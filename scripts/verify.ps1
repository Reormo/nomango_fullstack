$ErrorActionPreference = "Stop"

Write-Host "=== Noman-Go Verification ==="

Write-Host "`n[1/5] Git diff check"
git diff --check

Write-Host "`n[2/5] Backend tests"
Push-Location backend
try {
    .\gradlew.bat test
}
finally {
    Pop-Location
}

Write-Host "`n[3/5] Frontend tests"
Push-Location frontend
try {
    npm test -- --watchAll=false
}
finally {
    Pop-Location
}

Write-Host "`n[4/5] Backend build"
Push-Location backend
try {
    .\gradlew.bat build
}
finally {
    Pop-Location
}

Write-Host "`n[5/5] Frontend build"
Push-Location frontend
try {
    npm run build
}
finally {
    Pop-Location
}

Write-Host "`nVerification finished."
