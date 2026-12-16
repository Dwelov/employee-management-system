# Employee Management System

An academic project that implements an **Employee Management System** backed by a **Binary Search Tree (BST)** keyed on Employee ID. It ships with an interactive menu-driven CLI (REPL) and JSON/CSV file persistence.

- **Language / toolchain:** Java 17+, Maven 3.6+ (optional)
- **Dependencies:** Jackson 2.17 (JSON), OpenCSV 5.8 (CSV), JUnit 5.10 (tests)
- **Source location:** [`app/`](app/) — all code, build script, bundled dependency jars and sample data live there.

---

## Quick Start

```bash
# From the repository root: build + launch the interactive app
./start.sh

# Launch in CSV mode, or with a custom data file
./start.sh --format CSV
./start.sh -d /tmp/my-employees.json

# Build only / run tests (from app/)
cd app
./build.sh
./build.sh test
```

`start.sh` resolves its own location, so it works from any directory. It delegates to `app/build.sh run`, which compiles with `javac` against the jars already bundled in `app/deps/` — **Maven is not required**. CLI arguments are forwarded to `Main`.

---

## 1. High-Level Architecture

```
                    ┌──────────────────────────────────────────┐
                    │                 USER                     │
                    │        terminal / keyboard input         │
                    └───────────────────┬──────────────────────┘
                                        │
                              menu choices + IDs
                                        ▼
┌───────────────────────────────────────────────────────────────────────────┐
│  ENTRY + UI LAYER    Main  →  Menu (REPL)                                 │
│  Parse CLI args, bootstrap services, print menu, read/validate input      │
└───────────────────────────────┬───────────────────────────────────────────┘
                                │ service calls (insertEmployee, getInorder, save…)
                                ▼
┌───────────────────────────────────────────────────────────────────────────┐
│  SERVICE LAYER       EmployeeService                                      │
│  Business rules, coordinates the BST with the selected persistence        │
└──────────────┬─────────────────────────────────────┬──────────────────────┘
               │                                     │
               ▼                                     ▼
┌──────────────────────────────┐      ┌───────────────────────────────────┐
│  DATA STRUCTURE LAYER        │      │  PERSISTENCE LAYER                │
│  BST / BSTImpl / Node        │      │  Storage → JsonStorage            │
│  insert, search, delete,     │      │           → CsvStorage            │
│  3 traversals, stats         │      │  Strategy pattern for file format │
└──────────────┬───────────────┘      └──────────────────┬────────────────┘
               │                                         │
               ▼                                         ▼
      ┌────────────────┐                    ┌──────────────────────────┐
      │  Employee      │                    │  data/employees.json     │
      │  (id only)     │                    │  data/employees.csv      │
      └────────────────┘                    └──────────────────────────┘
```

**The dependency rule:** each layer only calls downward. The UI never touches the BST or the filesystem directly; the BST never knows about files; persistence only deals with lists of integer IDs, not `Employee` objects.

The same structure as a Mermaid diagram:

```mermaid
flowchart TD
    U[User / terminal] -->|menu choice + ID| M[Menu REPL]
    E[Main<br/>entry point] -->|constructs| M
    M -->|service calls| S[EmployeeService]
    S -->|CRUD + traversals| B[BST / BSTImpl]
    S -->|save / load IDs| P[Storage interface]
    B -->|stores| N[Node]
    N -->|holds| EM[Employee]
    P -->|JSON| J[JsonStorage]
    P -->|CSV| C[CsvStorage]
    J --> FJ[(data/employees.json)]
    C --> FC[(data/employees.csv)]
```

---

## 2. Component Diagram

