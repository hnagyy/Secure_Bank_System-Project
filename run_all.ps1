# COE817 Secure Banking Project - Run all (build, server, 3 ATMs)
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

# Build
& .\build.bat
if ($LASTEXITCODE -ne 0) {
    Write-Error "Build failed. Fix errors and try again."
    exit $LASTEXITCODE
}

# Start bank server in new window
Start-Process -FilePath "javaw" -ArgumentList "-cp", "build", "coe817.project.server.BankServer" -WorkingDirectory $PWD
Start-Sleep -Seconds 3

# Start three ATM clients in separate windows (short pause between each reduces Windows DWM repaint glitches)
Start-Process -FilePath "javaw" -ArgumentList "-cp", "build", "coe817.project.client.ATMClientUI", "localhost", "9888", "ATM1" -WorkingDirectory $PWD
Start-Sleep -Milliseconds 600
Start-Process -FilePath "javaw" -ArgumentList "-cp", "build", "coe817.project.client.ATMClientUI", "localhost", "9888", "ATM2" -WorkingDirectory $PWD
Start-Sleep -Milliseconds 600
Start-Process -FilePath "javaw" -ArgumentList "-cp", "build", "coe817.project.client.ATMClientUI", "localhost", "9888", "ATM3" -WorkingDirectory $PWD

Write-Host "Server and 3 ATM clients started. Close each window when done."
