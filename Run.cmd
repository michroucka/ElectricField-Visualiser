@echo off
echo Running Java program...

REM Define the main class and JAR path
set MAIN_CLASS=Main
set LIB_DIR=lib
set JFREECHART_JAR=%LIB_DIR%\jfreechart-1.5.3.jar

REM Check if a parameter was passed
if "%1"=="" (
    REM Run without parameters (default route)
    java -cp bin;%JFREECHART_JAR% %MAIN_CLASS%
) else (
    REM Run with the provided parameters
    java -cp bin;%JFREECHART_JAR% %MAIN_CLASS% %*
)

if %errorlevel% neq 0 (
    echo Failed to run the program.
    exit /b %errorlevel%
) else (
    echo Program finished.
)