package com.snapselect.Controller;

import com.snapselect.Model.PhotoCopyResult;
import com.snapselect.Model.PhotoFileType;
import com.snapselect.Service.ExcelReaderService;
import com.snapselect.Service.PhotoCopyService;
import com.snapselect.Service.PhotoMatchingService;
import com.snapselect.Service.PhotoScannerService;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.prefs.Preferences;

public class DashboardController {

    private static final String READY_MESSAGE =
            "Select your Excel file, source folder and output folder to begin.";

    /** Result of the background copy task. */
    private record CopyOutcome(PhotoCopyResult result, List<String> presentNames) {}

    // ---- Layout ----
    @FXML private BorderPane root;
    @FXML private Button themeButton;

    // ---- Step cards ----
    @FXML private Pane excelCard;
    @FXML private Pane sourceCard;
    @FXML private Pane outputCard;
    @FXML private Label excelBadge;
    @FXML private Label sourceBadge;
    @FXML private Label outputBadge;
    @FXML private Label excelFileLabel;
    @FXML private Label sourceFolderLabel;
    @FXML private Label outputFolderLabel;
    @FXML private Button excelButton;
    @FXML private Button sourceButton;
    @FXML private ComboBox<PhotoFileType> fileTypeCombo;
    @FXML private Button outputButton;
    @FXML private Button newSelectionButton;

    // ---- Stats ----
    @FXML private Label scannedSummaryLabel;
    @FXML private Label matchedSummaryLabel;
    @FXML private Label missingSummaryLabel;
    @FXML private Label copiedSummaryLabel;

    // ---- Action ----
    @FXML private Label matchCountLabel; // status message
    @FXML private ProgressBar progressBar;
    @FXML private Button copyButton;

    // ---- Results ----
    @FXML private ToggleGroup resultsTabs;
    @FXML private ToggleButton importedTab;
    @FXML private ToggleButton copyTab;
    @FXML private ToggleButton missingTab;
    @FXML private ToggleButton duplicatesTab;
    @FXML private FlowPane chipPane;

    private File sourceFolder;
    private File selectedExcelFile;
    private File outputFolder;

    private final ExcelReaderService excelReaderService = new ExcelReaderService();
    private final PhotoScannerService photoScannerService = new PhotoScannerService();
    private final PhotoMatchingService photoMatchingService = new PhotoMatchingService();
    private final PhotoCopyService photoCopyService = new PhotoCopyService();

    private List<String> selectedPhotoNumbers = new ArrayList<>();
    private List<File> scannedPhotos = new ArrayList<>();
    private List<File> matchedPhotos = new ArrayList<>();
    private List<String> missingPhotos = new ArrayList<>();
    private List<String> copyResultNames = new ArrayList<>();
    private List<String> duplicateNumbers = new ArrayList<>(); // e.g. "IMG_001 (3 times)"

    private static final String PREF_DARK = "darkTheme";
    private final Preferences prefs = Preferences.userNodeForPackage(DashboardController.class);

    private boolean busy = false;

