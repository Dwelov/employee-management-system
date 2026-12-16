package com.employee.bst.model;

/**
 * Simple Employee model with only Employee ID as required.
 * Persistence stores IDs only, so this model has no library dependencies.
 */
public class Employee {
    private final int id;

    public Employee(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    // Reason of using @Override : we are using the builtin methods of the java

    @Override
    public String toString() {
        return "Employee{id=" + id + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Employee employee = (Employee) obj;
        return id == employee.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}