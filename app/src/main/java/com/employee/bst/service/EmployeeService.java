package com.employee.bst.service;

import com.employee.bst.datastructure.BST;
import com.employee.bst.datastructure.BSTImpl;
import com.employee.bst.model.Employee;
import com.employee.bst.persistence.Storage;
import com.employee.bst.persistence.CsvStorage;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Service layer for Employee Management operations.
 * Handles business logic and coordinates between BST and persistence.
 */
public class EmployeeService {
    private final BST bst;
    private Storage storage;
    private File dataFile;

    public EmployeeService() {
        this.bst = new BSTImpl();
        this.storage = new CsvStorage();
        this.dataFile = new File("data/employees.csv");
    }

    public EmployeeService(Storage storage, File dataFile) {
        this.bst = new BSTImpl();
        this.storage = storage;
        this.dataFile = dataFile;
    }

    /**
     * Insert a new employee.
     * @param id employee ID
     * @return true if inserted, false if duplicate
     */
    public boolean insertEmployee(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Employee ID must be positive");
        }
        Employee employee = new Employee(id);
        return bst.insert(employee);
    }

    /**
     * Search for an employee by ID.
     * @param id employee ID to search
     * @return Employee if found, null otherwise
     */
    public Employee searchEmployee(int id) {
        return bst.search(id);
    }

    /**
     * Delete an employee by ID.
     * @param id employee ID to delete
     * @return true if deleted, false if not found
     */
    public boolean deleteEmployee(int id) {
        return bst.delete(id);
    }

    /**
     * Get employees in inorder traversal (sorted by ID).
     */
    public List<Employee> getInorder() {
        return bst.inorderTraversal();
    }

    /**
     * Get employees in preorder traversal.
     */
    public List<Employee> getPreorder() {
        return bst.preorderTraversal();
    }

    /**
     * Get employees in postorder traversal.
     */
    public List<Employee> getPostorder() {
        return bst.postorderTraversal();
    }

    /**
     * Get total number of employees.
     */
    public int getCount() {
        return bst.size();
    }

    /**
     * Check if tree is empty.
     */
    public boolean isEmpty() {
        return bst.isEmpty();
    }

    /**
     * Get tree height.
     */
    public int getHeight() {
        return bst.height();
    }

    /**
     * Get minimum employee ID.
     */
    public int getMinId() {
        return bst.min();
    }

    /**
     * Get maximum employee ID.
     */
    public int getMaxId() {
        return bst.max();
    }

    /**
     * Save current tree to the CSV file.
     */
    public void save() {
        try {
            List<Integer> ids = ((BSTImpl) bst).getAllIds();
            storage.save(ids, dataFile);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save data", e);
        }
    }

    /**
     * Load tree from the CSV file.
     */
    public void load() {
        try {
            List<Integer> ids = storage.load(dataFile);
            ((BSTImpl) bst).buildFromIds(ids);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load data", e);
        }
    }

    public File getDataFile() {
        return dataFile;
    }

    /**
     * Clear all employees from the tree.
     */
    public void clear() {
        bst.clear();
    }
}