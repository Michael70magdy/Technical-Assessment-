package utilities;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public final class TestConfig {
    private static final Properties PROPERTIES = load();

    private TestConfig() {
    }

    public static String property(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing configuration: " + key);
        }
        return value;
    }

    private static Properties load() {
        try (InputStream input = TestConfig.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties was not found on the test classpath");
            }
            Properties properties = new Properties();
            properties.load(input);
            try (InputStream local = TestConfig.class.getResourceAsStream("/config.local.properties")) {
                if (local != null) properties.load(local);
            }
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
    }

    public static String baseUrl() {
        return System.getProperty("baseUrl", property("base.url")).replaceAll("/+$", "");
    }

    public static Duration waitTimeout() {
        long seconds = Long.parseLong(System.getProperty("wait.seconds", property("wait.seconds")));
        if (seconds <= 0) {
            throw new IllegalStateException("wait.seconds must be positive");
        }
        return Duration.ofSeconds(seconds);
    }

    public static boolean headless() {
        return Boolean.getBoolean("headless");
    }

    public static String accountEmail(String alias) {
        return accountValue(alias, "email");
    }

    public static String accountPassword(String alias) {
        return accountValue(alias, "password");
    }

    public static String accountScreenName(String alias) {
        if (!"defaultAccount".equalsIgnoreCase(alias)) {
            throw new IllegalArgumentException("Only defaultAccount is configured");
        }
        String value = System.getenv("OL_SCREEN_NAME");
        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty("account.defaultaccount.screenname");
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set account.defaultaccount.screenname in resources/config.properties");
        }
        return value;
    }

    private static String accountValue(String alias, String field) {
        if (!"defaultAccount".equalsIgnoreCase(alias)) {
            throw new IllegalArgumentException("Only defaultAccount is configured");
        }
        String key = "account.defaultaccount." + field;
        String environmentVariable = field.equals("email") ? "OL_EMAIL" : "OL_PASSWORD";
        String environmentValue = System.getenv(environmentVariable);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + key + " in resources/config.properties");
        }
        if ("reader@example.com".equals(value) || "example-password".equals(value)) {
            throw new IllegalStateException(
                    "Replace the sample account values in resources/config.properties " +
                    "with an activated Open Library test account, or set OL_EMAIL and OL_PASSWORD");
        }
        return value;
    }
}


