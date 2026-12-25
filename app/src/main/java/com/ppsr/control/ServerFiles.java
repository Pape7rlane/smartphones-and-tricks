package com.ppsr.control;

import android.content.Context;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

final class ServerFiles {
    private ServerFiles() {}

    static File directory(Context context) {
        return new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), "ppSR");
    }

    static synchronized String installedVersion(Context context) throws IOException {
        return installedVersion(directory(context));
    }

    static String installedVersion(File root) throws IOException {
        File marker = new File(root, ".payload-version");
        if (!marker.isFile()) return "";
        return PayloadVersion.fromMarker(new String(
                Files.readAllBytes(marker.toPath()), StandardCharsets.UTF_8));
    }

    static File requireInstalled(Context context) throws IOException {
        if (!StorageAccess.isGranted(context)) {
            throw new IOException(UiLanguage.text(context, R.string.storage_access_required));
        }
        File root = directory(context);
        if (!new File(root, ".payload-version").isFile()) {
            throw new IOException("请等待服务端下载完成");
        }
        return root;
    }

    static boolean complete(File root) {
        for (String path : new String[]{"ppsr.pyc", "game/gameserver.pyc", "game/router.pyc",
                "dispatch/dispatchserver.pyc", "msg/classes_pb2.pyc",
                "misc/persistent.json", "misc/freesr-data.json",
                "misc/resources/Config/LevelOutput/CustomEntrance.json",
                "misc/resources/Excel/MapDefaultEntrance.json"}) {
            File file = new File(root, path);
            if (!file.isFile() || file.length() == 0) return false;
        }
        return true;
    }

    static void installFromDirectory(File destination, File source, String version)
            throws IOException {
        PayloadVersion.requireCurrentOrNewer(version, installedVersion(destination));
        if (!complete(source)) throw new IOException("服务端压缩包不完整");
        if (!destination.isDirectory() && !destination.mkdirs()) {
            throw new IOException("Cannot create " + destination);
        }
        Files.deleteIfExists(new File(destination, ".payload-version").toPath());
        clearStalePayload(destination, destination);
        copyDirectory(source, destination, destination);
        if (!complete(destination)) throw new IOException("服务端安装不完整");
        writeFile(new File(destination, ".payload-version"),
                PayloadVersion.marker(version).getBytes(StandardCharsets.UTF_8));
    }

    private static void copyDirectory(File source, File target, File serverRoot) throws IOException {
        File[] children = source.listFiles();
        if (children == null) throw new IOException("无法读取 " + source);
        if (!target.isDirectory() && !target.mkdirs()) throw new IOException("Cannot create " + target);
        for (File child : children) {
            File destination = new File(target, child.getName());
            if (child.isDirectory()) {
                copyDirectory(child, destination, serverRoot);
                continue;
            }
            if (isUserData(serverRoot, destination) && destination.isFile()) continue;
            try (InputStream input = new java.io.FileInputStream(child)) {
                writeFile(destination, input);
            }
        }
    }

    /**
     * Deletes every file under {@code dir} except user data and {@code logs/}, so
     * a payload update leaves no stale files from the previous build behind.
     * Directories that end up empty are removed too.
     */
    private static void clearStalePayload(File serverRoot, File dir) {
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (isUserData(serverRoot, child)) continue;
            if (child.equals(new File(serverRoot, "logs"))) continue;
            if (child.isDirectory()) {
                clearStalePayload(serverRoot, child);
                File[] remaining = child.listFiles();
                if (remaining != null && remaining.length == 0) child.delete();
            } else {
                child.delete();
            }
        }
    }

    private static void writeFile(File target, byte[] value) throws IOException {
        writeFile(target, new java.io.ByteArrayInputStream(value));
    }

    private static void writeFile(File target, InputStream input) throws IOException {
        File parent = target.getParentFile();
        if (parent == null) throw new IOException("Invalid target " + target);
        File temporary = File.createTempFile(".ppsr-", ".tmp", parent);
        try (OutputStream output = new FileOutputStream(temporary)) {
            byte[] buffer = new byte[16384];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        }
        try {
            Files.move(temporary.toPath(), target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicError) {
            try {
                Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException replaceError) {
                replaceError.addSuppressed(atomicError);
                throw replaceError;
            }
        } finally {
            if (temporary.exists()) temporary.delete();
        }
    }

    private static boolean isUserData(File serverRoot, File target) {
        File misc = new File(serverRoot, "misc");
        return target.equals(new File(misc, "persistent.json"))
                || target.equals(new File(misc, "persistent.json.bak"))
                || target.equals(new File(misc, "persistent.json.pre-entry-id.bak"))
                || target.equals(new File(misc, "freesr-data.json"));
    }
}
