package com.snapselect.Controller;

import java.util.ArrayList;
import java.util.List;
import java.io.File;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import com.snapselect.Service.PhotoMatchingService;

import com.snapselect.Service.ExcelReaderService;
import javafx.scene.control.TextArea;
import java.util.List;

import javafx.stage.FileChooser;
import java.io.File;

import com.snapselect.Service.PhotoScannerService;
import java.util.List;

public class DashboardController {
    private File sourceFolder;
    private File selectedExcelFile;
    private File outputFolder;

    private BorderPane root;
    private Label excelFileLabel;
    private Label sourceFolderLabel;
    private Label outputFolderLabel;

    private final ExcelReaderService excelReaderService = new ExcelReaderService();
    private TextArea photoNumbersArea;

    private final PhotoScannerService photoScannerService = new PhotoScannerService();

    private Label photoCountLabel;

    private final PhotoMatchingService photoMatchingService =
            new PhotoMatchingService();

    private List<String> selectedPhotoNumbers = new ArrayList<>();
    private List<File> scannedPhotos = new ArrayList<>();
    private List<File> matchedPhotos = new ArrayList<>();

    private Label matchCountLabel;

    public BorderPane createDashboard() {

        root = new BorderPane();
        root.setPadding(new Insets(20));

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

        photoNumbersArea = new TextArea();
        photoNumbersArea.setEditable(false);
        photoNumbersArea.setWrapText(true);
        photoNumbersArea.setPromptText("Imported photo numbers will appear here...");
        photoNumbersArea.setPrefRowCount(6);

        // Sidebar
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(220);
        sidebar.getStyleClass().add("sidebar");
        Label appName = new Label("SnapSelect");
        appName.getStyleClass().add("app-name");


        Button dashboardButton = new Button("Dashboard");
        Button settingsButton = new Button("Settings");

        sidebar.getChildren().addAll(
                appName,
                dashboardButton,
                settingsButton
        );

        // Button Styling
        dashboardButton.getStyleClass().addAll(
                "sidebar-button",
                "sidebar-button-active"
        );

        settingsButton.getStyleClass().add("sidebar-button");

        // Main content
        VBox content = new VBox(20);
        content.getStyleClass().add("dashboard-content");

        Label title = new Label("Welcome to SnapSelect");
        title.getStyleClass().add("dashboard-title");

        Label numbersTitle = new Label("Imported Photo Numbers");
        numbersTitle.getStyleClass().add("card-title");

        Label description = new Label();
        description.getStyleClass().add("dashboard-description");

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

        content.getChildren().addAll(numbersTitle, photoNumbersArea);
        content.getChildren().add(photoCountLabel);
        content.getChildren().add(matchCountLabel);

        content.getChildren().addAll(
                title,
                description,
                actionCards
        );

        root.setLeft(sidebar);
        root.setCenter(content);

        return root;
    }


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

            System.out.println(
                    "Selected Excel File: "
                            + selectedExcelFile.getAbsolutePath()
            );

            try {
                List<String> photoNumbers =
                        excelReaderService.readSelectedPhotoNumbers(selectedExcelFile);

                photoNumbersArea.setText(
                        String.join("\n", photoNumbers)
                );

                System.out.println("Imported Photo Numbers: " + photoNumbers);

                selectedPhotoNumbers = excelReaderService
                        .readSelectedPhotoNumbers(selectedExcelFile);

                photoNumbersArea.setText(
                        String.join("\n", selectedPhotoNumbers)
                );

                performPhotoMatching();

            } catch (Exception e) {
                photoNumbersArea.setText("Error reading Excel file.");
                e.printStackTrace();
            }

        } else {
            System.out.println("No Excel file selected.");
        }
    }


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

            System.out.println(
                    "Source Folder: " + sourceFolder.getAbsolutePath()
            );

            List<File> photos =
                    photoScannerService.scanPhotos(sourceFolder);

            photoCountLabel.setText(
                    "Photos found: " + photos.size()
            );

            System.out.println("Photos found: " + photos.size());

            scannedPhotos =
                    photoScannerService.scanPhotos(sourceFolder);

            photoCountLabel.setText(
                    "Photos found: " + scannedPhotos.size()
            );

            performPhotoMatching();

        } else {
            System.out.println("No source folder selected.");
        }
    }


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

        } else {
            System.out.println("No output folder selected.");
        }
    }

    private void performPhotoMatching() {

        if (selectedPhotoNumbers.isEmpty() || scannedPhotos.isEmpty()) {
            matchCountLabel.setText("Waiting for Excel file and source folder...");
            return;
        }

        matchedPhotos = photoMatchingService.matchPhotos(
                selectedPhotoNumbers,
                scannedPhotos
        );

        matchCountLabel.setText(
                "Matching photos found: " + matchedPhotos.size()
        );

        System.out.println("Matched Photos:");

        for (File photo : matchedPhotos) {
            System.out.println(photo.getName());
        }
    }
}

