#Requires -Version 5.1
<#
.SYNOPSIS
  Quick health check for a running AbhiOS stack.
#>
[CmdletBinding()]
param()

$ErrorActionPreference = "Continue"

try {
  $r = Invoke-RestMethod http://localhost:8080/actuator/health
  Write-Host ("Backend health: " + ($r | ConvertTo-Json -Compress))
}
catch {
  Write-Host "Backend not reachable on :8080"
  exit 1
}

try {
  $null = Invoke-WebRequest -Uri http://localhost:5173 -UseBasicParsing -TimeoutSec 3
  Write-Host "Frontend reachable on :5173"
}
catch {
  Write-Host "Frontend not reachable on :5173"
  exit 1
}
