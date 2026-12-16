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

    public BSTImpl() {
        this.root = null;
        this.size = 0;
    }

    @Override
    public boolean insert(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }

        Node current = root;
        Node parent = null;
        int compare = 0;

        // Walk down to the insertion point using parent/current pointers.
        // No recursion and no instance flag are needed to detect duplicates.
        while (current != null) {
            parent = current;
            compare = Integer.compare(employee.getId(), current.employee.getId());
            if (compare < 0) {
                current = current.left;
            } else if (compare > 0) {
                current = current.right;
            } else {
                return false; // Duplicate ID - nothing inserted.
            }
        }

        Node node = new Node(employee);
        if (parent == null) {
            root = node; // Empty tree.
        } else if (compare < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }
        size++;
        return true;
    }

    @Override
    public Employee search(int id) {
        Node current = root;
        while (current != null) {
            int compare = Integer.compare(id, current.employee.getId());
            if (compare < 0) {
                current = current.left;
            } else if (compare > 0) {
                current = current.right;
            } else {
                return current.employee;
            }
        }
        return null;
    }

    @Override
    public boolean delete(int id) {
        int oldSize = size;
        root = deleteRecursive(root, id);
        return size < oldSize;
    }

    /**
     * Deletes {@code id} from the subtree rooted at {@code current}.
     * {@code size} is decremented exactly once, at the node that is physically
     * unlinked. For a two-child node that is its inorder successor, not the
     * node whose employee value was replaced.
     */
    private Node deleteRecursive(Node current, int id) {
        if (current == null) {
            return null;
        }

        int compare = Integer.compare(id, current.employee.getId());
        if (compare < 0) {
            current.left = deleteRecursive(current.left, id);
            return current;
        }
        if (compare > 0) {
            current.right = deleteRecursive(current.right, id);
            return current;
        }

        // Found the node to delete.
        if (current.left == null || current.right == null) {
            // Case 1 (leaf) or Case 2 (one child): unlink this node.
            size--;
            return (current.left != null) ? current.left : current.right;
        }

        // Case 3 (two children): replace with the inorder successor's employee,
        // then remove the successor from the right subtree. The successor has no
        // left child, so its removal is a leaf/one-child case and decrements
        // size exactly once. No duplicate delete logic is required.
        Node successor = findMin(current.right);
        current.employee = successor.employee;
        current.right = deleteRecursive(current.right, successor.employee.getId());
        return current;
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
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
            return -1; // Height of empty tree is -1 (edges).
        }
        return 1 + Math.max(heightRecursive(node.left), heightRecursive(node.right));
    }

    @Override
    public int min() {
        if (root == null) {
            return -1;
        }
        Node current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.employee.getId();
    }

    @Override
    public int max() {
        if (root == null) {
            return -1;
        }
        Node current = root;
        while (current.right != null) {
            current = current.right;
        }
        return current.employee.getId();
    }

    /**
     * Returns all employee IDs in preorder (root, left, right) for persistence.
     * Preorder preserves the tree shape: rebuilding with {@link #buildFromIds}
     * in this order reproduces the original structure instead of degenerating
     * into a right-skewed chain.
     */
    public List<Integer> getAllIds() {
        List<Integer> ids = new ArrayList<>();
        collectIdsPreorder(root, ids);
        return ids;
    }

    private void collectIdsPreorder(Node node, List<Integer> ids) {
        if (node != null) {
            ids.add(node.employee.getId());
            collectIdsPreorder(node.left, ids);
            collectIdsPreorder(node.right, ids);
        }
    }

    /**
     * Builds tree from a list of IDs (for loading from persistence).
     * Inserts in the given order; passing preorder IDs (from getAllIds)
     * reconstructs the exact original tree shape.
     */
    public void buildFromIds(List<Integer> ids) {
        clear();
        for (int id : ids) {
            insert(new Employee(id));
        }
    }
}
