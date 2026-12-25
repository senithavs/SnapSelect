# SnapSelect – User Guide

SnapSelect finds the photos your client picked and copies them into one folder.
You give it an Excel list of photo numbers and the folder with the original
photos, and it does the rest. Your original photos are never moved or deleted.

You do **not** need to install Java or anything else.

---

## 1. Install

Use the installer that matches your computer.

### Mac

1. Open **SnapSelect-1.0.dmg**.
2. Drag **SnapSelect** into the **Applications** folder.
3. Open SnapSelect from Applications (or Launchpad).

**First launch only:** macOS may say the app *"can't be opened because Apple
cannot check it for malicious software"*. This is normal for apps that are not
from the App Store. To open it:

1. Click **Done** (or **Cancel**) on the warning.
2. Open **Applications**, **right-click** SnapSelect and choose **Open**.
3. Click **Open** again.

You only need to do this once. If you still can't open it, go to
**System Settings → Privacy & Security**, scroll down and click
**Open Anyway** next to SnapSelect.

> The Apple Silicon installer works on Macs with an M1 chip or newer. Intel
> Macs need the separate Intel installer.

### Windows

1. Double-click **SnapSelect-1.0.exe**.
2. If a blue **"Windows protected your PC"** screen appears, click
   **More info**, then **Run anyway**.
3. Choose where to install, click through the setup, and finish.
4. Start SnapSelect from the **Start Menu** or the desktop shortcut.

---

## 2. How to use it

SnapSelect works in three steps, from left to right on the Dashboard.

### Step 1 – Import Excel

Click **Choose Excel** and pick your client's list.

- Use an `.xlsx` or `.xls` file.
- Put the photo numbers in **column A**, one per row.
- Leave **row 1** for a heading (for example, "Photo Number"). It is skipped.

Photo numbers match the file name with or without the extension and without
caring about upper or lower case. For example, `IMG_0042` matches
`IMG_0042.jpg`.

If the same number appears more than once, SnapSelect uses it **only once** and
lists the repeats in the **Duplicates** tab so you can see them.

### Step 2 – Source Folder

Click **Choose Folder** and pick the folder that holds the original photos.

Then set **File type**:

- **JPG / JPEG** – regular photos.
- **RAW** – camera RAW files (Canon, Nikon, Sony, Fujifilm and others).

Only the chosen type is searched. If you change the type later, SnapSelect
scans again automatically.

### Step 3 – Output Folder

Click **Choose Folder** and pick where the selected photos should be copied. It
must be a different folder from the source folder.

Each card turns **green** once it has been chosen.

### Copy the photos

When all three steps are done and at least one photo matches, the
**Copy Matched Photos** button turns on. Click it and watch the progress bar.

- Photos are **copied**, not moved. The originals stay where they are.
- If a file with the same name is already in the output folder, it is skipped
  and not overwritten.

---

## 3. Reading the results

The four boxes at the top of the results show:

| Box | Meaning |
|---|---|
| **Scanned** | Photos found in the source folder (of the chosen type) |
| **Matched** | Photos found that are on your Excel list |
| **Missing** | Numbers on your list that have no photo |
| **Copied** | Photos copied in the last run |

Use the tabs under them to see the details:

- **Imported numbers** – every number read from the Excel file (each once).
- **Copy results** – the photos that are now in the output folder.
- **Missing photos** – numbers with no matching photo. Check these with the
  photographer or client.
- **Duplicates** – numbers that were listed more than once in the Excel file.

---

## 4. Other buttons

- **New selection** (top right) clears everything so you can start a new job.
  Your File type choice is kept.
- **Switch to dark / light** (bottom left) changes the colour theme. SnapSelect
  remembers your choice.

---

## 5. Troubleshooting

| Problem | What to try |
|---|---|
| **Copy Matched Photos** is greyed out | Make sure all three cards are green and the **Matched** number is above 0 |
| Matched is 0 | Check the **File type** (JPG vs RAW) and that the numbers in Excel match the file names |
| "Excel import failed" | Make sure the file is a real `.xlsx` or `.xls`, is not open in Excel, and is not password protected |
| "Choose a different output folder" | The output folder can't be the same as the source folder |
| A photo is listed as **Missing** | Its number isn't spelled the same as the file name, or it's a different file type |
