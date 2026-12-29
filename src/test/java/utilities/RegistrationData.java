package utilities;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

public record RegistrationData(String email, String screenName, String password) {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static RegistrationData generate() {
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        byte[] randomBytes = new byte[18];
        RANDOM.nextBytes(randomBytes);
        String password = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes) + "Aa1!";
        return new RegistrationData("reader." + id + "@example.test", "Reader" + id, password);
    }

    @Override
    public String toString() {
        return "RegistrationData[redacted]";
    }
}

