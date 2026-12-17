@echo off
setlocal
cd /d "%~dp0"
:pickdir
set "build_dir=%TEMP%\pr7-%RANDOM%-%RANDOM%"
if exist "%build_dir%" goto pickdir
mkdir "%build_dir%"
if errorlevel 1 exit /b 1
javac -encoding UTF-8 -d "%build_dir%" src\ru\edu\pr04\*.java
if errorlevel 1 (
    rmdir /s /q "%build_dir%"
    exit /b 1
)
java -cp "%build_dir%" ru.edu.pr04.SelfCheck %*
set "result=%errorlevel%"
rmdir /s /q "%build_dir%"
exit /b %result%
