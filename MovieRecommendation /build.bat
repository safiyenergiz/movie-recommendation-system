@echo off
REM ============================================================
REM build.bat – Compile and package MovieRecommendation (Windows)
REM Requirements: JDK 11+ installed and on PATH
REM Usage: Double-click or run from Command Prompt
REM ============================================================

SET SRC_DIR=src\main\java
SET OUT_DIR=out
SET JAR_NAME=MovieRecommendation.jar
SET MAIN_CLASS=com.movierecommendation.gui.MainFrame

echo === Cleaning output directory ===
if exist %OUT_DIR% rmdir /s /q %OUT_DIR%
mkdir %OUT_DIR%

echo === Compiling sources ===
dir /s /b %SRC_DIR%\*.java > sources.txt
javac -d %OUT_DIR% -sourcepath %SRC_DIR% @sources.txt
if errorlevel 1 (
    echo Compilation FAILED.
    pause
    exit /b 1
)
echo Compilation successful.

echo === Creating JAR ===
echo Main-Class: %MAIN_CLASS% > manifest.txt
jar cfm %JAR_NAME% manifest.txt -C %OUT_DIR% .
echo JAR created: %JAR_NAME%

echo.
echo === To run the application ===
echo    java -jar %JAR_NAME%
echo.
echo Make sure the 'data' folder is in the SAME directory as the JAR.

del sources.txt
del manifest.txt
pause
