@echo off
echo ========================================
echo     Virtual Scroll Access System (VSAS)
echo           Java 21 Compatible
echo ========================================
echo.

REM Check if JAR exists
if not exist "build\libs\vsas-1.0-SNAPSHOT.jar" (
    echo Building project first...
    call gradlew.bat jar
    if %ERRORLEVEL% neq 0 (
        echo Build failed!
        pause
        exit /b 1
    )
)

echo Starting VSAS...
echo.
echo NOTE: Use the following options:
echo   1 - Login
echo   2 - Register  
echo   3 - Browse as Guest
echo   4 - Exit
echo.

REM Run the JAR file with console input
java -jar build\libs\vsas-1.0-SNAPSHOT.jar

pause
