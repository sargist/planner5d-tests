package framework.config;

import api.config.PropertiesReader;

import java.util.Arrays;
import java.util.List;

public final class TestConfig {

    private static final PropertiesReader READER = new PropertiesReader("config");

    private TestConfig() {
    }

    public static String baseUrl() {
        return READER.get("base.url");
    }

    public static String browser() {
        return READER.getOrDefault("browser", "chrome");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(READER.getOrDefault("headless", "false"));
    }

    public static int windowWidth() {
        return Integer.parseInt(READER.getOrDefault("window.width", "1600"));
    }

    public static int windowHeight() {
        return Integer.parseInt(READER.getOrDefault("window.height", "950"));
    }

    public static List<String> blockedHosts() {
        return Arrays.stream(READER.getOrDefault("blocked.hosts", "").split(","))
                .map(String::trim)
                .filter(host -> !host.isEmpty())
                .toList();
    }

    public static long implicitWait() {
        return Long.parseLong(READER.getOrDefault("implicit.wait", "0"));
    }

    public static long explicitWait() {
        return Long.parseLong(READER.getOrDefault("explicit.wait", "30"));
    }

    public static long editorLoadTimeout() {
        return Long.parseLong(READER.getOrDefault("editor.load.timeout", "90"));
    }

    public static long pageLoadTimeout() {
        return Long.parseLong(READER.getOrDefault("page.load.timeout", "60"));
    }
}
