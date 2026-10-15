#!/usr/bin/env bash
set -e
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out ru.edu.pr01.SelfCheck
java -cp out ru.edu.pr01.AdditionalChecks
