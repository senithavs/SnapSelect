
package com.snapselect.Model;


import java.io.File;
import java.util.List;

public class PhotoCopyResult {

    private final List<File> copiedPhotos;
    private final int skippedCount;

    public PhotoCopyResult(
            List<File> copiedPhotos,
            int skippedCount
    ) {
        this.copiedPhotos = copiedPhotos;
        this.skippedCount = skippedCount;
    }

    public List<File> getCopiedPhotos() {
        return copiedPhotos;
    }

    public int getSkippedCount() {
        return skippedCount;
    }
}
