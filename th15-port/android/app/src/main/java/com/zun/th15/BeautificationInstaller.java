package com.zun.th15;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Releases the supplied TH15 beautification archive from APK assets into
 * <data>/beautification/ only when the user enables the switch.
 *
 * The 80,977,315-byte archive is verified by SHA-256 while copying. Its bytes
 * are an unmodified copy of the submitted pack's th15.dat (the pack's preview
 * PNGs and desktop.ini are not used by the game). Extraction commits through a
 * sibling .part file and a digest marker, so a killed launcher cannot leave a
 * truncated archive under the final name.
 */
final class BeautificationInstaller {
    static final String ASSET = "beautification/th15.dat";
    static final String SHA256 =
            "88630e1149788eda691a7392c33101befbb59188b7c4f743602eb5bd2b446c50";
    private static final long SIZE = 80977315L;
    private static final String MARKER = ".complete";
    private static final String NAME = "th15.dat";

    private BeautificationInstaller() {}

    static File directory(File dataDir) {
        return new File(dataDir, "beautification");
    }

    static File archive(File dataDir) {
        return new File(directory(dataDir), NAME);
    }

    static boolean isInstalled(File dataDir) {
        File archive = archive(dataDir);
        return archive.isFile() && archive.length() == SIZE
                && SHA256.equals(readSmall(new File(directory(dataDir), MARKER)));
    }

    static void installIfNeeded(Context context, File dataDir) throws IOException {
        if (!BuildConfig.BEAUTIFICATION_PACK_AVAILABLE) {
            throw new IOException("此安装包未内置美化包");
        }
        if (isInstalled(dataDir)) return;
        File dir = directory(dataDir);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("无法创建 beautification 目录");
        File target = new File(dir, NAME);
        File tmp = new File(dir, NAME + ".part");
        MessageDigest digest = sha256();
        long total = 0;
        try (InputStream in = context.getAssets().open(ASSET);
             FileOutputStream out = new FileOutputStream(tmp)) {
            byte[] buffer = new byte[1 << 20];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                digest.update(buffer, 0, read);
                total += read;
            }
            out.getFD().sync();
        } catch (IOException e) {
            tmp.delete();
            throw e;
        }
        String actual = hex(digest.digest());
        if (total != SIZE || !SHA256.equals(actual)) {
            tmp.delete();
            throw new IOException("内置美化包校验失败：" + actual);
        }
        if (target.exists() && !target.delete()) {
            tmp.delete();
            throw new IOException("无法替换旧的美化包");
        }
        if (!tmp.renameTo(target)) {
            tmp.delete();
            throw new IOException("无法启用已释放的美化包");
        }
        File marker = new File(dir, MARKER);
        File markerTmp = new File(dir, MARKER + ".tmp");
        try (FileOutputStream out = new FileOutputStream(markerTmp)) {
            out.write((SHA256 + "\n").getBytes(StandardCharsets.US_ASCII));
            out.getFD().sync();
        }
        if (marker.exists() && !marker.delete()) {
            throw new IOException("无法更新美化包校验标记");
        }
        if (!markerTmp.renameTo(marker)) throw new IOException("无法保存美化包校验标记");
    }

    private static MessageDigest sha256() throws IOException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (Exception e) {
            throw new IOException("SHA-256 unavailable", e);
        }
    }

    private static String readSmall(File file) {
        if (!file.isFile()) return "";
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
}
