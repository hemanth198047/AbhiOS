#Requires -Version 5.1
<#
.SYNOPSIS
  Start AbhiOS backend + frontend on Windows.

.DESCRIPTION
  Checks Java/npm, optionally starts Postgres via Docker Compose, installs
  frontend packages when missing, launches backend (:8080) and frontend (:5173),
  and waits until both are healthy.

  Default database is H2 (backend\data) — Docker not required.

.PARAMETER Postgres
  Start docker compose db and run backend with SPRING_PROFILES_ACTIVE=postgres.

.PARAMETER SkipInstall
  Skip npm install even if node_modules is missing.

.PARAMETER WaitSeconds
  How long to wait for health checks (default 90).

.EXAMPLE
  .\scripts\windows\start.ps1

.EXAMPLE
  .\scripts\windows\start.ps1 -Postgres
#>
[CmdletBinding()]
param(
  [switch]$Postgres,
  [switch]$SkipInstall,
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
  $deadline = (Get-Date).AddSeconds($WaitSeconds)
  while ((Get-Date) -lt $deadline) {
    try {
      $resp = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 2
      if ($resp.StatusCode -ge 200 -and $resp.StatusCode -lt 500) {
        Write-Abhios "$Label is up ($Url)"
        return
      }
    }
    catch {
      Start-Sleep -Seconds 1
    }
  }
  throw "$Label did not become ready within ${WaitSeconds}s — see logs in $LogDir"
}

function Start-LoggedProcess {
  param(
    [Parameter(Mandatory = $true)][string]$WorkingDirectory,
    [Parameter(Mandatory = $true)][string]$FilePath,
    [Parameter(Mandatory = $true)][string[]]$ArgumentList,
    [Parameter(Mandatory = $true)][string]$LogPath,
    [hashtable]$Environment = @{}
  )

  # cmd.exe redirection keeps Gradle/npm child output in one log file
  $argLine = ($ArgumentList | ForEach-Object {
      if ($_ -match '\s') { '"' + ($_ -replace '"', '\"') + '"' } else { $_ }
    }) -join ' '
  $cmd = "cd /d `"$WorkingDirectory`" && `"$FilePath`" $argLine > `"$LogPath`" 2>&1"

  $startInfo = @{
    FilePath               = "cmd.exe"
    ArgumentList           = @("/c", $cmd)
    WorkingDirectory       = $WorkingDirectory
    WindowStyle            = "Hidden"
    PassThru               = $true
  }

  # Apply env for this process tree via a wrapper when needed
  foreach ($key in $Environment.Keys) {
    Set-Item -Path "Env:$key" -Value $Environment[$key]
  }

  return Start-Process @startInfo
}

New-Item -ItemType Directory -Force -Path $RunDir, $LogDir, (Join-Path $Root "backend\data") | Out-Null

# —— Prerequisites ——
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

# —— Optional Postgres ——
$backendEnv = @{}
if ($Postgres) {
  if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker is required for -Postgres."
  }
  Write-Abhios "Starting Postgres (docker compose)…"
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

  Write-Abhios "Waiting for Postgres on localhost:5432…"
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

# —— Frontend deps ——
$nodeModules = Join-Path $Root "frontend\node_modules"
if (-not $SkipInstall) {
  if (-not (Test-Path $nodeModules)) {
    Write-Abhios "Installing frontend dependencies (npm install)…"
    Push-Location (Join-Path $Root "frontend")
    try {
      & npm install
      if ($LASTEXITCODE -ne 0) { throw "npm install failed" }
    }
    finally {
      Pop-Location
    }
  }
  else {
    Write-Abhios "Frontend node_modules present — skipping npm install"
  }
}

# —— Start backend ——
if (Test-PidRunning $BackendPidFile) {
  Write-Abhios "Backend already running (pid $(Get-Content $BackendPidFile -TotalCount 1))"
}
else {
  Write-Abhios "Starting backend on :8080…"
  if (Test-Path $BackendLog) { Remove-Item $BackendLog -Force -ErrorAction SilentlyContinue }
  $backendProc = Start-LoggedProcess `
    -WorkingDirectory (Join-Path $Root "backend") `
    -FilePath ".\gradlew.bat" `
    -ArgumentList @("bootRun", "--no-daemon") `
    -LogPath $BackendLog `
    -Environment $backendEnv
  Set-Content -Path $BackendPidFile -Value $backendProc.Id -Encoding ascii
}

# —— Start frontend ——
if (Test-PidRunning $FrontendPidFile) {
  Write-Abhios "Frontend already running (pid $(Get-Content $FrontendPidFile -TotalCount 1))"
}
else {
  Write-Abhios "Starting frontend on :5173…"
  if (Test-Path $FrontendLog) { Remove-Item $FrontendLog -Force -ErrorAction SilentlyContinue }
  $frontendProc = Start-LoggedProcess `
    -WorkingDirectory (Join-Path $Root "frontend") `
    -FilePath "npm.cmd" `
    -ArgumentList @("run", "dev", "--", "--host", "127.0.0.1", "--port", "5173") `
    -LogPath $FrontendLog
  Set-Content -Path $FrontendPidFile -Value $frontendProc.Id -Encoding ascii
}

Wait-Http -Url "http://127.0.0.1:8080/actuator/health" -Label "Backend"
Wait-Http -Url "http://127.0.0.1:5173" -Label "Frontend"

Write-Host ""
Write-Host "AbhiOS is running."
Write-Host ""
Write-Host "  App       http://localhost:5173"
Write-Host "  API       http://localhost:8080"
Write-Host "  Health    http://localhost:8080/actuator/health"
Write-Host ""
Write-Host "  Logs      $LogDir"
Write-Host "  PIDs      $RunDir"
Write-Host ""
Write-Host "Stop with:  .\scripts\windows\stop.ps1"
if ($Postgres) {
  Write-Host "            .\scripts\windows\stop.ps1 -Postgres"
}
Write-Host ""
