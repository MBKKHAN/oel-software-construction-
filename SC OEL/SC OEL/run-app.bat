@echo off
REM Compiles and starts the console application.
cd /d "%~dp0"
if not exist out\main mkdir out\main
javac -d out\main src\main\java\tracker\*.java || exit /b 1
java -cp out\main tracker.Main
