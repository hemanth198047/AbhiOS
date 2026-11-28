# Backup H2 file database directory
$ErrorActionPreference = "Stop"
$root = Resolve-Path "$PSScriptRoot\..\.."
$src = Join-Path $root "backend\data"
$destRoot = Join-Path $root "backups"
New-Item -ItemType Directory -Force -Path $destRoot | Out-Null
$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$dest = Join-Path $destRoot "abhios-$stamp"
Copy-Item -Recurse -Force $src $dest
Write-Host "Backup written to $dest"
