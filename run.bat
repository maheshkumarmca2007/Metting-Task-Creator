@echo off
REM Meeting MOM Application Launcher for Windows

echo Starting Meeting MOM Application...

REM Try to use Java 17+ if available in common locations
if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot\bin\java.exe" (
    "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot\bin\java.exe" -jar target\meeting-mom-app-1.0.0.jar
    goto :end
)

REM Fall back to default java in PATH
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher from: https://adoptium.net/
    pause
    exit /b 1
)

java -jar target\meeting-mom-app-1.0.0.jar

:end
pause
