package com.snapselect.Service;

import java.io.File;
import java.util.*;

public class PhotoMatchingService {

    public List<File> matchPhotos(
            List<String> selectedNumbers,
            List<File> availablePhotos) {

        List<File> matchedPhotos = new ArrayList<>();

        Map<String, File> photoMap = new HashMap<>();

        // Store available photos using their filename without extension
        for (File photo : availablePhotos) {

            String fileName = photo.getName();

            int dotIndex = fileName.lastIndexOf(".");

            String photoNumber =
                    dotIndex > 0
                            ? fileName.substring(0, dotIndex)
                            : fileName;

            photoMap.putIfAbsent(
                    photoNumber.toLowerCase(Locale.ROOT),
                    photo
            );
        }

        // Find the requested photos
        for (String number : selectedNumbers) {

            File matchedPhoto =
                    photoMap.get(number.trim().toLowerCase(Locale.ROOT));

            if (matchedPhoto != null) {
                matchedPhotos.add(matchedPhoto);
            }
        }

        return matchedPhotos;
    }
}