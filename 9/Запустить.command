#!/bin/bash
cd -- "$(dirname -- "$0")/starter_project" || exit 1
exec bash run_selfcheck.sh --interactive "$@"
