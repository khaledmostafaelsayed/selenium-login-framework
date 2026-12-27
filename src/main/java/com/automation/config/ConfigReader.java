
package com.automation.config;

import java.io.InputStream;
import java.io.IOException;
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
