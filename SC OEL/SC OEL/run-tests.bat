@echo off
REM Compiles the app and tests, then runs every JUnit check and prints a report.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out\main out\test

javac -d out\main src\main\java\tracker\*.java || exit /b 1
javac -d out\test -cp out\main;lib\junit-platform-console-standalone.jar src\test\java\tracker\*.java || exit /b 1

java -jar lib\junit-platform-console-standalone.jar execute --class-path out\main;out\test --scan-class-path --details=tree
