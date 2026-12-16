package com.employee.bst;

import com.employee.bst.persistence.CsvStorage;
import com.employee.bst.service.EmployeeService;
import com.employee.bst.ui.Menu;

import java.io.File;

/**
 * Main entry point for the Employee Management System (BST).
 * Academic project demonstrating Binary Search Tree operations
 * with interactive menu-driven REPL and CSV file persistence.
 *
 * Run with: java -jar target/employee-bst-cli-1.0.0.jar
 * Or via Maven: mvn exec:java -Dexec.mainClass=com.employee.bst.Main
 */
public class Main {
    public static void main(String[] args) {
        String dataFilePath = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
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

        // Initialize service with optional custom CSV file
        EmployeeService service;
        if (dataFilePath != null) {
            service = new EmployeeService(new CsvStorage(), new File(dataFilePath));
        } else {
            service = new EmployeeService();
        }

        // Start the interactive menu
        Menu menu = new Menu(service);
        menu.start();
    }

    private static void printHelp() {
        System.out.println("Employee Management System (BST) - Help");
        System.out.println();
        System.out.println("Usage: java -jar employee-bst-cli.jar [options]");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  -d, --file <PATH>       Custom CSV data file path");
        System.out.println("  -h, --help              Show this help message");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java -jar employee-bst-cli.jar");
        System.out.println("  java -jar employee-bst-cli.jar -d mydata.csv");
    }
}
