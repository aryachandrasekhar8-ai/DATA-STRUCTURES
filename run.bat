@echo off
setlocal
cd /d "%~dp0"
title Traffic Fine Management System
set "PORT=%~1"
if not defined PORT set "PORT=8080"

echo ==============================================================
echo   Traffic Fine Management System - build and start
echo ==============================================================

set "JAVAC="
for /f "delims=" %%J in ('where javac 2^>nul') do set "JAVAC=%%J"
if not defined JAVAC (
    echo [ERROR] Java Development Kit was not found.
    echo Install a JDK, then run this file again.
    pause
    exit /b 1
)
set "JAVA=%JAVAC:javac.exe=java.exe%"

if not exist bin mkdir bin
echo Compiling Java application...
"%JAVAC%" -encoding UTF-8 -sourcepath src -d bin src\Main.java
if errorlevel 1 (
    echo [ERROR] Compilation failed. Review the messages above.
    pause
    exit /b 1
)

echo [OK] Compilation successful.
echo Starting the Java server on http://localhost:%PORT% ...
start "Traffic Fine Management System" cmd /k ""%JAVA%" -cp bin Main %PORT%"
timeout /t 2 /nobreak >nul
start "" "http://localhost:%PORT%"
echo.
echo The application opens in your browser. Keep the server window open.
echo Close that window or press Ctrl+C there to stop the server.
echo.
pause
