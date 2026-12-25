package com.ppsr.control;

import java.io.IOException;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Server release families (e.g. 4.8.5X) are independent of the APK versionCode. */
final class PayloadVersion {
    static final String CURRENT = "4.8.5X";
    static final String SOURCE = "https://file.garden/aewBviVxx2XDWgM-/4.8.5X/build.zip";
    // Re-download once when upgrading from a bundled installation.
    private static final String CURRENT_MARKER = CURRENT + "-4";
    private static final Pattern FAMILY = Pattern.compile("([0-9]{1,4})\\.([0-9]{1,4})\\.([0-9])X");
    private static final Pattern PATH = Pattern.compile("/([^/]+)/build\\.zip$");

    private PayloadVersion() {}

    static String fromUrl(String value, String installed) throws IOException {
        if (value == null || value.isEmpty()) throw new IOException("更新配置缺少服务端下载地址");
        URL url = new URL(value);
        Matcher path = PATH.matcher(url.getPath());
        if (!"https".equals(url.getProtocol()) || url.getHost().isEmpty() || !path.find()) {
            throw new IOException("无效的服务端下载地址");
        }
        String version = path.group(1);
        requireCurrentOrNewer(version, installed);
        return version;
    }

    private static int number(String version) {
        Matcher match = FAMILY.matcher(version);
        if (!match.matches()) return -1;
        return Integer.parseInt(match.group(1)) * 100000
                + Integer.parseInt(match.group(2)) * 10 + Integer.parseInt(match.group(3));
    }

    static void requireCurrentOrNewer(String version, String installed) throws IOException {
        int candidate = number(version);
        if (candidate < 0) throw new IOException("无法识别服务端版本");
        if (candidate < Math.max(number(CURRENT), number(installed))) {
            throw new IOException("已阻止降级到 " + version);
        }
    }

    static String marker(String version) {
        return CURRENT.equals(version) ? CURRENT_MARKER : version;
    }

    static String fromMarker(String marker) {
        if (CURRENT_MARKER.equals(marker)) return CURRENT;
        // Keep a newer downloaded server across restarts. Reinstall untrusted legacy markers.
        return number(marker) > number(CURRENT) ? marker : "";
    }
}
