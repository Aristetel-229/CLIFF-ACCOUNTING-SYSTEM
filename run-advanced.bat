@echo off
REM FinTrack Advanced - start the ready-built program (needs Java 11+ and MySQL/XAMPP running).
cd /d "%~dp0"
java -jar FinTrack-Advanced.jar
if errorlevel 1 pause
