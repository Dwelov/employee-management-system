# AGENTS.md - Employee Management System (BST)

## Project Overview
Academic project demonstrating a **Binary Search Tree** implementation with interactive CLI REPL and file persistence (JSON/CSV). Single Maven module: `employee-bst-cli/`.

## Key Commands

| Task | Command |
|------|---------|
| Compile & run tests | `mvn clean test` |
| Build executable JAR (with deps) | `mvn clean package` |
| Build without tests | `mvn clean package -DskipTests` |
| Run interactively (Maven) | `mvn exec:java -Dexec.mainClass=com.employee.bst.Main` |
| Run JAR | `java -jar target/employee-bst-cli-1.0.0.jar` |
| Run JAR with CSV | `java -jar target/employee-bst-cli-1.0.0.jar --format CSV` |
| Run specific test class | `mvn test -Dtest=BSTTest` |

## Architecture (Clean Layers)
```
com.employee.bst
├── Main.java                    # Entry point, CLI arg parsing
├── model/Employee.java          # Employee model (ID only)
├── datastructure/
│   ├── BST.java                 # BST interface
│   ├── BSTImpl.java             # BST implementation (insert, search, delete, 3 traversals)
│   └── Node.java                # Internal node class
├── service/EmployeeService.java # Business logic, coordinates BST + Storage
├── persistence/
│   ├── Storage.java             # Storage interface + Format enum (JSON/CSV)
│   ├── JsonStorage.java         # Jackson persistence
│   └── CsvStorage.java          # OpenCSV persistence
└── ui/Menu.java                 # Interactive REPL menu
```

## Testing
- **Framework**: JUnit 5 (Jupiter)
- **Test files**: `BSTTest.java` (core BST ops), `EmployeeServiceTest.java` (service + persistence)
- **Run all**: `mvn test`
- **Run one**: `mvn test -Dtest=BSTTest`

## Viva Prep (Key Concepts)
- **BST Property**: Left subtree keys < node key < right subtree keys
- **Inorder = Sorted**: LEFT → ROOT → RIGHT recursively visits smaller, then root, then larger
- **Deletion cases**: Leaf, one child, two children (inorder successor)
- **Complexities**: Avg O(log n), Worst O(n) for insert/search/delete; traversals O(n)

## Persistence Details
- **Default format**: JSON (`data/employees.json`)
- **CSV format**: `data/employees.csv` (header: `id`)
- **Storage strategy**: Strategy pattern via `Storage` interface
- **CLI args**: `-f/--format JSON|CSV`, `-d/--file <path>`, `-h/--help`

## Java/Maven Versions
- Java 17 (source/target)
- Maven 3.6+
- Dependencies: Jackson 2.17, OpenCSV 5.8, JUnit 5.10

Dont commit the code, i will do it myself after the review.