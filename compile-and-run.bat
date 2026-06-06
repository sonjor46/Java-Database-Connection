@echo off
setlocal
cd /d "%~dp0"

if not exist lib\h2.jar (
    echo Downloading H2 database driver...
    powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar' -OutFile 'lib\h2.jar'"
)

if not exist out mkdir out
javac -encoding UTF-8 -d out -cp lib\h2.jar src\StudentResultSystem.java
if errorlevel 1 exit /b 1

java -cp out;lib\h2.jar StudentResultSystem
pause
