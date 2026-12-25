package com.snapselect.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PhotoScannerService {

    public List<File> scanPhotos(File sourceFolder) {

        List<File> photos = new ArrayList<>();

        File[] files = sourceFolder.listFiles();

        if (files == null) {
            return photos;
        }

        for (File file : files) {

            if (file.isFile()) {

                String fileName =
                        file.getName().toLowerCase();

                if (fileName.endsWith(".jpg")
                        || fileName.endsWith(".jpeg")
                        || fileName.endsWith(".png")) {

                    photos.add(file);
                }
            }
        }

        return photos;
    }
}