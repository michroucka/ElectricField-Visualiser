@echo off
echo Building Java project...

REM Define source and bin directories
set SRC_DIR=src
set BIN_DIR=bin

REM Create bin directory if it doesn't exist
if not exist %BIN_DIR% (
    mkdir %BIN_DIR%
)

REM Compile the Java files
javac -d %BIN_DIR% %SRC_DIR%\*.java

if %errorlevel% neq 0 (
    echo Build failed.
    exit /b %errorlevel%
) else (
    echo Build successful.
)