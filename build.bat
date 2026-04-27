@echo off
REM Secure File Sharing System - Build Script for Windows

echo ===================================================
echo    Building Secure File Sharing System
echo ===================================================

REM Create necessary directories
echo Creating directories...
if not exist "bin" mkdir bin
if not exist "secure_storage" mkdir secure_storage
if not exist "downloads" mkdir downloads
if not exist "lib" mkdir lib

REM Check for SQLite JDBC driver
if not exist "lib\sqlite-jdbc-3.44.1.0.jar" (
    echo Please download SQLite JDBC driver manually from:
    echo https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/sqlite-jdbc-3.44.1.0.jar
    echo Place it in the lib\ directory
    pause
)

REM Compile the project
echo Compiling source files...
javac -encoding UTF-8 -d bin -cp "lib/*" src/common/*.java src/database/*.java src/server/*.java src/client/*.java src/gui/*.java

if %errorlevel% equ 0 (
    echo Compilation successful!
    echo.
    echo To run the server:
    echo   run-server.bat
    echo.
    echo To run the client:
    echo   run-client.bat
) else (
    echo Compilation failed!
    pause
    exit /b 1
)

echo ===================================================
pause
