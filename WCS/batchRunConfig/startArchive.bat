@echo off
setlocal
cd /d "%~dp0"

echo Starting WcsDbArchiveJob runner...
start "WcsDbArchiveJobRunner" java -Darchive.runner.tag=WcsDbArchiveJob -cp ".;.\lib;.\lib\*;" com.atos.batch.ArchiveBatchRunner
echo WcsDbArchiveJob runner started.

pause
