# Backup AbhiOS local H2 data (stop AbhiOS first for a consistent snapshot).
$ErrorActionPreference = "Stop"
$Root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$DataDir = Join-Path $Root "backend\data"
$BackupRoot = if ($env:ABHIOS_BACKUP_DIR) { $env:ABHIOS_BACKUP_DIR } else { Join-Path $Root ".abhios\backups" }
$Stamp = (Get-Date).ToUniversalTime().ToString("yyyyMMddTHHmmssZ")
$Dest = Join-Path $BackupRoot "abhios-$Stamp"
$DestData = Join-Path $Dest "data"

New-Item -ItemType Directory -Force -Path $DestData | Out-Null
if (-not (Test-Path $DataDir)) {
  Write-Host "[abhios] No data directory at $DataDir — nothing to back up."
  exit 0
}

$PidFile = Join-Path $Root ".abhios\run\backend.pid"
if (Test-Path $PidFile) {
  Write-Host "[abhios] WARNING: backend pid file present. Prefer stop.ps1 before backup."
}

Copy-Item -Path (Join-Path $DataDir "*") -Destination $DestData -Recurse -Force
@"
createdAt=$Stamp
source=$DataDir
"@ | Set-Content -Path (Join-Path $Dest "MANIFEST.txt") -Encoding UTF8

Write-Host "[abhios] Backup written to $Dest"
Write-Output $Dest
