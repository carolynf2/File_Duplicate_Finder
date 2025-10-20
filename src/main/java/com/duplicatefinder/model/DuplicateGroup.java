package com.duplicatefinder.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a group of duplicate files (files with identical content hash).
 */
public class DuplicateGroup {

    private final String hash;
    private final List<FileInfo> files;
    private final long fileSize;

    public DuplicateGroup(String hash, long fileSize) {
        this.hash = hash;
        this.fileSize = fileSize;
        this.files = new ArrayList<>();
    }

    public void addFile(FileInfo file) {
        files.add(file);
    }

    public String getHash() {
        return hash;
    }

    public List<FileInfo> getFiles() {
        return Collections.unmodifiableList(files);
    }

    public int getFileCount() {
        return files.size();
    }

    public long getFileSize() {
        return fileSize;
    }

    /**
     * Calculate wasted space (total size of all duplicates except one original)
     */
    public long getWastedSpace() {
        if (files.size() <= 1) {
            return 0;
        }
        return fileSize * (files.size() - 1);
    }

    /**
     * Get formatted wasted space
     */
    public String getFormattedWastedSpace() {
        long wasted = getWastedSpace();
        if (wasted < 1024) {
            return wasted + " B";
        } else if (wasted < 1024 * 1024) {
            return String.format("%.2f KB", wasted / 1024.0);
        } else if (wasted < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", wasted / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", wasted / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * Get formatted file size
     */
    public String getFormattedFileSize() {
        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.2f KB", fileSize / 1024.0);
        } else if (fileSize < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", fileSize / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", fileSize / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * Check if this is actually a duplicate group (has more than 1 file)
     */
    public boolean isDuplicate() {
        return files.size() > 1;
    }

    @Override
    public String toString() {
        return String.format("DuplicateGroup{hash=%s, files=%d, size=%s, wasted=%s}",
            hash.substring(0, 8) + "...", files.size(),
            getFormattedFileSize(), getFormattedWastedSpace());
    }
}