```mermaid
flowchart LR
    subgraph entry["Entry"]
        MAIN["Main.main(String[] args)<br/>arg parsing: -f/-d/-h"]
    end

    subgraph ui["UI layer"]
        MENU["Menu<br/>- EmployeeService service<br/>- Scanner in<br/>+ start()<br/>+ handleChoice(int)<br/>+ readIntChoice / readPositiveInt"]
    end

    subgraph service["Service layer"]
        SVC["EmployeeService<br/>- BST bst<br/>- Storage storage<br/>- File dataFile<br/>- Format currentFormat<br/>+ insert/search/delete<br/>+ getInorder/Preorder/Postorder<br/>+ save() / load()<br/>+ setStorageFormat()"]
    end

    subgraph ds["Data structure layer"]
        BSTI["«interface» BST"]
        BIMPL["BSTImpl<br/>- Node root<br/>- int size<br/>+ getAllIds()<br/>+ buildFromIds(List)"]
        NODE["Node<br/>- Employee employee<br/>- Node left, right"]
        BSTI -.implemented by.-> BIMPL
        BIMPL --> NODE
    end

    subgraph model["Model"]
        EMP["Employee<br/>- final int id<br/>+ getId() / equals / hashCode"]
        NODE --> EMP
    end

    subgraph persist["Persistence layer"]
        STOR["«interface» Storage<br/>+ save(List,File)<br/>+ load(File)<br/>+ getFormat()<br/>«enum» Format JSON CSV BINARY"]
        JS["JsonStorage<br/>Jackson ObjectMapper"]
        CS["CsvStorage<br/>OpenCSV reader/writer"]
        STOR -.implemented by.-> JS
        STOR -.implemented by.-> CS
    end

    MAIN --> MENU
    MENU --> SVC
    SVC --> BSTI
    SVC --> STOR
```

**Who owns what**

| Directory / class | Responsibility |
|---|---|
| `com.employee.bst.Main` | Entry point; parses `--format`, `--file`, `--help`; creates service and menu. |
| `com.employee.bst.ui.Menu` | Owns the `Scanner`, prints menu/welcome/stats, validates input, dispatches choices. |
| `com.employee.bst.service.EmployeeService` | Business logic; single owner of the `BST` and the active `Storage`. |
| `datastructure.BST` / `BSTImpl` / `Node` | BST algorithms: iterative insert/search/min/max, single-path recursive delete (all three cases), traversals, height, ID import/export. |
| `model.Employee` | Immutable value object keyed by `id`. |
| `persistence.Storage` / `JsonStorage` / `CsvStorage` | Strategy interface and two file-format implementations. |

---

## 3. Class / Relationship Diagram

```mermaid
classDiagram
    direction LR

    class Main {
        +main(String[] args)
        -createStorage(Format) Storage
        -printHelp()
    }
    class Menu {
        -EmployeeService service
        -Scanner scanner
        -boolean running
        +start()
        -handleChoice(int)
        -handleInsert()
        -handleSearch()
        -handleDelete()
        -handleDisplay(List, String)
        -handleSave()
        -handleLoad()
        -handleChangeFormat()
        -handleStatistics()
        -handleClear()
        -handleExit()
        -loadOnStartup()
        -readIntChoice(String) int
    }
    class EmployeeService {
        -BST bst
        -Storage storage
        -File dataFile
        -Format currentFormat
        +insertEmployee(int) boolean
        +searchEmployee(int) Employee
        +deleteEmployee(int) boolean
        +getInorder() List
        +getPreorder() List
        +getPostorder() List
        +getCount() int
        +getHeight() int
        +getMinId() int
        +getMaxId() int
        +save()
        +load()
        +setStorageFormat(Format)
        +clear()
    }
    class BST {
        <<interface>>
        +insert(Employee) boolean
        +search(int) Employee
        +delete(int) boolean
        +inorderTraversal() List
        +preorderTraversal() List
        +postorderTraversal() List
        +size() int
        +isEmpty() boolean
        +height() int
        +min() int
        +max() int
        +clear()
    }
    class BSTImpl {
        -Node root
        -int size
        +getAllIds() List~Integer~
        +buildFromIds(List~Integer~)
    }
    class Node {
        -Employee employee
        -Node left
        -Node right
    }
    class Employee {
        -int id
        +Employee(int id)
        +getId() int
    }
    class Storage {
        <<interface>>
        +save(List~Integer~, File)
        +load(File) List~Integer~
        +getFormat() Format
    }
    class Format {
        <<enumeration>>
        JSON
        CSV
        BINARY
    }
    class JsonStorage {
        -ObjectMapper mapper
    }
    class CsvStorage {
    }

    Main --> Menu : constructs
    Main ..> Storage : chooses implementation
    Menu --> EmployeeService : calls
    EmployeeService --> BST : delegates CRUD
    EmployeeService --> Storage : save/load
    BST <|.. BSTImpl : implements
    BSTImpl *-- Node : root / children
    Node --> Employee : holds
    Storage <|.. JsonStorage : implements
    Storage <|.. CsvStorage : implements
    Storage --> Format : uses
    EmployeeService --> Format : configures
```

