# ============================================================
#  build_report.ps1
#  PowerShell build script for the project report.
#  Run from the report\ directory:
#      .\build_report.ps1
# ============================================================

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "`n=== Step 1: Generate diagrams ===" -ForegroundColor Cyan
python diagrams\generate_all.py
if ($LASTEXITCODE -ne 0) { throw "Diagram generation failed." }

Write-Host "`n=== Step 2: LaTeX pass 1 ===" -ForegroundColor Cyan
pdflatex -interaction=nonstopmode -output-directory=. main.tex
if ($LASTEXITCODE -ne 0) { throw "pdflatex pass 1 failed." }

Write-Host "`n=== Step 3: LaTeX pass 2 (TOC + refs) ===" -ForegroundColor Cyan
pdflatex -interaction=nonstopmode -output-directory=. main.tex
if ($LASTEXITCODE -ne 0) { throw "pdflatex pass 2 failed." }

Write-Host "`n=== Done!  Output: report\main.pdf ===" -ForegroundColor Green
