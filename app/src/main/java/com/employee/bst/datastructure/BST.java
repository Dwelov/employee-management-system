package com.employee.bst.datastructure;

import com.employee.bst.model.Employee;
import java.util.List;

/**
 * Binary Search Tree interface defining the core operations.
 * The BST maintains the property: left child < parent < right child
 * Inorder traversal yields elements in sorted (ascending) order.
 */
public interface BST {
    /**
     * Inserts an employee into the BST.
     * @param employee the employee to insert
     * @return true if inserted, false if duplicate ID exists
     */
    boolean insert(Employee employee);

    /**
     * Searches for an employee by ID.
     * @param id the employee ID to search for
     * @return the employee if found, null otherwise
     */
    Employee search(int id);

    /**
     * Deletes an employee by ID.
     * @param id the employee ID to delete
     * @return true if deleted, false if not found
     */
    boolean delete(int id);

    /**
     * Returns employees in inorder traversal (sorted ascending by ID).
     * @return list of employees in sorted order
     */
    List<Employee> inorderTraversal();

    /**
     * Returns employees in preorder traversal (root, left, right).
     * @return list of employees in preorder
     */
    List<Employee> preorderTraversal();

    /**
     * Returns employees in postorder traversal (left, right, root).
     * @return list of employees in postorder
     */
    List<Employee> postorderTraversal();

    /**
     * Returns the number of nodes in the tree.
     * @return size of the tree
     */
    int size();

    /**
     * Checks if the tree is empty.
     * @return true if empty, false otherwise
     */
    boolean isEmpty();

    /**
     * Clears all nodes from the tree.
     */
    void clear();

    /**
     * Returns the height of the tree.
     * @return height (number of edges on longest path from root to leaf)
     */
    int height();

    /**
     * Returns the minimum employee ID in the tree.
     * @return minimum ID, or -1 if empty
     */
    int min();

    /**
     * Returns the maximum employee ID in the tree.
     * @return maximum ID, or -1 if empty
     */
    int max();
}