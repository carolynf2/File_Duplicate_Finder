package com.duplicatefinder.cli;

import com.duplicatefinder.core.DuplicateDetector;
import com.duplicatefinder.core.FileScanner;
import com.duplicatefinder.core.ScanResult;
import com.duplicatefinder.reports.*;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

/**
 * Command-line interface for the Duplicate File Finder.
 */
@Command(
    name = "duplicate-finder",
    description = "Find duplicate files using content hashing",
    version = "Duplicate Finder 1.0.0",
    mixinStandardHelpOptions = true
)
public class CliMain implements Callable<Integer> {

    @Parameters(
        description = "Directories to scan for duplicates",
        arity = "1..*"
    )
    private List<File> directories;

    @Option(
        names = {"-f", "--format"},
        description = "Output format: console, csv, json, html (default: console)",
        defaultValue = "console"
    )
    private String format;

    @Option(
        names = {"-o", "--output"},
        description = "Output file path (required for csv, json, html formats)"
    )
    private String outputPath;

    @Option(
        names = {"-t", "--threads"},
        description = "Number of threads for parallel processing (default: CPU cores)",
        defaultValue = "0"
    )
    private int threads;

    @Option(
        names = {"--min-size"},
        description = "Minimum file size in bytes (default: 0)"
    )
    private long minSize = 0;

    @Option(
        names = {"--max-size"},
        description = "Maximum file size in bytes (default: unlimited)"
    )
    private long maxSize = Long.MAX_VALUE;

    @Option(
        names = {"-e", "--extensions"},
        description = "File extensions to include (e.g., .jpg,.png)",
        split = ","
    )
    private List<String> extensions;

    @Option(
        names = {"--include-hidden"},
        description = "Include hidden files and directories"
    )
    private boolean includeHidden = false;

    @Option(
        names = {"-v", "--verbose"},
        description = "Enable verbose output"
    )
    private boolean verbose = false;

    @Override
    public Integer call() {
        try {
            // Validate inputs
            if (!validateInputs()) {
                return 1;
            }

            // Configure thread count
            int threadCount = threads > 0 ? threads : Runtime.getRuntime().availableProcessors();

            System.out.println("Duplicate File Finder v1.0.0");
            System.out.println("=============================");
            System.out.println();

            // Configure scan options
            FileScanner.ScanOptions scanOptions = new FileScanner.ScanOptions()
                .minSize(minSize)
                .maxSize(maxSize)
                .skipHidden(!includeHidden);

            if (extensions != null && !extensions.isEmpty()) {
                scanOptions.addExtensions(extensions);
            }

            // Convert directories to Path objects
            List<Path> paths = directories.stream()
                .map(File::toPath)
                .collect(Collectors.toList());

            System.out.println("Scanning directories:");
            paths.forEach(p -> System.out.println("  - " + p.toAbsolutePath()));
            System.out.println();

            // Create detector with progress listener
            DuplicateDetector detector = new DuplicateDetector(
                scanOptions,
                threadCount,
                new ConsoleProgressListener(verbose)
            );

            // Run detection
            ScanResult result = detector.findDuplicates(paths);

            System.out.println();

            // Generate report
            generateReport(result);

            // Return exit code based on results
            return result.hasDuplicates() ? 0 : 0;

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            if (verbose) {
                e.printStackTrace();
            }
            return 1;
        }
    }

    private boolean validateInputs() {
        // Validate directories
        for (File dir : directories) {
            if (!dir.exists()) {
                System.err.println("Error: Directory does not exist: " + dir);
                return false;
            }
            if (!dir.isDirectory()) {
                System.err.println("Error: Not a directory: " + dir);
                return false;
            }
        }

        // Validate format
        List<String> validFormats = Arrays.asList("console", "csv", "json", "html");
        if (!validFormats.contains(format.toLowerCase())) {
            System.err.println("Error: Invalid format. Use: " + String.join(", ", validFormats));
            return false;
        }

        // Validate output path for non-console formats
        if (!format.equalsIgnoreCase("console") && outputPath == null) {
            System.err.println("Error: Output path (-o) required for " + format + " format");
            return false;
        }

        return true;
    }

    private void generateReport(ScanResult result) throws Exception {
        ReportGenerator reporter = switch (format.toLowerCase()) {
            case "csv" -> new CsvReporter();
            case "json" -> new JsonReporter();
            case "html" -> new HtmlReporter();
            default -> new ConsoleReporter();
        };

        reporter.generateReport(result, outputPath);
    }

    /**
     * Progress listener for console output
     */
    private static class ConsoleProgressListener implements DuplicateDetector.ProgressListener {
        private final boolean verbose;
        private String currentPhase = "";

        public ConsoleProgressListener(boolean verbose) {
            this.verbose = verbose;
        }

        @Override
        public void onPhaseChange(String phase) {
            currentPhase = phase;
            System.out.println(phase);
        }

        @Override
        public void onScanProgress(int filesFound, int directoriesScanned) {
            if (verbose) {
                System.out.printf("\r  Files found: %d", filesFound);
            }
        }

        @Override
        public void onHashProgress(int filesHashed, int totalFiles, double progress) {
            if (verbose && filesHashed % 50 == 0) {
                System.out.printf("\r  Hashed: %d/%d (%.1f%%)",
                    filesHashed, totalFiles, progress * 100);
            }
        }

        @Override
        public void onComplete(ScanResult result) {
            if (verbose) {
                System.out.println();
            }
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CliMain()).execute(args);
        System.exit(exitCode);
    }
}
