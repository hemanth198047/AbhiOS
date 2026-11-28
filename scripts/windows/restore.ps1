# Restore AbhiOS local H2 data from a backup directory.
param(
  [Parameter(Mandatory = $true)]
  [string]$BackupDir
)
$ErrorActionPreference = "Stop"
$Root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$DataDir = Join-Path $Root "backend\data"
$SrcData = Join-Path $BackupDir "data"

if (-not (Test-Path $SrcData)) {
  throw "[abhios] ERROR: $SrcData not found (expected backup layout)."
}

$PidFile = Join-Path $Root ".abhios\run\backend.pid"
if (Test-Path $PidFile) {
  throw "[abhios] ERROR: stop AbhiOS before restore: .\scripts\windows\stop.ps1"
}

$Safety = Join-Path $Root (".abhios\backups\pre-restore-" + (Get-Date).ToUniversalTime().ToString("yyyyMMddTHHmmssZ"))
$SafetyData = Join-Path $Safety "data"
New-Item -ItemType Directory -Force -Path $SafetyData | Out-Null
New-Item -ItemType Directory -Force -Path $DataDir | Out-Null
if (Get-ChildItem -Path $DataDir -Force -ErrorAction SilentlyContinue) {
  Copy-Item -Path (Join-Path $DataDir "*") -Destination $SafetyData -Recurse -Force
  Write-Host "[abhios] Current data copied to $Safety"
}

Get-ChildItem -Path $DataDir -Force | Remove-Item -Recurse -Force
Copy-Item -Path (Join-Path $SrcData "*") -Destination $DataDir -Recurse -Force
Write-Host "[abhios] Restored from $BackupDir into $DataDir"
Write-Host "[abhios] Start AbhiOS with .\scripts\windows\start.ps1"
