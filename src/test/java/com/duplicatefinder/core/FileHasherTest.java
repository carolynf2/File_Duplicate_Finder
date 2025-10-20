package com.duplicatefinder.core;

import com.duplicatefinder.model.FileInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for FileHasher
 */
class FileHasherTest {

    @Test
    void testComputeHash(@TempDir Path tempDir) throws IOException {
        FileHasher hasher = new FileHasher();

        // Create a test file
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "Hello, World!");

        // Compute hash
        String hash = hasher.computeHash(testFile);

        assertNotNull(hash);
        assertEquals(64, hash.length()); // SHA-256 produces 64 hex characters
    }

    @Test
    void testIdenticalFilesProduceSameHash(@TempDir Path tempDir) throws IOException {
        FileHasher hasher = new FileHasher();

        // Create two identical files
        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.txt");

        String content = "This is test content for duplicate detection";
        Files.writeString(file1, content);
        Files.writeString(file2, content);

        // Compute hashes
        String hash1 = hasher.computeHash(file1);
        String hash2 = hasher.computeHash(file2);

        assertEquals(hash1, hash2);
    }

    @Test
    void testDifferentFilesProduceDifferentHashes(@TempDir Path tempDir) throws IOException {
        FileHasher hasher = new FileHasher();

        // Create two different files
        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.txt");

        Files.writeString(file1, "Content A");
        Files.writeString(file2, "Content B");

        // Compute hashes
        String hash1 = hasher.computeHash(file1);
        String hash2 = hasher.computeHash(file2);

        assertNotEquals(hash1, hash2);
    }

    @Test
    void testHashFileInfo(@TempDir Path tempDir) throws IOException {
        FileHasher hasher = new FileHasher();

        // Create a test file
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "Test content");

        // Create FileInfo
        FileInfo fileInfo = new FileInfo(testFile, Files.size(testFile),
            LocalDateTime.now(), true);

        // Hash the file
        boolean success = hasher.hashFile(fileInfo);

        assertTrue(success);
        assertTrue(fileInfo.hasHash());
        assertNotNull(fileInfo.getHash());
        assertEquals(64, fileInfo.getHash().length());
    }

    @Test
    void testAreFilesIdentical(@TempDir Path tempDir) throws IOException {
        FileHasher hasher = new FileHasher();

        // Create identical files
        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.txt");
        Path file3 = tempDir.resolve("file3.txt");

        Files.writeString(file1, "Identical content");
        Files.writeString(file2, "Identical content");
        Files.writeString(file3, "Different content");

        assertTrue(hasher.areFilesIdentical(file1, file2));
        assertFalse(hasher.areFilesIdentical(file1, file3));
    }

    @Test
    void testPartialHash(@TempDir Path tempDir) throws IOException {
        FileHasher hasher = new FileHasher();

        // Create a test file with enough content
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "0123456789".repeat(10));

        // Compute partial hash (first 50 bytes)
        String partialHash = hasher.computePartialHash(testFile, 50);

        assertNotNull(partialHash);
        assertEquals(64, partialHash.length());
    }
}
