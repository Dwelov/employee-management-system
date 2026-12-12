package com.employee.bst.persistence;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Interface for data persistence strategies.
 * Supports different file formats for saving/loading employee IDs.
 */
public interface Storage {
    /**
     * Save list of employee IDs to file.
     * @param ids list of employee IDs
     * @param file target file
     * @throws IOException if save fails
     */
    void save(List<Integer> ids, File file) throws IOException;

    /**
     * Load list of employee IDs from file.
     * @param file source file
     * @return list of employee IDs (empty if file doesn't exist)
     * @throws IOException if load fails
     */
    List<Integer> load(File file) throws IOException;

    /**
     * Get the format this storage implementation handles.
     */
    Format getFormat();

    /**
     * Supported storage formats.
     */
    enum Format {
        JSON("json"),
        CSV("csv"),
        BINARY("bin");

        private final String extension;

        Format(String extension) {
            this.extension = extension;
        }

        public String getExtension() {
            return extension;
        }

        public static Format fromString(String s) {
            for (Format f : values()) {
                if (f.name().equalsIgnoreCase(s) || f.extension.equalsIgnoreCase(s)) {
                    return f;
                }
            }
            throw new IllegalArgumentException("Unknown format: " + s);
        }
    }
}