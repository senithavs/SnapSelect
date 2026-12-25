
package com.snapselect.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class PhotoCopyService {

    public int copyPhotos(
            List<File> matchedPhotos,
            File outputFolder
    ) throws Exception {

        int copiedCount = 0;

        if (!outputFolder.exists()) {
            Files.createDirectories(outputFolder.toPath());
        }

        for (File photo : matchedPhotos) {

            File destination = new File(
                    outputFolder,
                    photo.getName()
            );

            // Skip files that already exist
            if (destination.exists()) {
                continue;
            }

            Files.copy(
                    photo.toPath(),
                    destination.toPath(),
                    StandardCopyOption.COPY_ATTRIBUTES
            );

            copiedCount++;
        }

        return copiedCount;
    }
}
