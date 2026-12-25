
package com.snapselect.Service;

import com.snapselect.Model.PhotoFileType;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PhotoScannerService {

    /** Scans for photos of the given type only (JPG/JPEG or RAW). */
    public List<File> scanPhotos(File sourceFolder, PhotoFileType fileType) {
        List<File> photos = new ArrayList<>();

        if (sourceFolder == null || !sourceFolder.isDirectory()) {
            return photos;
        }

        File[] files = sourceFolder.listFiles();

        if (files == null) {
            return photos;
        }

        for (File file : files) {
            if (file.isFile() && fileType.accepts(file)) {
                photos.add(file);
            }
        }

        return photos;
    }

    public List<File> scanPhotos(File sourceFolder) {

        List<File> photos = new ArrayList<>();

        if (sourceFolder == null || !sourceFolder.isDirectory()) {
            return photos;
        }

        File[] files = sourceFolder.listFiles();
        System.out.println("Source folder: "
                + sourceFolder.getAbsolutePath());

        System.out.println("Folder exists: "
                + sourceFolder.exists());

        System.out.println("Is directory: "
                + sourceFolder.isDirectory());

        System.out.println("Can read folder: "
                + sourceFolder.canRead());

        System.out.println("Files found directly: "
                + (files == null ? "null" : files.length));

        if (files == null) {
            return photos;
        }

        for (File file : files) {

            if (file.isFile()) {

                String fileName = file.getName().toLowerCase();

                if (fileName.endsWith(".jpg")
                        || fileName.endsWith(".jpeg")
                        || fileName.endsWith(".png")) {

                    photos.add(file);
                }
                System.out.println("Checking file: " + file.getName());
            }
        }

        return photos;
    }
}
