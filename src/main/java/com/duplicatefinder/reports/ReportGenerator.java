package com.duplicatefinder.reports;

import com.duplicatefinder.core.ScanResult;

import java.io.IOException;

/**
 * Interface for generating reports from duplicate scan results.
 */
public interface ReportGenerator {

    /**
     * Generate a report and write it to the specified output
     *
     * @param result The scan result to report
     * @param outputPath Path to write the report (null for console output)
     * @throws IOException if report cannot be generated
     */
    void generateReport(ScanResult result, String outputPath) throws IOException;

    /**
     * Get the report format name
     *
     * @return Format name (e.g., "Console", "CSV", "JSON", "HTML")
     */
    String getFormatName();
}
