package dao;

import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import util.PasswordUtil;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class UserDaoTest {

    @TempDir
    Path tempDir;

    File file;

    @Nested
    class FileInitializationTests {
        @BeforeEach
        void setUp() {
            file = tempDir.resolve("user.txt").toFile();
        }

        @Test
        void testCreateFileIfNotExists() throws IOException {
            // Arrange
            assertFalse(file.exists(), "The test file should not exist yet");

            // Act
            new UserDao(file);

            // Assert
            assertTrue(file.exists(), "The constructor should create the file");
            assertTrue(file.isFile(), "The path should point to a regular file");
            assertEquals(0L, file.length(), "The new file should be empty");
        }

        @Test
        void testCreateMissingParentDirectories() throws IOException {
            //Arrange
            File nestedFile = tempDir.resolve("data/account/local/users.txt").toFile();
            File parentFile = nestedFile.getParentFile();
            assertFalse(parentFile.exists(), "The parent directory should not exist yet");

            // Act
            new UserDao(nestedFile);

            // Assert
            assertTrue(parentFile.isDirectory(),
                    "The constructor should create missing parent directories");

            assertTrue(nestedFile.isFile(),
                    "The constructor should create a regular file");

            assertEquals(0L, nestedFile.length(),
                    "The new file should be empty");

        }

        @Test
        void testPreserveExistingFileContent() throws IOException {
            // Arrange
            String originalContent = "Alice|existingData\nBob|existingData";
            Files.writeString(file.toPath(), originalContent);
            assertTrue(file.exists(), "The file should exist");

            // Act
            new UserDao(file);

            // Assert
            assertTrue(file.isFile(), "The file should be a regular file");
            String content = Files.readString(file.toPath());
            assertEquals(originalContent, content, "The file should be the same content");
        }

        @Test
        void testRejectDirectoryAsFile() throws IOException {
            Path dir = tempDir.resolve("users.txt");

            Files.createDirectory(dir);

            IOException e = assertThrows(IOException.class,  () ->{
                new UserDao(dir.toFile());
            });

            assertTrue(e.getMessage().contains("File is not a regular file"));
        }

        @Test
        void testRejectFileAsParentDirectory() throws IOException {
            Path parentFile = tempDir.resolve("parent.txt");
            Files.createFile(parentFile);

            Path nestedFile = parentFile.resolve("users.txt");
            IOException e = assertThrows(IOException.class,  () ->{
                new UserDao(nestedFile.toFile());
            });

            assertTrue(e.getMessage().contains("Path is not a directory"));

        }

    }

    @Nested
    class GetFileContentTests {
        private UserDao userDao;

        @BeforeEach
        void setUp() throws IOException {
            file = tempDir.resolve("users.txt").toFile();
            userDao = new UserDao(file);
        }

        @Test
        void testSaveSingleUser() throws IOException {
            String username = "Alice";
            String passwordHash = "sampleHash";
            User user = new User(username, passwordHash);

            userDao.saveUser(user);

            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);

            assertEquals(1, lines.size(), "The line should have been saved");

            assertEquals(username + "|" + passwordHash, lines.getFirst(),
                    "The saved record should match the expected format");
        }

        @Test
        void testSaveMultipleUsers() throws IOException {
            String username1 = "Alice";
            String passwordHash1 = "sampleHash1";

            String username2 = "Bob";
            String passwordHash2 = "sampleHash2";



            User user1 = new User(username1, passwordHash1);
            User user2 = new User(username2, passwordHash2);

            userDao.saveUser(user1);
            userDao.saveUser(user2);

            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);

            assertEquals(2, lines.size(), "The line should have been saved");

            assertEquals(username1 + "|" + passwordHash1, lines.get(0),
                    "The saved record should match the expected format");

            assertEquals(username2 + "|" + passwordHash2, lines.get(1),
                    "The saved record should match the expected format");
        }

        @ParameterizedTest
        @ValueSource(strings = {"张三", "山田太郎", "José", "😀", "Alice张三"})
        void testSaveUnicodeUsername(String username) throws IOException {
            User user = new User(username, "sampleHash");

            userDao.saveUser(user);

            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);

            assertEquals(1, lines.size(), "The line should have been saved");

            assertEquals(username + "|sampleHash", lines.getFirst(),
                    "The saved record should match the expected format");
        }
    }

    @Nested
    class LoadUserTests {
        private UserDao userDao;

        @BeforeEach
        void setUp() throws IOException {
            file = tempDir.resolve("users.txt").toFile();
            userDao = new UserDao(file);
        }

        @Test
        void testLoadEmptyFile() throws IOException {
            // Arrange
            assertEquals(0L, Files.size(file.toPath()), "The test file should be empty");

            // Act
            List<User> users = userDao.loadUsers();

            // Assert
            assertNotNull(users, "loadUsers() should return a list");
            assertTrue(users.isEmpty(), "An empty file should yield no users");
        }

        @Test
        void testLoadSingleUser()
                throws IOException, GeneralSecurityException {

            // Arrange
            // Prepare username
            // Generate a valid password hash
            // Construct a user record
            // Write the record into the temporary file
            String username = "Alice";
            String passwordHash = PasswordUtil.hashPassword("password".toCharArray());
            User user = new User(username, passwordHash);
            userDao.saveUser(user);

            // Act
            // Load users
            ArrayList<User> users = userDao.loadUsers();

            // Assert
            // Verify list size
            // Verify username
            // Verify password hash
            assertEquals(1, users.size(), "The loaded users should match the expected size");
            assertEquals(username, users.get(0).getUsername(), "The loaded user should match the expected username");
            assertEquals(passwordHash, users.get(0).getPasswordHash(), "The loaded user should match the expected passwordHash");
        }

        @Test
        void testLoadMultipleUsers()
                throws IOException, GeneralSecurityException {

            // Arrange
            String hash1 = PasswordUtil.hashPassword(
                    "password1".toCharArray());

            String hash2 = PasswordUtil.hashPassword(
                    "password2".toCharArray());

            String hash3 = PasswordUtil.hashPassword(
                    "password3".toCharArray());

            List<String> records = List.of(
                    "Alice|" + hash1,
                    "Bob|" + hash2,
                    "Cathy|" + hash3
            );

            Files.write(file.toPath(), records, StandardCharsets.UTF_8);

            // Act
            List<User> users = userDao.loadUsers();

            // Assert
            assertNotNull(users);
            assertEquals(3, users.size());

            assertEquals("Alice", users.get(0).getUsername());
            assertEquals(hash1, users.get(0).getPasswordHash());

            assertEquals("Bob", users.get(1).getUsername());
            assertEquals(hash2, users.get(1).getPasswordHash());

            assertEquals("Cathy", users.get(2).getUsername());
            assertEquals(hash3, users.get(2).getPasswordHash());
        }

        @ParameterizedTest
        @ValueSource(strings = {"张三", "山田太郎", "José", "😀", "Alice张三"})
        void testLoadUnicodeUsername(String username) throws IOException, GeneralSecurityException {
            User user = new User(username, PasswordUtil.hashPassword("sampleHash".toCharArray()));
            Files.writeString(
                    file.toPath(),
                    user.toFileString(),
                    StandardCharsets.UTF_8
            );

            ArrayList<User> users = userDao.loadUsers();

            assertNotNull(users);
            assertEquals(1, users.size());

            assertEquals(username, users.get(0).getUsername());
        }

    }

    @Nested
    class RecordValidationTests {

        private UserDao userDao;

        @BeforeEach
        void setUp() throws IOException {
            // Initialize file
            // Initialize UserDao
            file = tempDir.resolve("users.txt").toFile();
            userDao = new UserDao(file);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "",
                "   ",
                "Alice",
                "Alice|",
                "Alice||hash",
                "Alice|hash|extra"
        })
        void testSkipMalformedRecords(String record) throws IOException {
            Files.write(file.toPath(), List.of(record), StandardCharsets.UTF_8);
            List<User> users = userDao.loadUsers();

            assertNotNull(users);
            assertTrue(users.isEmpty(), "The loaded users should not be empty");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " ", "   ", "\t"})
        void testSkipBlankUsername(String record) throws IOException, GeneralSecurityException {
            String passwordHash = PasswordUtil.hashPassword("password".toCharArray());
            String hash = record + "|" + passwordHash;

            Files.write(file.toPath(), List.of(hash), StandardCharsets.UTF_8);
            List<User> users = userDao.loadUsers();

            assertNotNull(users);
            assertTrue(users.isEmpty(), "The loaded users should not be empty");
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "",
                "   ",
                "plaintext",
                "invalidHash",
                "abc$123$xyz"
        })
        void testSkipInvalidPasswordHash(String record) throws IOException, GeneralSecurityException {
            String name = "Alice";
            String hash = name + "|" + record;

            Files.write(file.toPath(), List.of(hash), StandardCharsets.UTF_8);
            List<User> users = userDao.loadUsers();

            assertNotNull(users);
            assertTrue(users.isEmpty(), "The loaded users should not be empty");
        }

        @Test
        void testLoadMixedRecords() throws GeneralSecurityException, IOException {
            String hash1 = "Alice|" + PasswordUtil.hashPassword("password1".toCharArray());
            String hash2 = "This is wrong record";
            String hash3 = "Bob|password3";
            String hash4 = "|" + PasswordUtil.hashPassword("password4".toCharArray());
            String hash5 = "Cathy|" + PasswordUtil.hashPassword("password5".toCharArray());

            Files.write(file.toPath(), List.of(hash1,hash2,hash3,hash4,hash5),StandardCharsets.UTF_8);
            List<User> users = userDao.loadUsers();

            assertNotNull(users);
            assertEquals(2, users.size());
            assertEquals("Alice", users.get(0).getUsername());
            assertTrue(PasswordUtil.verifyPassword("password1".toCharArray(), users.get(0).getPasswordHash()));

            assertEquals("Cathy", users.get(1).getUsername());
            assertTrue(PasswordUtil.verifyPassword("password5".toCharArray(), users.get(1).getPasswordHash()));
        }
    }
}
