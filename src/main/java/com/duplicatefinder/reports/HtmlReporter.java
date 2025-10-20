package com.duplicatefinder.reports;

import com.duplicatefinder.core.ScanResult;
import com.duplicatefinder.model.DuplicateGroup;
import com.duplicatefinder.model.FileInfo;
import com.duplicatefinder.model.ScanStatistics;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generates interactive HTML reports for duplicate files.
 */
public class HtmlReporter implements ReportGenerator {

    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void generateReport(ScanResult result, String outputPath) throws IOException {
        if (outputPath == null) {
            throw new IllegalArgumentException("Output path required for HTML report");
        }

        String html = generateHtml(result);

        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(html);
        }

        System.out.println("HTML report generated: " + outputPath);
    }

    private String generateHtml(ScanResult result) {
        StringBuilder html = new StringBuilder();

        html.append(getHtmlHeader());
        html.append(getStatisticsSection(result.getStatistics()));
        html.append(getDuplicateGroupsSection(result));
        html.append(getHtmlFooter());

        return html.toString();
    }

    private String getHtmlHeader() {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Duplicate File Finder - Report</title>
                <style>
                    * { margin: 0; padding: 0; box-sizing: border-box; }
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        padding: 20px;
                        color: #333;
                    }
                    .container {
                        max-width: 1200px;
                        margin: 0 auto;
                        background: white;
                        border-radius: 10px;
                        box-shadow: 0 10px 30px rgba(0,0,0,0.3);
                        padding: 30px;
                    }
                    h1 {
                        color: #667eea;
                        margin-bottom: 10px;
                        font-size: 2.5em;
                    }
                    .subtitle {
                        color: #666;
                        margin-bottom: 30px;
                        font-size: 1.1em;
                    }
                    .stats-grid {
                        display: grid;
                        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
                        gap: 20px;
                        margin-bottom: 30px;
                    }
                    .stat-card {
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        color: white;
                        padding: 20px;
                        border-radius: 8px;
                        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
                    }
                    .stat-card h3 {
                        font-size: 0.9em;
                        opacity: 0.9;
                        margin-bottom: 10px;
                    }
                    .stat-card .value {
                        font-size: 2em;
                        font-weight: bold;
                    }
                    .group {
                        background: #f8f9fa;
                        border-left: 4px solid #667eea;
                        padding: 20px;
                        margin-bottom: 20px;
                        border-radius: 5px;
                    }
                    .group-header {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        margin-bottom: 15px;
                    }
                    .group-title {
                        font-size: 1.3em;
                        color: #667eea;
                        font-weight: bold;
                    }
                    .group-info {
                        display: grid;
                        grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
                        gap: 10px;
                        margin-bottom: 15px;
                        padding: 10px;
                        background: white;
                        border-radius: 5px;
                    }
                    .info-item {
                        padding: 5px;
                    }
                    .info-label {
                        font-weight: bold;
                        color: #666;
                        font-size: 0.9em;
                    }
                    .info-value {
                        color: #333;
                        margin-top: 3px;
                    }
                    .file-list {
                        list-style: none;
                    }
                    .file-item {
                        padding: 10px;
                        background: white;
                        margin-bottom: 5px;
                        border-radius: 3px;
                        display: flex;
                        align-items: center;
                    }
                    .file-item.original {
                        border-left: 4px solid #28a745;
                    }
                    .file-item.duplicate {
                        border-left: 4px solid #dc3545;
                    }
                    .file-badge {
                        display: inline-block;
                        padding: 3px 8px;
                        border-radius: 3px;
                        font-size: 0.8em;
                        font-weight: bold;
                        margin-right: 10px;
                    }
                    .badge-original {
                        background: #28a745;
                        color: white;
                    }
                    .badge-duplicate {
                        background: #dc3545;
                        color: white;
                    }
                    .file-path {
                        font-family: 'Courier New', monospace;
                        font-size: 0.9em;
                        flex: 1;
                        word-break: break-all;
                    }
                    .warning {
                        background: #fff3cd;
                        border: 1px solid #ffc107;
                        color: #856404;
                        padding: 15px;
                        border-radius: 5px;
                        margin-bottom: 20px;
                    }
                    .success {
                        background: #d4edda;
                        border: 1px solid #28a745;
                        color: #155724;
                        padding: 15px;
                        border-radius: 5px;
                        margin-bottom: 20px;
                    }
                    .footer {
                        margin-top: 30px;
                        padding-top: 20px;
                        border-top: 2px solid #eee;
                        text-align: center;
                        color: #666;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <h1>📁 Duplicate File Finder</h1>
                    <div class="subtitle">Scan Report - Generated on """ +
            LocalDateTime.now().format(DATE_FORMATTER) + """
            </div>
            """;
    }

    private String getStatisticsSection(ScanStatistics stats) {
        StringBuilder section = new StringBuilder();

        section.append("<div class=\"stats-grid\">");

        section.append(createStatCard("Total Files", String.format("%,d", stats.getTotalFiles())));
        section.append(createStatCard("Duplicate Files",
            String.format("%,d", stats.getDuplicateFiles())));
        section.append(createStatCard("Duplicate Groups",
            String.format("%,d", stats.getDuplicateGroups())));
        section.append(createStatCard("Wasted Space", stats.getFormattedWastedSpace()));
        section.append(createStatCard("Duplicate %",
            String.format("%.1f%%", stats.getDuplicatePercentage())));
        section.append(createStatCard("Scan Duration", stats.getFormattedDuration()));

        section.append("</div>");

        return section.toString();
    }

    private String createStatCard(String title, String value) {
        return String.format("""
            <div class="stat-card">
                <h3>%s</h3>
                <div class="value">%s</div>
            </div>
            """, title, value);
    }

    private String getDuplicateGroupsSection(ScanResult result) {
        StringBuilder section = new StringBuilder();

        if (!result.hasDuplicates()) {
            section.append("<div class=\"success\">");
            section.append("<strong>✓ No duplicate files found!</strong>");
            section.append("</div>");
            return section.toString();
        }

        section.append("<h2 style=\"margin-top: 30px; margin-bottom: 20px; color: #667eea;\">");
        section.append("Duplicate Groups (").append(result.getDuplicateGroups().size()).append(")</h2>");

        int groupNumber = 1;
        for (DuplicateGroup group : result.getDuplicateGroups()) {
            section.append(createGroupHtml(group, groupNumber++));
        }

        return section.toString();
    }

    private String createGroupHtml(DuplicateGroup group, int groupNumber) {
        StringBuilder html = new StringBuilder();

        html.append("<div class=\"group\">");

        html.append("<div class=\"group-header\">");
        html.append("<div class=\"group-title\">Group #").append(groupNumber).append("</div>");
        html.append("</div>");

        html.append("<div class=\"group-info\">");
        html.append(createInfoItem("Hash", group.getHash().substring(0, 16) + "..."));
        html.append(createInfoItem("File Size", group.getFormattedFileSize()));
        html.append(createInfoItem("Copies", String.valueOf(group.getFileCount())));
        html.append(createInfoItem("Wasted Space", group.getFormattedWastedSpace()));
        html.append("</div>");

        html.append("<ul class=\"file-list\">");

        int fileNumber = 1;
        for (FileInfo file : group.getFiles()) {
            boolean isOriginal = fileNumber == 1;
            html.append(createFileItemHtml(file, isOriginal, fileNumber - 1));
            fileNumber++;
        }

        html.append("</ul>");
        html.append("</div>");

        return html.toString();
    }

    private String createInfoItem(String label, String value) {
        return String.format("""
            <div class="info-item">
                <div class="info-label">%s</div>
                <div class="info-value">%s</div>
            </div>
            """, label, escapeHtml(value));
    }

    private String createFileItemHtml(FileInfo file, boolean isOriginal, int dupNumber) {
        String badgeClass = isOriginal ? "badge-original" : "badge-duplicate";
        String itemClass = isOriginal ? "original" : "duplicate";
        String badge = isOriginal ? "ORIGINAL" : "DUP #" + dupNumber;

        return String.format("""
            <li class="file-item %s">
                <span class="file-badge %s">%s</span>
                <span class="file-path">%s</span>
            </li>
            """, itemClass, badgeClass, badge, escapeHtml(file.getAbsolutePath()));
    }

    private String getHtmlFooter() {
        return """
                    <div class="footer">
                        Generated by Duplicate File Finder v1.0.0
                    </div>
                </div>
            </body>
            </html>
            """;
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    @Override
    public String getFormatName() {
        return "HTML";
    }
}
