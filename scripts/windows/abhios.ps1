#Requires -Version 5.1
<#
.SYNOPSIS
  Single entrypoint: start or stop AbhiOS in the same PowerShell window.

.EXAMPLE
  .\scripts\windows\abhios.ps1 start
  .\scripts\windows\abhios.ps1 stop

.EXAMPLE
  .\scripts\windows\abhios.ps1 start -Stay
#>
[CmdletBinding()]
param(
  [Parameter(Position = 0)]
  [ValidateSet("start", "stop")]
  [string]$Command = "start",

  [switch]$Postgres,
  [switch]$SkipBuild,
  [switch]$SkipInstall,
  [switch]$Wait,
  [switch]$Stay,
  [int]$WaitSeconds = 90
)

$here = $PSScriptRoot
switch ($Command) {
  "start" {
    $argsMap = @{
      Postgres     = $Postgres
      SkipBuild    = $SkipBuild
      SkipInstall  = $SkipInstall
      Wait         = $Wait
      Stay         = $Stay
      WaitSeconds  = $WaitSeconds
    }
    & (Join-Path $here "start.ps1") @argsMap
  }
  "stop" {
    if ($Postgres) {
      & (Join-Path $here "stop.ps1") -Postgres
    }
    else {
      & (Join-Path $here "stop.ps1")
    }
  }
}
