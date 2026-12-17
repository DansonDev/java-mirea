#!/bin/bash
set -e
cd -- "$(dirname -- "$0")"
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/ru/edu/pr11/*.java
exec java -cp out ru.edu.pr11.SelfCheck "$@"
