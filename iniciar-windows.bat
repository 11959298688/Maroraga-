@echo off
cd /d "%~dp0"
if /I "%~1"=="--offline" goto offline
if /I "%~1"=="--manual" goto manual
where py >nul 2>nul
if errorlevel 1 (
  python multiplatform\start_local.py %*
) else (
  py -3 multiplatform\start_local.py %*
)
goto done
:offline
where py >nul 2>nul
if errorlevel 1 (
  python multiplatform\server.py --offline
) else (
  py -3 multiplatform\server.py --offline
)
goto done
:manual
where py >nul 2>nul
if errorlevel 1 (
  python multiplatform\server.py
) else (
  py -3 multiplatform\server.py
)
:done
set "MAHORAGA_EXIT=%errorlevel%"
pause
exit /b %MAHORAGA_EXIT%
