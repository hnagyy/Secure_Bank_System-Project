@echo off
setlocal
set SRC=src
set OUT=build
if not exist "%OUT%" mkdir "%OUT%"
javac -encoding UTF-8 -d "%OUT%" ^
  "%SRC%\coe817\project\common\BankConfig.java" ^
  "%SRC%\coe817\project\common\ProtocolMessage.java" ^
  "%SRC%\coe817\project\common\CryptoUtils.java" ^
  "%SRC%\coe817\project\common\KeyDerivation.java" ^
  "%SRC%\coe817\project\server\AccountStore.java" ^
  "%SRC%\coe817\project\server\AuditLogger.java" ^
  "%SRC%\coe817\project\server\BankServerUI.java" ^
  "%SRC%\coe817\project\server\ClientSessionHandler.java" ^
  "%SRC%\coe817\project\server\BankServer.java" ^
  "%SRC%\coe817\project\client\ClientUI.java" ^
  "%SRC%\coe817\project\client\ATMClient.java" ^
  "%SRC%\coe817\project\client\ATMClientUI.java" ^
  "%SRC%\coe817\project\client\ConsoleDemo.java" ^
  "%SRC%\coe817\project\tools\ScreenshotCapture.java"
if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%
echo Build OK. Run: run_server.bat and run_atm.bat
