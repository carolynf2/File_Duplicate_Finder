package com.duplicatefinder.core;

import com.duplicatefinder.model.DuplicateGroup;
import com.duplicatefinder.model.ScanStatistics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Container for all results from a duplicate file scan.
 */
public class ScanResult {

    private final List<DuplicateGroup> duplicateGroups;
    private final ScanStatistics statistics;

    public ScanResult() {
        this.duplicateGroups = new ArrayList<>();
        this.statistics = new ScanStatistics();
    }

    public void addDuplicateGroup(DuplicateGroup group) {
        if (group.isDuplicate()) {
            duplicateGroups.add(group);
        }
    }

    public List<DuplicateGroup> getDuplicateGroups() {
        return Collections.unmodifiableList(duplicateGroups);
    }

    public ScanStatistics getStatistics() {
        return statistics;
    }

    /**
     * Check if any duplicates were found
     */
    public boolean hasDuplicates() {
        return !duplicateGroups.isEmpty();
    }

    /**
     * Get total number of duplicate files across all groups
     */
    public int getTotalDuplicateFiles() {
        return duplicateGroups.stream()
            .mapToInt(DuplicateGroup::getFileCount)
            .sum();
    }

    /**
     * Get total wasted space across all duplicate groups
     */
    public long getTotalWastedSpace() {
        return duplicateGroups.stream()
            .mapToLong(DuplicateGroup::getWastedSpace)
            .sum();
    }

    @Override
    public String toString() {
        return String.format("ScanResult{groups=%d, duplicates=%d, wasted=%s}",
            duplicateGroups.size(), getTotalDuplicateFiles(),
            formatBytes(getTotalWastedSpace()));
    }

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
}
