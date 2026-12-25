# SnapSelect – Smart Photo Selection

<p align="center">
  <img src="src/main/resources/images/SnapSelectLogo.png" alt="SnapSelect logo" width="360">
</p>

SnapSelect is a desktop app for photographers. After a client picks their
favourite shots, SnapSelect reads the client's Excel list of photo numbers,
finds those photos in the original folder and copies them into a separate
output folder, ready for editing or delivery.

It replaces the slow, error-prone job of searching for each file by hand.

## Features

- **Excel import** – reads photo numbers from an `.xlsx` or `.xls` file.
- **Duplicate detection** – a number listed more than once is used only once,
  and the repeats are shown in a **Duplicates** tab.
- **File type filter** – choose **JPG / JPEG** or **RAW** (Canon, Nikon, Sony,
  Fujifilm and other formats) with a drop-down.
- **Smart matching** – matches `IMG_0042` to `IMG_0042.jpg`, ignoring upper or
  lower case and the file extension.
- **Missing photo report** – lists every number that has no matching photo.
- **Safe copying** – photos are copied, never moved or deleted. Files that
  already exist in the output folder are skipped, not overwritten.
- **Responsive UI** – scanning and copying run in the background with a live
  progress bar, so the window never freezes.
- **Dashboard** – live counts for Scanned, Matched, Missing and Copied photos,
  and a results area with Imported numbers, Copy results, Missing photos and
  Duplicates tabs.
- **Light and dark themes** – switch with one button; the choice is remembered.
- **Installers** – ready-made `.dmg` (macOS) and `.exe` (Windows) installers
  that include their own Java runtime.

## How it works

```
 Excel file ──► photo numbers ──► remove duplicates ─┐
                                                      ├─► match ──► copy to output folder
 Source folder ──► scan (JPG/JPEG or RAW) ───────────┘       │
                                                             └─► missing photo list
```

1. **Import Excel** – the first sheet is read; photo numbers are in column A and
   row 1 is treated as a heading.
2. **Choose the source folder and file type** – the folder is scanned in a
   background task.
3. **Match** – each number is looked up against the scanned file names (with and
   without extension).
4. **Choose the output folder and copy** – matched photos are copied in a
   background task with progress reporting.

See the [User Guide](docs/USER_GUIDE.md) for installation and step-by-step
instructions for end users.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 26 |
| UI | JavaFX 25 (FXML + one CSS stylesheet) |
| Excel reading | Apache POI 5.4 |
| Build | Maven |
| Packaging | `jpackage` (bundled Java runtime) |
| CI/CD | GitHub Actions |
| Fonts | Inter and Sora (SIL Open Font License) |

## Project structure

```
src/main/java/com/snapselect/
├── MainApplication.java        App window, font loading, icon
├── Launcher.java               Entry point for the packaged installer
├── Controller/
│   └── DashboardController.java  UI logic and background tasks
├── Model/
│   ├── PhotoCopyResult.java      Result of a copy run
│   └── PhotoFileType.java        JPG/JPEG and RAW extension lists
└── Service/
    ├── ExcelReaderService.java   Reads photo numbers from Excel
    ├── PhotoScannerService.java  Finds photos in a folder
    ├── PhotoMatchingService.java Matches numbers to files
    └── PhotoCopyService.java     Copies files with progress

src/main/resources/
├── fxml/dashboard.fxml         Layout
├── css/styles.css              All styling, including the dark theme
├── fonts/                      Inter and Sora font files
└── images/                     Logo and app icon

packaging/                      Installer build scripts and icons
.github/workflows/              Automatic installer builds
docs/USER_GUIDE.md              Guide for end users
```

## Getting started (developers)

**Requirements:** JDK 26 and Maven.

```bash
mvn clean javafx:run
```

### Build an installer

Installers must be built on the operating system they are for.

```bash
./packaging/build-mac.sh        # macOS  -> target/installer/SnapSelect-1.0.dmg
packaging\build-windows.bat     # Windows -> target\installer\ (needs the WiX Toolset v3)
```

### Automatic builds

Every push to `main` runs the **Build installers** workflow, which builds the
macOS (Apple Silicon and Intel) and Windows installers and publishes them to the
**Latest build** release on GitHub.

## Known limitations

- Only the selected folder is scanned. Photos inside sub-folders are not found.
- Only the first Excel sheet is read, and only column A.
- The installers are not code-signed, so macOS and Windows show a security
  warning the first time the app is opened.

## Licence

Inter and Sora are used under the SIL Open Font License. Add a licence for the
SnapSelect source code here.
