package com.duplicatefinder.core;

import com.duplicatefinder.model.FileInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Scans directories recursively to find all files matching specified criteria.
 */
public class FileScanner {

    private static final Logger logger = LoggerFactory.getLogger(FileScanner.class);

    private final ScanOptions options;
    private final ProgressCallback progressCallback;

    public FileScanner(ScanOptions options) {
        this(options, null);
    }

    public FileScanner(ScanOptions options, ProgressCallback progressCallback) {
        this.options = options;
        this.progressCallback = progressCallback;
    }

    /**
     * Scan directories and return list of FileInfo objects
     *
     * @param directories Directories to scan
     * @return List of FileInfo objects for all found files
     */
    public List<FileInfo> scan(List<Path> directories) {
        logger.info("Starting file scan of {} director{}", directories.size(),
            directories.size() == 1 ? "y" : "ies");

        List<FileInfo> allFiles = new ArrayList<>();

        for (Path directory : directories) {
            if (!Files.exists(directory)) {
                logger.warn("Directory does not exist: {}", directory);
                continue;
            }

            if (!Files.isDirectory(directory)) {
                logger.warn("Path is not a directory: {}", directory);
                continue;
            }

            logger.info("Scanning: {}", directory);
            List<FileInfo> files = scanDirectory(directory);
            allFiles.addAll(files);
        }

        logger.info("Scan complete. Found {} file{}", allFiles.size(),
            allFiles.size() == 1 ? "" : "s");

        return allFiles;
    }

    /**
     * Scan a single directory
     */
    private List<FileInfo> scanDirectory(Path directory) {
        List<FileInfo> files = new ArrayList<>();

        try {
            Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    try {
                        // Apply filters
                        if (!shouldIncludeFile(file, attrs)) {
                            return FileVisitResult.CONTINUE;
                        }

                        // Create FileInfo
                        long size = attrs.size();
                        LocalDateTime modified = LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(attrs.lastModifiedTime().toMillis()),
                            ZoneId.systemDefault()
                        );
                        boolean readable = Files.isReadable(file);

                        FileInfo fileInfo = new FileInfo(file, size, modified, readable);
                        files.add(fileInfo);

                        // Report progress
                        if (progressCallback != null) {
                            progressCallback.onFileFound(file, files.size());
                        }

                    } catch (Exception e) {
                        logger.error("Error processing file: {}", file, e);
                    }

                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    logger.warn("Cannot access file: {} - {}", file, exc.getMessage());
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    // Skip hidden directories if configured
                    if (options.skipHidden && isHidden(dir)) {
                        logger.debug("Skipping hidden directory: {}", dir);
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    return FileVisitResult.CONTINUE;
                }
            });

        } catch (IOException e) {
            logger.error("Error scanning directory: {}", directory, e);
        }

        return files;
    }

    /**
     * Check if file should be included based on filters
     */
    private boolean shouldIncludeFile(Path file, BasicFileAttributes attrs) {
        // Skip non-regular files
        if (!attrs.isRegularFile()) {
            return false;
        }

        // Skip hidden files if configured
        if (options.skipHidden && isHidden(file)) {
            return false;
        }

        // Check file size constraints
        if (attrs.size() < options.minSize || attrs.size() > options.maxSize) {
            return false;
        }

        // Check file extensions
        if (!options.extensions.isEmpty()) {
            String fileName = file.getFileName().toString().toLowerCase();
            boolean matchesExtension = options.extensions.stream()
                .anyMatch(ext -> fileName.endsWith(ext.toLowerCase()));
            if (!matchesExtension) {
                return false;
            }
        }

        return true;
    }

    /**
     * Check if a file or directory is hidden
     */
    private boolean isHidden(Path path) {
        try {
            return Files.isHidden(path);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Scan options for file filtering
     */
    public static class ScanOptions {
        private long minSize = 0;
        private long maxSize = Long.MAX_VALUE;
        private Set<String> extensions = new HashSet<>();
        private boolean skipHidden = true;

        public ScanOptions() {
        }

        public ScanOptions minSize(long minSize) {
            this.minSize = minSize;
            return this;
        }

        public ScanOptions maxSize(long maxSize) {
            this.maxSize = maxSize;
            return this;
        }

        public ScanOptions addExtension(String extension) {
            if (!extension.startsWith(".")) {
                extension = "." + extension;
            }
            this.extensions.add(extension.toLowerCase());
            return this;
        }

        public ScanOptions addExtensions(List<String> extensions) {
            extensions.forEach(this::addExtension);
            return this;
        }

        public ScanOptions skipHidden(boolean skipHidden) {
            this.skipHidden = skipHidden;
            return this;
        }

        public long getMinSize() {
            return minSize;
        }

        public long getMaxSize() {
            return maxSize;
        }

        public Set<String> getExtensions() {
            return new HashSet<>(extensions);
        }

        public boolean isSkipHidden() {
            return skipHidden;
        }
    }

    /**
     * Callback interface for progress reporting during scanning
     */
    public interface ProgressCallback {
        /**
         * Called when a file is found during scanning
         *
         * @param file The file that was found
         * @param totalFound Total number of files found so far
         */
        void onFileFound(Path file, int totalFound);
    }
}
