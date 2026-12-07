@echo off
REM FinTrack Advanced - rebuild FinTrack-Advanced.jar from src (needs JDK 11+ on PATH).
REM Close FinTrack first: Windows can't replace the jar while the program is running.
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build\classes
javac --release 11 -encoding UTF-8 -cp "lib/*" -d build\classes src\app\*.java src\data\*.java src\accounting\*.java src\ui\*.java src\screens\*.java src\pages\*.java
if errorlevel 1 (
  echo.
  echo Compile failed. Check that the JDK is installed: javac -version
  pause
  exit /b 1
)
xcopy /e /i /q resources build\classes >nul
echo Main-Class: FinTrack> build\manifest.txt
echo Class-Path: lib/mysql-connector-j-8.4.0.jar lib/protobuf-java-3.25.1.jar>> build\manifest.txt
jar cfm FinTrack-Advanced.jar build\manifest.txt -C build\classes .
if errorlevel 1 (
  rmdir /s /q build
  echo.
  echo Could not write FinTrack-Advanced.jar. Close FinTrack and try again.
  pause
  exit /b 1
)
rmdir /s /q build
echo Built FinTrack-Advanced.jar