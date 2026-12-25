package com.ppsr.control;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public class PayloadUpdateTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    private static String url(String version) {
        return "https://file.garden/example/" + version + "/build.zip";
    }

    @Test public void fetchesMainAndAllowsSameFamilyRepairs() throws Exception {
        assertTrue(ReleaseInfo.CONFIG_URL.endsWith("/main/update.json"));
        assertEquals("4.8.5X", PayloadVersion.fromUrl(url("4.8.5X") + "?t=1", "4.8.5X"));
    }

    @Test public void invalidSourcesNeverFallBack() {
        for (String source : new String[]{null, "", "http://example.org/4.8.5X/build.zip",
                url("unknown"), url("4.6.5X"), url("4.8.4X"), url("4.8.5X") + ".bak"}) {
            assertThrows(IOException.class, () -> PayloadVersion.fromUrl(source, ""));
        }
    }

    @Test public void newerDownloadSurvivesRestartAndCannotBeDowngraded() throws Exception {
        String newer = PayloadVersion.fromUrl(url("4.10.5X"), "4.9.5X");
        String installed = PayloadVersion.fromMarker(PayloadVersion.marker(newer));
        assertEquals("4.10.5X", installed);
        assertThrows(IOException.class, () -> PayloadVersion.fromUrl(url("4.9.5X"), installed));
        assertThrows(IOException.class, () -> PayloadVersion.fromUrl(url("4.8.5X"), installed));
    }

    @Test public void oldMarkerForcesOneDownload() {
        assertEquals("", PayloadVersion.fromMarker("4.8.5X-2"));
        assertEquals("", PayloadVersion.fromMarker("4.8.5X-3"));
        assertEquals("", PayloadVersion.fromMarker("4.6.5X"));
        assertEquals("4.8.5X", PayloadVersion.fromMarker(PayloadVersion.marker("4.8.5X")));
    }

    private static void write(ZipOutputStream zip, String path) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(path.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    @Test public void firstDownloadAndRepairKeepPlayerData() throws Exception {
        assertEquals("https://file.garden/aewBviVxx2XDWgM-/4.8.5X/build.zip", PayloadVersion.SOURCE);
        File root = new File(temp.getRoot(), "ppSR");
        File archive = temp.newFile("build.zip");
        File staging = temp.newFolder("staging");
        assertFalse(PayloadUpdater.ready(root));
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(archive.toPath()))) {
            for (String file : new String[]{"ppsr.pyc", "game/gameserver.pyc", "game/router.pyc",
                    "dispatch/dispatchserver.pyc", "msg/classes_pb2.pyc",
                    "misc/persistent.json", "misc/freesr-data.json",
                    "misc/resources/Config/LevelOutput/CustomEntrance.json",
                    "misc/resources/Excel/MapDefaultEntrance.json", "ppsr/ppsr.pkg"}) {
                write(zip, "build/" + file);
            }
        }
        assertEquals(9, PayloadUpdater.extract(archive, staging));
        ServerFiles.installFromDirectory(root, staging, "4.8.5X");
        assertTrue(PayloadUpdater.ready(root));
        assertFalse(new File(root, "build").exists());
        assertFalse(new File(root, "ppsr").exists());
        assertFalse(new File(root, "misc/hotfix.json").exists());
        String[] userFiles = {"misc/persistent.json", "misc/freesr-data.json",
                "misc/persistent.json.pre-entry-id.bak", "logs/server.log"};
        for (String name : userFiles) {
            File file = new File(root, name);
            Files.createDirectories(file.getParentFile().toPath());
            Files.write(file.toPath(), new byte[]{42});
        }
        Files.delete(new File(root, "ppsr.pyc").toPath());
        assertFalse(PayloadUpdater.ready(root));
        ServerFiles.installFromDirectory(root, staging, "4.8.5X");
        assertTrue(PayloadUpdater.ready(root));
        for (String name : userFiles) {
            assertArrayEquals(new byte[]{42}, Files.readAllBytes(new File(root, name).toPath()));
        }
    }

    @Test public void incompleteArchiveLeavesOldInstallationAlone() throws Exception {
        File root = temp.newFolder("ppSR");
        File old = new File(root, "ppsr.pyc");
        Files.write(old.toPath(), new byte[]{1});
        File empty = temp.newFolder("empty");
        assertThrows(IOException.class, () -> ServerFiles.installFromDirectory(root, empty, "4.8.5X"));
        assertArrayEquals(new byte[]{1}, Files.readAllBytes(old.toPath()));
        File archive = temp.newFile("bad.zip");
        Files.write(archive.toPath(), new byte[]{1});
        assertThrows(IOException.class, () -> PayloadUpdater.extract(archive, empty));
    }
}
