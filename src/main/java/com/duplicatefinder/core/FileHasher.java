package com.duplicatefinder.core;

import com.duplicatefinder.model.FileInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Handles file hashing using SHA-256 algorithm.
 * Provides efficient hashing with buffered I/O for large files.
 */
public class FileHasher {

    private static final Logger logger = LoggerFactory.getLogger(FileHasher.class);
    private static final int BUFFER_SIZE = 8192; // 8KB buffer
    private static final String HASH_ALGORITHM = "SHA-256";

    private final ProgressCallback progressCallback;

    public FileHasher() {
        this(null);
    }

    public FileHasher(ProgressCallback progressCallback) {
        this.progressCallback = progressCallback;
    }

    /**
     * Compute SHA-256 hash for a file
     *
     * @param file The file to hash
     * @return The SHA-256 hash as a hexadecimal string
     * @throws IOException if file cannot be read
     */
    public String computeHash(Path file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);

            try (BufferedInputStream bis = new BufferedInputStream(
                    Files.newInputStream(file), BUFFER_SIZE)) {

                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;
                long totalBytesRead = 0;
                long fileSize = Files.size(file);

                while ((bytesRead = bis.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                    totalBytesRead += bytesRead;

                    // Report progress if callback is set
                    if (progressCallback != null && fileSize > 0) {
                        double progress = (double) totalBytesRead / fileSize;
                        progressCallback.onProgress(file, progress);
                    }
                }
            }

            byte[] hashBytes = digest.digest();
            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Compute hash for a FileInfo object and update it
     *
     * @param fileInfo The FileInfo to hash
     * @return true if hashing was successful, false otherwise
     */
    public boolean hashFile(FileInfo fileInfo) {
        if (!fileInfo.isReadable()) {
            logger.warn("File is not readable: {}", fileInfo.getPath());
            return false;
        }

        try {
            String hash = computeHash(fileInfo.getPath());
            fileInfo.setHash(hash);
            logger.debug("Hashed file: {} -> {}", fileInfo.getFileName(),
                hash.substring(0, 8) + "...");
            return true;
        } catch (IOException e) {
            logger.error("Failed to hash file: {}", fileInfo.getPath(), e);
            return false;
        }
    }

    /**
     * Quick hash comparison for two files (first checks size, then hash if needed)
     *
     * @param file1 First file
     * @param file2 Second file
     * @return true if files have identical content, false otherwise
     */
    public boolean areFilesIdentical(Path file1, Path file2) {
        try {
            // Quick size comparison first
            long size1 = Files.size(file1);
            long size2 = Files.size(file2);

            if (size1 != size2) {
                return false;
            }

            // If sizes match, compute and compare hashes
            String hash1 = computeHash(file1);
            String hash2 = computeHash(file2);

            return hash1.equals(hash2);

        } catch (IOException e) {
            logger.error("Error comparing files: {} and {}", file1, file2, e);
            return false;
        }
    }

    /**
     * Compute partial hash (first N bytes) for quick duplicate detection
     * Useful for very large files where full hashing is expensive
     *
     * @param file The file to hash
     * @param bytesToRead Number of bytes to read from the beginning
     * @return The SHA-256 hash of the first N bytes
     */
    public String computePartialHash(Path file, int bytesToRead) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);

            try (BufferedInputStream bis = new BufferedInputStream(
                    Files.newInputStream(file), BUFFER_SIZE)) {

                byte[] buffer = new byte[BUFFER_SIZE];
                int totalRead = 0;
                int bytesRead;

                while (totalRead < bytesToRead && (bytesRead = bis.read(buffer)) != -1) {
                    int toUpdate = Math.min(bytesRead, bytesToRead - totalRead);
                    digest.update(buffer, 0, toUpdate);
                    totalRead += toUpdate;
                }
            }

            byte[] hashBytes = digest.digest();
            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Callback interface for progress reporting during hashing
     */
    public interface ProgressCallback {
        /**
         * Called periodically during file hashing
         *
         * @param file The file being hashed
         * @param progress Progress from 0.0 to 1.0
         */
        void onProgress(Path file, double progress);
    }
}
