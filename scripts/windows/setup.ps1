#Requires -Version 5.1
<#
.SYNOPSIS
  One-time / refresh setup for AbhiOS on Windows.

.DESCRIPTION
  Verifies Java 21+ and npm, builds the backend (test + bootJar), installs
  frontend packages, and creates local data folders.

  Run this once after cloning (or when dependencies change).
  Day-to-day: use start.ps1 instead.

.EXAMPLE
  .\scripts\windows\setup.ps1
#>
[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..\..")

function Write-Abhios([string]$Message) {
  Write-Host "[abhios] $Message"
}

function Get-JavaMajor {
  # java -version writes to stderr; under $ErrorActionPreference=Stop that becomes
  # a terminating NativeCommandError. Capture via cmd so stderr is plain text.
  $out = cmd /c "java -version 2>&1"
  $text = if ($out -is [array]) { $out -join "`n" } else { [string]$out }
  if ($text -match '"(\d+)') { return [int]$Matches[1] }
  return 0
}

Write-Abhios "AbhiOS setup (Windows)"

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
  throw "Java not found. Install Temurin/OpenJDK 21+ and ensure java is on PATH."
}
$major = Get-JavaMajor
if ($major -lt 21) {
  throw "Java 21+ required (found major version $major)."
}

if (-not (Get-Command npm -ErrorAction SilentlyContinue)) {
  throw "npm not found. Install Node.js 22+ and ensure npm is on PATH."
}

New-Item -ItemType Directory -Force -Path (Join-Path $Root "backend\data") | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $Root ".abhios\logs") | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $Root ".abhios\run") | Out-Null

$gradlew = Join-Path $Root "backend\gradlew.bat"
if (-not (Test-Path $gradlew)) {
  throw "Missing backend\gradlew.bat"
}

Write-Abhios "Building backend (tests + bootJar)..."
Push-Location (Join-Path $Root "backend")
try {
  & .\gradlew.bat test bootJar --no-daemon
  if ($LASTEXITCODE -ne 0) { throw "Gradle setup failed with exit code $LASTEXITCODE" }
}
finally {
  Pop-Location
}

Write-Abhios "Installing frontend dependencies..."
Push-Location (Join-Path $Root "frontend")
try {
  & npm install
  if ($LASTEXITCODE -ne 0) { throw "npm install failed with exit code $LASTEXITCODE" }
  & npm run build
  if ($LASTEXITCODE -ne 0) { throw "npm run build failed with exit code $LASTEXITCODE" }
}
finally {
  Pop-Location
}

Write-Abhios "Setup complete."
Write-Host ""
Write-Host "Next: start the app with:"
Write-Host "  .\scripts\windows\start.ps1"
Write-Host ""
Write-Host "Use setup.ps1 only when cloning or updating dependencies."
Write-Host "Use start.ps1 every time you want to run AbhiOS."
