@echo off
REM ===================================
REM Restore Secret Files After Git Push
REM ===================================

echo [RESTORE] Restoring secret configuration files...

if not exist "secrets-backup" (
    echo [ERROR] Backup folder not found!
    echo Please run backup-secrets.bat first.
    pause
    exit /b 1
)

REM Restore Backend application.properties
echo [RESTORE] Backend application.properties...
copy "secrets-backup\application.properties.backup" "backend\src\main\resources\application.properties" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Backend config restored
) else (
    echo [SKIP] Backend backup not found
)

REM Restore ML Service .env
echo [RESTORE] ML Service .env...
copy "secrets-backup\.env.backup" "ml_recommendation_service\.env" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] ML Service config restored
) else (
    echo [SKIP] ML Service backup not found
)

REM Restore Frontend .env.local
echo [RESTORE] Frontend .env.local...
copy "secrets-backup\.env.local.backup" "frontend_web\ecommerce-frontend\.env.local" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Frontend config restored
) else (
    echo [SKIP] Frontend backup not found
)

echo.
echo [SUCCESS] Restore completed!
echo Your local development environment is ready.
echo.
pause
