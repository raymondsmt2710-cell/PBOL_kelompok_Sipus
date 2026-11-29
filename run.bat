@echo off
REM Kompilasi dan jalankan SIPUS (Windows) - layout Maven, tanpa Maven CLI
cd /d "%~dp0"
if not exist db.properties (
    echo db.properties belum ada. Salin dari db.properties.example lalu sesuaikan.
    pause
    exit /b 1
)
if not exist out mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
if errorlevel 1 (
    pause
    exit /b 1
)
java -cp "out;lib/*" app.Main
