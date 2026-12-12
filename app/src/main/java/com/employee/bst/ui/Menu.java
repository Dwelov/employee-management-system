package com.employee.bst.ui;

import com.employee.bst.model.Employee;
import com.employee.bst.persistence.Storage;
import com.employee.bst.service.EmployeeService;

import java.io.File;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive menu-driven REPL for the Employee Management System.
 * Provides a simple numbered menu interface for all operations.
 */
public class Menu {
    private final EmployeeService service;
    private final Scanner scanner;
    private boolean running;

    public Menu(EmployeeService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    /**
     * Starts the interactive REPL loop.
     */
    public void start() {
        printWelcome();
        loadOnStartup();

        while (running) {
            printMenu();
            int choice = readIntChoice("Enter choice: ");

            try {
                handleChoice(choice);
            } catch (Exception e) {
                printError("Error: " + e.getMessage());
            }

            if (running) {
                pressEnterToContinue();
            }
        }

        printGoodbye();
    }

    private void printWelcome() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║     Employee Management System (Binary Search Tree)         ║");
        System.out.println("║                    Academic Project                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printGoodbye() {
        System.out.println();
        System.out.println("Thank you for using Employee Management System!");
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("┌──────────────────────────────────────────────────────────────┐");
        System.out.println("│                        MAIN MENU                             │");
        System.out.println("├──────────────────────────────────────────────────────────────┤");
        System.out.println("│  1. Insert Employee                                          │");
        System.out.println("│  2. Search Employee                                          │");
        System.out.println("│  3. Delete Employee                                          │");
        System.out.println("│  4. Display Inorder (Sorted Ascending)                       │");
        System.out.println("│  5. Display Preorder                                         │");
        System.out.println("│  6. Display Postorder                                        │");
        System.out.println("│  7. Save to File                                             │");
        System.out.println("│  8. Load from File                                           │");
        System.out.println("│  9. Change Storage Format (JSON/CSV)                         │");
        System.out.println("│ 10. Show Tree Statistics                                     │");
        System.out.println("│ 11. Clear All Data                                           │");
        System.out.println("│  0. Exit                                                     │");
        System.out.println("└──────────────────────────────────────────────────────────────┘");
        System.out.println("Current Format: " + service.getCurrentFormat().name() + " | File: " + service.getDataFile().getPath());
        System.out.println("Employees in tree: " + service.getCount());
    }

    private void handleChoice(int choice) {
        switch (choice) {
            case 1 -> handleInsert();
            case 2 -> handleSearch();
            case 3 -> handleDelete();
            case 4 -> handleDisplay(service.getInorder(), "INORDER (Sorted Ascending)");
            case 5 -> handleDisplay(service.getPreorder(), "PREORDER");
            case 6 -> handleDisplay(service.getPostorder(), "POSTORDER");
            case 7 -> handleSave();
            case 8 -> handleLoad();
            case 9 -> handleChangeFormat();
            case 10 -> handleStatistics();
            case 11 -> handleClear();
            case 0 -> handleExit();
            default -> printError("Invalid choice. Please enter a number 0-11.");
        }
    }

    private void handleInsert() {
        int id = readPositiveInt("Enter Employee ID: ");
        if (service.insertEmployee(id)) {
            printSuccess("Employee with ID " + id + " inserted successfully.");
        } else {
            printError("Employee with ID " + id + " already exists (duplicate).");
        }
    }

    private void handleSearch() {
        if (service.isEmpty()) {
            printWarning("Tree is empty. No employees to search.");
            return;
        }
        int id = readPositiveInt("Enter Employee ID to search: ");
        Employee emp = service.searchEmployee(id);
        if (emp != null) {
            printSuccess("Found: " + emp);
        } else {
            printWarning("Employee with ID " + id + " not found.");
        }
    }

    private void handleDelete() {
        if (service.isEmpty()) {
            printWarning("Tree is empty. No employees to delete.");
            return;
        }
        int id = readPositiveInt("Enter Employee ID to delete: ");
        if (service.deleteEmployee(id)) {
            printSuccess("Employee with ID " + id + " deleted successfully.");
        } else {
            printWarning("Employee with ID " + id + " not found.");
        }
    }

    private void handleDisplay(List<Employee> employees, String traversalName) {
        if (employees.isEmpty()) {
            printWarning("Tree is empty. No employees to display.");
            return;
        }

        System.out.println();
        System.out.println("═══ " + traversalName + " TRAVERSAL ═══");
        System.out.println("Count: " + employees.size());
        System.out.println("─".repeat(50));

        for (int i = 0; i < employees.size(); i++) {
            System.out.printf("  %3d. %s%n", i + 1, employees.get(i));
            // Print newline every 10 items for readability
            if ((i + 1) % 10 == 0 && i + 1 < employees.size()) {
                System.out.println();
            }
        }
        System.out.println("─".repeat(50));

        // Viva focus explanation for inorder
        if (traversalName.contains("INORDER")) {
            System.out.println();
            System.out.println("📚 VIVA NOTE: Inorder traversal of a BST visits nodes in");
            System.out.println("   ascending order because of the BST property:");
            System.out.println("   LEFT subtree < ROOT < RIGHT subtree");
            System.out.println("   This recursively ensures sorted output!");
        }
    }

    private void handleSave() {
        try {
            service.save();
            printSuccess("Data saved to " + service.getDataFile().getPath());
        } catch (Exception e) {
            printError("Failed to save: " + e.getMessage());
        }
    }

    private void handleLoad() {
        try {
            service.load();
            printSuccess("Data loaded from " + service.getDataFile().getPath() + " (" + service.getCount() + " employees)");
        } catch (Exception e) {
            printError("Failed to load: " + e.getMessage());
        }
    }

    private void handleChangeFormat() {
        System.out.println();
        System.out.println("Available formats:");
        System.out.println("  1. JSON (default, human-readable)");
        System.out.println("  2. CSV (spreadsheet compatible)");
        int fmtChoice = readIntChoice("Select format (1-2): ");

        Storage.Format format = switch (fmtChoice) {
            case 1 -> Storage.Format.JSON;
            case 2 -> Storage.Format.CSV;
            default -> {
                printError("Invalid choice. Keeping current format.");
                yield service.getCurrentFormat();
            }
        };

        service.setStorageFormat(format);
        printSuccess("Storage format changed to " + format.name() + ". File: " + service.getDataFile().getPath());
    }

    private void handleStatistics() {
        System.out.println();
        System.out.println("═══ TREE STATISTICS ═══");
        System.out.println("  Total Employees: " + service.getCount());
        System.out.println("  Tree Height:     " + service.getHeight());
        System.out.println("  Minimum ID:      " + (service.isEmpty() ? "N/A" : service.getMinId()));
        System.out.println("  Maximum ID:      " + (service.isEmpty() ? "N/A" : service.getMaxId()));
        System.out.println("  Storage Format:  " + service.getCurrentFormat().name());
        System.out.println("  Data File:       " + service.getDataFile().getPath());
        System.out.println("  Is Empty:        " + service.isEmpty());
    }

    private void handleClear() {
        if (service.isEmpty()) {
            printWarning("Tree is already empty.");
            return;
        }

        System.out.print("Are you sure you want to delete ALL employees? (y/N): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y") || confirm.equals("yes")) {
            service.clear();
            printSuccess("All employees cleared.");
        } else {
            printInfo("Clear operation cancelled.");
        }
    }

    private void handleExit() {
        // Auto-save on exit
        try {
            service.save();
            printInfo("Auto-saved to " + service.getDataFile().getPath());
        } catch (Exception e) {
            printWarning("Auto-save failed: " + e.getMessage());
        }
        running = false;
    }

    private void loadOnStartup() {
        File file = service.getDataFile();
        if (file.exists()) {
            try {
                service.load();
                printInfo("Loaded " + service.getCount() + " employees from " + file.getPath());
            } catch (Exception e) {
                printWarning("Could not load existing data: " + e.getMessage());
            }
        }
    }

    // Input helper methods
    private int readIntChoice(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Please enter a valid number.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            int value = readIntChoice(prompt);
            if (value > 0) {
                return value;
            }
            printError("Please enter a positive integer.");
        }
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
        System.out.println();
    }

    // Output helper methods
    private void printSuccess(String msg) {
        System.out.println("✅ " + msg);
    }

    private void printError(String msg) {
        System.out.println("❌ " + msg);
    }

    private void printWarning(String msg) {
        System.out.println("⚠️  " + msg);
    }

    private void printInfo(String msg) {
        System.out.println("ℹ️  " + msg);
    }
}