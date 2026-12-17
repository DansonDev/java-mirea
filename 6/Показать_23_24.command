#!/bin/zsh
set -e
cd -- "${0:A:h}"
javac -encoding UTF-8 -d out src/ru/edu/pr03/*.java
java -cp out ru.edu.pr03.SelfCheck --interactive
