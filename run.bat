@echo off
REM FinTrack - compile and run (Windows). Needs JDK 11+ on PATH and MySQL/XAMPP running.
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\app\*.java src\data\*.java src\accounting\*.java src\ui\*.java src\screens\*.java src\pages\*.java
if errorlevel 1 (
  echo.
  echo Compile failed. Check that the JDK is installed: javac -version
  pause
  exit /b 1
)
java -cp "out;lib/*;resources" FinTrack
if errorlevel 1 pause