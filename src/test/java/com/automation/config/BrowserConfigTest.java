package com.automation.config;

/** Run directly with test resources on the classpath. No browser required. */
public final class BrowserConfigTest {

    private static final String KEY = "browser";

    public static void main(String[] args) {
        String previous = System.getProperty(KEY);
        try {
            System.clearProperty(KEY);
            checkBrowser("chrome");
            System.setProperty(KEY, " CHROME ");
            checkBrowser("chrome");
            System.setProperty(KEY, "FIREFOX");
            checkBrowser("firefox");
            System.setProperty(KEY, "Edge");
            checkBrowser("edge");

            for (String value : new String[]{"", " ", "synthetic-marker", "chrome\nsynthetic-marker"}) {
                System.setProperty(KEY, value);
                try {
                    ConfigReader.browser();
                    throw new AssertionError("Accepted an invalid browser setting");
                } catch (IllegalArgumentException e) {
                    if (!e.getMessage().contains(KEY) || e.getMessage().contains("synthetic-marker")
                            || e.getCause() != null) {
                        throw new AssertionError("Expected a safe diagnostic naming the browser setting");
                    }
                }
            }
        } finally {
            if (previous == null) {
                System.clearProperty(KEY);
            } else {
                System.setProperty(KEY, previous);
            }
        }
    }

    private static void checkBrowser(String expected) {
        if (!expected.equals(ConfigReader.browser())) {
            throw new AssertionError("Incorrect browser selection");
        }
    }
}
