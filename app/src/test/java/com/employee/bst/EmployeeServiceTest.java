package com.employee.bst;

import com.employee.bst.model.Employee;
import com.employee.bst.persistence.CsvStorage;
import com.employee.bst.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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
    private File csvFile;

    @BeforeEach
    void setUp() {
        csvFile = tempDir.resolve("employees.csv").toFile();
        service = new EmployeeService();
    }

    @Test
    @DisplayName("Default service uses the CSV file")
    void defaultUsesCsvFile() {
        assertTrue(service.getDataFile().getName().endsWith(".csv"));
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

        @Test
        @DisplayName("Load legacy id-only CSV rows")
        void loadLegacyIdOnlyCsv() throws IOException {
            Files.writeString(csvFile.toPath(), "\"id\"\n\"10\"\n\"20\"\n");
            EmployeeService csvService = new EmployeeService(new CsvStorage(), csvFile);
            csvService.load();
            assertEquals(2, csvService.getCount());
            assertEquals(List.of(10, 20),
                csvService.getInorder().stream().map(Employee::getId).toList());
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