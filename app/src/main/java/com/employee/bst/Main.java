package com.employee.bst;

import com.employee.bst.persistence.Storage;
import com.employee.bst.service.EmployeeService;
import com.employee.bst.ui.Menu;

import java.io.File;

/**
 * Main entry point for the Employee Management System (BST).
 * Academic project demonstrating Binary Search Tree operations
 * with interactive menu-driven REPL and file persistence.
 *
 * Run with: java -jar target/employee-bst-cli-1.0.0.jar
 * Or via Maven: mvn exec:java -Dexec.mainClass=com.employee.bst.Main
 */
public class Main {
    public static void main(String[] args) {
        // Parse command line arguments for storage format
        Storage.Format format = Storage.Format.JSON;
        String dataFilePath = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--format", "-f" -> {
                    if (i + 1 < args.length) {
                        try {
                            format = Storage.Format.fromString(args[++i]);
                        } catch (IllegalArgumentException e) {
                            System.err.println("Invalid format: " + args[i] + ". Using JSON.");
                        }
                    }
                }
                case "--file", "-d" -> {
                    if (i + 1 < args.length) {
                        dataFilePath = args[++i];
                    }
                }
                case "--help", "-h" -> {
                    printHelp();
                    return;
                }
            }
        }

        // Initialize service with optional custom file
        EmployeeService service;
        if (dataFilePath != null) {
            File dataFile = new File(dataFilePath);
            Storage storage = createStorage(format);
            service = new EmployeeService(storage, dataFile);
        } else {
            service = new EmployeeService();
            service.setStorageFormat(format);
        }

        // Start the interactive menu
        Menu menu = new Menu(service);
        menu.start();
    }

    private static Storage createStorage(Storage.Format format) {
        return switch (format) {
            case JSON -> new com.employee.bst.persistence.JsonStorage();
            case CSV -> new com.employee.bst.persistence.CsvStorage();
            default -> new com.employee.bst.persistence.JsonStorage();
        };
    }

    private static void printHelp() {
        System.out.println("Employee Management System (BST) - Help");
        System.out.println();
        System.out.println("Usage: java -jar employee-bst-cli.jar [options]");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  -f, --format <FORMAT>   Storage format: JSON, CSV (default: JSON)");
        System.out.println("  -d, --file <PATH>       Custom data file path");
        System.out.println("  -h, --help              Show this help message");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java -jar employee-bst-cli.jar");
        System.out.println("  java -jar employee-bst-cli.jar --format CSV");
        System.out.println("  java -jar employee-bst-cli.jar -f JSON -d mydata.json");
    }
}