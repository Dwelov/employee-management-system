package com.employee.bst.persistence;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV storage implementation using OpenCSV.
 * Saves employee IDs as a single column CSV with header:
 * id
 * 101
 * 105
 * 98
 * 110
 */
public class CsvStorage implements Storage {

    @Override
    public void save(List<Integer> ids, File file) throws IOException {
        // Ensure parent directory exists
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (CSVWriter writer = new CSVWriter(new FileWriter(file))) {
            // Write header
            writer.writeNext(new String[]{"id"});
            // Write each ID as a row
            for (Integer id : ids) {
                writer.writeNext(new String[]{String.valueOf(id)});
            }
        }
    }

    @Override
    public List<Integer> load(File file) throws IOException {
        List<Integer> ids = new ArrayList<>();

        if (!file.exists()) {
            return ids;
        }

        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            List<String[]> records = reader.readAll();

            if (records.isEmpty()) {
                return ids;
            }

            // Skip header (first row)
            for (int i = 1; i < records.size(); i++) {
                String[] row = records.get(i);
                if (row.length > 0 && !row[0].trim().isEmpty()) {
                    try {
                        ids.add(Integer.parseInt(row[0].trim()));
                    } catch (NumberFormatException e) {
                        // Skip invalid rows
                    }
                }
            }
        } catch (CsvException e) {
            throw new IOException("Failed to parse CSV file", e);
        }

        return ids;
    }

    @Override
    public Format getFormat() {
        return Format.CSV;
    }
}