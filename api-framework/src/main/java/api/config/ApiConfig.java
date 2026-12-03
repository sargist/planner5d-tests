package api.config;

import api.model.Credentials;

import java.time.Duration;

public final class ApiConfig {

    private static final PropertiesReader READER = new PropertiesReader("api");

    private ApiConfig() {
    }

    public static String baseUrl() {
        return READER.get("api.base.url");
    }

    public static int connectTimeoutMs() {
        return Integer.parseInt(READER.getOrDefault("api.connect.timeout.ms", "10000"));
    }

    public static int readTimeoutMs() {
        return Integer.parseInt(READER.getOrDefault("api.read.timeout.ms", "30000"));
    }

    public static boolean logRequests() {
        return Boolean.parseBoolean(READER.getOrDefault("api.log.requests", "false"));
    }

    public static Duration saveDelay() {
        return Duration.ofSeconds(Long.parseLong(READER.getOrDefault("project.save.delay.seconds", "10")));
    }

    public static Credentials user() {
        return new Credentials(READER.get("user.email"), READER.get("user.password"));
    }
}
