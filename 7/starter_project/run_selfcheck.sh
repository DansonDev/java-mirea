#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
build_dir="$(mktemp -d "${TMPDIR:-/tmp}/pr7.XXXXXX")"
trap 'rm -rf "$build_dir"' EXIT
javac -encoding UTF-8 -d "$build_dir" src/ru/edu/pr04/*.java
main_class=ru.edu.pr04.SelfCheck
case "${1:-}" in
  --task3) main_class=ru.edu.pr04.Task3; shift ;;
  --task4) main_class=ru.edu.pr04.Task4; shift ;;
esac
java -cp "$build_dir" "$main_class" "$@"
