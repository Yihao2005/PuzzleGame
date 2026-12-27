package util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilTest {

    @Test
    void testHashPasswordFormat() throws GeneralSecurityException {
        // Arrange
        char[] password = "password".toCharArray();

        // Act
        String storedHash = PasswordUtil.hashPassword(password);

        // Assert
        assertNotNull(storedHash);
        String[] parts = storedHash.split("\\$", -1);
        assertEquals(4, parts.length, "Field count");
        assertEquals("PBKDF2WithHmacSHA256", parts[0], "Algorithm");
        assertEquals("600000", parts[1], "Iteration count");
        assertEquals(24, parts[2].length(), "Base64 salt length");
        assertEquals(44, parts[3].length(), "Base64 hash length");// 32 * 8 / 6 + 2
    }

    @Test
    void testCorrectPassword() throws GeneralSecurityException {
        char[] password = "password".toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);

        assertTrue(PasswordUtil.verifyPassword(password, storedHash));
    }

    @Test
    void testWrongPassword() throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        char[] wrongPassword = "wPassword".toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);

        assertFalse(PasswordUtil.verifyPassword(wrongPassword, storedHash));
    }

    @Test
    void testCaseSensitivePassword() throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        char[] wrongPassword = "Password".toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);

        assertFalse(PasswordUtil.verifyPassword(wrongPassword, storedHash));
    }

    @Test
    void testNullHash() throws GeneralSecurityException {
        char[] password = "password".toCharArray();

        assertFalse(PasswordUtil.verifyPassword(password, null));
    }

    @Test
    void testNullPassword() throws GeneralSecurityException {
        char[] password = "password".toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);

        assertFalse(PasswordUtil.verifyPassword(null, storedHash));
    }

    @Test
    void testInvalidHashFormat() throws GeneralSecurityException {
        String storedHash = "PASSWORD";

        assertFalse(PasswordUtil.verifyPassword("password".toCharArray(), storedHash));
    }

    @Test
    void testUnsupportedAlgorithm() throws GeneralSecurityException {
        char[] password = "password".toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split("\\$", -1);
        parts[0] = "Unknown";
        String invalidHash = String.join("$", parts);

        assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
    }

    @ParameterizedTest
    @ValueSource(strings = {"100", "abc", ""})
    void testInvalidIterations(String s) throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split("\\$", -1);
        parts[1] = s;
        String invalidHash = String.join("$", parts);
        assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
    }

    @Test
    void testEmptySalt() throws GeneralSecurityException {
        char[] password = "password".toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split("\\$", -1);
        parts[2] = "";
        String invalidHash = String.join("$", parts);

        assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
    }

    @Test
    void testEmptyHash() throws GeneralSecurityException {
        char[] password = "password".toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split("\\$", -1);
        parts[3] = "";
        String invalidHash = String.join("$", parts);

        assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
    }

    @Test
    void testInvalidBase64() throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split("\\$");

        parts[2] = "!!!";
        String invalidHash = String.join("$", parts);
        assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
    }

    @Test
    void testInvalidSaltLength() throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split("\\$");

        byte[] badSalt = new byte[8];
        Random random = new Random();
        random.nextBytes(badSalt);
        parts[2] = Base64.getEncoder().encodeToString(badSalt);
        String invalidHash = String.join("$", parts);
        assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
    }

    @Test
    void testInvalidHashLength() throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split("\\$");

        byte[] badHash = new byte[16];
        Random random = new Random();
        random.nextBytes(badHash);
        parts[3] = Base64.getEncoder().encodeToString(badHash);
        String invalidHash = String.join("$", parts);
        assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
    }

    @Test
    void testEmptyStoredHash() throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        String emptyHash = "";

        assertFalse(PasswordUtil.verifyPassword(password,emptyHash));
    }

    @Test
    void testSamePasswordDifferentHashes() throws GeneralSecurityException {
        char[] password = "password".toCharArray();
        String storedHash1 = PasswordUtil.hashPassword(password);
        String storedHash2 = PasswordUtil.hashPassword(password);

        assertNotEquals(storedHash1, storedHash2,
                "Same password should produce different stored hashes");

        assertTrue(PasswordUtil.verifyPassword(password, storedHash1),
                "First hash should match the original password");

        assertTrue(PasswordUtil.verifyPassword(password, storedHash2),
                "Second hash should match the original password");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void testNullOrBlankStoredHash(String input) throws GeneralSecurityException {
        char[] password = "password".toCharArray();

        assertFalse(PasswordUtil.verifyPassword(password, input));
    }

    @ParameterizedTest
    @CsvSource({
            "password, password, true",
            "password, wrongPassword, false",
            "password, Password, false",
            "Java123, Java123, true",
            "Java123, java123, false"
    })
    void testVerifyPassword(
            String originalPassword,
            String inputPassword,
            boolean expected
    ) throws GeneralSecurityException {
        char[] password = originalPassword.toCharArray();

        String storedHash = PasswordUtil.hashPassword(password);

        assertEquals(expected, PasswordUtil.verifyPassword(inputPassword.toCharArray(), storedHash));

    }

    static Stream<Arguments> providePasswordCases() {
        return Stream.of(
                Arguments.of(
                        "password".toCharArray(),
                        "password".toCharArray(),
                        true
                ),
                Arguments.of(
                        "password".toCharArray(),
                        "wrongPassword".toCharArray(),
                        false
                ),
                Arguments.of(
                        "password".toCharArray(),
                        "Password".toCharArray(),
                        false
                ),
                Arguments.of(
                        "Java123".toCharArray(),
                        "Java123".toCharArray(),
                        true
                ),
                Arguments.of(
                        "Java123".toCharArray(),
                        "java123".toCharArray(),
                        false
                ),
                Arguments.of(
                        "password".toCharArray(),
                        null,
                        false
                ),
                Arguments.of(
                        "password".toCharArray(),
                        new char[0],
                        false
                )

        );
    }

    @ParameterizedTest
    @MethodSource("providePasswordCases")
    void testVerifyPasswordWithMethodSource(
            char[] originalPassword,
            char[] inputPassword,
            boolean expected
    ) throws GeneralSecurityException {
        String storedHash = PasswordUtil.hashPassword(originalPassword);

        assertEquals(expected, PasswordUtil.verifyPassword(inputPassword, storedHash));
    }

}
