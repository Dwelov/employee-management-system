package com.employee.bst.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * JSON storage implementation using Jackson.
 * Saves employee IDs as a JSON array: [101, 105, 98, 110]
 */
public class JsonStorage implements Storage {
    private final ObjectMapper mapper;

    public JsonStorage() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void save(List<Integer> ids, File file) throws IOException {
        // Ensure parent directory exists
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        mapper.writeValue(file, ids);
    }

    @Override
    public List<Integer> load(File file) throws IOException {
        if (!file.exists()) {
            return List.of();
        }
        Integer[] array = mapper.readValue(file, Integer[].class);
        return Arrays.asList(array);
    }

    @Override
    public Format getFormat() {
        return Format.JSON;
    }
}