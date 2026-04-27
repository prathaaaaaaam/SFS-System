@echo off
REM Run Secure File Sharing Server

echo Starting Secure File Sharing Server...
java -cp "bin;lib/*" server.Server
pause
