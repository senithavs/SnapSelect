package com.snapselect.Model;

import java.io.File;
import java.util.Locale;
import java.util.Set;

/** The photo file types the user can filter by. */
public enum PhotoFileType {

    JPEG("JPG / JPEG", Set.of("jpg", "jpeg")),
    RAW("RAW", Set.of(
            "cr2", "cr3", "crw",   // Canon
            "nef", "nrw",          // Nikon
            "arw", "srf", "sr2",   // Sony
            "dng",                 // Adobe / Leica / others
            "orf",                 // Olympus
            "rw2",                 // Panasonic
            "raf",                 // Fujifilm
            "pef",                 // Pentax
            "srw",                 // Samsung
            "3fr", "erf", "kdc", "mrw", "x3f"
    ));

    private final String label;
    private final Set<String> extensions;

    PhotoFileType(String label, Set<String> extensions) {
        this.label = label;
        this.extensions = extensions;
    }

    public Set<String> getExtensions() {
        return extensions;
    }

    public boolean accepts(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        return dot > 0 && extensions.contains(name.substring(dot + 1));
    }

    @Override
    public String toString() {
        return label;
    }
}
