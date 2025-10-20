package com.duplicatefinder.reports;

import com.duplicatefinder.core.ScanResult;
import com.duplicatefinder.model.DuplicateGroup;
import com.duplicatefinder.model.FileInfo;
import com.duplicatefinder.model.ScanStatistics;

/**
 * Generates formatted console output with ANSI colors.
 */
public class ConsoleReporter implements ReportGenerator {

    // ANSI color codes
    private static final String RESET = "\033[0m";
    private static final String BOLD = "\033[1m";
    private static final String RED = "\033[31m";
    private static final String GREEN = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String BLUE = "\033[34m";
    private static final String CYAN = "\033[36m";

    private final boolean useColors;

    public ConsoleReporter() {
        this(true);
    }

    public ConsoleReporter(boolean useColors) {
        this.useColors = useColors;
    }

    @Override
    public void generateReport(ScanResult result, String outputPath) {
        printHeader();
        printStatistics(result.getStatistics());

        if (!result.hasDuplicates()) {
            printNoD uplicates();
            return;
        }

        printDuplicateGroups(result);
        printFooter(result.getStatistics());
    }

    private void printHeader() {
        println(BOLD + CYAN + "═══════════════════════════════════════════════════════" + RESET);
        println(BOLD + CYAN + "           DUPLICATE FILE FINDER - RESULTS             " + RESET);
        println(BOLD + CYAN + "═══════════════════════════════════════════════════════" + RESET);
        println();
    }

    private void printStatistics(ScanStatistics stats) {
        println(BOLD + "Scan Statistics:" + RESET);
        println("  Total files scanned:    " + formatNumber(stats.getTotalFiles()));
        println("  Duplicate files found:  " + formatDuplicateCount(stats.getDuplicateFiles()));
        println("  Duplicate groups:       " + formatNumber(stats.getDuplicateGroups()));
        println("  Total size:             " + CYAN + stats.getFormattedTotalSize() + RESET);
        println("  Wasted space:           " + formatWastedSpace(stats.getFormattedWastedSpace()));
        println("  Duplicate percentage:   " + formatPercentage(stats.getDuplicatePercentage()));
        println("  Scan duration:          " + BLUE + stats.getFormattedDuration() + RESET);

        if (stats.getErrorCount() > 0) {
            println("  Errors:                 " + RED + stats.getErrorCount() + RESET);
        }

        println();
    }

    private void printNoDuplicates() {
        println(GREEN + BOLD + "✓ No duplicate files found!" + RESET);
        println();
    }

    private void printDuplicateGroups(ScanResult result) {
        println(BOLD + "Duplicate Groups:" + RESET);
        println();

        int groupNumber = 1;
        for (DuplicateGroup group : result.getDuplicateGroups()) {
            printDuplicateGroup(group, groupNumber++);
            println();
        }
    }

    private void printDuplicateGroup(DuplicateGroup group, int groupNumber) {
        println(BOLD + YELLOW + "Group #" + groupNumber + RESET);
        println("  Hash:         " + group.getHash().substring(0, 16) + "...");
        println("  File size:    " + CYAN + group.getFormattedFileSize() + RESET);
        println("  Duplicates:   " + RED + group.getFileCount() + " copies" + RESET);
        println("  Wasted space: " + RED + group.getFormattedWastedSpace() + RESET);
        println("  Files:");

        int fileNumber = 1;
        for (FileInfo file : group.getFiles()) {
            String prefix = fileNumber == 1 ? "    [ORIGINAL] " : "    [DUP #" + (fileNumber - 1) + "] ";
            println(prefix + file.getAbsolutePath());
            fileNumber++;
        }
    }

    private void printFooter(ScanStatistics stats) {
        println(BOLD + CYAN + "═══════════════════════════════════════════════════════" + RESET);
        println(BOLD + "Summary: " + RESET +
            formatDuplicateCount(stats.getDuplicateFiles()) + " duplicate files in " +
            stats.getDuplicateGroups() + " groups, wasting " +
            formatWastedSpace(stats.getFormattedWastedSpace()));
        println(BOLD + CYAN + "═══════════════════════════════════════════════════════" + RESET);
    }

    private String formatNumber(int number) {
        return String.format("%,d", number);
    }

    private String formatDuplicateCount(int count) {
        String color = count > 0 ? RED : GREEN;
        return color + BOLD + formatNumber(count) + RESET;
    }

    private String formatWastedSpace(String space) {
        return RED + BOLD + space + RESET;
    }

    private String formatPercentage(double percentage) {
        String color = percentage > 10 ? RED : (percentage > 5 ? YELLOW : GREEN);
        return color + String.format("%.2f%%", percentage) + RESET;
    }

    private void println(String text) {
        if (useColors) {
            System.out.println(text);
        } else {
            System.out.println(stripAnsiCodes(text));
        }
    }

    private void println() {
        System.out.println();
    }

    private String stripAnsiCodes(String text) {
        return text.replaceAll("\033\\[[0-9;]+m", "");
    }

    @Override
    public String getFormatName() {
        return "Console";
    }
}
