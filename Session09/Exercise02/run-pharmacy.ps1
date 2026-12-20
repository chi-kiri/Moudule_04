$ErrorActionPreference = "Stop"
if (-not $env:DB_PASSWORD) {
    $securePassword = Read-Host "Nhap mat khau PostgreSQL" -AsSecureString
    $env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
}
Push-Location (Join-Path $PSScriptRoot "pharmacy-service")
try {
    & .\gradlew.bat bootRun
    if ($LASTEXITCODE -ne 0) { throw "Pharmacy Service khoi dong that bai." }
} finally {
    Pop-Location
}
