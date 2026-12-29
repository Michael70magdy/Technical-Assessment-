package utilities;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

public record RegistrationData(String email, String screenName, String password) {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static RegistrationData generate() {
        return generate("Reader");
    }

    public static RegistrationData generate(String prefix) {
        if (prefix == null || !prefix.matches("[A-Za-z]{1,8}")) {
            throw new IllegalArgumentException("Name prefix must contain 1 to 8 letters");
        }
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        byte[] randomBytes = new byte[18];
        RANDOM.nextBytes(randomBytes);
        String password = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes) + "Aa1!";
        return new RegistrationData("reader." + id + "@example.test", prefix + id, password);
    }

    @Override
    public String toString() {
        return "RegistrationData[redacted]";
    }
}

