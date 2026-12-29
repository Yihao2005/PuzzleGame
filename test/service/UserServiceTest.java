package service;

import dao.UserDao;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import util.PasswordUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {
    @TempDir
    Path tempDir;

    private File file;
    private UserDao userDao;

    @BeforeEach
    void setUp() throws IOException {
        file = tempDir.resolve("users.txt").toFile();
        userDao = new UserDao(file);
    }

    @Nested
    class ServiceInitializationTests {
        @Test
        void testInitializeWithEmptyFile() throws IOException {
            assertEquals(0L, Files.size(file.toPath()));

            UserService userService = new UserService(userDao);

            assertFalse(userService.usernameExists("Alice"));
        }

        @Test
        void testInitializeWithExistingUsers() throws GeneralSecurityException, IOException {
            assertEquals(0L, Files.size(file.toPath()));

            String hash1 = "Alice|" + PasswordUtil.hashPassword("password1".toCharArray());
            String hash2 = "Bob|" + PasswordUtil.hashPassword("password2".toCharArray());
            userDao.saveUser(new User(hash1));
            userDao.saveUser(new User(hash2));
            UserService userService = new UserService(userDao);

            assertTrue(userService.usernameExists("Alice"));
            assertTrue(userService.usernameExists("Bob"));
            assertFalse(userService.usernameExists("Cathy"));
        }
    }

    @Nested
    class UsernameExistenceTests {

        private UserService userService;

        @BeforeEach
        void setUpUsers()
                throws IOException, GeneralSecurityException {

            // Prepare existing users
                String passwordHash1 = PasswordUtil.hashPassword("password1".toCharArray());
                String passwordHash2 = PasswordUtil.hashPassword("password2".toCharArray());
                String passwordHash3 = PasswordUtil.hashPassword("password3".toCharArray());
                User user1 = new User("Alice",passwordHash1);
                User user2 = new User(" Bob ",passwordHash2);
                User user3 = new User("张三",passwordHash3);
            // Save users through UserDao
                userDao.saveUser(user1);
                userDao.saveUser(user2);
                userDao.saveUser(user3);

            // Initialize UserService
                userService = new UserService(userDao);
        }

        @Test
        void testExistingUsername() {
            // Act & Assert
            assertTrue(userService.usernameExists("Alice"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"Cathy", "David", "Unknown"})
        void testNonExistingUsername(String username) {
            // Your implementation
            assertFalse(userService.usernameExists(username));
        }

        @ParameterizedTest
        @ValueSource(strings = {"Alice", "alice", "ALICE", "AlIcE"})
        void testCaseSensitiveUsername(String username) {
            if (username.equals("Alice")) {
                assertTrue(userService.usernameExists(username));
            } else {
                assertFalse(userService.usernameExists(username));
            }
        }

        @ParameterizedTest
        @CsvSource({
                "' Bob ', true",
                "'Bob', false",
                "' Bob', false",
                "'Bob ', false"
        })
        void testUsernameWithSpaces(String username, boolean expected) {
            assertEquals(expected, userService.usernameExists(username));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "   ", "\t", "\n"})
        void testNullOrBlankUsername(String username){
            assertFalse(userService.usernameExists(username));
        }

        @Test
        void testUnicodeUsername(){
            assertTrue(userService.usernameExists("张三"));
            assertFalse(userService.usernameExists("李四"));
        }
    }

    @Nested
    class UsernameValidationTests {

        private UserService userService;

        @BeforeEach
        void setUpService() throws IOException, GeneralSecurityException {

            // Initialize UserService
            String passwordHash1 = PasswordUtil.hashPassword("password1".toCharArray());
            String passwordHash2 = PasswordUtil.hashPassword("password2".toCharArray());
            String passwordHash3 = PasswordUtil.hashPassword("password3".toCharArray());
            User user1 = new User("Alice",passwordHash1);
            User user2 = new User(" Bob ",passwordHash2);
            User user3 = new User("张三",passwordHash3);
            // Save users through UserDao
            userDao.saveUser(user1);
            userDao.saveUser(user2);
            userDao.saveUser(user3);

            // Initialize UserService
            userService = new UserService(userDao);

        }

        @ParameterizedTest
        @CsvSource({
                "'Alice', true",
                "'alice', true",
                "'Alice123', true",
                "'Alice Bob', true",
                "' Alice ', true",
                "'Alice_123', true",
                "'Alice-123', true"
        })
        void testValidUsername(String username, boolean expected) {
            assertEquals(expected, userService.isValidUsername(username));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "   ", "\t", "\n", "\r"})
        void testNullOrBlankUsername(String username){
            assertFalse(userService.isValidUsername(username));
        }

        @ParameterizedTest
        @ValueSource(strings = {"Alice|Bob", "|Alice", "Alice|", "|", "Alice||Bob"})
        void testUsernameContainingSeparator(String username){
            assertFalse(userService.isValidUsername(username));
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "Alice\nBob",
                "Alice\rBob",
                "Alice\r\nBob",
                "\nAlice",
                "Alice\n",
                "\rAlice",
                "Alice\r"
        })
        void testUsernameContainingLineBreak(String username){
            assertFalse(userService.isValidUsername(username));
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "张三",
                "山田太郎",
                "José",
                "😀",
                "Alice张三"
        })
        void testValidUnicodeUsername(String username){
            assertTrue(userService.isValidUsername(username));
        }
    }
}
