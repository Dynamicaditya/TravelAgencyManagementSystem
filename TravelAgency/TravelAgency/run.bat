@echo off
REM Starts the Travel Agency web server. Run compile.bat first.
dir /b lib\mysql-connector*.jar >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: MySQL Connector jar not found in the lib folder.
    echo Download it and place it in lib\  - see README.md, Step 3.
    exit /b 1
)
java -cp "out;lib/*" Main
