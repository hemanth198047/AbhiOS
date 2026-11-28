#Requires -Version 5.1
<#
.SYNOPSIS
  Stop AbhiOS processes started by start.ps1.

.PARAMETER Postgres
  Also stop the docker compose db service.

.EXAMPLE
  .\scripts\windows\stop.ps1

.EXAMPLE
  .\scripts\windows\stop.ps1 -Postgres
#>
[CmdletBinding()]
param(
  [switch]$Postgres
)

$ErrorActionPreference = "Continue"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$RunDir = Join-Path $Root ".abhios\run"
$BackendPidFile = Join-Path $RunDir "backend.pid"
$FrontendPidFile = Join-Path $RunDir "frontend.pid"

function Write-Abhios([string]$Message) {
  Write-Host "[abhios] $Message"
}

function Stop-TrackedProcess([string]$Label, [string]$PidFile) {
  if (-not (Test-Path $PidFile)) {
    Write-Abhios "${Label}: no pid file"
    return
  }
  $raw = (Get-Content $PidFile -ErrorAction SilentlyContinue | Select-Object -First 1)
  if (-not $raw) {
    Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
    Write-Abhios "${Label}: empty pid file removed"
    return
  }
  $procId = 0
  if (-not [int]::TryParse("$raw", [ref]$procId)) {
    Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
    Write-Abhios "${Label}: invalid pid file removed"
    return
  }

  $proc = Get-Process -Id $procId -ErrorAction SilentlyContinue
  if (-not $proc) {
    Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
    Write-Abhios "${Label}: not running (stale pid $procId)"
    return
  }

  # Stop the process and its children (cmd -> gradle/npm -> java/node)
  try {
    $tree = Get-CimInstance Win32_Process -Filter "ProcessId=$procId" -ErrorAction SilentlyContinue
    Get-CimInstance Win32_Process -ErrorAction SilentlyContinue |
      Where-Object { $_.ParentProcessId -eq $procId -or $_.ProcessId -eq $procId } |
      ForEach-Object {
        Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue
      }
    if ($tree) {
      Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
    }
  }
  catch {
    Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
  }

  Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
  Write-Abhios "${Label}: stopped (was pid $procId)"
}

function Clear-Port([int]$Port) {
  try {
    Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue |
      ForEach-Object {
        Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue
      }
  }
  catch {
    # Fallback for environments without Get-NetTCPConnection privileges
    $lines = netstat -ano | Select-String ":$Port\s+.*LISTENING"
    foreach ($line in $lines) {
      if ($line -match '\s+(\d+)\s*$') {
        Stop-Process -Id ([int]$Matches[1]) -Force -ErrorAction SilentlyContinue
      }
    }
  }
}

Stop-TrackedProcess -Label "backend" -PidFile $BackendPidFile
Stop-TrackedProcess -Label "frontend" -PidFile $FrontendPidFile
Clear-Port -Port 8080
Clear-Port -Port 5173
Write-Abhios "Cleared listeners on ports 8080 / 5173 (best effort)"

if ($Postgres) {
  if (Get-Command docker -ErrorAction SilentlyContinue) {
    Push-Location $Root
    try {
      & docker compose stop db 2>$null
      if ($LASTEXITCODE -ne 0) {
        & docker-compose stop db 2>$null
      }
      Write-Abhios "Postgres compose service stop requested"
    }
    finally {
      Pop-Location
    }
  }
  else {
    Write-Abhios "Docker not available - skipped -Postgres stop"
  }
}

Write-Abhios "Done."
