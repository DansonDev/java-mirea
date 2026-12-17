#!/bin/bash
set -e
cd -- "$(dirname -- "$0")/starter_project"
./run_selfcheck.sh
export PATH="$HOME/.local/bin:$PATH"
exec mvn test
