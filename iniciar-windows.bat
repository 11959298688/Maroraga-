@echo off
cd /d "%~dp0"
where py >nul 2>nul
if errorlevel 1 (
  python multiplatform\server.py %*
) else (
  py -3 multiplatform\server.py %*
)
pause
