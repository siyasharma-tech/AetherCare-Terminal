import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** Basic salted SHA-256. The database stores "salt:hash" (both in hex), never the password. */
final class PasswordHasher {
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() { }

    /** A new random salt every time, so equal passwords get different stored values. */
    static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltHex = toHex(salt);
        return saltHex + ":" + sha256(saltHex + password);
    }

    /** Hashes the typed password with the stored salt and compares the results. */
    static boolean matches(String password, String stored) {
        int colon = stored.indexOf(':');
        if (colon < 0) {
            return false;
        }
        String expected = stored.substring(colon + 1);
        String actual = sha256(stored.substring(0, colon) + password);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 is not available.", error);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b & 0xff));
        }
        return hex.toString();
    }
}
