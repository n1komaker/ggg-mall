@echo off
chcp 65001 >nul
powershell -ExecutionPolicy Bypass -File "%~dp0hosts.append.ps1"
ipconfig /flushdns
pause
