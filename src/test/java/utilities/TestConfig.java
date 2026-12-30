package utilities;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public final class TestConfig {
    private static final Properties PROPERTIES = load();
    private static final ThreadLocal<String> LOCAL_URL = new ThreadLocal<>();

    private TestConfig() {
    }

    private static Properties load() {
        try (InputStream input = TestConfig.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties was not found on the test classpath");
            }
            Properties properties = new Properties();
            properties.load(input);
            if ("live".equalsIgnoreCase(System.getProperty("test.site", properties.getProperty("test.site", "local")))) {
                try (InputStream local = TestConfig.class.getResourceAsStream("/config.local.properties")) {
                    if (local != null) properties.load(local);
                }
            }
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
    }

    public static String baseUrl() {
        if (useLocalSite()) {
            String url = LOCAL_URL.get();
            if (url == null) throw new IllegalStateException("Local test site has not started");
            return url;
        }
        return System.getProperty("baseUrl", "https://openlibrary.org").replaceAll("/+$", "");
    }

    public static boolean useLocalSite() {
        String mode = System.getProperty("test.site", PROPERTIES.getProperty("test.site", "local"));
        if (!mode.equalsIgnoreCase("local") && !mode.equalsIgnoreCase("live")) {
            throw new IllegalStateException("test.site must be local or live");
        }
        return mode.equalsIgnoreCase("local");
    }

    public static void setLocalUrl(String url) { LOCAL_URL.set(url); }
    public static void clearLocalUrl() { LOCAL_URL.remove(); }

    public static Duration waitTimeout() {
        long seconds = Long.parseLong(System.getProperty("wait.seconds", "20"));
        if (seconds <= 0) {
            throw new IllegalStateException("wait.seconds must be positive");
        }
        return Duration.ofSeconds(seconds);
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
        String value = useLocalSite() ? null : System.getenv("OL_SCREEN_NAME");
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
        String environmentValue = useLocalSite() ? null : System.getenv(environmentVariable);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + key + " in resources/config.properties");
        }
        if (!useLocalSite() && ("reader@example.com".equals(value) || "example-password".equals(value))) {
            throw new IllegalStateException(
                    "Replace the sample account values in resources/config.properties " +
                    "with an activated Open Library test account, or set OL_EMAIL and OL_PASSWORD");
        }
        return value;
    }
}


