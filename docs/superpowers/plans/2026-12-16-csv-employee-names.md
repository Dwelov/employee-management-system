# CSV-only persistence with employee names — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Employees have an ID and a name (entered in that order), and the program persists them only to `data/employees.csv`, with JSON storage removed completely.

**Architecture:** `Employee` becomes a two-field immutable value object, still keyed by ID. `Storage` carries `Employee` lists instead of ID lists; `CsvStorage` writes `id,name` rows in preorder so a reload restores both names and the exact tree shape. `BSTImpl` gains employee-based export/import; the service, CLI, and menu drop all format switching.

**Tech Stack:** Java 17, OpenCSV 5.8 (bundled jar), JUnit 5.10, `app/build.sh` (Maven is not installed here).

**Spec:** `docs/superpowers/specs/2026-12-16-csv-employee-names-design.md`

## Global Constraints

- Java 17 source/target; build and test with `cd app && ./build.sh test`.
- Keep every `BST` interface signature unchanged.
- Keep iterative `insert`/`search`/`min`/`max`, single-path `delete`, edge-based `height()` (`-1` empty, `0` single node), and preorder shape-preserving rebuild.
- BST ordering and employee equality/hashCode are keyed on `id` only.
- CSV format: header `id,name`; rows in preorder; default file `data/employees.csv`.
- Keep package declarations and Javadocs; add no new dependencies.

## Review Focus

- **Blank name at insert** — must be rejected, never stored. Test: `blankNameRejected` in Task 4.
- **Name containing a comma or quote** — must round-trip through CSV without corrupting columns. Test: `nameWithCommaAndQuoteRoundTrips` in Task 3.
- **Duplicate ID with a different name** — must return false and keep the original name. Test: `duplicateIdKeepsOriginalName` in Task 4.
- **Missing or empty CSV file** — load returns an empty list, no exception. Test: `loadMissingFileReturnsEmpty` in Task 3.
- **Legacy `id`-only CSV rows** — load must accept them with a blank name. Test: `loadSkipsLegacyIdOnlyRows` in Task 3.

---

### Task 1: Employee gains a name

**Files:**
- Modify: `app/src/main/java/com/employee/bst/model/Employee.java`
- Create: `app/src/test/java/com/employee/bst/EmployeeTest.java`

**Interfaces:**
- Consumes: existing `Employee(int id)` callers across the codebase.
- Produces: `Employee(int id, String name)`, `String getName()`; `Employee(int id)` retained with blank name `""`; `toString()` renders `Employee{id=7, name='Ada'}` (omit the `, name=''` part when blank); `equals`/`hashCode` keyed on `id` only.

- [ ] **Step 1: Write the failing tests**

```java
@Test void twoArgConstructorStoresName() {
    Employee e = new Employee(7, "Ada");
    assertEquals(7, e.getId());
    assertEquals("Ada", e.getName());
}
@Test void oneArgConstructorHasBlankName() { assertEquals("", new Employee(7).getName()); }
@Test void nullNameRejected() { assertThrows(NullPointerException.class, () -> new Employee(7, null)); }
@Test void toStringShowsName() {
    assertEquals("Employee{id=7, name='Ada'}", new Employee(7, "Ada").toString());
}
@Test void equalityIsByIdOnly() {
    assertEquals(new Employee(7, "Ada"), new Employee(7, "Grace"));
    assertEquals(new Employee(7, "Ada").hashCode(), new Employee(7, "Grace").hashCode());
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: compile failure — `getName()` missing and `Employee(int, String)` missing.

- [ ] **Step 3: Implement the model**

Add `private final String name`. `Employee(int id)` delegates to `Employee(int id, "")`. Two-arg constructor uses `Objects.requireNonNull(name, "Name cannot be null")`. Add `getName()`, update Javadoc and `toString()`. Leave `equals`/`hashCode` on `id`.

- [ ] **Step 4: Run tests to verify they pass**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: all tests pass (existing tests still use `Employee(int)`).

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/employee/bst/model/Employee.java app/src/test/java/com/employee/bst/EmployeeTest.java
git commit -m "feat: add employee name to model"
```

