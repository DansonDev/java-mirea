@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
if not exist out mkdir out
type nul > out/sources.txt
for /r src %%f in (*.java) do (
    set "source=%%f"
    echo "!source:\=/!">>out/sources.txt
)
javac -encoding UTF-8 -d out @out/sources.txt
set "compile_status=%errorlevel%"
del out\sources.txt
if not "%compile_status%"=="0" exit /b %compile_status%
java -cp out ru.edu.pr08.SelfCheck %*
