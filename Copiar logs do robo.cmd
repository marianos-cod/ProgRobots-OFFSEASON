@echo off
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File "%~dp0tools\CopiarLog.ps1" -RevLog REV_20261204_180701.revlog
pause
