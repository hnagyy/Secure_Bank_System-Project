@echo off
REM ============================================================
REM  capture_screenshots.bat
REM  Builds the project and runs ScreenshotCapture to generate
REM  PNG screenshots of every UI screen.
REM  Output: report\figures\screenshots\
REM
REM  Run from the Project\ directory.
REM ============================================================
setlocal
cd /d "%~dp0"

echo.
echo === Building project ===
call build.bat
if errorlevel 1 ( echo Build failed. & exit /b 1 )

echo.
echo === Capturing screenshots ===
java -cp build coe817.project.tools.ScreenshotCapture

echo.
echo === Done! Screenshots in report\figures\screenshots\ ===
endlocal
