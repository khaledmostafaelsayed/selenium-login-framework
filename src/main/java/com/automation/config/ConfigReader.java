
package com.automation.config;

import java.io.InputStream;
import java.io.IOException;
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
