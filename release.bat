@echo off
setlocal
cd /d "%~dp0"
set "PYTHONUTF8=1"
if not "%~1"=="" (
    python -B tools\release.py %*
    exit /b
)
:menu
echo.
echo God Wand Animation ^& Camera Compat - CurseForge
echo [1] Build all JARs and preview
echo [2] Preview current JARs
echo [3] Check CurseForge token
echo [4] Build and upload Beta
echo [5] Build and upload Release
echo [6] Copy current JARs to SKlauncher
echo [0] Exit
choice /C 1234560 /N /M "Choose: "
if errorlevel 7 exit /b 0
if errorlevel 6 goto install_sklauncher
if errorlevel 5 goto upload_release
if errorlevel 4 goto upload_beta
if errorlevel 3 goto check
if errorlevel 2 goto preview
if errorlevel 1 goto build_preview
exit /b 1
:build_preview
python -B tools\release.py --build --dry-run
goto done
:preview
python -B tools\release.py --dry-run
goto done
:check
python -B tools\release.py --check-token
goto done
:upload_beta
python -B tools\release.py --build --upload --release-type beta
goto done
:upload_release
python -B tools\release.py --build --upload --release-type release
goto done
:install_sklauncher
python -B tools\release.py --install-sklauncher
:done
pause
goto menu
