@echo off
setlocal
cd /d "%~dp0" || exit /b 1
if not exist out mkdir out
(for /r src %%f in (*.java) do @echo "%%f") > out\sources.txt
javac -encoding UTF-8 -d out @out\sources.txt
set "compile_status=%errorlevel%"
del out\sources.txt
if not "%compile_status%"=="0" exit /b %compile_status%
java -cp out ru.edu.pr07.SelfCheck %*
