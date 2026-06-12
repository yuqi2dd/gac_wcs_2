@echo off
setlocal
cd /d "%~dp0"

echo Sending stop signal to WcsDbArchiveJob...
java -cp ".;.\lib;.\lib\*;" com.atos.batch.ArchiveBatchStopRunner
echo Stop signal sent. Running archive loop will stop after current case.

pause
