#Requires -Version 5.1
<#
.SYNOPSIS
  Build and start AbhiOS (backend + frontend) on Windows.

.DESCRIPTION
  One command for daily use - no separate setup step:
    1. Checks Java 21+ and npm
    2. Builds the backend (bootJar)
    3. Installs frontend packages when needed
    4. Starts backend (:8080) and frontend (:5173) in the background
    5. Returns THIS window's prompt so you can type stop here

  Stop later in the SAME window:
    .\scripts\windows\stop.ps1

.PARAMETER Postgres
  Start docker compose db and run backend with SPRING_PROFILES_ACTIVE=postgres.

.PARAMETER SkipBuild
  Skip backend bootJar (still starts bootRun, which compiles as needed).

.PARAMETER SkipInstall
  Skip npm install even if node_modules is missing.

.PARAMETER Wait
  Wait until health checks pass before returning the prompt (default: return immediately).

.PARAMETER WaitSeconds
  Health-check timeout when -Wait is set (default 90).

.PARAMETER Stay
  After start, wait in this window for Enter, then stop the apps (no second command).

.EXAMPLE
  .\scripts\windows\start.ps1

.EXAMPLE
  .\scripts\windows\start.ps1 -Stay

.EXAMPLE
  .\scripts\windows\start.ps1 -Postgres -Wait
#>
[CmdletBinding()]
param(
  [switch]$Postgres,
  [switch]$SkipBuild,
  [switch]$SkipInstall,
  [switch]$Wait,
  [switch]$Stay,
  [int]$WaitSeconds = 90
)

$ErrorActionPreference = "Stop"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$RunDir = Join-Path $Root ".abhios\run"
$LogDir = Join-Path $Root ".abhios\logs"
$BackendPidFile = Join-Path $RunDir "backend.pid"
$FrontendPidFile = Join-Path $RunDir "frontend.pid"
$BackendLog = Join-Path $LogDir "backend.log"
$FrontendLog = Join-Path $LogDir "frontend.log"
$StopScript = Join-Path $PSScriptRoot "stop.ps1"

function Write-Abhios([string]$Message) {
  Write-Host "[abhios] $Message"
}

function Get-JavaMajor {
  $out = cmd /c "java -version 2>&1"
  $text = if ($out -is [array]) { $out -join "`n" } else { [string]$out }
  if ($text -match '"(\d+)') { return [int]$Matches[1] }
  return 0
}

function Test-PidRunning([string]$PidFile) {
  if (-not (Test-Path $PidFile)) { return $false }
  $raw = (Get-Content $PidFile -ErrorAction SilentlyContinue | Select-Object -First 1)
  if (-not $raw) { return $false }
  $procId = 0
  if (-not [int]::TryParse("$raw", [ref]$procId)) { return $false }
  try {
    $null = Get-Process -Id $procId -ErrorAction Stop
    return $true
  }
  catch {
    return $false
  }
}

function Wait-Http([string]$Url, [string]$Label) {
  Write-Abhios "Waiting for $Label (up to ${WaitSeconds}s)..."
  $deadline = (Get-Date).AddSeconds($WaitSeconds)
  $tick = 0
  while ((Get-Date) -lt $deadline) {
    try {
      $resp = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 2
      if ($resp.StatusCode -ge 200 -and $resp.StatusCode -lt 500) {
        Write-Abhios "$Label is up ($Url)"
        return
      }
    }
    catch { }
    Start-Sleep -Seconds 1
    $tick++
    if (($tick % 10) -eq 0) {
      Write-Abhios ("Still waiting for {0}... ({1}s)" -f $Label, $tick)
    }
  }
  throw ("{0} did not become ready within {1}s - see logs in {2}" -f $Label, $WaitSeconds, $LogDir)
}

