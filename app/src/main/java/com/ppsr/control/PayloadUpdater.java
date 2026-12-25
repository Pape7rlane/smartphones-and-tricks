package com.ppsr.control;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Enumeration;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** The only downloader for both initial setup and manual server updates. */
final class PayloadUpdater {
    private static final String ZIP_ROOT = "build/";
    private static final long MAX_ARCHIVE_BYTES = 64L * 1024 * 1024;
    private static final long MAX_EXTRACTED_BYTES = 256L * 1024 * 1024;

    interface Progress {
        void show(String status);
    }

    private PayloadUpdater() {}

    // Serialize across activity recreation. Configuration readers never start a download.
    static synchronized int prepare(Context context, boolean force, Progress progress)
            throws IOException {
        File root = ServerFiles.directory(context);
        if (!force && ready(root)) return 0;
        String version = PayloadVersion.fromUrl(PayloadVersion.SOURCE, ServerFiles.installedVersion(root));
        File cache = context.getCacheDir();
        File archive = new File(cache, "ppsr-payload.zip");
        File staging = new File(cache, "ppsr-payload");
        try {
            progress.show("正在下载服务端…");
            download(archive, progress);
            progress.show("正在解压服务端…");
            deleteTree(staging);
            if (!staging.mkdir()) throw new IOException("无法创建解压目录");
            int files = extract(archive, staging);
            if (!StorageAccess.isGranted(context)) {
                throw new IOException(UiLanguage.text(context, R.string.storage_access_required));
            }
            progress.show("正在安装服务端…");
            ServerFiles.installFromDirectory(root, staging, version);
            return files;
        } finally {
            archive.delete();
            deleteTree(staging);
        }
    }

    static boolean ready(File root) throws IOException {
        return !ServerFiles.installedVersion(root).isEmpty() && ServerFiles.complete(root);
    }

    private static void download(File target, Progress progress) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(PayloadVersion.SOURCE).openConnection();
        try {
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setUseCaches(false);
            connection.setRequestProperty("User-Agent", "ppSR-android");
            connection.setRequestProperty("Accept-Encoding", "identity");
            int status = connection.getResponseCode();
            if (status != 200) throw new IOException("HTTP " + status);
            long length = connection.getContentLengthLong();
            if (length > MAX_ARCHIVE_BYTES) throw new IOException("安装包过大");
            long total = 0;
            long previous = -1;
            try (InputStream input = connection.getInputStream();
                 OutputStream output = new FileOutputStream(target)) {
                byte[] buffer = new byte[32768];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > MAX_ARCHIVE_BYTES) throw new IOException("安装包过大");
                    output.write(buffer, 0, count);
                    long value = length > 0 ? total * 100 / length : total / 1048576;
                    if (value != previous) {
                        progress.show("正在下载服务端 " + value + (length > 0 ? "%" : " MB"));
                        previous = value;
                    }
                }
            }
            if (length >= 0 && total != length) throw new IOException("下载不完整");
        } finally {
            connection.disconnect();
        }
    }

    static int extract(File archive, File staging) throws IOException {
        int files = 0;
        long total = 0;
        byte[] buffer = new byte[32768];
        // Require a central directory so truncated downloads cannot be installed.
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName().replace('\\', '/');
                if (!name.startsWith(ZIP_ROOT) || entry.isDirectory()) continue;
                String relative = name.substring(ZIP_ROOT.length());
                if (relative.isEmpty() || relative.startsWith("/") || relative.contains("..")) {
                    throw new IOException("压缩包路径无效");
                }
                // Windows packaging output is not part of the Android runtime.
                if (relative.startsWith("ppsr/") || relative.equals(".payload-version")
                        || relative.startsWith("logs/") || relative.endsWith(".bak")) continue;
                File target = new File(staging, relative);
                File parent = target.getParentFile();
                if (!parent.isDirectory() && !parent.mkdirs()) throw new IOException("无法创建 " + parent);
                if (!target.createNewFile()) throw new IOException("压缩包内有重复文件");
                CRC32 crc = new CRC32();
                try (InputStream input = zip.getInputStream(entry);
                     OutputStream output = new FileOutputStream(target)) {
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        total += count;
                        if (total > MAX_EXTRACTED_BYTES) throw new IOException("解压文件过大");
                        crc.update(buffer, 0, count);
                        output.write(buffer, 0, count);
                    }
                }
                if (entry.getCrc() != crc.getValue()) throw new IOException("文件校验失败 " + name);
                files++;
            }
        }
        return files;
    }

    private static void deleteTree(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        file.delete();
    }
}