### Task 2: BSTImpl exports and imports employees in preorder

**Files:**
- Modify: `app/src/main/java/com/employee/bst/datastructure/BSTImpl.java`
- Modify: `app/src/test/java/com/employee/bst/BSTTest.java`

**Interfaces:**
- Consumes: `Employee.getName()`, `BST` interface methods (unchanged).
- Produces: `List<Employee> getAllEmployees()`, `void buildFromEmployees(List<Employee>)`. Remove `getAllIds()` and `buildFromIds(List<Integer>)`.

- [ ] **Step 1: Write the failing tests** (in `BSTTest.PersistenceHelpers`; replace the two old ID-based tests there)

```java
@Test void getAllEmployeesIsPreorderWithNames() {
    bst.insert(new Employee(10, "Root"));
    bst.insert(new Employee(5, "Left"));
    bst.insert(new Employee(15, "Right"));
    List<Employee> employees = ((BSTImpl) bst).getAllEmployees();
    assertEquals(List.of(10, 5, 15), employees.stream().map(Employee::getId).toList());
    assertEquals(List.of("Root", "Left", "Right"),
        employees.stream().map(Employee::getName).toList());
}
@Test void buildFromEmployeesRestoresNamesAndShape() {
    bst.insert(new Employee(10, "Root"));
    bst.insert(new Employee(5, "Left"));
    bst.insert(new Employee(15, "Right"));
    bst.insert(new Employee(3, "LeftLeft"));
    BSTImpl original = (BSTImpl) bst;
    BSTImpl reloaded = new BSTImpl();
    reloaded.buildFromEmployees(original.getAllEmployees());
    assertEquals(4, reloaded.size());
    assertEquals(original.height(), reloaded.height());
    assertEquals(List.of("Root", "Left", "LeftLeft", "Right"),
        reloaded.preorderTraversal().stream().map(Employee::getName).toList());
    assertEquals("LeftLeft", reloaded.search(3).getName());
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: compile failure — `getAllEmployees` / `buildFromEmployees` missing.

- [ ] **Step 3: Replace the ID-based helpers**

Rename `collectIdsPreorder` to `collectEmployeesPreorder(Node, List<Employee>)` adding the node's `Employee` itself. Replace `getAllIds()` with `getAllEmployees()` and `buildFromIds(List<Integer>)` with `buildFromEmployees(List<Employee>)`, keeping `clear()` followed by `insert(employee)`. Update Javadocs to say preorder preserves names and shape.

- [ ] **Step 4: Run tests to verify they pass**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: all tests pass.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/employee/bst/datastructure/BSTImpl.java app/src/test/java/com/employee/bst/BSTTest.java
git commit -m "feat: export and rebuild employees, not IDs"
```

### Task 3: CSV-only persistence contract

**Files:**
- Modify: `app/src/main/java/com/employee/bst/persistence/Storage.java`
- Modify: `app/src/main/java/com/employee/bst/persistence/CsvStorage.java`
- Delete: `app/src/main/java/com/employee/bst/persistence/JsonStorage.java`
- Modify: `app/src/main/java/com/employee/bst/service/EmployeeService.java` (save/load only)
- Modify: `app/src/main/java/com/employee/bst/Main.java` (`createStorage` only)
- Modify: `app/pom.xml`, `app/build.sh`
- Delete: `app/deps/jackson-*.jar`, `app/data/employees.json`
- Create: `app/src/test/java/com/employee/bst/CsvStorageTest.java`
- Modify: `app/src/test/java/com/employee/bst/EmployeeServiceTest.java` (remove JSON tests; adapt CSV ones)

