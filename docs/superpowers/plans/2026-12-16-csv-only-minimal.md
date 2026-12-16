# Minimal JSON Removal (CSV-only) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Remove JSON storage completely so employees are persisted only to `data/employees.csv`, keeping the existing ID-only model and storage contract.

**Architecture:** The `Storage` interface keeps its `List<Integer>` contract but drops the `Format` enum and `getFormat()`. `CsvStorage` becomes the sole implementation; `EmployeeService` defaults to it and loses all format-switching state. `Main` and `Menu` drop the format flag/option, and the build drops Jackson. The repository is left uncommitted.

**Tech Stack:** Java 17, OpenCSV 5.8 (bundled jar), JUnit 5.10, `app/build.sh` (Maven is not installed here).

**Spec:** `docs/superpowers/specs/2026-12-16-csv-only-minimal-design.md`

## Global Constraints

- Java 17 source/target; build and test with `cd app && ./build.sh test`.
- Keep every `BST` interface signature and the `Employee` model unchanged.
- Keep `Storage.save(List<Integer>, File)` and `Storage.load(File)` signatures unchanged.
- CSV format stays header `id`, one ID per row, default file `data/employees.csv`.
- Keep package declarations and Javadocs; add no new dependencies.
- **Do not commit anything** — the user commits after review.

## Review Focus

- **No-args run** must use CSV, not the old JSON default. Test: `defaultUsesCsvFile` (Task 1).
- **Legacy `id`-only CSV** must still load. Test: `loadLegacyIdOnlyCsv` (Task 1); existing `saveLoadCsv`/`csvFileFormat` remain.
- **Custom `-d/--file` path** must still work with no format flag. Smoke test: `./build.sh run --help` and `./build.sh run -d /tmp/opencode/employees.csv` (Task 3).
- **Leftover Jackson reference** would break the jar-free build. Verification: grep for `jackson|JsonStorage|Format.JSON` returns nothing in compiled sources (Task 3).
- **Menu numbering after removing option 9** must include every remaining option and reject out-of-range input consistently (Task 4).

---

### Task 1: Pin the CSV-only behaviour in tests

**Files:**
- Modify: `app/src/test/java/com/employee/bst/EmployeeServiceTest.java`

**Interfaces:**
- Consumes: existing `EmployeeService()`, `EmployeeService(Storage, File)`, `CsvStorage`.
- Produces: passing test suite that no longer references `JsonStorage` or `Storage.Format`.

- [ ] **Step 1: Add the failing default-file test**

In `EmployeeServiceTest`, add a test that compiles against the current code but fails on it:

```java
@Test
@DisplayName("Default service uses the CSV file")
void defaultUsesCsvFile() {
    assertTrue(service.getDataFile().getName().endsWith(".csv"));
}
```

Also add a CSV legacy-format test:

```java
@Test
@DisplayName("Load legacy id-only CSV rows")
void loadLegacyIdOnlyCsv() throws IOException {
    Files.writeString(csvFile.toPath(), "\"id\"\n\"10\"\n\"20\"\n");
    EmployeeService csvService = new EmployeeService(new CsvStorage(), csvFile);
    csvService.load();
    assertEquals(2, csvService.getCount());
    assertEquals(List.of(10, 20),
        csvService.getInorder().stream().map(Employee::getId).toList());
}
```

- [ ] **Step 2: Delete the obsolete tests**

Remove the `JsonPersistence` and `FormatSwitching` nested classes entirely, plus the `jsonFile` field and its `setUp` line, and the `JsonStorage` and `Storage` imports. Keep CRUD, Traversals, CSV Persistence, Statistics, Clear.

- [ ] **Step 3: Run tests to verify the expected failure**

Run: `cd app && ./build.sh test 2>&1 | tail -25`
Expected: compile succeeds; `defaultUsesCsvFile` FAILS (file is `employees.json`); all other tests pass.

### Task 2: Make the source CSV-only

**Files:**
- Modify: `app/src/main/java/com/employee/bst/persistence/Storage.java`
- Modify: `app/src/main/java/com/employee/bst/persistence/CsvStorage.java`
- Delete: `app/src/main/java/com/employee/bst/persistence/JsonStorage.java`
- Modify: `app/src/main/java/com/employee/bst/service/EmployeeService.java`
- Modify: `app/src/main/java/com/employee/bst/Main.java`
- Modify: `app/src/main/java/com/employee/bst/ui/Menu.java`

