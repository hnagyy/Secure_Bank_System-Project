@echo off
if not exist build echo Run build.bat first. && exit /b 1
set ID=%~1
if "%ID%"=="" set ID=ATM1
javaw -cp build coe817.project.client.ATMClientUI localhost 9888 %ID%
pause
