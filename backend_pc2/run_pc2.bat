@echo off
title CivicWatch Authority System - PC 2
color 0b
echo =====================================================================
echo           CIVICWATCH AUTHORITY SYSTEM (PC 2 SETUP)
echo =====================================================================
echo.

cd /d "%~dp0"

echo [1/3] Checking Python installation...
python --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Python is not installed or not in PATH!
    echo Please install Python 3.10+ from python.org and check "Add Python to PATH".
    pause
    exit /b 1
)

echo [2/3] Installing / Verifying requirements...
pip install -r requirements.txt --quiet
if %errorlevel% neq 0 (
    echo [WARN] Dependency installation had warnings, attempting to start server anyway...
)

echo [3/3] Launching CivicWatch Authority Server and Persistent Storage...
start http://localhost:8000

echo.
echo =====================================================================
echo  Authority Dashboard: http://localhost:8000
echo  Persistent DB:       complaints_store.json
echo =====================================================================
echo.
echo To connect with Android Phone across networks, run in a separate terminal:
echo       ngrok http 8000
echo Then enter the ngrok HTTPS URL on the Android App (Profile -> Authority Sync Server)
echo.

python main.py
pause
