
package com.snapselect.Controller;

import com.snapselect.Service.ExcelReaderService;
import com.snapselect.Service.PhotoScannerService;
import com.snapselect.Service.PhotoMatchingService;
import com.snapselect.Service.PhotoCopyService;
import com.snapselect.Model.PhotoCopyResult;

import java.util.HashSet;
import java.util.Set;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.scene.control.ScrollPane;

public class DashboardController {

    private File sourceFolder;
    private File selectedExcelFile;
    private File outputFolder;

    private BorderPane root;

    private Label excelFileLabel;
    private Label sourceFolderLabel;
    private Label outputFolderLabel;

    private Label photoCountLabel;
    private Label matchCountLabel;
    private Label scannedSummaryLabel;
    private Label matchedSummaryLabel;
    private Label missingSummaryLabel;
    private Label copiedSummaryLabel;

    private TextArea photoNumbersArea;
    private TextArea copyResultsArea;
    private TextArea missingPhotosArea;

    private final ExcelReaderService excelReaderService =
            new ExcelReaderService();

    private final PhotoScannerService photoScannerService =
            new PhotoScannerService();

    private final PhotoMatchingService photoMatchingService =
            new PhotoMatchingService();

    private final PhotoCopyService photoCopyService =
            new PhotoCopyService();

    private List<String> selectedPhotoNumbers = new ArrayList<>();
    private List<File> scannedPhotos = new ArrayList<>();
    private List<File> matchedPhotos = new ArrayList<>();
    private List<String> missingPhotos = new ArrayList<>();

    public BorderPane createDashboard() {

        root = new BorderPane();
        root.setPadding(new Insets(20));

        // Status labels
        excelFileLabel = new Label("No Excel file selected");
        excelFileLabel.getStyleClass().add("card-description");

        sourceFolderLabel = new Label("No folder selected");
        sourceFolderLabel.getStyleClass().add("card-description");

        outputFolderLabel = new Label("No folder selected");
        outputFolderLabel.getStyleClass().add("card-description");

        photoCountLabel = new Label("No photos scanned yet");
        photoCountLabel.getStyleClass().add("card-description");

        matchCountLabel = new Label("No matching performed yet");
        matchCountLabel.getStyleClass().add("card-description");

        scannedSummaryLabel = new Label("0");
        matchedSummaryLabel = new Label("0");
        missingSummaryLabel = new Label("0");
        copiedSummaryLabel = new Label("0");

        // Photo numbers display
        photoNumbersArea = new TextArea();
        photoNumbersArea.setEditable(false);
        photoNumbersArea.setWrapText(true);
        photoNumbersArea.setPromptText(
                "Imported photo numbers will appear here..."
        );
        photoNumbersArea.setPrefRowCount(6);

        copyResultsArea = new TextArea();
        copyResultsArea.setEditable(false);
        copyResultsArea.setWrapText(true);
        copyResultsArea.setPromptText(
                "Copied photo filenames will appear here..."
        );
        copyResultsArea.setPrefRowCount(8);

        missingPhotosArea = new TextArea();
        missingPhotosArea.setEditable(false);
        missingPhotosArea.setWrapText(true);
        missingPhotosArea.setPromptText(
                "Missing photo numbers will appear here..."
        );
        missingPhotosArea.setPrefRowCount(6);

        // Sidebar
        VBox sidebar = new VBox(20);
        VBox scannedCard = createSummaryCard(
                "Scanned Photos", scannedSummaryLabel);

        VBox matchedCard = createSummaryCard(
                "Matched Photos", matchedSummaryLabel);

        VBox missingCard = createSummaryCard(
                "Missing Photos", missingSummaryLabel);

        VBox copiedCard = createSummaryCard(
                "Copied Photos", copiedSummaryLabel);

        HBox summaryCards = new HBox(15);
        summaryCards.getChildren().addAll(
                scannedCard,
                matchedCard,
                missingCard,
                copiedCard
        );

        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(220);
        sidebar.getStyleClass().add("sidebar");

        Label appName = new Label("SnapSelect");
        appName.getStyleClass().add("app-name");

        Button dashboardButton = new Button("Dashboard");
        Button settingsButton = new Button("Settings");

        dashboardButton.getStyleClass().addAll(
                "sidebar-button",
                "sidebar-button-active"
        );

        settingsButton.getStyleClass().add("sidebar-button");

        sidebar.getChildren().addAll(
                appName,
                dashboardButton,
                settingsButton
        );

        // Main content
        VBox content = new VBox(20);
        content.getStyleClass().add("dashboard-content");

        Label title = new Label("Welcome to SnapSelect");
        title.getStyleClass().add("dashboard-title");

        Label description = new Label(
                "Select photos easily and efficiently."
        );
        description.getStyleClass().add("dashboard-description");

        // Action cards
        HBox actionCards = new HBox(20);

        actionCards.getChildren().addAll(

                createActionCard(
                        "Import Excel",
                        "Upload the client's selected photo numbers.",
                        "Choose Excel",
                        this::chooseExcelFile,
                        excelFileLabel
                ),

                createActionCard(
                        "Source Folder",
                        "Select the folder containing original photos.",
                        "Choose Folder",
                        this::chooseSourceFolder,
                        sourceFolderLabel
                ),

                createActionCard(
                        "Output Folder",
                        "Choose where selected photos will be copied.",
                        "Choose Folder",
                        this::chooseOutputFolder,
                        outputFolderLabel
                )
        );

        // Results section
        Label resultsTitle = new Label("Matching Results");
        resultsTitle.getStyleClass().add("card-title");

        Label numbersTitle = new Label("Imported Photo Numbers");
        numbersTitle.getStyleClass().add("card-title");

        Label copyResultsTitle = new Label("Copy Results");
        copyResultsTitle.getStyleClass().add("card-title");

        Label missingPhotosTitle = new Label("Missing Photos");
        missingPhotosTitle.getStyleClass().add("card-title");

        // Results cards

        VBox numbersCard = new VBox(10);
        numbersCard.getStyleClass().add("result-card");
        numbersCard.getChildren().addAll(
                numbersTitle,
                photoNumbersArea
        );

        VBox copyResultsCard = new VBox(10);
        copyResultsCard.getStyleClass().add("result-card");
        copyResultsCard.getChildren().addAll(
                copyResultsTitle,
                copyResultsArea
        );

        VBox missingPhotosCard = new VBox(10);
        missingPhotosCard.getStyleClass().add("result-card");
        missingPhotosCard.getChildren().addAll(
                missingPhotosTitle,
                missingPhotosArea
        );
        // Copy button
        Button copyButton = new Button("Move Matched Photos");
        copyButton.getStyleClass().add("action-button");
        copyButton.setOnAction(event -> copyMatchedPhotos());

        // Add everything to content
        content.getChildren().addAll(
                title,
                description,

                summaryCards,

                actionCards,

                resultsTitle,
                photoCountLabel,
                matchCountLabel,
                copyButton,

                numbersCard,
                copyResultsCard,
                missingPhotosCard
        );


        // Keep sidebar fixed and make only body scrollable
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);

