@echo off
title ATLAS GUI Launcher
cd /d "%~dp0"

if not exist "bin" mkdir bin

echo Compiling ATLAS Java source files...
javac -encoding UTF-8 -d bin src\*.java
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. Ensure JDK 17 or newer is installed and added to PATH.
    pause
    exit /b 1
)

echo Launching ATLAS Graphical Interface...
start "" javaw -cp bin AtlasGUI
exit /b 0
