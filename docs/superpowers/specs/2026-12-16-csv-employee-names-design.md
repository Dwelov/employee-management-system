# Design: CSV-only persistence with employee names

Date: 2026-12-16

## Intent

Employees should have a name as well as an ID. When inserting, the program asks for the ID first, then the name. The BST remains keyed by ID. JSON persistence is removed completely from the program; CSV is the only storage format.

## Goals

- Insert flow prompts `ID` → `Name`; both are stored on the `Employee`.
- Search results and all three traversals display the name alongside the ID.
- Save/load uses a single file, `data/employees.csv`, with an `id,name` header.
- Reload restores names **and** the exact tree shape (preorder export/import, as already established).
- No JSON code, dependency, CLI flag, menu option, or data file remains in use.

## Non-goals

- No search-by-name, rename, or name uniqueness rule.
- No rebalancing of the BST (shape preservation, not balancing).
- No migration of the old `data/employees.json`; it is simply no longer used.
- No change to the `BST` interface method signatures.

## Constraints

- Java 17; build/test through `app/build.sh` with the bundled jars (Maven is not installed in this environment).
- Preserve package declarations, Javadocs, and the clean layer structure.
- Keep the iterative `insert`/`search`/`min`/`max`, single-path `delete`, and edge-based `height()` from the previous refactor.

## Approaches considered

- **A — Full-record CSV (chosen).** `Storage` carries `Employee` objects; `CsvStorage` writes `id,name` in preorder. Names survive reload, there is one source of truth, and the existing preorder shape-preserving rebuild keeps working. Touches every layer, but each change is small and direct.
- **B — Keep ID-only storage and bolt names on separately.** Would split one entity across two paths, risk names drifting out of sync, and lose names on rebuild-by-ID. Rejected.
- **C — Introduce an `EmployeeRecord` persistence DTO.** Preserves the old "persistence never sees the model" rule but adds a type and mapping code for no gain here, since `Employee` is a dependency-free immutable value object. Rejected.

## Design

1. **`Employee`** (`model`): add `private final String name`. Two constructors: `Employee(int id)` delegates with a blank name `""`, and `Employee(int id, String name)` rejects `null`. Add `getName()`. `toString()` renders `Employee{id=10, name='Alice'}` (omit the name when blank). `equals`/`hashCode` stay keyed on `id` only, because the BST is keyed by ID.

2. **`Storage`** (`persistence`): change to `void save(List<Employee>, File)` and `List<Employee> load(File)`. Remove the `Format` enum and `getFormat()`.

3. **`CsvStorage`**: write header `id,name`, then one preorder employee per row; OpenCSV handles quoting of commas/quotes. On load, skip the header, tolerate the legacy `id`-only header (blank name), skip malformed rows, and return an empty list when the file does not exist.

4. **`BSTImpl`**: replace `getAllIds()` / `buildFromIds(List<Integer>)` with `getAllEmployees()` / `buildFromEmployees(List<Employee>)`, still using preorder so the rebuild reproduces the exact shape. No change to the `BST` interface.

5. **`EmployeeService`**: add `insertEmployee(int id, String name)` validating a positive ID and a non-blank name; keep `insertEmployee(int)` delegating with a blank name. Drop `setStorageFormat` / `getCurrentFormat` / `getFormat`-related state. Default data file becomes `data/employees.csv`; second constructor takes a `File`.

6. **`Main`**: remove `-f/--format`; keep `-d/--file <path>` (a CSV path) and `-h/--help`; help text and examples updated.

7. **`Menu`**: insert prompts ID then name, re-prompting on a blank name; remove storage-format option 9 and renumber the remaining options (10→9, 11→10); drop the "Current Format" line; names appear automatically through `Employee.toString()`.

8. **Removals**: delete `JsonStorage.java`; remove Jackson dependencies from `pom.xml` and Jackson downloads from `build.sh`; delete the bundled Jackson jars and `data/employees.json`. Keep the legacy `id`-only `employees.csv` readable (item 3) and overwrite it with `id,name` on the next save.

9. **Tests and docs**: update `BSTTest`, `EmployeeServiceTest` (drop JSON/format-switch tests, add name round-trip and preorder-shape tests), add CSV persistence coverage; update root `README.md` and `app/README.md` (CSV-only, name field, new file format, complexity-table row renamed to `getAllEmployees`). Verify with `./build.sh test`.

## Calls made here (no further approval needed)

- Keep the convenience `Employee(int id)` constructor with a blank name so existing callers and tests continue to work.
- Preserve readability of legacy `id`-only CSV rows on load.
- Remove the `Format` enum entirely rather than leaving a one-value enum behind.
- Renumber menu options rather than leaving a gap.

## Left to the implementer

None material. Use the existing OpenCSV library; do not add new dependencies.
