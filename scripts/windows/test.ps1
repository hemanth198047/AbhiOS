$ErrorActionPreference = "Stop"
$root = Resolve-Path "$PSScriptRoot\..\.."
Push-Location "$root\backend"
if (Test-Path .\mvnw.cmd) { .\mvnw.cmd test } else { mvn test }
Pop-Location
Push-Location "$root\frontend"
npm run build
Pop-Location
