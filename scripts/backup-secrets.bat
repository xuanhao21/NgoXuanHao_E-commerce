@echo off
REM ===================================
REM Backup Secret Files Before Git Push
REM ===================================

echo [BACKUP] Backing up secret configuration files...

REM Create backup directory
if not exist "secrets-backup" mkdir secrets-backup

REM Backup Backend application.properties
echo [BACKUP] Backend application.properties...
copy "backend\src\main\resources\application.properties" "secrets-backup\application.properties.backup" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Backend config backed up
) else (
    echo [SKIP] Backend config not found or already backed up
)

REM Backup ML Service .env
echo [BACKUP] ML Service .env...
copy "ml_recommendation_service\.env" "secrets-backup\.env.backup" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] ML Service config backed up
) else (
    echo [SKIP] ML Service config not found or already backed up
)

REM Backup Frontend .env.local (if exists)
echo [BACKUP] Frontend .env.local...
copy "frontend_web\ecommerce-frontend\.env.local" "secrets-backup\.env.local.backup" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Frontend config backed up
) else (
    echo [SKIP] Frontend config not found
)

echo.
echo [SUCCESS] Backup completed!
echo Backup location: secrets-backup\
echo.
echo IMPORTANT: Keep this backup folder SAFE and NEVER commit it to Git!
echo.
pause
