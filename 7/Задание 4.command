#!/bin/bash
cd -- "$(dirname -- "$0")/starter_project" || exit 1
bash run_selfcheck.sh --task4
status_code=$?
if [ -t 0 ]; then
    printf '\nНажмите Enter, чтобы закрыть окно...'
    read -r answer
fi
exit "$status_code"
