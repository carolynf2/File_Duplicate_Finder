package com.duplicatefinder.gui;

import com.duplicatefinder.core.DuplicateDetector;
import com.duplicatefinder.core.FileScanner;
import com.duplicatefinder.core.ScanResult;
import com.duplicatefinder.model.DuplicateGroup;
import com.duplicatefinder.model.FileInfo;
import com.duplicatefinder.reports.CsvReporter;
import com.duplicatefinder.reports.HtmlReporter;
import com.duplicatefinder.reports.JsonReporter;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaFX GUI for the Duplicate File Finder.
 */
public class GuiMain extends Application {

    private final List<Path> selectedDirectories = new ArrayList<>();
    private ListView<String> directoryListView;
    private TextArea resultsTextArea;
    private ProgressBar progressBar;
    private Label statusLabel;
    private Label statsLabel;
    private Button scanButton;
    private ScanResult currentResult;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Duplicate File Finder");

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        // Header
        Label titleLabel = new Label("Duplicate File Finder");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Directory selection section
        VBox directorySection = createDirectorySection();

        // Options section
        HBox optionsSection = createOptionsSection();

        // Progress section
        VBox progressSection = createProgressSection();

        // Results section
        VBox resultsSection = createResultsSection();

        // Action buttons
        HBox actionButtons = createActionButtons();

        root.getChildren().addAll(
            titleLabel,
            new Separator(),
            directorySection,
            optionsSection,
            new Separator(),
            progressSection,
            resultsSection,
            actionButtons
        );

        Scene scene = new Scene(root, 900, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createDirectorySection() {
        VBox section = new VBox(5);

        Label label = new Label("Directories to Scan:");
        label.setStyle("-fx-font-weight: bold;");

        directoryListView = new ListView<>();
        directoryListView.setPrefHeight(100);

        HBox buttons = new HBox(10);
        Button addButton = new Button("Add Directory");
        Button removeButton = new Button("Remove Selected");

        addButton.setOnAction(e -> addDirectory());
        removeButton.setOnAction(e -> removeSelectedDirectory());

        buttons.getChildren().addAll(addButton, removeButton);

        section.getChildren().addAll(label, directoryListView, buttons);
        return section;
    }

    private HBox createOptionsSection() {
        HBox section = new HBox(15);
        section.setAlignment(Pos.CENTER_LEFT);

        CheckBox includeHiddenCheckbox = new CheckBox("Include Hidden Files");

        Label threadsLabel = new Label("Threads:");
        Spinner<Integer> threadsSpinner = new Spinner<>(1, 16,
            Runtime.getRuntime().availableProcessors());
        threadsSpinner.setPrefWidth(80);

        section.getChildren().addAll(includeHiddenCheckbox, threadsLabel, threadsSpinner);
        return section;
    }

    private VBox createProgressSection() {
        VBox section = new VBox(5);

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(Double.MAX_VALUE);

        statusLabel = new Label("Ready to scan");
        statsLabel = new Label("");

        section.getChildren().addAll(progressBar, statusLabel, statsLabel);
        return section;
    }

    private VBox createResultsSection() {
        VBox section = new VBox(5);

        Label label = new Label("Results:");
        label.setStyle("-fx-font-weight: bold;");

        resultsTextArea = new TextArea();
        resultsTextArea.setEditable(false);
        resultsTextArea.setPrefHeight(300);
        resultsTextArea.setStyle("-fx-font-family: 'Courier New', monospace;");

        section.getChildren().addAll(label, resultsTextArea);
        VBox.setVgrow(resultsTextArea, Priority.ALWAYS);
        return section;
    }

    private HBox createActionButtons() {
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);

        scanButton = new Button("Start Scan");
        scanButton.setStyle("-fx-font-size: 14px; -fx-padding: 10px 30px;");
        scanButton.setOnAction(e -> startScan());

        Button exportCsvButton = new Button("Export CSV");
        Button exportJsonButton = new Button("Export JSON");
        Button exportHtmlButton = new Button("Export HTML");

        exportCsvButton.setOnAction(e -> exportReport("csv"));
        exportJsonButton.setOnAction(e -> exportReport("json"));
        exportHtmlButton.setOnAction(e -> exportReport("html"));

        buttons.getChildren().addAll(
            scanButton,
            new Separator(),
            exportCsvButton,
            exportJsonButton,
            exportHtmlButton
        );

        return buttons;
    }

    private void addDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Directory to Scan");
        File directory = chooser.showDialog(null);

