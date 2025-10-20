package com.duplicatefinder.model;

import java.time.Duration;

/**
 * Statistics and metrics from a duplicate file scan.
 */
public class ScanStatistics {

    private int totalFiles;
    private int duplicateFiles;
    private int duplicateGroups;
    private long totalSize;
    private long wastedSpace;
    private Duration scanDuration;
    private int errorCount;

    public ScanStatistics() {
        this.totalFiles = 0;
        this.duplicateFiles = 0;
        this.duplicateGroups = 0;
        this.totalSize = 0;
        this.wastedSpace = 0;
        this.scanDuration = Duration.ZERO;
        this.errorCount = 0;
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    public int getDuplicateFiles() {
        return duplicateFiles;
    }

    public void setDuplicateFiles(int duplicateFiles) {
        this.duplicateFiles = duplicateFiles;
    }

    public int getDuplicateGroups() {
        return duplicateGroups;
    }

    public void setDuplicateGroups(int duplicateGroups) {
        this.duplicateGroups = duplicateGroups;
    }

    public long getTotalSize() {
        return totalSize;
    }

    public void setTotalSize(long totalSize) {
        this.totalSize = totalSize;
    }

    public long getWastedSpace() {
        return wastedSpace;
    }

    public void setWastedSpace(long wastedSpace) {
        this.wastedSpace = wastedSpace;
    }

    public Duration getScanDuration() {
        return scanDuration;
    }

    public void setScanDuration(Duration scanDuration) {
        this.scanDuration = scanDuration;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public void incrementErrorCount() {
        this.errorCount++;
    }

    /**
     * Get percentage of duplicate files
     */
    public double getDuplicatePercentage() {
        if (totalFiles == 0) {
            return 0.0;
        }
        return (duplicateFiles * 100.0) / totalFiles;
    }

    /**
     * Get formatted total size
     */
    public String getFormattedTotalSize() {
        return formatBytes(totalSize);
    }

    /**
     * Get formatted wasted space
     */
    public String getFormattedWastedSpace() {
        return formatBytes(wastedSpace);
    }

    /**
     * Get formatted scan duration
     */
    public String getFormattedDuration() {
        long seconds = scanDuration.getSeconds();
        if (seconds < 60) {
            return seconds + " seconds";
        } else if (seconds < 3600) {
            return String.format("%d minutes %d seconds",
                seconds / 60, seconds % 60);
        } else {
            return String.format("%d hours %d minutes",
                seconds / 3600, (seconds % 3600) / 60);
        }
    }

    /**
     * Format bytes to human-readable size
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }

    @Override
    public String toString() {
        return String.format("ScanStatistics{files=%d, duplicates=%d (%.1f%%), groups=%d, " +
                "wasted=%s, duration=%s}",
            totalFiles, duplicateFiles, getDuplicatePercentage(), duplicateGroups,
            getFormattedWastedSpace(), getFormattedDuration());
    }
}
