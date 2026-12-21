@echo off
set ROOT=%~dp0
java -version 2>&1 | findstr /C:"25." >nul
if errorlevel 1 (echo JDK 25 is required. & exit /b 1)
gradle --version
if errorlevel 1 (echo Gradle 9.9.4 or newer is required. & exit /b 1)
gradle -p "%ROOT%client" clean build
if errorlevel 1 exit /b 1
gradle -p "%ROOT%server" clean build
if errorlevel 1 exit /b 1
echo Client JAR: %ROOT%clientuild\libs
echo Server JAR: %ROOT%serveruild\libs
