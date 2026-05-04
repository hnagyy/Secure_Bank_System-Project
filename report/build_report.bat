@echo off
REM ============================================================
REM  build_report.bat
REM  1. Generate diagram PDFs with Python
REM  2. Compile the LaTeX report (pdflatex x2 for TOC/refs)
REM  Run from the report\ directory.
REM ============================================================

setlocal
set REPORT_DIR=%~dp0
cd /d "%REPORT_DIR%"

echo.
echo === Step 1: Generate diagrams ===
python diagrams\generate_all.py
if errorlevel 1 (
    echo ERROR: diagram generation failed.
    exit /b 1
)

echo.
echo === Step 2: Compile LaTeX (pass 1) ===
pdflatex -interaction=nonstopmode -output-directory=. main.tex
if errorlevel 1 (
    echo ERROR: pdflatex pass 1 failed.
    exit /b 1
)

echo.
echo === Step 3: Compile LaTeX (pass 2 - for TOC and cross-refs) ===
pdflatex -interaction=nonstopmode -output-directory=. main.tex
if errorlevel 1 (
    echo ERROR: pdflatex pass 2 failed.
    exit /b 1
)

echo.
echo === Done! Output: report\main.pdf ===
endlocal
