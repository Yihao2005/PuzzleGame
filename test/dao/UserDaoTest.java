package dao;

import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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

            assertEquals(username + "|" + passwordHash, lines.get(0),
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

            assertEquals(username + "|sampleHash", lines.get(0),
                    "The saved record should match the expected format");
        }
    }
}