function Start-LoggedProcess {
  param(
    [Parameter(Mandatory = $true)][string]$WorkingDirectory,
    [Parameter(Mandatory = $true)][string]$FilePath,
    [Parameter(Mandatory = $true)][string[]]$ArgumentList,
    [Parameter(Mandatory = $true)][string]$LogPath,
    [hashtable]$Environment = @{}
  )

  foreach ($key in $Environment.Keys) {
    Set-Item -Path "Env:$key" -Value $Environment[$key]
  }

  $exe = $FilePath
  if ($FilePath -eq "npm.cmd") {
    $npm = Get-Command npm.cmd -ErrorAction SilentlyContinue
    if (-not $npm) { $npm = Get-Command npm -ErrorAction Stop }
    $exe = $npm.Source
  }
  elseif (($FilePath -eq ".\gradlew.bat") -or ($FilePath -eq "gradlew.bat")) {
    $exe = Join-Path $WorkingDirectory "gradlew.bat"
  }

  $errLog = "$LogPath.err"
  return Start-Process `
    -FilePath $exe `
    -ArgumentList $ArgumentList `
    -WorkingDirectory $WorkingDirectory `
    -RedirectStandardOutput $LogPath `
    -RedirectStandardError $errLog `
    -WindowStyle Hidden `
    -PassThru
}

function Invoke-StopHere {
  param([switch]$WithPostgres)
  if (-not (Test-Path $StopScript)) {
    throw "Missing stop script: $StopScript"
  }
  if ($WithPostgres) {
    & $StopScript -Postgres
  }
  else {
    & $StopScript
  }
}

New-Item -ItemType Directory -Force -Path $RunDir, $LogDir, (Join-Path $Root "backend\data") | Out-Null

# Prerequisites
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
  throw "Java not found. Install Temurin/OpenJDK 21+."
}
$major = Get-JavaMajor
if ($major -lt 21) {
  throw "Java 21+ required (found major version $major)."
}
if (-not (Get-Command npm -ErrorAction SilentlyContinue)) {
  throw "npm not found. Install Node.js 22+."
}
$gradlew = Join-Path $Root "backend\gradlew.bat"
if (-not (Test-Path $gradlew)) {
  throw "Missing backend\gradlew.bat"
}

# Build backend (replaces separate setup.ps1 for day-to-day use)
if (-not $SkipBuild) {
  Write-Abhios "Building backend (bootJar)..."
  Push-Location (Join-Path $Root "backend")
  try {
    & .\gradlew.bat bootJar --no-daemon
    if ($LASTEXITCODE -ne 0) { throw "Backend build failed (exit $LASTEXITCODE)" }
  }
  finally {
    Pop-Location
  }
}
else {
  Write-Abhios "Skipping backend bootJar (-SkipBuild)"
}

# Frontend deps (always ensure packages exist; refresh when missing)
$nodeModules = Join-Path $Root "frontend\node_modules"
if (-not $SkipInstall) {
  if (-not (Test-Path $nodeModules)) {
    Write-Abhios "Installing frontend dependencies (npm install)..."
  }
  else {
    Write-Abhios "Refreshing frontend dependencies (npm install)..."
  }
  Push-Location (Join-Path $Root "frontend")
  try {
    & npm install
    if ($LASTEXITCODE -ne 0) { throw "npm install failed" }
  }
  finally {
    Pop-Location
  }
}

# Optional Postgres
$backendEnv = @{}
if ($Postgres) {
  if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker is required for -Postgres."
  }
  Write-Abhios "Starting Postgres (docker compose)..."
  Push-Location $Root
  try {
    & docker compose up -d db
    if ($LASTEXITCODE -ne 0) {
      & docker-compose up -d db
      if ($LASTEXITCODE -ne 0) { throw "Failed to start Postgres via docker compose" }
    }
  }
  finally {
    Pop-Location
  }

  Write-Abhios "Waiting for Postgres on localhost:5432..."
  $deadline = (Get-Date).AddSeconds($WaitSeconds)
  $ready = $false
  while ((Get-Date) -lt $deadline) {
    try {
      $client = New-Object System.Net.Sockets.TcpClient
      $client.Connect("127.0.0.1", 5432)
      $client.Close()
      $ready = $true
      break
    }
    catch {
      Start-Sleep -Seconds 1
    }
  }
  if (-not $ready) { throw "Postgres did not open port 5432 in time" }
  Start-Sleep -Seconds 2
  $backendEnv["SPRING_PROFILES_ACTIVE"] = "postgres"
  $env:SPRING_PROFILES_ACTIVE = "postgres"
  Write-Abhios "Backend will use profile: postgres"
}
else {
  Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
  Write-Abhios "Using default H2 database (backend\data)"
}

# Start backend
if (Test-PidRunning $BackendPidFile) {
  Write-Abhios ("Backend already running (pid {0})" -f (Get-Content $BackendPidFile -TotalCount 1))
}
else {
  Write-Abhios "Starting backend on :8080..."
  if (Test-Path $BackendLog) { Remove-Item $BackendLog -Force -ErrorAction SilentlyContinue }
  if (Test-Path "$BackendLog.err") { Remove-Item "$BackendLog.err" -Force -ErrorAction SilentlyContinue }
  $backendProc = Start-LoggedProcess `
    -WorkingDirectory (Join-Path $Root "backend") `
    -FilePath ".\gradlew.bat" `
    -ArgumentList @("bootRun", "--no-daemon") `
    -LogPath $BackendLog `
    -Environment $backendEnv
  Set-Content -Path $BackendPidFile -Value $backendProc.Id -Encoding ascii
}

