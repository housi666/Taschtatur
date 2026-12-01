@echo off
REM Taschtatur v0.1.1.0 - Build 7 - 2026-12-01
REM Baut die Debug-APK nach teilen\ (Doppelklick genuegt)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0Android\tools\bauen.ps1"
pause
