@echo off
rem Avvia SpazioDIEM: serve Java 8 di Oracle (con JavaFX)
cd /d "%~dp0"
if exist "%JAVA_HOME%\bin\javaw.exe" (
    start "" "%JAVA_HOME%\bin\javaw.exe" -jar SpazioDIEM.jar
) else (
    start "" javaw -jar SpazioDIEM.jar
)
