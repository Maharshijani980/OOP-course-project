

@echo off
REM Parking Lot Management System - Compile and Run Script
REM For Windows

echo ==========================================
echo   PARKING LOT MANAGEMENT SYSTEM
echo   Compilation and Execution Script
echo ==========================================
echo.

REM Check if Java is installed
echo [1/4] Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH!
    echo Please install JDK 8 or higher.
    pause
    exit /b 1
)
echo Java found!
echo.

REM Check if lib folder exists
echo [2/4] Checking libraries...
if not exist "lib" (
    echo ERROR: lib folder not found!
    echo Please create a lib folder and add required JAR files:
    echo   - sqlite-jdbc-*.jar
    echo   - core-*.jar
    echo   - javase-*.jar
    pause
    exit /b 1
)

if not exist "lib\*.jar" (
    echo ERROR: No JAR files found in lib folder!
    echo Please download required libraries and place in lib folder.
    pause
    exit /b 1
)
echo Libraries found!
echo.

REM Compile
echo [3/4] Compiling source files...
javac -cp ".;lib\*" -d . Main.java backend\model\*.java backend\service\*.java backend\database\*.java backend\util\*.java frontend\ui\*.java

if %errorlevel% neq 0 (
    echo ERROR: Compilation failed!
    echo Please check the error messages above.
    pause
    exit /b 1
)
echo Compilation successful!
echo.

REM Run
echo [4/4] Starting application...
echo.
echo ==========================================
echo   Application is starting...
echo   Default Login Credentials:
echo   Username: admin
echo   Password: admin123
echo ==========================================
echo.

java -cp ".;lib\*" Main

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Application terminated with errors!
    pause
    exit /b 1
)

echo.
echo Application closed successfully.
pause
