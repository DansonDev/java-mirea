#!/bin/bash
cd -- "$(dirname -- "$0")/starter_project" || exit 1
if [ "$#" -eq 0 ]; then
    set -- --interactive
fi
exec bash run_selfcheck.sh "$@"
