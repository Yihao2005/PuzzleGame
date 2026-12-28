package dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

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
        @BeforeEach
        void setUp() {}
    }
}
