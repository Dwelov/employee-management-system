# Employee Management System (BST)

Academic project demonstrating a **Binary Search Tree** implementation with an interactive menu-driven CLI REPL and file persistence.

## Overview

- **Project**: Project 5 — Employee Management System
- **Difficulty**: Easy
- **Main Data Structure**: Binary Search Tree (BST)
- **Focus**: Correct implementation of insert/search/delete and traversals (Inorder, Preorder, Postorder)

### Requirements Implemented
- Insert employee records using Employee ID
- Search and delete employee records
- Display employees using Inorder, Preorder, and Postorder traversals
- Persistence (save/load) to file (JSON/CSV) for convenience
- Interactive menu-driven REPL

## Tech Stack
- **Language**: Java 17+
- **Build**: Maven 3.6+
- **Libraries**: Jackson (JSON), OpenCSV (CSV), JUnit 5 (tests)

## Project Structure

```
employee-bst-cli/
├── pom.xml                          # Maven config (dependencies, plugins)
├── build.sh                         # Helper script (no-Maven build/run/test)
├── README.md                        # This file
├── src/
│   ├── main/java/com/employee/bst/
│   │   ├── Main.java                # Entry point, CLI args (--format, --file, --help)
│   │   ├── model/
│   │   │   └── Employee.java        # Employee model (Employee ID only)
│   │   ├── datastructure/
│   │   │   ├── BST.java             # BST interface (contract for operations)
│   │   │   ├── BSTImpl.java         # BST implementation (core logic)
│   │   │   └── Node.java            # Internal BST node (package-private)
│   │   ├── service/
│   │   │   └── EmployeeService.java # Business logic; coordinates BST + storage
│   │   ├── persistence/
│   │   │   ├── Storage.java         # Storage interface + Format enum (JSON/CSV)
│   │   │   ├── JsonStorage.java     # JSON save/load (Jackson)
│   │   │   └── CsvStorage.java      # CSV save/load (OpenCSV)
│   │   └── ui/
│   │       └── Menu.java            # Interactive REPL menu and input handling
│   └── test/java/com/employee/bst/
│       ├── BSTTest.java             # Unit tests for BST operations & traversals
│       └── EmployeeServiceTest.java # Service + persistence tests
└── data/                            # Created at runtime (saved files)
```

## Architecture (Clean Layers)

| Layer | Responsibility | Key Classes |
|---|---|---|
| Model | Data representation | `Employee` |
| Data Structure | BST algorithms (insert/search/delete/traverse) | `BST`, `BSTImpl`, `Node` |
| Service | Orchestrates operations and persistence | `EmployeeService` |
| Persistence | File I/O strategy (JSON/CSV) | `Storage`, `JsonStorage`, `CsvStorage` |
| UI | Menu-driven REPL | `Menu` |
| Entry | CLI args and app bootstrap | `Main` |

This separation makes the BST logic easy to test and explain during viva.

## Features

- **Core Data Structure**: Binary Search Tree (BST) keyed by Employee ID
- **Operations**:
  - Insert employee (rejects duplicates)
  - Search employee by ID
  - Delete employee by ID (handles leaf, one child, two children)
  - Display traversals: Inorder, Preorder, Postorder
- **Persistence**: Save/load to JSON or CSV
- **Interactive REPL**: Simple numbered menu
- **Extras**: Tree stats (count, height, min/max), clear, auto-save on exit

## Building

### With Maven (recommended)
```bash
# Compile and run tests
mvn clean test

# Build executable JAR (fat JAR with dependencies)
mvn clean package

# Build without tests
mvn clean package -DskipTests
```

### Without Maven (helper script)
```bash
cd employee-bst-cli
./build.sh          # compile
./build.sh test     # compile + run JUnit tests
./build.sh run      # run the app
```

> Note: `build.sh` downloads dependencies into `deps/` if missing.

## Running

### Interactive Mode (Default)
```bash
# Run with Maven
mvn exec:java -Dexec.mainClass=com.employee.bst.Main

# Or run the built JAR
java -jar target/employee-bst-cli-1.0.0.jar
```

### With Options
```bash
# Use CSV format
java -jar target/employee-bst-cli-1.0.0.jar --format CSV

# Custom data file
java -jar target/employee-bst-cli-1.0.0.jar -f JSON -d mydata.json

# Show help
java -jar target/employee-bst-cli-1.0.0.jar --help
```

## Menu Options

```
┌──────────────────────────────────────────────────────────────┐
│                        MAIN MENU                             │
├──────────────────────────────────────────────────────────────┤
│  1. Insert Employee                                          │
│  2. Search Employee                                          │
│  3. Delete Employee                                          │
│  4. Display Inorder (Sorted Ascending)                       │
│  5. Display Preorder                                         │
│  6. Display Postorder                                        │
│  7. Save to File                                             │
│  8. Load from File                                           │
│  9. Change Storage Format (JSON/CSV)                         │
│ 10. Show Tree Statistics                                     │
│ 11. Clear All Data                                           │
│  0. Exit                                                     │
└──────────────────────────────────────────────────────────────┘
```

## Data Persistence

### JSON Format (Default)
`data/employees.json`
```json
[101, 105, 98, 110, 120]
```

### CSV Format
`data/employees.csv`
```csv
id
101
105
98
110
120
```

## BST & Viva Notes

### BST Property
For every node `N`:
- All keys in `N.left` subtree are **less than** `N.key`
- All keys in `N.right` subtree are **greater than** `N.key`

### Why Inorder Traversal is Sorted
Inorder visits: **LEFT → ROOT → RIGHT**.  
Because left subtree contains smaller keys and right subtree contains larger keys (recursively), visiting in this order produces ascending sorted IDs.

### Traversals
- **Inorder**: Left, Root, Right → sorted order
- **Preorder**: Root, Left, Right → useful for copying/serializing structure
- **Postorder**: Left, Right, Root → useful for deleting/freeing nodes

### Deletion Cases (BST)
1. **Leaf node**: remove it directly
2. **One child**: replace node with its child
3. **Two children**: replace node with inorder successor (smallest in right subtree), then delete successor

### Complexity (n = number of nodes, h = tree height)
| Operation | Average | Worst (skewed tree) |
|-----------|---------|---------------------|
| Insert    | O(log n) | O(n)               |
| Search    | O(log n) | O(n)               |
| Delete    | O(log n) | O(n)               |
| Traversals| O(n)     | O(n)               |

## Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=BSTTest
mvn test -Dtest=EmployeeServiceTest
```

Test coverage includes:
- Insert/search/delete (including duplicate and two-children delete case)
- Inorder/preorder/postorder traversal correctness
- Tree properties (height, min/max, clear)
- JSON/CSV persistence save & load

## Academic Notes

This project demonstrates:
1. **Binary Search Tree** implemented from scratch
2. **Three traversal algorithms** (Inorder, Preorder, Postorder)
3. **All BST deletion cases** including inorder successor replacement
4. **Persistence** using Strategy pattern (`Storage` interface)
5. **Layered design** (Model / DataStructure / Service / Persistence / UI)
6. **Unit tests** with JUnit 5

## License

Academic project for educational purposes.