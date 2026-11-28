# Best-effort stop of AbhiOS Java/Node dev processes on common ports
$ErrorActionPreference = "SilentlyContinue"
Write-Host "Attempting to stop listeners on 8080 and 5173 (untested automation — verify manually)."
Get-NetTCPConnection -LocalPort 8080,5173 -ErrorAction SilentlyContinue |
  ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }
Write-Host "Done."
