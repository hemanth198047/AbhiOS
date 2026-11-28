#Requires -Version 5.1
<#
.SYNOPSIS
  Deprecated - use start.ps1 instead.

.DESCRIPTION
  Setup is now folded into start.ps1 (build + npm install + run).
  This script just forwards to start.ps1 -SkipBuild:$false so one command does everything.

.EXAMPLE
  .\scripts\windows\start.ps1
#>
[CmdletBinding()]
param(
  [switch]$Postgres,
  [switch]$Stay
)

Write-Host "[abhios] setup.ps1 is no longer needed - start.ps1 builds and runs."
Write-Host "[abhios] Forwarding to start.ps1 ..."
$start = Join-Path $PSScriptRoot "start.ps1"
$argsList = @()
if ($Postgres) { $argsList += "-Postgres" }
if ($Stay) { $argsList += "-Stay" }
& $start @argsList
