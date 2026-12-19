@echo off
setlocal
echo ============================================
echo   SmartPark - Compile and Run (Java Swing)
echo ============================================

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac not found in PATH. Please install JDK 8/11/17/21 and try again.
    pause
    exit /b 1
)

if not exist out mkdir out

powershell -NoProfile -Command "Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { '\"' + $_.FullName + '\"' } | Set-Content -Encoding ASCII sources.txt"
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    del sources.txt >nul 2>nul
    pause
    exit /b 1
)
del sources.txt >nul 2>nul

echo Compilation successful! Launching SmartPark...
java -cp out com.parking.Main
endlocal
