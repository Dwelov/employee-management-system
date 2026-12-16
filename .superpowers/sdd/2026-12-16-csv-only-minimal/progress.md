# SDD ledger — plan: docs/superpowers/plans/2026-12-16-csv-only-minimal.md

Ruling: Work directly on `main` in the existing working tree, not an isolated worktree — the user explicitly wants to review and commit the changes themselves. Cost: no isolation; preserve the user's local modifications (AGENTS.md, data files, untracked docs/).
Ruling: No commits at any step — the user said "Dont commit the code, i will do it myself after the review." Cost: git-based task ranges/review packages are unavailable; completion is tracked by test runs in this ledger.
Ruling: Use this plain ledger and skip the commit-dependent task-start/task-done scripts. Cost: final review is against the working-tree diff instead of a commit range.
Pre-flight: T1 produces tests calling `getDataFile()` and `EmployeeService(Storage, File)`; T2 consumes them and keeps both signatures. No conflict. T3 consumes compiling CSV-only source; T4 is docs-only. No other shared interfaces.
Task 1: complete (tests: `cd app && ./build.sh test` → RED 52/53, `defaultUsesCsvFile` failed as expected; GREEN confirmed in Task 2).
Task 2: complete (tests: `cd app && ./build.sh test` → 53 successful, 0 failed).

