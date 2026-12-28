@echo off
REM Requires JDK 8 and Gradle 4.9 on PATH.
gradle build
if errorlevel 1 exit /b 1
echo Built JAR is in build\libs\
pause
