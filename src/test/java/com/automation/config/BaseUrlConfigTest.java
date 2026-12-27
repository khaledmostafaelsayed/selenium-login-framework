package com.automation.config;

/** Run directly with test resources on the classpath. No network access required. */
public final class BaseUrlConfigTest {

    private static final String KEY = "base.url";

    public static void main(String[] args) {
        String previous = System.getProperty(KEY);
        try {
            System.clearProperty(KEY);
            ConfigReader.baseUrl();

            for (String url : new String[]{"http://localhost:8080", "HTTPS://demo.invalid/login?lang=en#form",
                    "http://[::1]:65535/path%20name"}) {
                System.setProperty(KEY, " " + url + " ");
                if (!url.equals(ConfigReader.baseUrl())) {
                    throw new AssertionError("Unexpected change to the configured URL");
                }
            }

            for (String value : new String[]{" ", "/login", "//demo.invalid", "https:///login",
                    "file:///login", "https://marker@demo.invalid", "http://demo.invalid:0",
                    "http://demo.invalid:65536", "https://demo.invalid/marker path"}) {
                System.setProperty(KEY, value);
                try {
                    ConfigReader.baseUrl();
                    throw new AssertionError("Accepted an invalid base URL");
                } catch (IllegalArgumentException e) {
                    if (!e.getMessage().contains(KEY) || e.getMessage().contains("marker")
                            || e.getCause() != null) {
                        throw new AssertionError("Expected a safe diagnostic naming the URL setting");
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
}