# Start frontend
if (Test-PidRunning $FrontendPidFile) {
  Write-Abhios ("Frontend already running (pid {0})" -f (Get-Content $FrontendPidFile -TotalCount 1))
}
else {
  Write-Abhios "Starting frontend on :5173..."
  if (Test-Path $FrontendLog) { Remove-Item $FrontendLog -Force -ErrorAction SilentlyContinue }
  if (Test-Path "$FrontendLog.err") { Remove-Item "$FrontendLog.err" -Force -ErrorAction SilentlyContinue }
  $frontendProc = Start-LoggedProcess `
    -WorkingDirectory (Join-Path $Root "frontend") `
    -FilePath "npm.cmd" `
    -ArgumentList @("run", "dev", "--", "--host", "127.0.0.1", "--port", "5173") `
    -LogPath $FrontendLog
  Set-Content -Path $FrontendPidFile -Value $frontendProc.Id -Encoding ascii
}

if ($Wait) {
  Wait-Http -Url "http://127.0.0.1:8080/actuator/health" -Label "Backend"
  Wait-Http -Url "http://127.0.0.1:5173" -Label "Frontend"
}
else {
  Write-Abhios "Apps are starting in the background (prompt is free now)."
  Write-Abhios "Give them ~20-40s, then open http://localhost:5173"
}

Write-Host ""
Write-Host "AbhiOS launched."
Write-Host ""
Write-Host "  App       http://localhost:5173"
Write-Host "  API       http://localhost:8080"
Write-Host "  Pomodoro  http://localhost:5173/pomodoro"
Write-Host "  Logs      $LogDir"
Write-Host ""

if ($Stay) {
  Write-Host "This window is waiting. Press Enter to STOP AbhiOS."
  Write-Host "(Or press Ctrl+C to leave the apps running and exit the script.)"
  Write-Host ""
  try {
    $null = Read-Host "STOP"
  }
  catch {
    Write-Abhios "Interrupted - apps left running. Stop later with: .\scripts\windows\stop.ps1"
    return
  }
  Write-Abhios "Stopping from this same window..."
  Invoke-StopHere -WithPostgres:$Postgres
  return
}

Write-Host "Stop in THIS same window (no new window needed):"
Write-Host "  .\scripts\windows\stop.ps1"
if ($Postgres) {
  Write-Host "  .\scripts\windows\stop.ps1 -Postgres"
}
Write-Host ""
Write-Host "Or start with -Stay to stop by pressing Enter in this window."
Write-Host ""
