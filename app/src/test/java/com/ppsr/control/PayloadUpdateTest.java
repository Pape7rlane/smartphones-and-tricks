package com.ppsr.control;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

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

    @Test public void oldMarkerForcesOneBundledReinstall() {
        assertEquals("", PayloadVersion.fromMarker("4.8.5X-2"));
        assertEquals("", PayloadVersion.fromMarker("4.6.5X"));
        assertEquals("4.8.5X", PayloadVersion.fromMarker(PayloadVersion.marker("4.8.5X")));
    }

    @Test public void checksArchiveBeforeReplacingServerFiles() throws Exception {
        File root = temp.getRoot();
        File file = new File(temp.newFolder("misc"), "hotfix.json");
        for (String invalid : new String[]{"{", "{}", "{\"OSBETAAndroid4.6.54\":{}}"}) {
            Files.write(file.toPath(), invalid.getBytes(StandardCharsets.UTF_8));
            assertThrows(IOException.class, () -> PayloadUpdater.verifyHotfix(root, "4.8.5X"));
        }
        for (String platform : new String[]{"Win", "Android"}) {
            String json = "{\"OSBETA" + platform + "4.8.51\":{}}";
            Files.write(file.toPath(), json.getBytes(StandardCharsets.UTF_8));
            PayloadUpdater.verifyHotfix(root, "4.8.5X");
        }
    }
}
