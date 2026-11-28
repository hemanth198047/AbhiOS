# AbhiOS Windows setup (requires Java 21+, Node 22+)
$ErrorActionPreference = "Stop"
Write-Host "AbhiOS setup"

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
  throw "Java not found. Install Temurin/OpenJDK 21."
}

Push-Location "$PSScriptRoot\..\..\backend"
.\gradlew.bat test --no-daemon
.\gradlew.bat bootJar --no-daemon
Pop-Location

Push-Location "$PSScriptRoot\..\..\frontend"
npm install
Pop-Location

New-Item -ItemType Directory -Force -Path "$PSScriptRoot\..\..\backend\data" | Out-Null
Write-Host "Setup complete. Use start.ps1"
