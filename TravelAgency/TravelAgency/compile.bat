@echo off
REM Compiles all Java files from the src folder into the out folder.
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\*.java
if %errorlevel% neq 0 (
    echo.
    echo COMPILATION FAILED. Read the error messages above.
    exit /b 1
)
echo Compilation successful. Now run run.bat
