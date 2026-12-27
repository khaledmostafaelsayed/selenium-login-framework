
package com.automation.config;

import java.io.InputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Locale;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config/config.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Configuration file not found");
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load configuration file", e);
        }
    }

    private ConfigReader() {
    }

    public static String baseUrl() {
        String value = getProperty("base.url");
        try {
            URI uri = new URI(value);
            int port = uri.getPort();
            if (("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null && uri.getRawUserInfo() == null
                    && (port == -1 || (port > 0 && port <= 65535))) {
                return value;
            }
        } catch (URISyntaxException ignored) {
            // URI syntax errors can include the entire supplied URL.
        }
        throw new IllegalArgumentException(
                "Invalid base.url setting. Expected an HTTP(S) URL with a host, valid port and no user info.");
    }

    public static String browser() {
        String browser = getProperty("browser").toLowerCase(Locale.ROOT);
        return switch (browser) {
            case "chrome", "firefox", "edge" -> browser;
            default -> throw new IllegalArgumentException(
                    "Invalid browser setting. Expected chrome, firefox or edge.");
        };
    }

    public static boolean isHeadless() {
        String value = getProperty("headless");
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("Invalid headless setting. Expected true or false.");
    }

    public static Duration explicitWait() {
        String value = getProperty("explicit.wait");
        try {
            long seconds = Long.parseLong(value);
            if (seconds > 0) {
                return Duration.ofSeconds(seconds);
            }
        } catch (NumberFormatException ignored) {
            // The parser includes the supplied value in its exception message.
        }
        throw new IllegalArgumentException("Invalid explicit.wait setting. Expected positive whole seconds.");
    }

    public static String getProperty(String key) {

        // Allow overriding configuration from command line
        String value = System.getProperty(
                key, properties.getProperty(key));

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing configuration property: " + key);
        }

        return value.trim();
    }
}
