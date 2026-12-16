package com.employee.bst;

import com.employee.bst.model.Employee;
import com.employee.bst.persistence.Storage;
import com.employee.bst.persistence.JsonStorage;
import com.employee.bst.persistence.CsvStorage;
import com.employee.bst.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for EmployeeService layer including persistence.
 */
class EmployeeServiceTest {

    @TempDir
    Path tempDir;

    private EmployeeService service;
    private File jsonFile;
    private File csvFile;

    @BeforeEach
    void setUp() {
        jsonFile = tempDir.resolve("employees.json").toFile();
        csvFile = tempDir.resolve("employees.csv").toFile();
        service = new EmployeeService();
    }

    @Nested
    @DisplayName("CRUD Operations")
    class CrudOperations {
        @Test
        @DisplayName("Insert valid positive ID")
        void insertValidId() {
            assertTrue(service.insertEmployee(101));
            assertEquals(1, service.getCount());
        }

        @Test
        @DisplayName("Insert duplicate returns false")
        void insertDuplicate() {
            service.insertEmployee(101);
            assertFalse(service.insertEmployee(101));
            assertEquals(1, service.getCount());
        }

        @Test
        @DisplayName("Insert negative ID throws exception")
        void insertNegativeThrows() {
            assertThrows(IllegalArgumentException.class, () -> service.insertEmployee(-1));
            assertThrows(IllegalArgumentException.class, () -> service.insertEmployee(0));
        }

        @Test
        @DisplayName("Search finds existing employee")
        void searchFinds() {
            service.insertEmployee(101);
            Employee emp = service.searchEmployee(101);
            assertNotNull(emp);
            assertEquals(101, emp.getId());
        }

        @Test
        @DisplayName("Search non-existent returns null")
        void searchNotFound() {
            service.insertEmployee(101);
            assertNull(service.searchEmployee(999));
        }

        @Test
        @DisplayName("Delete existing employee")
        void deleteExisting() {
            service.insertEmployee(101);
            service.insertEmployee(102);
            assertTrue(service.deleteEmployee(101));
            assertEquals(1, service.getCount());
            assertNull(service.searchEmployee(101));
        }

        @Test
        @DisplayName("Delete non-existent returns false")
        void deleteNonExistent() {
            service.insertEmployee(101);
            assertFalse(service.deleteEmployee(999));
            assertEquals(1, service.getCount());
        }
    }

    @Nested
    @DisplayName("Traversals")
    class Traversals {
        @BeforeEach
        void setupTree() {
            // Build:       50
            //            /    \
            //          30      70
            //         /  \    /  \
            //       20   40  60   80
            service.insertEmployee(50);
            service.insertEmployee(30);
            service.insertEmployee(70);
            service.insertEmployee(20);
            service.insertEmployee(40);
            service.insertEmployee(60);
            service.insertEmployee(80);
        }

