package com.employee.bst.datastructure;

import com.employee.bst.model.Employee;

/**
 * Internal node class for the Binary Search Tree.
 * Package-private to encapsulate implementation details.
 */
class Node {
    Employee employee;
    Node left;
    Node right;

    Node(Employee employee) {
        this.employee = employee;
        this.left = null;
        this.right = null;
    }

    @Override
    public String toString() {
        return "Node{" + employee + "}";
    }
}