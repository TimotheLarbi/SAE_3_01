@echo off
cd /d "%~dp0"

if not exist bin mkdir bin

echo Compilation...
javac -encoding UTF-8 -d bin -cp "lib\jdom-2.0.6.jar;lib/openpdf-1.3.43.jar" metier\*.java IHM\*.java Controleur\*.java

if errorlevel 1 (
    echo Erreur de compilation
    pause
    exit /b 1
)

echo Lancement...
java -cp bin;lib/jdom-2.0.6.jar;lib/openpdf-1.3.43.jar Controleur.Controleur

if errorlevel 1 pause