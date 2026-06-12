@echo off
cd /d "%~dp0"
java -cp ".;.\lib;.\lib\*;" com.atos.batch.BatchRunListener
pause