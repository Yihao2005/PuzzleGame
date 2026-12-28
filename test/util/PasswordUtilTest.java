package util;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilTest {

    private static final String TEST_PASSWORD = "password";
    private static final String FIELD_SEPARATOR = "$";
    private static final String FIELD_SEPARATOR_REGEX = "\\$";

    private static final int EXPECTED_FIELD_COUNT = 4;
    private static final String EXPECTED_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String EXPECTED_ITERATIONS = "600000";
    private static final int EXPECTED_BASE64_SALT_LENGTH = 24;
    private static final int EXPECTED_BASE64_HASH_LENGTH = 44;

    private static String createModifiedHash(
            char[] password,
            int fieldIndex,
            String replacement
    ) throws GeneralSecurityException {
        String storedHash = PasswordUtil.hashPassword(password);
        String[] parts = storedHash.split(FIELD_SEPARATOR_REGEX, -1);
        parts[fieldIndex] = replacement;
        return String.join(FIELD_SEPARATOR, parts);
    }

    @Nested
    class HashPasswordTests{
        @Test
        void testHashPasswordFormat() throws GeneralSecurityException {
            // Arrange
            char[] password = TEST_PASSWORD.toCharArray();

            // Act
            String storedHash = PasswordUtil.hashPassword(password);

            // Assert
            assertNotNull(storedHash);
            String[] parts = storedHash.split(FIELD_SEPARATOR_REGEX, -1);
            assertEquals(EXPECTED_FIELD_COUNT, parts.length, "Field count");
            assertEquals(EXPECTED_ALGORITHM, parts[0], "Algorithm");
            assertEquals(EXPECTED_ITERATIONS, parts[1], "Iteration count");
            assertEquals(EXPECTED_BASE64_SALT_LENGTH, parts[2].length(), "Base64 salt length");
            assertEquals(EXPECTED_BASE64_HASH_LENGTH, parts[3].length(), "Base64 hash length");
        }

        @Test
        void testSamePasswordDifferentHashes() throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();
            String storedHash1 = PasswordUtil.hashPassword(password);
            String storedHash2 = PasswordUtil.hashPassword(password);

            assertNotEquals(storedHash1, storedHash2,
                    "Same password should produce different stored hashes");

            assertTrue(PasswordUtil.verifyPassword(password, storedHash1),
                    "First hash should match the original password");

            assertTrue(PasswordUtil.verifyPassword(password, storedHash2),
                    "Second hash should match the original password");
        }
    }

    @Nested
    class VerifyPasswordTests{
        static Stream<Arguments> providePasswordCases() {
            return Stream.of(
                    Arguments.of(
                            TEST_PASSWORD.toCharArray(),
                            TEST_PASSWORD.toCharArray(),
                            true
                    ),
                    Arguments.of(
                            TEST_PASSWORD.toCharArray(),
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
                            TEST_PASSWORD.toCharArray(),
                            null,
                            false
                    ),
                    Arguments.of(
                            TEST_PASSWORD.toCharArray(),
                            new char[0],
                            false
                    )

            );
        }

        @ParameterizedTest
        @MethodSource("providePasswordCases")
        void testVerifyPassword(
                char[] originalPassword,
                char[] inputPassword,
                boolean expected
        ) throws GeneralSecurityException {
            String storedHash = PasswordUtil.hashPassword(originalPassword);

            assertEquals(expected, PasswordUtil.verifyPassword(inputPassword, storedHash));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "   ", "\t", "\n"})
        void testNullOrBlankStoredHash(String input) throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();

            assertFalse(PasswordUtil.verifyPassword(password, input));
        }
    }

    @Nested
    class InvalidStoredHashTests{
        @Test
        void testInvalidHashFormat() throws GeneralSecurityException {
            String storedHash = "PASSWORD";

            assertFalse(PasswordUtil.verifyPassword(TEST_PASSWORD.toCharArray(), storedHash));
        }

        @Test
        void testUnsupportedAlgorithm() throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();

            String invalidHash = createModifiedHash(password, 0, "Unknown");

            assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
        }

        @ParameterizedTest
        @ValueSource(strings = {"100", "abc", ""})
        void testInvalidIterations(String s) throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();
            String invalidHash = createModifiedHash(password, 1, s);
            assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
        }

        @Test
        void testEmptySalt() throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();

            String invalidHash = createModifiedHash(password, 2, "");

            assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
        }

        @Test
        void testEmptyHash() throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();

            String invalidHash = createModifiedHash(password, 3, "");

            assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
        }

        @Test
        void testInvalidBase64() throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();

            String invalidHash = createModifiedHash(password, 2, "!!!");

            assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
        }

        @Test
        void testInvalidSaltLength() throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();

            byte[] badSalt = new byte[8];
            Random random = new Random();
            random.nextBytes(badSalt);

            String invalidHash = createModifiedHash(password, 2, Base64.getEncoder().encodeToString(badSalt));
            assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
        }

        @Test
        void testInvalidHashLength() throws GeneralSecurityException {
            char[] password = TEST_PASSWORD.toCharArray();

            byte[] badHash = new byte[16];
            Random random = new Random();
            random.nextBytes(badHash);

            String invalidHash = createModifiedHash(password, 3, Base64.getEncoder().encodeToString(badHash));
            assertFalse(PasswordUtil.verifyPassword(password, invalidHash));
        }


    }

}
