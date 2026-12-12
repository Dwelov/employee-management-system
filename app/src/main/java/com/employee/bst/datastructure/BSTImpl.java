package com.employee.bst.datastructure;

import com.employee.bst.model.Employee;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree implementation for Employee records.
 * Maintains BST property: left child ID < parent ID < right child ID
 * All operations are O(h) where h is the height of the tree.
 * Inorder traversal yields IDs in ascending sorted order.
 */
public class BSTImpl implements BST {
    private Node root;
    private int size;
    private boolean inserted; // tracks whether last insert added a new node

    public BSTImpl() {
        this.root = null;
        this.size = 0;
        this.inserted = false;
    }

    @Override
    public boolean insert(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        inserted = false;
        root = insertRecursive(root, employee);
        return inserted;
    }

    private Node insertRecursive(Node current, Employee employee) {
        if (current == null) {
            size++;
            inserted = true;
            return new Node(employee);
        }

        int compare = Integer.compare(employee.getId(), current.employee.getId());

        if (compare < 0) {
            current.left = insertRecursive(current.left, employee);
        } else if (compare > 0) {
            current.right = insertRecursive(current.right, employee);
        } else {
            // Duplicate ID - do not insert, size not incremented
            inserted = false;
            return current;
        }

        return current;
    }

    @Override
    public Employee search(int id) {
        return searchRecursive(root, id);
    }

    private Employee searchRecursive(Node current, int id) {
        if (current == null) {
            return null;
        }

        int compare = Integer.compare(id, current.employee.getId());

        if (compare < 0) {
            return searchRecursive(current.left, id);
        } else if (compare > 0) {
            return searchRecursive(current.right, id);
        } else {
            return current.employee;
        }
    }

    @Override
    public boolean delete(int id) {
        int oldSize = size;
        root = deleteRecursive(root, id);
        return size < oldSize;
    }

    private Node deleteRecursive(Node current, int id) {
        if (current == null) {
            return null;
        }

        int compare = Integer.compare(id, current.employee.getId());

        if (compare < 0) {
            current.left = deleteRecursive(current.left, id);
            return current;
        } else if (compare > 0) {
            current.right = deleteRecursive(current.right, id);
            return current;
        } else {
            // Found the node to delete
            size--;

            // Case 1: No children (leaf node)
            if (current.left == null && current.right == null) {
                return null;
            }

            // Case 2: One child
            if (current.left == null) {
                return current.right;
            }
            if (current.right == null) {
                return current.left;
            }

            // Case 3: Two children
            // Find inorder successor (minimum in right subtree)
            Node successor = findMin(current.right);
            current.employee = successor.employee;
            // Delete the successor WITHOUT decrementing size again (already decremented above)
            current.right = deleteRecursiveNoSizeChange(current.right, successor.employee.getId());
            return current;
        }
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    /**
     * Delete helper that doesn't modify size (used for inorder successor deletion).
     */
    private Node deleteRecursiveNoSizeChange(Node current, int id) {
        if (current == null) {
            return null;
        }

        int compare = Integer.compare(id, current.employee.getId());

        if (compare < 0) {
            current.left = deleteRecursiveNoSizeChange(current.left, id);
            return current;
        } else if (compare > 0) {
            current.right = deleteRecursiveNoSizeChange(current.right, id);
            return current;
        } else {
            // Found the node to delete - NO size change
            // Case 1: No children (leaf node)
            if (current.left == null && current.right == null) {
                return null;
            }

            // Case 2: One child
            if (current.left == null) {
                return current.right;
            }
            if (current.right == null) {
                return current.left;
            }

            // Case 3: Two children - find inorder successor
            Node successor = findMin(current.right);
            current.employee = successor.employee;
            current.right = deleteRecursiveNoSizeChange(current.right, successor.employee.getId());
            return current;
        }
    }

    @Override
    public List<Employee> inorderTraversal() {
        List<Employee> result = new ArrayList<>();
        inorderRecursive(root, result);
        return result;
    }

    private void inorderRecursive(Node node, List<Employee> result) {
        if (node != null) {
            inorderRecursive(node.left, result);
            result.add(node.employee);
            inorderRecursive(node.right, result);
        }
    }

    @Override
    public List<Employee> preorderTraversal() {
        List<Employee> result = new ArrayList<>();
        preorderRecursive(root, result);
        return result;
    }

    private void preorderRecursive(Node node, List<Employee> result) {
        if (node != null) {
            result.add(node.employee);
            preorderRecursive(node.left, result);
            preorderRecursive(node.right, result);
        }
    }

    @Override
    public List<Employee> postorderTraversal() {
        List<Employee> result = new ArrayList<>();
        postorderRecursive(root, result);
        return result;
    }

    private void postorderRecursive(Node node, List<Employee> result) {
        if (node != null) {
            postorderRecursive(node.left, result);
            postorderRecursive(node.right, result);
            result.add(node.employee);
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public int height() {
        return heightRecursive(root);
    }

    private int heightRecursive(Node node) {
        if (node == null) {
            return -1; // Height of empty tree is -1 (edges)
        }
        return 1 + Math.max(heightRecursive(node.left), heightRecursive(node.right));
    }

    @Override
    public int min() {
        if (root == null) return -1;
        Node current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.employee.getId();
    }

    @Override
    public int max() {
        if (root == null) return -1;
        Node current = root;
        while (current.right != null) {
            current = current.right;
        }
        return current.employee.getId();
    }

    /**
     * Returns all employee IDs as a list (for persistence).
     * Uses inorder traversal to get sorted order.
     */
    public List<Integer> getAllIds() {
        List<Integer> ids = new ArrayList<>();
        collectIdsInorder(root, ids);
        return ids;
    }

    private void collectIdsInorder(Node node, List<Integer> ids) {
        if (node != null) {
            collectIdsInorder(node.left, ids);
            ids.add(node.employee.getId());
            collectIdsInorder(node.right, ids);
        }
    }

    /**
     * Builds tree from a list of IDs (for loading from persistence).
     * Inserts in the given order - not necessarily balanced.
     */
    public void buildFromIds(List<Integer> ids) {
        clear();
        for (int id : ids) {
            insert(new Employee(id));
        }
    }
}