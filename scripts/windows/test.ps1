$ErrorActionPreference = "Stop"
$root = Resolve-Path "$PSScriptRoot\..\.."
Push-Location "$root\backend"
.\gradlew.bat test
Pop-Location
Push-Location "$root\frontend"
npm run build
Pop-Location
