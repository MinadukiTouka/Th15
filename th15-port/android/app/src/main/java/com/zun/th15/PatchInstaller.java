package com.zun.th15;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Extracts a built-in language diff pack from APK assets into
 * <data>/patches/<language>/ so the native renderer can read it with fopen.
 *
 * The archive checksum is verified before use. Extraction goes to a sibling
 * .part directory and is renamed only after every entry and the marker were
 * written; a killed launcher can therefore never expose a half-extracted pack
 * as complete. No base th15.dat is duplicated here.
 */
final class PatchInstaller {
    // Keep in sync with localization/{zh,en}/manifest.json.
    private static final String ZH_SHA256 =
            "2d58cdf506954f3a689438a1764e129af904c1ea8a2c6983cba36e698cc2340f";
    private static final String EN_SHA256 =
            "7bf486f55694caad2d3e277077b67d17839cb5381fa01e7b4b5e600377a6a98f";
    private static final String MARKER = ".complete";

    private PatchInstaller() {}

    private static String expectedDigest(String language) throws IOException {
        if (LaunchSettings.LANG_ZH.equals(language)) return ZH_SHA256;
        if (LaunchSettings.LANG_EN.equals(language)) return EN_SHA256;
        throw new IOException("没有可用的 " + language + " 语言差异包");
    }

    static void installIfNeeded(Context context, File dataDir, String language) throws IOException {
        if (LaunchSettings.LANG_JA.equals(language)) return;
        if (!LaunchSettings.isGameLanguageAvailable(language)) {
            throw new IOException("所选语言差异包未内置：" + language);
        }
        final String expected = expectedDigest(language);
        final String asset = "i18n/th15_" + language + ".zip";
        File patches = new File(dataDir, "patches");
        if (!patches.isDirectory() && !patches.mkdirs()) throw new IOException("无法创建 patches 目录");
        File target = new File(patches, language);
        File marker = new File(target, MARKER);
        if (marker.isFile() && expected.equals(readSmall(marker))) return;

        MessageDigest digest = sha256();
        try (InputStream in = context.getAssets().open(asset)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) digest.update(buffer, 0, read);
        }
        String actual = hex(digest.digest());
        if (!expected.equals(actual)) {
            throw new IOException("内置语言包校验失败：" + actual);
        }

        File tmp = new File(patches, language + ".part");
        deleteTree(tmp);
        if (!tmp.mkdirs()) throw new IOException("无法创建临时语言包目录");
        try {
            String root = tmp.getCanonicalPath() + File.separator;
            int files = 0;
            try (ZipInputStream zip = new ZipInputStream(context.getAssets().open(asset))) {
                ZipEntry entry;
                byte[] buffer = new byte[64 * 1024];
                while ((entry = zip.getNextEntry()) != null) {
                    if (entry.isDirectory()) continue;
                    String name = entry.getName().replace('\\', '/');
                    if (name.startsWith("/") || name.contains("..") || name.indexOf(':') >= 0) {
                        throw new IOException("非法语言包路径：" + name);
                    }
                    File out = new File(tmp, name);
                    if (!out.getCanonicalPath().startsWith(root)) {
                        throw new IOException("语言包路径越界：" + name);
                    }
                    File parent = out.getParentFile();
                    if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                        throw new IOException("无法创建语言包子目录");
                    }
                    try (FileOutputStream os = new FileOutputStream(out)) {
                        int read;
                        while ((read = zip.read(buffer)) > 0) os.write(buffer, 0, read);
                    }
                    files++;
                }
            }
            if (files == 0) throw new IOException("语言包为空");
            File newMarker = new File(tmp, MARKER);
            try (FileOutputStream os = new FileOutputStream(newMarker)) {
                os.write((expected + "\n").getBytes(StandardCharsets.US_ASCII));
                os.getFD().sync();
            }
            deleteTree(target);
            if (!tmp.renameTo(target)) throw new IOException("无法启用已释放的语言包");
        } finally {
            if (tmp.exists()) deleteTree(tmp);
        }
    }

    private static MessageDigest sha256() throws IOException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (Exception e) {
            throw new IOException("SHA-256 unavailable", e);
        }
    }

    private static String readSmall(File file) {
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] bytes = new byte[128];
            int n = in.read(bytes);
            return n <= 0 ? "" : new String(bytes, 0, n, StandardCharsets.US_ASCII).trim();
        } catch (IOException e) {
            return "";
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) text.append(String.format("%02x", b & 0xff));
        return text.toString();
    }

    private static void deleteTree(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