        @Test
        @DisplayName("Inorder returns sorted")
        void inorderSorted() {
            List<Employee> inorder = service.getInorder();
            assertEquals(List.of(20, 30, 40, 50, 60, 70, 80),
                inorder.stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("Preorder root-left-right")
        void preorder() {
            List<Employee> preorder = service.getPreorder();
            assertEquals(List.of(50, 30, 20, 40, 70, 60, 80),
                preorder.stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("Postorder left-right-root")
        void postorder() {
            List<Employee> postorder = service.getPostorder();
            assertEquals(List.of(20, 40, 30, 60, 80, 70, 50),
                postorder.stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("Empty tree traversals return empty lists")
        void emptyTraversals() {
            EmployeeService emptyService = new EmployeeService();
            assertTrue(emptyService.getInorder().isEmpty());
            assertTrue(emptyService.getPreorder().isEmpty());
            assertTrue(emptyService.getPostorder().isEmpty());
        }
    }

    @Nested
    @DisplayName("JSON Persistence")
    class JsonPersistence {
        @Test
        @DisplayName("Save and load JSON")
        void saveLoadJson() throws IOException {
            service.insertEmployee(10);
            service.insertEmployee(20);
            service.insertEmployee(5);

            // Use custom service with JSON file
            EmployeeService jsonService = new EmployeeService(new JsonStorage(), jsonFile);
            jsonService.insertEmployee(10);
            jsonService.insertEmployee(20);
            jsonService.insertEmployee(5);

            jsonService.save();

            // Verify file exists
            assertTrue(jsonFile.exists());

            // Load into new service
            EmployeeService loadedService = new EmployeeService(new JsonStorage(), jsonFile);
            loadedService.load();

            assertEquals(3, loadedService.getCount());
            assertEquals(List.of(5, 10, 20),
                loadedService.getInorder().stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("Save/reload preserves the exact tree structure")
        void saveReloadPreservesShape() throws IOException {
            EmployeeService jsonService = new EmployeeService(new JsonStorage(), jsonFile);
            //       50
            //      /  \
            //     30   70
            //    /
            //   20
            jsonService.insertEmployee(50);
            jsonService.insertEmployee(30);
            jsonService.insertEmployee(70);
            jsonService.insertEmployee(20);

            List<Integer> beforePreorder = jsonService.getPreorder().stream()
                .map(Employee::getId).toList();
            int beforeHeight = jsonService.getHeight();

            jsonService.save();

            EmployeeService reloaded = new EmployeeService(new JsonStorage(), jsonFile);
            reloaded.load();

            assertEquals(4, reloaded.getCount());
            assertEquals(beforePreorder, reloaded.getPreorder().stream()
                .map(Employee::getId).toList());
            assertEquals(beforeHeight, reloaded.getHeight());

            // A sorted (inorder) rebuild would be right-skewed with a greater height.
            assertEquals(2, reloaded.getHeight());
        }

        @Test
        @DisplayName("Load non-existent JSON returns empty")
        void loadNonExistentJson() throws IOException {
            EmployeeService jsonService = new EmployeeService(new JsonStorage(), jsonFile);
            jsonService.load(); // Should not throw
            assertEquals(0, jsonService.getCount());
        }

        @Test
        @DisplayName("JSON file contains valid array")
        void jsonFileFormat() throws IOException {
            EmployeeService jsonService = new EmployeeService(new JsonStorage(), jsonFile);
            jsonService.insertEmployee(10);
            jsonService.insertEmployee(20);
            jsonService.save();

            String content = new String(java.nio.file.Files.readAllBytes(jsonFile.toPath()));
            assertTrue(content.contains("10"));
            assertTrue(content.contains("20"));
            assertTrue(content.startsWith("["));
            assertTrue(content.endsWith("]"));
        }
    }

    @Nested
    @DisplayName("CSV Persistence")
    class CsvPersistence {
        @Test
        @DisplayName("Save and load CSV")
        void saveLoadCsv() throws IOException {
            EmployeeService csvService = new EmployeeService(new CsvStorage(), csvFile);
            csvService.insertEmployee(10);
            csvService.insertEmployee(20);
            csvService.insertEmployee(5);

            csvService.save();

            assertTrue(csvFile.exists());

            EmployeeService loadedService = new EmployeeService(new CsvStorage(), csvFile);
            loadedService.load();

            assertEquals(3, loadedService.getCount());
            assertEquals(List.of(5, 10, 20),
                loadedService.getInorder().stream().map(Employee::getId).toList());
        }

        @Test
        @DisplayName("CSV file has header and data rows")
        void csvFileFormat() throws IOException {
            EmployeeService csvService = new EmployeeService(new CsvStorage(), csvFile);
            csvService.insertEmployee(10);
            csvService.save();

            String content = new String(java.nio.file.Files.readAllBytes(csvFile.toPath()));
            String[] lines = content.split("\n");
            // OpenCSV may quote fields depending on config; handle both cases
            String header = lines[0].trim().replace("\"", "");
            String value = lines[1].trim().replace("\"", "");
            assertEquals("id", header); // Header
            assertEquals("10", value); // Data
        }

        @Test
        @DisplayName("Load non-existent CSV returns empty")
        void loadNonExistentCsv() throws IOException {
            EmployeeService csvService = new EmployeeService(new CsvStorage(), csvFile);
            csvService.load();
            assertEquals(0, csvService.getCount());
        }
    }

    @Nested
    @DisplayName("Format Switching")
    class FormatSwitching {
        @Test
        @DisplayName("Switch format changes file extension")
        void switchFormat() {
            assertEquals(Storage.Format.JSON, service.getCurrentFormat());
            assertTrue(service.getDataFile().getName().endsWith(".json"));

            service.setStorageFormat(Storage.Format.CSV);
            assertEquals(Storage.Format.CSV, service.getCurrentFormat());
            assertTrue(service.getDataFile().getName().endsWith(".csv"));
        }

        @Test
        @DisplayName("Data persists across format change (save/load)")
        void dataPersistsAcrossFormat() throws IOException {
            service.insertEmployee(10);
            service.insertEmployee(20);
            service.save(); // Save as JSON

            // Switch to CSV and save
            service.setStorageFormat(Storage.Format.CSV);
            service.save();

            // Load from CSV
            EmployeeService csvService = new EmployeeService(new CsvStorage(), service.getDataFile());
            csvService.load();

            assertEquals(2, csvService.getCount());
        }
    }

    @Nested
    @DisplayName("Tree Statistics")
    class Statistics {
        @Test
        @DisplayName("Statistics on empty tree")
        void statsEmpty() {
            assertEquals(0, service.getCount());
            assertEquals(-1, service.getHeight());
            assertEquals(-1, service.getMinId());
            assertEquals(-1, service.getMaxId());
            assertTrue(service.isEmpty());
        }

        @Test
        @DisplayName("Statistics on populated tree")
        void statsPopulated() {
            service.insertEmployee(50);
            service.insertEmployee(30);
            service.insertEmployee(70);
            service.insertEmployee(20);
            service.insertEmployee(40);

            assertEquals(5, service.getCount());
            assertEquals(2, service.getHeight()); // 50->30->20 (2 edges)
            assertEquals(20, service.getMinId());
            assertEquals(70, service.getMaxId());
            assertFalse(service.isEmpty());
        }
    }

    @Nested
    @DisplayName("Clear Operation")
    class ClearOperation {
        @Test
        @DisplayName("Clear removes all employees")
        void clearAll() {
            service.insertEmployee(10);
            service.insertEmployee(20);
            service.clear();

            assertEquals(0, service.getCount());
            assertTrue(service.isEmpty());
            assertNull(service.searchEmployee(10));
        }
    }
}