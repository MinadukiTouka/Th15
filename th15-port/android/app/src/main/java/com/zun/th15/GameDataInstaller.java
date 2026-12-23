package com.zun.th15;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * Imports the player's own original TH15 data through Android's document
 * picker. Every byte is copied while hashing, then the exact size and SHA-256
 * of the supported Japanese 1.00b files are checked before replacing the
 * previous complete file. A failed import never overwrites a valid old file.
 */
final class GameDataInstaller {
    private static final String TH15_SHA256 =
            "f3802e71db30f99b86d61b6e98b8325716c5cbae892547c563dded7837862ae7";
    private static final String THBGM_SHA256 =
            "6bba47e9cb7534c5a3eabc16d3cd2b9cbbee445b2d1dc6e60379ec17c732480a4";

    interface Progress {
        void update(String name, int percent);
    }

    static final class Source {
        final String name;
        final Uri uri;

        Source(String name, Uri uri) {
            this.name = name;
            this.uri = uri;
        }
    }

    private GameDataInstaller() {}

    static long expectedSize(String name) {
        if ("th15.dat".equals(name)) return 77453661L;
        if ("thbgm.dat".equals(name)) return 490441728L;
        return -1;
    }

    /** Returns null for unrelated files, so selecting extra files is harmless. */
    static Source identify(Context context, Uri uri) throws IOException {
        String display = null;
        long declaredSize = -1;
        try {
            try (Cursor cursor = context.getContentResolver().query(uri,
                    new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    int sizeColumn = cursor.getColumnIndex(OpenableColumns.SIZE);
                    if (nameColumn >= 0 && !cursor.isNull(nameColumn)) display = cursor.getString(nameColumn);
                    if (sizeColumn >= 0 && !cursor.isNull(sizeColumn)) declaredSize = cursor.getLong(sizeColumn);
                }
            }
        } catch (RuntimeException ignored) {
            // Some document providers reject projections or disappear while
            // the picker returns. Identification below can still use size.
        }
        String name = null;
        if (display != null) {
            int slash = Math.max(display.lastIndexOf('/'), display.lastIndexOf('\\'));
            if (slash >= 0) display = display.substring(slash + 1);
            name = display.toLowerCase(Locale.ROOT);
        }
        if ("th15.dat".equals(name) || "thbgm.dat".equals(name)) return new Source(name, uri);
        // Download managers and document providers may rename a file on save,
        // omit DISPLAY_NAME, or append "(1)". Use the exact original byte
        // length as a content hint; importOne still verifies the full digest.
        if (declaredSize < 0) {
            try (AssetFileDescriptor fd = context.getContentResolver().openAssetFileDescriptor(uri, "r")) {
                if (fd != null) declaredSize = fd.getLength();
            } catch (IOException | RuntimeException ignored) {
            }
        }
        if (declaredSize == expectedSize("th15.dat")) return new Source("th15.dat", uri);
        if (declaredSize == expectedSize("thbgm.dat")) return new Source("thbgm.dat", uri);
        return null;
    }

    static void importOne(Context context, File dataDir, Source source, Progress progress)
            throws IOException {
        if (!dataDir.isDirectory() && !dataDir.mkdirs()) {
            throw new IOException("无法创建数据目录");
        }
        final long expected = expectedSize(source.name);
        if (expected < 0) throw new IOException("不支持的文件：" + source.name);
        File temporary = new File(dataDir, source.name + ".import");
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (Exception e) {
            throw new IOException("SHA-256 unavailable", e);
        }
        long done = 0;
        int lastPercent = -1;
        try (InputStream input = context.getContentResolver().openInputStream(source.uri)) {
            if (input == null) throw new IOException("无法读取所选文件");
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                byte[] buffer = new byte[1 << 20];
                int read;
                while ((read = input.read(buffer)) > 0) {
                    done += read;
                    if (done > expected) throw new IOException(source.name + " 文件过大，不是对应的原版 1.00b 文件");
                    output.write(buffer, 0, read);
                    digest.update(buffer, 0, read);
                    int percent = (int) (done * 100 / expected);
                    if (percent != lastPercent) {
                        lastPercent = percent;
                        progress.update(source.name, percent);
                    }
                }
                output.getFD().sync();
            }
        } catch (IOException e) {
            temporary.delete();
            throw e;
        }
        if (done != expected) {
            temporary.delete();
            throw new IOException(source.name + " 大小不符：读取到 " + done
                    + " 字节，日文原版 1.00b 应为 " + expected + " 字节");
        }
        String actual = hex(digest.digest());
        String expectedHash = "th15.dat".equals(source.name) ? TH15_SHA256 : THBGM_SHA256;
        if (!expectedHash.equals(actual)) {
            temporary.delete();
            throw new IOException(source.name + " 校验失败：SHA-256 " + actual
                    + "，不是支持的原版日文 1.00b 文件");
        }
        File target = new File(dataDir, source.name);
        if (!temporary.renameTo(target)) {
            if (target.exists() && !target.delete()) {
                temporary.delete();
                throw new IOException("无法替换旧文件：" + source.name);
            }
            if (!temporary.renameTo(target)) {
                temporary.delete();
                throw new IOException("无法保存：" + source.name);
            }
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) text.append(String.format("%02x", b & 0xff));
        return text.toString();
    }
}
