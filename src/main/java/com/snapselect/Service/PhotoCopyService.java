package com.snapselect.Service;

import com.snapselect.Model.PhotoCopyResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class PhotoCopyService {

    public PhotoCopyResult copyPhotos(
            List<File> matchedPhotos,
            File outputFolder
    ) throws Exception {
        return copyPhotos(matchedPhotos, outputFolder, null);
    }

    /**
     * Same behaviour as {@link #copyPhotos(List, File)}, but reports
     * progress as (photosProcessed, totalPhotos) after each photo.
     */
    public PhotoCopyResult copyPhotos(
            List<File> matchedPhotos,
            File outputFolder,
            BiConsumer<Integer, Integer> progress
    ) throws Exception {

        List<File> copiedPhotos = new ArrayList<>();
        int skippedCount = 0;
        int processed = 0;
        int total = matchedPhotos.size();

        if (!outputFolder.exists()) {
            Files.createDirectories(outputFolder.toPath());
        }

        for (File photo : matchedPhotos) {

            File destination = new File(
                    outputFolder,
                    photo.getName()
            );

            if (destination.exists()) {
                skippedCount++;
            } else {
                Files.copy(
                        photo.toPath(),
                        destination.toPath(),
                        StandardCopyOption.COPY_ATTRIBUTES
                );

                copiedPhotos.add(destination);
            }

            processed++;
            if (progress != null) {
                progress.accept(processed, total);
            }
        }

        return new PhotoCopyResult(
                copiedPhotos,
                skippedCount
        );
    }

}
