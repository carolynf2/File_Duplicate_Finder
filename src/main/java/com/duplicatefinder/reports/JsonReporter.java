package com.duplicatefinder.reports;

import com.duplicatefinder.core.ScanResult;
import com.duplicatefinder.model.DuplicateGroup;
import com.duplicatefinder.model.FileInfo;
import com.duplicatefinder.model.ScanStatistics;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates JSON reports for duplicate files.
 */
public class JsonReporter implements ReportGenerator {

    private final Gson gson;

    public JsonReporter() {
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDateTime.class,
                (com.google.gson.JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                    context.serialize(src.toString()))
            .create();
    }

    @Override
    public void generateReport(ScanResult result, String outputPath) throws IOException {
        Map<String, Object> reportData = buildReportData(result);

        if (outputPath == null) {
            // Print to console
            System.out.println(gson.toJson(reportData));
        } else {
            // Write to file
            try (FileWriter writer = new FileWriter(outputPath)) {
                gson.toJson(reportData, writer);
            }
            System.out.println("JSON report generated: " + outputPath);
        }
    }

    private Map<String, Object> buildReportData(ScanResult result) {
        Map<String, Object> report = new HashMap<>();

        // Add metadata
        report.put("generatedAt", LocalDateTime.now().toString());
        report.put("version", "1.0.0");

        // Add statistics
        ScanStatistics stats = result.getStatistics();
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalFiles", stats.getTotalFiles());
        statistics.put("duplicateFiles", stats.getDuplicateFiles());
        statistics.put("duplicateGroups", stats.getDuplicateGroups());
        statistics.put("duplicatePercentage", stats.getDuplicatePercentage());
        statistics.put("totalSizeBytes", stats.getTotalSize());
        statistics.put("totalSize", stats.getFormattedTotalSize());
        statistics.put("wastedSpaceBytes", stats.getWastedSpace());
        statistics.put("wastedSpace", stats.getFormattedWastedSpace());
        statistics.put("scanDuration", stats.getFormattedDuration());
        statistics.put("errorCount", stats.getErrorCount());

        report.put("statistics", statistics);

        // Add duplicate groups
        List<Map<String, Object>> groups = new ArrayList<>();
        int groupId = 1;

        for (DuplicateGroup group : result.getDuplicateGroups()) {
            Map<String, Object> groupData = new HashMap<>();
            groupData.put("groupId", groupId++);
            groupData.put("hash", group.getHash());
            groupData.put("fileCount", group.getFileCount());
            groupData.put("fileSizeBytes", group.getFileSize());
            groupData.put("fileSize", group.getFormattedFileSize());
            groupData.put("wastedSpaceBytes", group.getWastedSpace());
            groupData.put("wastedSpace", group.getFormattedWastedSpace());

            List<Map<String, Object>> files = new ArrayList<>();
            for (FileInfo file : group.getFiles()) {
                Map<String, Object> fileData = new HashMap<>();
                fileData.put("path", file.getAbsolutePath());
                fileData.put("name", file.getFileName());
                fileData.put("sizeBytes", file.getSize());
                fileData.put("size", file.getFormattedSize());
                fileData.put("lastModified", file.getLastModified().toString());
                fileData.put("hash", file.getHash());
                files.add(fileData);
            }

            groupData.put("files", files);
            groups.add(groupData);
        }

        report.put("duplicateGroups", groups);

        return report;
    }

    @Override
    public String getFormatName() {
        return "JSON";
    }
}
