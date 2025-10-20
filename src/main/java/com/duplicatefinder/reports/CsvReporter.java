package com.duplicatefinder.reports;

import com.duplicatefinder.core.ScanResult;
import com.duplicatefinder.model.DuplicateGroup;
import com.duplicatefinder.model.FileInfo;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Generates CSV reports for duplicate files.
 */
public class CsvReporter implements ReportGenerator {

    private static final String[] HEADERS = {
        "Group ID", "Hash", "File Path", "File Size (bytes)",
        "File Size", "Last Modified", "Group Size", "Wasted Space"
    };

    @Override
    public void generateReport(ScanResult result, String outputPath) throws IOException {
        if (outputPath == null) {
            throw new IllegalArgumentException("Output path required for CSV report");
        }

        try (FileWriter writer = new FileWriter(outputPath);
             CSVPrinter csvPrinter = new CSVPrinter(writer,
                 CSVFormat.DEFAULT.builder().setHeader(HEADERS).build())) {

            int groupId = 1;
            for (DuplicateGroup group : result.getDuplicateGroups()) {
                for (FileInfo file : group.getFiles()) {
                    csvPrinter.printRecord(
                        groupId,
                        group.getHash(),
                        file.getAbsolutePath(),
                        file.getSize(),
                        file.getFormattedSize(),
                        file.getLastModified(),
                        group.getFileCount(),
                        group.getWastedSpace()
                    );
                }
                groupId++;
            }

            csvPrinter.flush();
        }

        System.out.println("CSV report generated: " + outputPath);
    }

    @Override
    public String getFormatName() {
        return "CSV";
    }
}