        root.setLeft(sidebar);
        root.setCenter(scrollPane);

        return root;
    }

    // Create action card
    private VBox createActionCard(
            String heading,
            String description,
            String buttonText,
            Runnable action,
            Label statusLabel
    ) {

        Label cardTitle = new Label(heading);
        cardTitle.getStyleClass().add("card-title");

        Label cardDescription = new Label(description);
        cardDescription.getStyleClass().add("card-description");

        Button actionButton = new Button(buttonText);
        actionButton.getStyleClass().add("action-button");
        actionButton.setOnAction(event -> action.run());

        VBox card = new VBox(12);
        card.getStyleClass().add("action-card");

        card.getChildren().addAll(
                cardTitle,
                cardDescription,
                actionButton,
                statusLabel
        );

        return card;
    }

    // Import Excel file
    private void chooseExcelFile() {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Client Excel File");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Excel Files",
                        "*.xlsx",
                        "*.xls"
                )
        );

        File selectedFile = fileChooser.showOpenDialog(
                root.getScene().getWindow()
        );

        if (selectedFile != null) {

            selectedExcelFile = selectedFile;

            excelFileLabel.setText(
                    "Selected: " + selectedExcelFile.getName()
            );

            try {

                selectedPhotoNumbers =
                        excelReaderService.readSelectedPhotoNumbers(
                                selectedExcelFile
                        );

                photoNumbersArea.setText(
                        String.join("\n", selectedPhotoNumbers)
                );

                System.out.println(
                        "Imported Photo Numbers: " + selectedPhotoNumbers
                );

                performPhotoMatching();

            } catch (Exception e) {

                selectedPhotoNumbers.clear();
                matchedPhotos.clear();

                photoNumbersArea.setText("Error reading Excel file.");
                matchCountLabel.setText("Excel import failed.");

                e.printStackTrace();
            }
        }
    }

    // Select source folder and scan photos
    private void chooseSourceFolder() {

        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Original Photos Folder");

        File selectedFolder = directoryChooser.showDialog(
                root.getScene().getWindow()
        );

        if (selectedFolder != null) {

            sourceFolder = selectedFolder;

            sourceFolderLabel.setText(
                    "Selected: " + sourceFolder.getName()
            );

            scannedPhotos =
                    photoScannerService.scanPhotos(sourceFolder);

            photoCountLabel.setText(
                    "Photos found: " + scannedPhotos.size()
            );
            scannedSummaryLabel.setText(
                    String.valueOf(scannedPhotos.size())
            );

            System.out.println(
                    "Photos found: " + scannedPhotos.size()
            );

            performPhotoMatching();
        }
    }

    // Select output folder
    private void chooseOutputFolder() {

        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Output Folder");

        File selectedFolder = directoryChooser.showDialog(
                root.getScene().getWindow()
        );

        if (selectedFolder != null) {

            outputFolder = selectedFolder;

            outputFolderLabel.setText(
                    "Selected: " + outputFolder.getName()
            );

            System.out.println(
                    "Output Folder: " + outputFolder.getAbsolutePath()
            );
        }
    }

    // Match selected photo numbers with available photos
    private void performPhotoMatching() {

        System.out.println("Selected Excel numbers: "
                + selectedPhotoNumbers);

        System.out.println("Scanned photos count: "
                + scannedPhotos.size());

        if (selectedExcelFile == null || sourceFolder == null) {

            matchCountLabel.setText(
                    "Waiting for Excel file and source folder..."
            );

            return;
        }

        matchedPhotos = photoMatchingService.matchPhotos(
                selectedPhotoNumbers,
                scannedPhotos
        );
        missingPhotos.clear();

        Set<String> matchedNames = new HashSet<>();

        for (File photo : matchedPhotos) {
            matchedNames.add(
                    photo.getName().toLowerCase(java.util.Locale.ROOT)
            );
        }

        for (String number : selectedPhotoNumbers) {

            if (!matchedNames.contains(
                    number.trim().toLowerCase(java.util.Locale.ROOT)
            )) {
                missingPhotos.add(number);
            }
        }
        matchedSummaryLabel.setText(
                String.valueOf(matchedPhotos.size())
        );
        missingSummaryLabel.setText(
                String.valueOf(missingPhotos.size())
        );

        // Display missing photos
        missingPhotosArea.setText(
                missingPhotos.isEmpty()
                        ? "No missing photos."
                        : String.join("\n", missingPhotos)
        );

        System.out.println("Matched photos count: "
                + matchedPhotos.size());

        for (File photo : matchedPhotos) {
            System.out.println("Matched: " + photo.getName());
        }

        matchCountLabel.setText(
                "Matching photos found: " + matchedPhotos.size()
        );

        System.out.println("Matched Photos:");

        for (File photo : matchedPhotos) {
            System.out.println(photo.getName());
        }
    }

    // Copy matched photos to output folder
    private void copyMatchedPhotos() {

        if (matchedPhotos.isEmpty()) {

            matchCountLabel.setText(
                    "No matched photos to copy."
            );

            return;
        }

        if (outputFolder == null) {

            matchCountLabel.setText(
                    "Please select an output folder."
            );

            return;
        }

        // Prevent copying photos into the same source folder
        try {

            if (sourceFolder != null &&
                    sourceFolder.getCanonicalFile().equals(
                            outputFolder.getCanonicalFile()
                    )) {

                matchCountLabel.setText(
                        "Choose a different output folder."
                );

                return;
            }

            PhotoCopyResult copyResult = photoCopyService.copyPhotos(
                    matchedPhotos,
                    outputFolder
            );

            List<File> copiedPhotos = copyResult.getCopiedPhotos();

            int copiedCount = copiedPhotos.size();
            copiedSummaryLabel.setText(
                    String.valueOf(copiedCount)
            );

            int skippedCount = copyResult.getSkippedCount();

            StringBuilder copiedNames = new StringBuilder();

            for (File photo : copiedPhotos) {
                copiedNames.append(photo.getName()).append("\n");
            }

            copyResultsArea.setText(copiedNames.toString());

            matchCountLabel.setText(
                    "Successfully copied: " + copiedCount
                            + " | Skipped: " + skippedCount
            );

            System.out.println("Successfully copied: " + copiedCount);
            System.out.println("Skipped existing photos: " + skippedCount);

            copiedNames = new StringBuilder();

            for (File photo : matchedPhotos) {

                File destination = new File(
                        outputFolder,
                        photo.getName()
                );

                if (destination.exists()) {
                    copiedNames.append(photo.getName()).append("\n");
                }
            }

            copyResultsArea.setText(copiedNames.toString());

        } catch (Exception e) {

            matchCountLabel.setText(
                    "Photo copying failed."
            );

            e.printStackTrace();
        }
    }
    private VBox createSummaryCard(String title, Label valueLabel) {

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("summary-title");

        valueLabel.getStyleClass().add("summary-value");

        VBox card = new VBox(10);
        card.getStyleClass().add("summary-card");

        card.getChildren().addAll(titleLabel, valueLabel);

        return card;
    }

}
