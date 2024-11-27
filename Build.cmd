@echo off
echo Building Java project...

REM Define source, bin directories, and JAR path
set SRC_DIR=src
set BIN_DIR=bin
set LIB_DIR=lib
set JFREECHART_JAR=%LIB_DIR%\jfreechart-1.5.3.jar

REM Create bin directory if it doesn't exist
if not exist %BIN_DIR% (
    mkdir %BIN_DIR%
)

REM Compile the Java files with JAR dependency
javac -d %BIN_DIR% -cp %JFREECHART_JAR% %SRC_DIR%\*.java

if %errorlevel% neq 0 (
    echo Build failed.
    exit /b %errorlevel%
) else (
    echo Build successful.
)