package util;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.StringJoiner;

public final class PasswordUtil {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS =  600_000;
    private static final int KEY_LENGTH = 256; //32 bytes = 256 bits
    private static final int SALT_LENGTH = 16;

    private PasswordUtil() {}

    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    private static String encodeBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    private static byte[] decodeBase64(String data) {
        return Base64.getDecoder().decode(data);
    }

    private static byte[] generateHash(
            char[] password,
            byte[] salt,
            int iteration
    ) throws GeneralSecurityException
    {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iteration, KEY_LENGTH);
        try {
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(ALGORITHM);
            SecretKey key = keyFactory.generateSecret(spec);
            return key.getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    public static String hashPassword(char[] password) throws GeneralSecurityException {
        byte[] salt = generateSalt();
        byte[] hash = generateHash(password, salt, ITERATIONS);

        String encodedSALT = encodeBase64(salt);
        String encodeHash = encodeBase64(hash);

        StringJoiner joiner = new StringJoiner("$");
        joiner.add(ALGORITHM);
        joiner.add(Integer.toString(ITERATIONS));
        joiner.add(encodedSALT);
        joiner.add(encodeHash);

        return joiner.toString();
    }

    public static boolean verifyPassword(char[] password, String storedHash) throws GeneralSecurityException {
        if (storedHash == null || password == null) {
            return false;
        }

        String[] parts = storedHash.split("\\$", -1);

        if (parts.length != 4 ||
                !parts[0].equals(ALGORITHM) ||
                !parts[1].equals(Integer.toString(ITERATIONS)) ||
                parts[2].isBlank() ||
                parts[3].isBlank()
        ) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = decodeBase64(parts[2]);
            byte[] expectedHash = decodeBase64(parts[3]);

            if (salt.length != SALT_LENGTH || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] generatedHash = generateHash(password, salt, iterations);
            return MessageDigest.isEqual(expectedHash, generatedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
