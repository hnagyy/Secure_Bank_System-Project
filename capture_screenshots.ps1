# ============================================================
#  capture_screenshots.ps1
#  Builds the project and captures PNG screenshots of every
#  UI screen using ScreenshotCapture.java.
#  Output: report\figures\screenshots\
#
#  Run from the Project\ directory:
#      .\capture_screenshots.ps1
# ============================================================
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "`n=== Building project ===" -ForegroundColor Cyan
& ".\build.bat"
if ($LASTEXITCODE -ne 0) { throw "Build failed." }

Write-Host "`n=== Capturing screenshots ===" -ForegroundColor Cyan
java -cp build coe817.project.tools.ScreenshotCapture
if ($LASTEXITCODE -ne 0) { throw "Screenshot capture failed." }

Write-Host "`n=== Done!  Screenshots saved to report\figures\screenshots\ ===" -ForegroundColor Green