**Interfaces:**
- Consumes: `BSTImpl.getAllEmployees()`, `BSTImpl.buildFromEmployees(List<Employee>)`.
- Produces: `Storage.save(List<Employee>, File)`, `Storage.load(File): List<Employee>`. Keep `Format` enum and `getFormat()` until Task 4.

- [ ] **Step 1: Write the failing tests** in `CsvStorageTest.java`

```java
@TempDir Path tempDir;
private final Storage storage = new CsvStorage();

@Test void saveWritesIdNameHeaderAndPreorderRows() throws IOException {
    File file = tempDir.resolve("employees.csv").toFile();
    storage.save(List.of(new Employee(10, "Root"), new Employee(5, "Left")), file);
    assertEquals(List.of("id,name", "10,Root", "5,Left"),
        Files.readAllLines(file.toPath()));
}
@Test void loadRestoresNamesAndOrder() throws IOException {
    File file = tempDir.resolve("employees.csv").toFile();
    storage.save(List.of(new Employee(10, "Root"), new Employee(5, "Left")), file);
    List<Employee> loaded = storage.load(file);
    assertEquals(List.of(10, 5), loaded.stream().map(Employee::getId).toList());
    assertEquals(List.of("Root", "Left"), loaded.stream().map(Employee::getName).toList());
}
@Test void loadMissingFileReturnsEmpty() throws IOException {
    assertTrue(storage.load(tempDir.resolve("none.csv").toFile()).isEmpty());
}
@Test void loadSkipsLegacyIdOnlyRows() throws IOException {
    File file = tempDir.resolve("employees.csv").toFile();
    Files.writeString(file.toPath(), "id\n10\n20\n");
    List<Employee> loaded = storage.load(file);
    assertEquals(List.of(10, 20), loaded.stream().map(Employee::getId).toList());
    assertEquals("", loaded.get(0).getName());
}
@Test void nameWithCommaAndQuoteRoundTrips() throws IOException {
    File file = tempDir.resolve("employees.csv").toFile();
    storage.save(List.of(new Employee(1, "Doe, Jane"), new Employee(2, "O\"Neil")), file);
    List<Employee> loaded = storage.load(file);
    assertEquals(List.of("Doe, Jane", "O\"Neil"),
        loaded.stream().map(Employee::getName).toList());
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: compile failure — `save(List<Employee>, File)` does not exist.

- [ ] **Step 3: Change the storage contract and implementation**

In `Storage`, change `save` to take `List<Employee>` and `load` to return `List<Employee>`; update Javadocs. In `CsvStorage`, write header `id,name` and one row per employee; on load skip row 0, parse `row[0]` as int, take `row[1]` when present else `""`, skip malformed rows, return empty when the file is missing. Delete `JsonStorage.java`.

- [ ] **Step 4: Update callers so the project compiles**

`EmployeeService.save()` passes `bst.getAllEmployees()`; `load()` calls `bst.buildFromEmployees(loaded)`. `Main.createStorage` returns `new CsvStorage()` for every case.

- [ ] **Step 5: Remove Jackson from the build and data files**

Remove Jackson dependencies from `pom.xml`, Jackson downloads from `build.sh`, bundled Jackson jars, and `data/employees.json`.

- [ ] **Step 6: Adapt EmployeeServiceTest**

Remove the `JsonPersistence` nested class and adapt the CSV persistence tests to names.

- [ ] **Step 7: Run tests to verify they pass**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: all tests pass.

- [ ] **Step 8: Commit**

```bash
git add -A
git commit -m "feat: persist employees as CSV only"
```

### Task 4: Service, CLI, and menu surface

**Files:**
- Modify: `app/src/main/java/com/employee/bst/service/EmployeeService.java`
- Modify: `app/src/main/java/com/employee/bst/persistence/Storage.java`
- Modify: `app/src/main/java/com/employee/bst/Main.java`
- Modify: `app/src/main/java/com/employee/bst/ui/Menu.java`
- Modify: `app/src/test/java/com/employee/bst/EmployeeServiceTest.java`

**Interfaces:**
- Consumes: `Storage.save/load` from Task 3.
- Produces: `EmployeeService.insertEmployee(int id, String name)` (blank name throws `IllegalArgumentException`); `EmployeeService(File dataFile)`; no `Format` enum or format-switching methods anywhere.

- [ ] **Step 1: Write the failing tests** in `EmployeeServiceTest`

```java
@Test void insertWithNameStoresName() {
    assertTrue(service.insertEmployee(101, "Ada"));
    assertEquals("Ada", service.searchEmployee(101).getName());
}
@Test void blankNameRejected() {
    assertThrows(IllegalArgumentException.class, () -> service.insertEmployee(1, "  "));
    assertEquals(0, service.getCount());
}
@Test void duplicateIdKeepsOriginalName() {
    assertTrue(service.insertEmployee(1, "Ada"));
    assertFalse(service.insertEmployee(1, "Grace"));
    assertEquals("Ada", service.searchEmployee(1).getName());
}
@Test void saveLoadPreservesNamesAndShape() throws IOException {
    EmployeeService saver = new EmployeeService(csvFile);
    saver.insertEmployee(50, "Root");
    saver.insertEmployee(30, "Left");
    saver.insertEmployee(70, "Right");
    saver.insertEmployee(20, "LeftLeft");
    saver.save();
    EmployeeService loaded = new EmployeeService(csvFile);
    loaded.load();
    assertEquals(4, loaded.getCount());
    assertEquals(List.of("Root", "Left", "LeftLeft", "Right"),
        loaded.getPreorder().stream().map(Employee::getName).toList());
    assertEquals(2, loaded.getHeight());
}
```

Also delete the `FormatSwitching` nested class and remove all `Storage.Format` / `getCurrentFormat` references from the test file.

- [ ] **Step 2: Run tests to verify they fail**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: compile failure — `insertEmployee(int, String)` and `EmployeeService(File)` missing.

- [ ] **Step 3: Update service and storage contract**

Add `insertEmployee(int id, String name)` validating `id > 0` and `!name.isBlank()`; keep `insertEmployee(int)` delegating with `""`. Remove `storage`/`currentFormat` switching state and the related methods; default file `new File("data/employees.csv")`; add `EmployeeService(File)` constructing `new CsvStorage()`. Remove `Format` enum and `getFormat()` from `Storage`.

- [ ] **Step 4: Update the CLI**

In `Main`, remove `-f/--format` parsing and `createStorage`; keep `-d/--file` and `-h/--help`; update help text.

- [ ] **Step 5: Update the menu**

Insert prompts ID then name via a `readNonBlankName(...)` helper that re-prompts on blank input; pass both to the service. Remove option 9 and renumber 10→9 and 11→10 (update `handleChoice` and the printed menu). Drop the "Current Format" line and the format line in statistics.

- [ ] **Step 6: Run tests to verify they pass**

Run: `cd app && ./build.sh test 2>&1 | tail -20`
Expected: all tests pass.

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat: enter names and drop format switching"
```

### Task 5: Documentation and final verification

**Files:**
- Modify: `README.md`, `app/README.md`

**Interfaces:** none — documentation only.

- [ ] **Step 1: Update both READMEs**

Remove all JSON references and the `--format` flag; document `id,name` CSV with preorder rows; update the menu reference to the renumbered options; state that insert asks ID then name; rename the complexity-table row `getAllIds` → `getAllEmployees`; update test counts to the actual final number.

- [ ] **Step 2: Verify the full suite**

Run: `cd app && ./build.sh test`
Expected: `tests failed = 0`, `tests successful = <final count>`.

- [ ] **Step 3: Commit**

```bash
git add README.md app/README.md
git commit -m "docs: describe CSV-only persistence and employee names"
```
