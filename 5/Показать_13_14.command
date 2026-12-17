#!/bin/zsh
set -e
cd -- "${0:A:h}"
javac -encoding UTF-8 -d out src/ru/edu/pr02/*.java
java -cp out ru.edu.pr02.SelfCheck --interactive
