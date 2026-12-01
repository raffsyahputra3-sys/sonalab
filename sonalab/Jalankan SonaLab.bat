@echo off
rem Menjalankan SonaLab secara lokal lalu membukanya di browser.
cd /d "%~dp0"
start "" "http://localhost:5173/"
node scripts/serve.js
