@echo off
echo ============================================
echo   Building and Launching Sid - Calculator
echo ============================================

REM Create bin directory if not exists
if not exist "bin" mkdir bin

REM Compile all Java files
echo Compiling source files...
javac -encoding UTF-8 -d bin src\com\calculator\engine\*.java src\com\calculator\model\*.java src\com\calculator\ui\components\*.java src\com\calculator\ui\*.java src\com\calculator\Main.java src\com\calculator\test\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed with error code %ERRORLEVEL%
    pause
    exit /b %ERRORLEVEL%
)

echo Compilation successful!
echo.
echo Running Sid - Calculator...
start javaw -cp bin com.calculator.Main
