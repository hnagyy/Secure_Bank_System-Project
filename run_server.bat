@echo off
if not exist build echo Run build.bat first. && exit /b 1
javaw -cp build coe817.project.server.BankServer
pause
