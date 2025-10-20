package com.duplicatefinder.model;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents metadata and hash information for a single file.
 */
public class FileInfo {

    private final Path path;
    private final long size;
    private final LocalDateTime lastModified;
    private String hash;
    private final boolean readable;

    public FileInfo(Path path, long size, LocalDateTime lastModified, boolean readable) {
        this.path = path;
        this.size = size;
        this.lastModified = lastModified;
        this.readable = readable;
        this.hash = null;
    }

    public Path getPath() {
        return path;
    }

    public String getAbsolutePath() {
        return path.toAbsolutePath().toString();
    }

    public String getFileName() {
        return path.getFileName().toString();
    }

    public long getSize() {
        return size;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public boolean isReadable() {
        return readable;
    }

    public boolean hasHash() {
        return hash != null && !hash.isEmpty();
    }

    /**
     * Get human-readable file size
     */
    public String getFormattedSize() {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FileInfo fileInfo = (FileInfo) o;
        return Objects.equals(path, fileInfo.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(path);
    }

    @Override
    public String toString() {
        return String.format("FileInfo{path=%s, size=%s, hash=%s}",
            path, getFormattedSize(), hash != null ? hash.substring(0, 8) + "..." : "none");
    }
}
