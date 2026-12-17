@echo off
cd /d "%~dp0"
if not exist out mkdir out
(for %%f in (src\ru\edu\pr09\*.java) do @echo %%f) > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    exit /b 1
)
del sources.txt
java -cp out ru.edu.pr09.SelfCheck %*