    @FXML
    private void initialize() {
        applyTheme(prefs.getBoolean(PREF_DARK, false));

        // One tab must always stay selected.
        resultsTabs.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                resultsTabs.selectToggle(oldToggle != null ? oldToggle : importedTab);
            } else {
                refreshResults();
            }
        });

        // File type filter (JPG/JPEG or RAW)
        fileTypeCombo.getItems().setAll(PhotoFileType.values());
        fileTypeCombo.setValue(PhotoFileType.JPEG);
        fileTypeCombo.valueProperty().addListener((obs, oldType, newType) -> {
            if (newType != null && newType != oldType && sourceFolder != null) {
                scanFolder(sourceFolder);
            }
        });
        // The popup is its own window, so it needs the theme class applied by hand.
        fileTypeCombo.showingProperty().addListener((obs, was, showing) -> {
            if (showing && fileTypeCombo.getSkin() instanceof ComboBoxListViewSkin<?> skin
                    && skin.getPopupContent() instanceof ListView<?> list) {
                toggleClass(list, "popup-list", true);
                toggleClass(list, "dark", root.getStyleClass().contains("dark"));
            }
        });

        refreshResults();
        refreshActionState();
    }

    // ------------------------------------------------------------
    // Theme
    // ------------------------------------------------------------
    @FXML
    private void toggleTheme() {
        boolean dark = !root.getStyleClass().contains("dark");
        applyTheme(dark);
        prefs.putBoolean(PREF_DARK, dark);
    }

    private void applyTheme(boolean dark) {
        toggleClass(root, "dark", dark);
        themeButton.setText(dark ? "☀  Switch to light" : "☾  Switch to dark");
        themeButton.setTooltip(new Tooltip(dark
                ? "Dark theme is on. Click for the light theme."
                : "Light theme is on. Click for the dark theme."));
    }

    // ------------------------------------------------------------
    // Step 1: Excel
    // ------------------------------------------------------------
    @FXML
    private void chooseExcelFile() {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Client Excel File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx", "*.xls")
        );

        File selectedFile = fileChooser.showOpenDialog(root.getScene().getWindow());

        if (selectedFile == null) {
            return;
        }

        try {
            List<String> numbers = excelReaderService.readSelectedPhotoNumbers(selectedFile);

            selectedExcelFile = selectedFile;
            selectedPhotoNumbers = removeDuplicates(numbers);
            setPath(excelFileLabel, excelCard, excelBadge, selectedFile);

            performPhotoMatching();

            if (!duplicateNumbers.isEmpty()) {
                duplicatesTab.setSelected(true);
            }

        } catch (Exception e) {
            selectedExcelFile = null;
            selectedPhotoNumbers = new ArrayList<>();
            duplicateNumbers = new ArrayList<>();
            matchedPhotos = new ArrayList<>();
            missingPhotos = new ArrayList<>();
            clearPath(excelFileLabel, excelCard, excelBadge, "No Excel file selected");
            updateMatchStats();
            setStatus("Excel import failed: " + describe(e), true);
            e.printStackTrace();
        }

        refreshResults();
        refreshActionState();
    }

    // ------------------------------------------------------------
    // Step 2: Source folder (scanned in a background Task)
    // ------------------------------------------------------------
    @FXML
    private void chooseSourceFolder() {

        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Original Photos Folder");

        File selectedFolder = directoryChooser.showDialog(root.getScene().getWindow());

        if (selectedFolder != null) {
            scanFolder(selectedFolder);
        }
    }

    /** Scans the folder for the selected file type in a background Task. */
    private void scanFolder(File selectedFolder) {

        final PhotoFileType fileType = fileTypeCombo.getValue();

        Task<List<File>> scanTask = new Task<>() {
            @Override
            protected List<File> call() {
                return photoScannerService.scanPhotos(selectedFolder, fileType);
            }
        };

        scanTask.setOnSucceeded(event -> {
            sourceFolder = selectedFolder;
            scannedPhotos = scanTask.getValue();
            setPath(sourceFolderLabel, sourceCard, sourceBadge, sourceFolder);
            scannedSummaryLabel.setText(String.valueOf(scannedPhotos.size()));

            finishTask(0);
            setStatus("Photos found: " + scannedPhotos.size() + " (" + fileType + ")", false);

            performPhotoMatching();
            refreshResults();
            refreshActionState();
        });

        scanTask.setOnFailed(event -> {
            finishTask(0);
            Throwable error = scanTask.getException();
            setStatus("Scanning failed: " + describe(error), true);
            if (error != null) {
                error.printStackTrace();
            }
        });

        setStatus("Scanning " + fileType + " photos...", false);
        startTask(scanTask);
    }

    // ------------------------------------------------------------
    // Step 3: Output folder
    // ------------------------------------------------------------
    @FXML
    private void chooseOutputFolder() {

        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Output Folder");

        File selectedFolder = directoryChooser.showDialog(root.getScene().getWindow());

        if (selectedFolder != null) {
            outputFolder = selectedFolder;
            setPath(outputFolderLabel, outputCard, outputBadge, outputFolder);
            refreshActionState();
        }
    }

    // ------------------------------------------------------------
    // Matching
    // ------------------------------------------------------------
    private void performPhotoMatching() {

        if (selectedExcelFile == null || sourceFolder == null) {
            setStatus("Waiting for Excel file and source folder..." + duplicateNote(), false);
            return;
        }

        matchedPhotos = photoMatchingService.matchPhotos(
                selectedPhotoNumbers,
                scannedPhotos
        );

        // A number is matched if it equals a matched file name, with or
        // without its extension.
        Set<String> matchedNames = new HashSet<>();
        for (File photo : matchedPhotos) {
            String name = photo.getName().toLowerCase(Locale.ROOT);
            matchedNames.add(name);
            int dot = name.lastIndexOf('.');
            if (dot > 0) {
                matchedNames.add(name.substring(0, dot));
            }
        }

        missingPhotos = new ArrayList<>();
        for (String number : selectedPhotoNumbers) {
            if (!matchedNames.contains(number.trim().toLowerCase(Locale.ROOT))) {
                missingPhotos.add(number);
            }
        }

        updateMatchStats();
        setStatus("Matching photos found: " + matchedPhotos.size()
                + " of " + selectedPhotoNumbers.size() + duplicateNote(), false);
    }

    /**
     * Keeps the first occurrence of each photo number (ignoring case and
     * surrounding spaces) and records the repeats in {@link #duplicateNumbers}.
     */
    private List<String> removeDuplicates(List<String> numbers) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, String> firstSeen = new LinkedHashMap<>();
        List<String> unique = new ArrayList<>();

        for (String number : numbers) {
            String key = number.trim().toLowerCase(Locale.ROOT);
            if (counts.merge(key, 1, Integer::sum) == 1) {
                firstSeen.put(key, number);
                unique.add(number);
            }
        }

        duplicateNumbers = new ArrayList<>();
        counts.forEach((key, count) -> {
            if (count > 1) {
                duplicateNumbers.add(firstSeen.get(key) + " (" + count + " times)");
            }
        });
        return unique;
    }

    private String duplicateNote() {
        return duplicateNumbers.isEmpty()
                ? ""
                : " | Duplicate numbers ignored: " + duplicateNumbers.size();
    }

    private void updateMatchStats() {
        matchedSummaryLabel.setText(String.valueOf(matchedPhotos.size()));
        missingSummaryLabel.setText(String.valueOf(missingPhotos.size()));
    }

    // ------------------------------------------------------------
    // Copy (background Task)
    // ------------------------------------------------------------
    @FXML
    private void copyMatchedPhotos() {

        if (matchedPhotos.isEmpty()) {
            setStatus("No matched photos to copy.", true);
            return;
        }

        if (outputFolder == null) {
            setStatus("Please select an output folder.", true);
            return;
        }

        try {
            // Prevent copying photos into the same source folder
            if (sourceFolder != null
                    && sourceFolder.getCanonicalFile().equals(outputFolder.getCanonicalFile())) {
                setStatus("Choose a different output folder.", true);
                return;
            }
        } catch (Exception e) {
            setStatus("Photo copying failed: " + describe(e), true);
            return;
        }

        final List<File> photos = new ArrayList<>(matchedPhotos);
        final File destinationFolder = outputFolder;

        Task<CopyOutcome> copyTask = new Task<>() {
            @Override
            protected CopyOutcome call() throws Exception {
                PhotoCopyResult result = photoCopyService.copyPhotos(
                        photos,
                        destinationFolder,
                        (done, total) -> updateProgress(done, total)
                );

                List<String> present = new ArrayList<>();
                for (File photo : photos) {
                    if (new File(destinationFolder, photo.getName()).exists()) {
                        present.add(photo.getName());
                    }
                }
                return new CopyOutcome(result, present);
            }
        };

        copyTask.setOnSucceeded(event -> {
            CopyOutcome outcome = copyTask.getValue();
            int copiedCount = outcome.result().getCopiedPhotos().size();
            int skippedCount = outcome.result().getSkippedCount();

            copyResultNames = outcome.presentNames();
            copiedSummaryLabel.setText(String.valueOf(copiedCount));

            finishTask(1);
            setStatus("Successfully copied: " + copiedCount
                    + " | Skipped: " + skippedCount, false);

            copyTab.setSelected(true);
            refreshResults();
            refreshActionState();
        });

        copyTask.setOnFailed(event -> {
            finishTask(0);
            Throwable error = copyTask.getException();
            setStatus("Photo copying failed: " + describe(error), true);
            if (error != null) {
                error.printStackTrace();
            }
        });

        setStatus("Copying photos...", false);
        startTask(copyTask);
    }

    // ------------------------------------------------------------
    // New selection (reset)
    // ------------------------------------------------------------
    @FXML
    private void resetSelection() {

        if (busy) {
            return;
        }

        selectedExcelFile = null;
        sourceFolder = null;
        outputFolder = null;
        selectedPhotoNumbers = new ArrayList<>();
        scannedPhotos = new ArrayList<>();
        matchedPhotos = new ArrayList<>();
        missingPhotos = new ArrayList<>();
        copyResultNames = new ArrayList<>();
        duplicateNumbers = new ArrayList<>();

        clearPath(excelFileLabel, excelCard, excelBadge, "No Excel file selected");
        clearPath(sourceFolderLabel, sourceCard, sourceBadge, "No folder selected");
        clearPath(outputFolderLabel, outputCard, outputBadge, "No folder selected");

        scannedSummaryLabel.setText("0");
        matchedSummaryLabel.setText("0");
        missingSummaryLabel.setText("0");
        copiedSummaryLabel.setText("0");

        progressBar.setProgress(0);
        importedTab.setSelected(true);
        setStatus(READY_MESSAGE, false);

        refreshResults();
        refreshActionState();
    }

    // ------------------------------------------------------------
    // Task helpers
    // ------------------------------------------------------------
    private void startTask(Task<?> task) {
        busy = true;
        refreshActionState();
        progressBar.progressProperty().bind(task.progressProperty());

        Thread thread = new Thread(task, "snapselect-worker");
        thread.setDaemon(true);
        thread.start();
    }

    private void finishTask(double finalProgress) {
        progressBar.progressProperty().unbind();
        progressBar.setProgress(finalProgress);
        busy = false;
        refreshActionState();
    }

    // ------------------------------------------------------------
    // UI helpers
    // ------------------------------------------------------------
    private void refreshActionState() {
        boolean ready = selectedExcelFile != null
                && sourceFolder != null
                && outputFolder != null
                && !matchedPhotos.isEmpty();

        copyButton.setDisable(busy || !ready);
        excelButton.setDisable(busy);
        sourceButton.setDisable(busy);
        fileTypeCombo.setDisable(busy);
        outputButton.setDisable(busy);
        newSelectionButton.setDisable(busy);
    }

    private void setStatus(String message, boolean error) {
        matchCountLabel.setText(message);
        toggleClass(matchCountLabel, "error", error);
    }

    private void setPath(Label pathLabel, Node card, Node badge, File file) {
        pathLabel.setText(file.getAbsolutePath());
        pathLabel.setTooltip(new Tooltip(file.getAbsolutePath()));
        toggleClass(pathLabel, "filled", true);
        toggleClass(card, "selected", true);
        toggleClass(badge, "selected", true);
    }

    private void clearPath(Label pathLabel, Node card, Node badge, String placeholder) {
        pathLabel.setText(placeholder);
        pathLabel.setTooltip(null);
        toggleClass(pathLabel, "filled", false);
        toggleClass(card, "selected", false);
        toggleClass(badge, "selected", false);
    }

    private static void toggleClass(Node node, String styleClass, boolean on) {
        node.getStyleClass().remove(styleClass);
        if (on) {
            node.getStyleClass().add(styleClass);
        }
    }

    private static String describe(Throwable t) {
        if (t == null) {
            return "unknown error";
        }
        String message = t.getMessage();
        return (message == null || message.isBlank())
                ? t.getClass().getSimpleName()
                : message;
    }

    // ------------------------------------------------------------
    // Results chips
    // ------------------------------------------------------------
    private void refreshResults() {
        Toggle selected = resultsTabs.getSelectedToggle();

        List<String> items;
        String placeholder;
        String chipClass;

        if (selected == copyTab) {
            items = copyResultNames;
            placeholder = "Copied photo filenames will appear here.";
            chipClass = "chip-green";
        } else if (selected == duplicatesTab) {
            items = duplicateNumbers;
            placeholder = "No duplicate photo numbers found.";
            chipClass = "chip-amber";
        } else if (selected == missingTab) {
            items = missingPhotos;
            placeholder = "No missing photos to show.";
            chipClass = "chip-amber";
        } else {
            items = selectedPhotoNumbers;
            placeholder = "Imported photo numbers will appear here.";
            chipClass = null;
        }

        chipPane.getChildren().clear();

        if (items.isEmpty()) {
            Label empty = new Label(placeholder);
            empty.getStyleClass().add("chip-placeholder");
            chipPane.getChildren().add(empty);
            return;
        }

        List<Node> chips = new ArrayList<>(items.size());
        for (String item : items) {
            Label chip = new Label(item);
            chip.getStyleClass().add("chip");
            if (chipClass != null) {
                chip.getStyleClass().add(chipClass);
            }
            chips.add(chip);
        }
        chipPane.getChildren().addAll(chips);
    }
}
