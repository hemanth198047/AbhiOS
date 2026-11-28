# AbhiOS Windows setup (requires Java 21+, Node 22+, Maven or ./backend/mvnw)
$ErrorActionPreference = "Stop"
Write-Host "AbhiOS setup"

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
  throw "Java not found. Install Temurin/OpenJDK 21."
}

Push-Location "$PSScriptRoot\..\..\backend"
if (Test-Path .\mvnw.cmd) { .\mvnw.cmd -DskipTests package } else { mvn -DskipTests package }
Pop-Location

Push-Location "$PSScriptRoot\..\..\frontend"
npm install
Pop-Location

New-Item -ItemType Directory -Force -Path "$PSScriptRoot\..\..\backend\data" | Out-Null
Write-Host "Setup complete. Use start.ps1"
