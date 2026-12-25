
package com.snapselect.Service;

import java.io.File;
import java.util.*;

public class PhotoMatchingService {

    public List<File> matchPhotos(
            List<String> selectedNumbers,
            List<File> availablePhotos) {

        List<File> matchedPhotos = new ArrayList<>();

        Map<String, File> photoMap = new HashMap<>();

        for (File photo : availablePhotos) {

            String fileName = photo.getName().toLowerCase(Locale.ROOT);

            photoMap.putIfAbsent(fileName, photo);

            int dotIndex = fileName.lastIndexOf(".");

            if (dotIndex > 0) {
                String nameWithoutExtension =
                        fileName.substring(0, dotIndex);

                photoMap.putIfAbsent(nameWithoutExtension, photo);
            }
        }

        for (String number : selectedNumbers) {

            String key = number.trim().toLowerCase(Locale.ROOT);

            File matchedPhoto = photoMap.get(key);

            if (matchedPhoto != null) {
                matchedPhotos.add(matchedPhoto);
            }
        }

        return matchedPhotos;
    }
}