---

## 4. Program Flow

### 4.1 Startup and main loop

```mermaid
flowchart TD
    A[Main.main] --> B{parse args}
    B -->|-h / --help| C[printHelp; exit]
    B -->|otherwise| D[create EmployeeService]
    D --> E[Menu.start]
    E --> F[printWelcome]
    F --> G{data file exists?}
    G -->|yes| H[loadOnStartup → service.load → print count]
    G -->|no| I[empty tree]
    H --> J[printMenu]
    I --> J
    J --> K[readIntChoice]
    K --> L[handleChoice]
    L --> M{running?}
    M -->|yes| N[pressEnterToContinue] --> J
    M -->|no choice 0| O[handleExit: auto-save] --> P[printGoodbye; exit]
```

### 4.2 Insert / Search / Delete — how a request reaches the BST

```mermaid
sequenceDiagram
    participant U as User
    participant M as Menu
    participant S as EmployeeService
    participant B as BSTImpl
    participant N as Node tree

    U->>M: choice 1 + employee ID
    M->>M: readPositiveInt (reject ≤ 0)
    M->>S: insertEmployee(id)
    S->>S: reject id ≤ 0
    S->>B: insert(new Employee(id))
    B->>N: iterative insert via parent/current pointers
    N-->>B: new node / duplicate ignored (size unchanged)
    B-->>S: true / false
    S-->>M: result
    M-->>U: ✅ inserted / ❌ duplicate
```

Search follows the same route as insert but walks the tree iteratively. Delete uses a single recursive path and handles three cases — leaf, one child, and two children (replace with the inorder successor, then unlink that successor). `size` is decremented exactly once.

### 4.3 Traversals

```mermaid
flowchart LR
    A[Menu choice 4/5/6] --> B[EmployeeService.getInorder / getPreorder / getPostorder]
    B --> C[BSTImpl recursive traversal]
    C -->|inorder: LEFT → ROOT → RIGHT| D[sorted ascending IDs]
    C -->|preorder: ROOT → LEFT → RIGHT| E[structure order]
    C -->|postorder: LEFT → RIGHT → ROOT| F[children-before-parent]
    D --> G[Menu.handleDisplay prints list]
    E --> G
    F --> G
```

### 4.4 Save / Load — how objects become bytes on disk

```mermaid
sequenceDiagram
    participant M as Menu
    participant S as EmployeeService
    participant B as BSTImpl
    participant ST as Storage strategy
    participant F as Data file (JSON or CSV)

    Note over M,F: SAVE (choice 7, or auto-save on exit)
    M->>S: save()
    S->>B: getAllIds()
    B-->>S: preorder list of integer IDs (tree structure)
    S->>ST: save(ids, dataFile)
    ST->>F: write JSON array / CSV with "id" header

    Note over M,F: LOAD (choice 8, or startup)
    M->>S: load()
    S->>ST: load(dataFile)
    ST-->>S: list of integer IDs
    S->>B: buildFromIds(ids)
    B->>B: clear(), then insert each ID
```

Persistence is deliberately ID-only: `JsonStorage` writes a JSON array such as `[ 10, 20, 123 ]`; `CsvStorage` writes a header `id` followed by one ID per row. `Employee` has no serialization annotations because it is never serialized directly.

### 4.5 Format switching

`Menu` choice 9 → `EmployeeService.setStorageFormat(format)` updates three things together: `currentFormat`, the data file path (`data/employees.<extension>`), and the `Storage` strategy instance (`JsonStorage` or `CsvStorage`). Subsequent saves/loads use the new format.

---

## 5. Menu Reference

```
 1. Insert Employee                     7. Save to File
 2. Search Employee                     8. Load from File
 3. Delete Employee                     9. Change Storage Format (JSON/CSV)
 4. Display Inorder (Sorted Ascending) 10. Show Tree Statistics
 5. Display Preorder                   11. Clear All Data
 6. Display Postorder                   0. Exit (auto-saves)
```

