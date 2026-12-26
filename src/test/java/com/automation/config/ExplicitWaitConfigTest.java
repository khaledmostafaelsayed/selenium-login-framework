package com.automation.config;

import java.time.Duration;

/** Run directly with test resources on the classpath. No browser required. */
public final class ExplicitWaitConfigTest {

    private static final String KEY = "explicit.wait";

    public static void main(String[] args) {
        String previous = System.getProperty(KEY);
        try {
            System.clearProperty(KEY);
            checkSeconds(10);
            System.setProperty(KEY, "1");
            checkSeconds(1);
            System.setProperty(KEY, " 15 ");
            checkSeconds(15);

            for (String value : new String[]{"", " ", "0", "-1", "1.5", "synthetic-invalid", "9223372036854775808"}) {
                System.setProperty(KEY, value);
                expectInvalid();
            }
        } finally {
            if (previous == null) {
                System.clearProperty(KEY);
            } else {
                System.setProperty(KEY, previous);
            }
        }
    }

    private static void checkSeconds(long expected) {
        if (!Duration.ofSeconds(expected).equals(ConfigReader.explicitWait())) {
            throw new AssertionError("Wrong explicit wait duration");
        }
    }

    private static void expectInvalid() {
        try {
            ConfigReader.explicitWait();
            throw new AssertionError("Accepted an invalid explicit wait");
        } catch (IllegalArgumentException e) {
            if (!e.getMessage().contains(KEY) || e.getMessage().contains("synthetic-invalid")
                    || e.getCause() != null) {
                throw new AssertionError("Expected a safe diagnostic naming the explicit wait setting");
            }
        }
    }
}
