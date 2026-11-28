param(
  [Parameter(Mandatory = $true)][string]$BackupPath
)
$ErrorActionPreference = "Stop"
$root = Resolve-Path "$PSScriptRoot\..\.."
$dest = Join-Path $root "backend\data"
if (-not (Test-Path $BackupPath)) { throw "Backup path not found: $BackupPath" }
Write-Host "Restoring from $BackupPath to $dest"
Remove-Item -Recurse -Force $dest -ErrorAction SilentlyContinue
Copy-Item -Recurse -Force $BackupPath $dest
Write-Host "Restore complete. Start the backend."
