try {
  $r = Invoke-RestMethod http://localhost:8080/actuator/health
  Write-Host ("Backend health: " + ($r | ConvertTo-Json -Compress))
} catch {
  Write-Host "Backend not reachable on :8080"
  exit 1
}
