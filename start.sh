#!/usr/bin/env bash
# Entry point: build and run the Employee Management System (BST).
# Works from any working directory; extra args are passed to the app
# (e.g. ./start.sh --format CSV).
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# The project sources live in app/. Fall back to the legacy folder name.
APP_DIR="$ROOT_DIR/app"
if [ ! -d "$APP_DIR/src" ] && [ -d "$ROOT_DIR/employee-bst-cli/src" ]; then
    APP_DIR="$ROOT_DIR/employee-bst-cli"
fi

cd "$APP_DIR"
exec bash build.sh run "$@"