**Interfaces:**
- Consumes: test expectations from Task 1.
- Produces: `Storage` with `save(List<Integer>, File)` / `load(File)` and no `Format`; `EmployeeService()` defaulting to CSV; `Main` with only `-d/--file` and `-h/--help`; `Menu` options 1-8, 9 (statistics), 10 (clear), 0 (exit).

- [ ] **Step 1: Simplify the storage contract**

In `Storage`, delete `getFormat()` and the entire `Format` enum; update the interface Javadoc to say CSV is the only format. In `CsvStorage`, delete the `getFormat()` override and update its class Javadoc if it mentions formats. Delete `JsonStorage.java`.

- [ ] **Step 2: Default the service to CSV**

In `EmployeeService`, remove the `JsonStorage` import, the `currentFormat` field, `setStorageFormat`, `getCurrentFormat`, `createStorage`, and the `Storage` import if unused. The no-arg constructor sets `storage = new CsvStorage()` and `dataFile = new File("data/employees.csv")`. Keep the `(Storage, File)` constructor unchanged; update Javadocs.

- [ ] **Step 3: Simplify the CLI**

In `Main`, remove the `-f/--format` case, the `Storage` import, `createStorage`, and the `format` variable. With a custom file, construct `new EmployeeService(new CsvStorage(), new File(dataFilePath))`; otherwise use `new EmployeeService()`. Update `printHelp()` to list only `-d/--file` and `-h/--help`, with CSV-only examples.

- [ ] **Step 4: Simplify the menu**

In `Menu`, remove the `Storage` import, option 9 ("Change Storage Format"), `handleChoice` case 9, and `handleChangeFormat()`. Renumber statistics 10→9 and clear 11→10, change the invalid-choice message to "0-9", drop the "Current Format" line (keep the "File:" part) and the "Storage Format" line in `handleStatistics()`.

- [ ] **Step 5: Run tests to verify they pass**

Run: `cd app && ./build.sh test 2>&1 | tail -25`
Expected: all tests pass, failing count 0.

### Task 3: Remove Jackson from the build and data files

**Files:**
- Modify: `app/pom.xml`
- Modify: `app/build.sh`
- Delete: `app/deps/jackson-databind-2.17.0.jar`, `app/deps/jackson-core-2.17.0.jar`, `app/deps/jackson-annotations-2.17.0.jar`
- Delete: `app/data/employees.json`

**Interfaces:**
- Consumes: compiling CSV-only source from Task 2.
- Produces: a build with no Jackson artifact on the classpath.

- [ ] **Step 1: Strip Jackson from the build**

In `pom.xml`, remove the `jackson.version` property and both Jackson dependencies. In `build.sh`, remove the `JACKSON_VERSION` variable and the three Jackson `download_dep` lines. Delete the three Jackson jars and `app/data/employees.json`.

- [ ] **Step 2: Verify a clean build and tests**

Run: `cd app && ./build.sh test 2>&1 | tail -25`
Expected: `tests failed = 0`, no "Downloading jackson" lines.

- [ ] **Step 3: Smoke-test the CLI**

Run: `cd app && ./build.sh run --help` and `cd app && printf '0\n' | ./build.sh run -d /tmp/opencode/employees.csv`.
Expected: help lists no `--format`; the app loads/saves only the CSV path.

- [ ] **Step 4: Check for leftovers**

Run: `grep -R -n -E 'jackson|JsonStorage|Format\.JSON|--format' app/src app/build.sh app/pom.xml || true`
Expected: no output from `app/src`, `app/build.sh`, or `app/pom.xml`.

### Task 4: Documentation and final verification

**Files:**
- Modify: `README.md`, `app/README.md`, `start.sh`, `AGENTS.md`

**Interfaces:** none — documentation only.

- [ ] **Step 1: Update the docs**

Remove all JSON references and the `--format` flag; describe `data/employees.csv` with the `id` header as the only format; update menu listings to the renumbered options (statistics 9, clear 10); update `start.sh` examples to CSV-only. In `AGENTS.md`, update only the stale JSON lines (overview, commands table, architecture tree, persistence details, CLI args, dependencies); leave all other content as-is.

- [ ] **Step 2: Final verification**

Run: `cd app && ./build.sh test`
Expected: `tests failed = 0`, `tests successful = <final count>`.

- [ ] **Step 3: Report, do not commit**

Report the final test count and the list of changed/deleted files. Leave all changes unstaged/uncommitted for the user's review.
