
package com.snapselect.Service;

import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class PhotoCopyService {


    public List<File> copyPhotos(
            List<File> matchedPhotos,
            File outputFolder
    ) throws Exception {

        List<File> copiedPhotos = new ArrayList<>();

        if (!outputFolder.exists()) {
            Files.createDirectories(outputFolder.toPath());
        }

        for (File photo : matchedPhotos) {

            File destination = new File(
                    outputFolder,
                    photo.getName()
            );

            if (destination.exists()) {
                continue;
            }

            Files.copy(
                    photo.toPath(),
                    destination.toPath(),
                    StandardCopyOption.COPY_ATTRIBUTES
            );

            copiedPhotos.add(destination);
        }

        return copiedPhotos;
    }
}
