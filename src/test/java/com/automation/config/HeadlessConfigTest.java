package com.automation.config;

/**
 * Offline check. Run this class directly with test resources on the classpath.
 * No browser or external dependencies are required.
 */
public final class HeadlessConfigTest {

    public static void main(String[] args) {
        String previous = System.getProperty("headless");
        try {
            checkMode("true", true);
            checkMode("  TrUe ", true);
            checkMode("false", false);
            checkMode("FALSE", false);
            for (String value : new String[]{"tru", "yes", "1", "0", " ", "synthetic-invalid"}) {
                expectInvalid(value);
            }
        } finally {
            if (previous == null) {
                System.clearProperty("headless");
            } else {
                System.setProperty("headless", previous);
            }
        }
    }

    private static void checkMode(String value, boolean expected) {
        System.setProperty("headless", value);
        if (ConfigReader.isHeadless() != expected) {
            throw new AssertionError("Incorrect headless mode");
        }
    }

    private static void expectInvalid(String value) {
        System.setProperty("headless", value);
        try {
            ConfigReader.isHeadless();
            throw new AssertionError("Accepted an invalid headless setting");
        } catch (IllegalArgumentException e) {
            if (!e.getMessage().contains("headless") || e.getMessage().contains("synthetic-invalid")) {
                throw new AssertionError("Expected a safe diagnostic naming the headless setting");
            }
        }
    }
}
