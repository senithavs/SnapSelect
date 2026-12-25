
package com.snapselect.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PhotoScannerService {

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
