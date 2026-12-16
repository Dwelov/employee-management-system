# Design: Minimal JSON removal (CSV-only persistence)

Date: 2026-12-16

## Intent

Remove the JSON storage option entirely. Employees continue to be stored as IDs, and `data/employees.csv` becomes the single data file. No employee-name feature is added.

## Goals

- Delete `JsonStorage.java` and `data/employees.json`.
- CSV is the only storage implementation, the default, and the only file format.
- No Jackson dependency, jar, download, or import remains.
- No JSON CLI flag, menu option, format enum, or test remains.
- Docs describe CSV only.

## Non-goals

- No employee names / `id,name` CSV (that is the separate, broader spec already in `docs/`).
- No change to the BST, `Employee`, or the ID-only `Storage` contract (`save(List<Integer>, File)` / `load(File)`).
- No migration of the old JSON data; it is deleted.

## Constraints

- Java 17; build/test with `cd app && ./build.sh test` (Maven is not installed here).
- Keep package declarations, Javadocs, and the clean layer structure.
- Do not commit anything (per AGENTS.md).

## Approaches considered

- **A — Minimal JSON removal (chosen).** Strip every JSON/format path but leave the ID-only model and storage contract untouched. Small, surgical, exactly matches the request; low regression risk.
- **B — Execute the existing `csv-employee-names` spec.** Also adds names and `id,name` CSV. Rejected for now: broader than the request and changes the data format.

## Design

1. **Delete** `app/src/main/java/com/employee/bst/persistence/JsonStorage.java` and `app/data/employees.json`.
2. **`Storage`**: remove `getFormat()` and the `Format` enum. Keep `save(List<Integer>, File)` and `load(File)` unchanged.
3. **`CsvStorage`**: remove the `getFormat()` override; everything else unchanged (header `id`, one ID per row).
4. **`EmployeeService`**: default constructor uses `new CsvStorage()` and `data/employees.csv`. Remove `currentFormat`, `setStorageFormat`, `getCurrentFormat`, `createStorage`, and the Jackson/JSON imports. Keep the `(Storage, File)` constructor for test injection.
5. **`Main`**: remove `-f/--format` parsing, `createStorage`, and the `Storage` import; keep `-d/--file` (a CSV path) and `-h/--help`. Build the custom-file service with `new CsvStorage()`. Update help text and examples.
6. **`Menu`**: remove option 9 ("Change Storage Format") and `handleChangeFormat()`; renumber 10→9 and 11→10, and the "Invalid choice" range to 0-10; drop the "Current Format" line and the "Storage Format" statistics line; remove the `Storage` import.
7. **`EmployeeServiceTest`**: delete the `JsonPersistence` and `FormatSwitching` nested classes, the `jsonFile` field/setup, and the `JsonStorage`/`Storage` imports. Keep CRUD, Traversals, CSV Persistence, Statistics, Clear.
8. **Build**: remove Jackson dependencies and `jackson.version` from `pom.xml`; remove the Jackson version var and three `download_dep` lines from `build.sh`; delete the three bundled Jackson jars in `app/deps/`.
9. **Docs**: remove JSON/`--format` references from root `README.md`, `app/README.md`, and `start.sh`; update the menu numbering. The broader `docs/superpowers/...csv-employee-names` spec/plan is left untouched (user work, describes a different future change).
10. **`AGENTS.md`**: it has local modifications; update only the stale JSON lines (overview, commands, architecture, persistence, CLI args, dependencies) and leave the rest as-is.

## Calls made here

- Keep the `(Storage, File)` service constructor so existing CSV tests can inject a storage/file without adding a new constructor.
- Remove the whole `Format` enum rather than leaving a one-value enum.
- Leave the existing names spec/plan in place; it no longer describes current behaviour but is not mine to delete.

## Left to the implementer

None material. Verify with `cd app && ./build.sh test` and report the result.