        if (directory != null) {
            Path path = directory.toPath();
            if (!selectedDirectories.contains(path)) {
                selectedDirectories.add(path);
                directoryListView.getItems().add(path.toString());
            }
        }
    }

    private void removeSelectedDirectory() {
        int selectedIndex = directoryListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            selectedDirectories.remove(selectedIndex);
            directoryListView.getItems().remove(selectedIndex);
        }
    }

    private void startScan() {
        if (selectedDirectories.isEmpty()) {
            showAlert("No Directories", "Please select at least one directory to scan.");
            return;
        }

        scanButton.setDisable(true);
        resultsTextArea.clear();
        progressBar.setProgress(0);
        statusLabel.setText("Scanning...");

        // Run scan in background thread
        new Thread(() -> {
            try {
                FileScanner.ScanOptions options = new FileScanner.ScanOptions();

                DuplicateDetector detector = new DuplicateDetector(
                    options,
                    Runtime.getRuntime().availableProcessors(),
                    new GuiProgressListener()
                );

                currentResult = detector.findDuplicates(selectedDirectories);

                Platform.runLater(() -> {
                    displayResults(currentResult);
                    progressBar.setProgress(1.0);
                    statusLabel.setText("Scan complete!");
                    scanButton.setDisable(false);
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Error", "Error during scan: " + e.getMessage());
                    statusLabel.setText("Error occurred");
                    scanButton.setDisable(false);
                });
            }
        }).start();
    }

    private void displayResults(ScanResult result) {
        StringBuilder output = new StringBuilder();

        output.append("═══════ SCAN RESULTS ═══════\n\n");
        output.append(String.format("Total Files:      %,d\n", result.getStatistics().getTotalFiles()));
        output.append(String.format("Duplicate Files:  %,d\n", result.getStatistics().getDuplicateFiles()));
        output.append(String.format("Duplicate Groups: %,d\n", result.getStatistics().getDuplicateGroups()));
        output.append(String.format("Wasted Space:     %s\n", result.getStatistics().getFormattedWastedSpace()));
        output.append(String.format("Scan Duration:    %s\n", result.getStatistics().getFormattedDuration()));
        output.append("\n");

        if (result.hasDuplicates()) {
            output.append("═══════ DUPLICATE GROUPS ═══════\n\n");

            int groupNum = 1;
            for (DuplicateGroup group : result.getDuplicateGroups()) {
                output.append(String.format("Group #%d:\n", groupNum++));
                output.append(String.format("  Hash: %s...\n", group.getHash().substring(0, 16)));
                output.append(String.format("  Size: %s\n", group.getFormattedFileSize()));
                output.append(String.format("  Copies: %d\n", group.getFileCount()));
                output.append(String.format("  Wasted: %s\n", group.getFormattedWastedSpace()));
                output.append("  Files:\n");

                int fileNum = 1;
                for (FileInfo file : group.getFiles()) {
                    String prefix = fileNum == 1 ? "    [ORIG] " : String.format("    [DUP%d] ", fileNum - 1);
                    output.append(prefix).append(file.getAbsolutePath()).append("\n");
                    fileNum++;
                }
                output.append("\n");
            }
        } else {
            output.append("No duplicate files found!\n");
        }

        resultsTextArea.setText(output.toString());

        statsLabel.setText(String.format(
            "Found %d duplicate files in %d groups, wasting %s",
            result.getStatistics().getDuplicateFiles(),
            result.getStatistics().getDuplicateGroups(),
            result.getStatistics().getFormattedWastedSpace()
        ));
    }

    private void exportReport(String format) {
        if (currentResult == null) {
            showAlert("No Results", "Please run a scan first.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Report");

        switch (format) {
            case "csv" -> {
                fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
                fileChooser.setInitialFileName("duplicates.csv");
            }
            case "json" -> {
                fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("JSON Files", "*.json"));
                fileChooser.setInitialFileName("duplicates.json");
            }
            case "html" -> {
                fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("HTML Files", "*.html"));
                fileChooser.setInitialFileName("duplicates.html");
            }
        }

        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                switch (format) {
                    case "csv" -> new CsvReporter().generateReport(currentResult, file.getAbsolutePath());
                    case "json" -> new JsonReporter().generateReport(currentResult, file.getAbsolutePath());
                    case "html" -> new HtmlReporter().generateReport(currentResult, file.getAbsolutePath());
                }
                showAlert("Success", "Report exported successfully!");
            } catch (Exception e) {
                showAlert("Error", "Failed to export report: " + e.getMessage());
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private class GuiProgressListener implements DuplicateDetector.ProgressListener {
        @Override
        public void onPhaseChange(String phase) {
            Platform.runLater(() -> statusLabel.setText(phase));
        }

        @Override
        public void onScanProgress(int filesFound, int directoriesScanned) {
            Platform.runLater(() -> statusLabel.setText("Scanning... " + filesFound + " files found"));
        }

        @Override
        public void onHashProgress(int filesHashed, int totalFiles, double progress) {
            Platform.runLater(() -> {
                progressBar.setProgress(progress);
                statusLabel.setText(String.format("Hashing files... %d/%d (%.1f%%)",
                    filesHashed, totalFiles, progress * 100));
            });
        }

        @Override
        public void onComplete(ScanResult result) {
            // Handled in main thread
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