Input validation: non-numeric choices and IDs ≤ 0 are rejected with a re-prompt; `Clear` asks for `y/N` confirmation; every menu method catches exceptions so a bad operation does not kill the REPL.

---

## 6. BST Properties (Viva Notes)

For every node `N`: all keys in `N.left` are **less** than `N.key`, all keys in `N.right` are **greater**.

- **Inorder is sorted:** `LEFT → ROOT → RIGHT` visits smaller keys, then the root, then larger keys, recursively → ascending order.
- **Preorder** (`ROOT → LEFT → RIGHT`) reflects tree structure; **postorder** (`LEFT → RIGHT → ROOT`) visits children before parents.
- **Deletion cases:** leaf → remove; one child → promote child; two children → replace with inorder successor (smallest node in the right subtree) and delete that successor.
- **Complexity:** insert/search/delete average `O(log n)`, worst `O(n)`; traversals `O(n)`.
- **Height convention:** empty tree = `-1`, single node = `0` (measured in edges).

> **Shape-preserving persistence:** saving writes IDs in **preorder** (`ROOT → LEFT → RIGHT`), and `BSTImpl.buildFromIds` re-inserts them in that same order. A load therefore rebuilds the exact original tree shape — it no longer degenerates into a right-skewed chain.

---

## 7. Project Structure

```
Project/
├── README.md                     # This document
├── Requirements.md               # Original assignment brief
├── start.sh                      # Root entry point → app/build.sh run
├── .vscode/settings.json         # Java IDE build path (source paths + bundled jars)
└── app/
    ├── pom.xml                   # Maven config (optional build path)
    ├── build.sh                  # No-Maven build / test / run
    ├── deps/                     # Bundled dependency jars
    ├── data/                     # Runtime data files (employees.json / .csv)
    └── src/
        ├── main/java/com/employee/bst/
        │   ├── Main.java
        │   ├── model/Employee.java
        │   ├── datastructure/{BST,BSTImpl,Node}.java
        │   ├── service/EmployeeService.java
        │   ├── persistence/{Storage,JsonStorage,CsvStorage}.java
        │   └── ui/Menu.java
        └── test/java/com/employee/bst/
            ├── BSTTest.java
            └── EmployeeServiceTest.java
```

## 8. Testing

```bash
cd app
./build.sh test          # 57 tests via the JUnit console launcher
```

Coverage: insert (including duplicates/nulls), search, all three deletion cases, inorder/preorder/postorder exact ordering, height/min/max/clear, JSON and CSV save/load and file formats, format switching, and service CRUD/statistics. With Maven installed, `mvn clean test` works equivalently.

See [`app/README.md`](app/README.md) for the extended menu walkthrough and academic notes.

---

## 9. Time Complexity

Here `n` is the number of nodes and `h` is the tree height (`O(log n)` when balanced, `O(n)` when skewed).

| Method | Best Case | Average Case | Worst Case | Extra Space | Notes |
|---|---|---|---|---|---|
| `insert` | O(1) | O(log n) | O(n) | O(1) | Iterative while loop; stops immediately on duplicate ID |
| `search` | O(1) | O(log n) | O(n) | O(1) | Iterative while loop; halves search space each step when balanced |
| `delete` | O(1) | O(log n) | O(n) | O(h) | Single recursive path; finds successor in O(h) without duplicate logic |
| `min` / `max` | O(1) | O(log n) | O(n) | O(1) | Walks straight down leftmost or rightmost pointers |
| Traversals (inorder, preorder, postorder) | O(n) | O(n) | O(n) | O(n) | Must visit every node once; stores n items in ArrayList |
| `height` | O(n) | O(n) | O(n) | O(h) | Must inspect every subtree to find the longest edge path |
| `size` / `isEmpty` / `clear` | O(1) | O(1) | O(1) | O(1) | Direct field access/reset |
| `getAllIds` | O(n) | O(n) | O(n) | O(n) | Preorder traversal preserves original tree shape |
| `buildFromIds` | O(n log n) | O(n log n) | O(n²) | O(1) | Calls O(h) insert n times |
