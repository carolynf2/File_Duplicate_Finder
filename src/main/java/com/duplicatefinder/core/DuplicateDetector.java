package com.duplicatefinder.core;

import com.duplicatefinder.model.DuplicateGroup;
import com.duplicatefinder.model.FileInfo;
import com.duplicatefinder.model.ScanStatistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Main engine for detecting duplicate files.
 * Orchestrates scanning, hashing, and duplicate detection with multi-threading.
 */
public class DuplicateDetector {

    private static final Logger logger = LoggerFactory.getLogger(DuplicateDetector.class);

    private final FileScanner scanner;
    private final FileHasher hasher;
    private final int threadCount;
    private final ProgressListener progressListener;

    public DuplicateDetector(FileScanner.ScanOptions scanOptions, int threadCount) {
        this(scanOptions, threadCount, null);
    }

    public DuplicateDetector(FileScanner.ScanOptions scanOptions, int threadCount,
                            ProgressListener progressListener) {
        this.scanner = new FileScanner(scanOptions, (file, count) -> {
            if (progressListener != null) {
                progressListener.onScanProgress(count, 0);
            }
        });
        this.hasher = new FileHasher();
        this.threadCount = threadCount;
        this.progressListener = progressListener;
    }

    /**
     * Detect duplicates in the specified directories
     *
     * @param directories Directories to scan
     * @return ScanResult containing duplicate groups and statistics
     */
    public ScanResult findDuplicates(List<Path> directories) {
        logger.info("Starting duplicate detection");
        Instant startTime = Instant.now();

        ScanResult result = new ScanResult();
        ScanStatistics stats = result.getStatistics();

        try {
            // Phase 1: Scan for files
            if (progressListener != null) {
                progressListener.onPhaseChange("Scanning directories...");
            }

            List<FileInfo> allFiles = scanner.scan(directories);
            stats.setTotalFiles(allFiles.size());

            if (allFiles.isEmpty()) {
                logger.warn("No files found to scan");
                stats.setScanDuration(Duration.between(startTime, Instant.now()));
                return result;
            }

            // Phase 2: Group by size (optimization - files must have same size to be duplicates)
            if (progressListener != null) {
                progressListener.onPhaseChange("Grouping files by size...");
            }

            Map<Long, List<FileInfo>> filesBySize = groupFilesBySize(allFiles);
            logger.info("Grouped {} files into {} size groups",
                allFiles.size(), filesBySize.size());

            // Remove groups with only one file (no possible duplicates)
            filesBySize.entrySet().removeIf(entry -> entry.getValue().size() == 1);
            logger.info("{} size groups have potential duplicates",
                filesBySize.size());

            // Phase 3: Hash files in parallel
            if (progressListener != null) {
                progressListener.onPhaseChange("Computing file hashes...");
            }

            List<FileInfo> filesToHash = filesBySize.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

            hashFilesInParallel(filesToHash, stats);

            // Phase 4: Group by hash to find duplicates
            if (progressListener != null) {
                progressListener.onPhaseChange("Finding duplicates...");
            }

            Map<String, DuplicateGroup> groupsByHash = new HashMap<>();

            for (List<FileInfo> sizeGroup : filesBySize.values()) {
                for (FileInfo file : sizeGroup) {
                    if (!file.hasHash()) {
                        continue; // Skip files that couldn't be hashed
                    }

                    String hash = file.getHash();
                    groupsByHash.putIfAbsent(hash, new DuplicateGroup(hash, file.getSize()));
                    groupsByHash.get(hash).addFile(file);
                }
            }

            // Phase 5: Collect results
            int duplicateFileCount = 0;
            long totalWastedSpace = 0;

            for (DuplicateGroup group : groupsByHash.values()) {
                if (group.isDuplicate()) {
                    result.addDuplicateGroup(group);
                    duplicateFileCount += group.getFileCount();
                    totalWastedSpace += group.getWastedSpace();
                }
            }

            // Update statistics
            stats.setDuplicateFiles(duplicateFileCount);
            stats.setDuplicateGroups(result.getDuplicateGroups().size());
            stats.setWastedSpace(totalWastedSpace);

            // Calculate total size
            long totalSize = allFiles.stream()
                .mapToLong(FileInfo::getSize)
                .sum();
            stats.setTotalSize(totalSize);

        } catch (Exception e) {
            logger.error("Error during duplicate detection", e);
        } finally {
            Instant endTime = Instant.now();
            stats.setScanDuration(Duration.between(startTime, endTime));

            if (progressListener != null) {
                progressListener.onComplete(result);
            }
        }

        logger.info("Duplicate detection complete: {}", stats);
        return result;
    }

    /**
     * Group files by size for optimization
     */
    private Map<Long, List<FileInfo>> groupFilesBySize(List<FileInfo> files) {
        return files.stream()
            .collect(Collectors.groupingBy(FileInfo::getSize));
    }

    /**
     * Hash files in parallel using a thread pool
     */
    private void hashFilesInParallel(List<FileInfo> files, ScanStatistics stats) {
        logger.info("Hashing {} files using {} threads", files.size(), threadCount);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        int totalFiles = files.size();
        AtomicInteger processedCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        try {
            // Submit hashing tasks
            List<Future<Boolean>> futures = new ArrayList<>();

            for (FileInfo file : files) {
                Future<Boolean> future = executor.submit(() -> {
                    boolean success = hasher.hashFile(file);
                    int processed = processedCount.incrementAndGet();

                    if (!success) {
                        errorCount.incrementAndGet();
                    }

                    // Report progress
                    if (progressListener != null && processed % 10 == 0) {
                        double progress = (double) processed / totalFiles;
                        progressListener.onHashProgress(processed, totalFiles, progress);
                    }

                    return success;
                });

                futures.add(future);
            }

            // Wait for all tasks to complete
            for (Future<Boolean> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    logger.error("Error during file hashing", e);
                    errorCount.incrementAndGet();
                }
            }

        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        stats.setErrorCount(errorCount.get());
        logger.info("Hashing complete. {} files processed, {} errors",
            processedCount.get(), errorCount.get());
    }

    /**
     * Progress listener interface for tracking detection progress
     */
    public interface ProgressListener {
        /**
         * Called when scan phase changes
         */
        void onPhaseChange(String phase);

        /**
         * Called during file scanning
         */
        void onScanProgress(int filesFound, int directoriesScanned);

        /**
         * Called during file hashing
         */
        void onHashProgress(int filesHashed, int totalFiles, double progress);

        /**
         * Called when detection is complete
         */
        void onComplete(ScanResult result);
    }
}
