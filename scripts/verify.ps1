$ErrorActionPreference = "Stop"

function Assert-NativeSuccess([string]$Step) {
    if ($LASTEXITCODE -ne 0) {
        throw "$Step failed (exit code $LASTEXITCODE)"
    }
}

Write-Host "=== Noman-Go Verification ==="

Write-Host "`n[1/5] Git diff check"
git diff --check
Assert-NativeSuccess "unstaged diff check"
git diff --cached --check
Assert-NativeSuccess "staged diff check"

Write-Host "`n[2/5] Backend tests"
Push-Location backend
try {
    .\gradlew.bat test
    Assert-NativeSuccess "backend tests"
}
finally {
    Pop-Location
}

Write-Host "`n[3/5] Frontend tests"
Push-Location frontend
try {
    npm test -- --watchAll=false
    Assert-NativeSuccess "frontend tests"
}
finally {
    Pop-Location
}

Write-Host "`n[4/5] Backend build"
Push-Location backend
try {
    .\gradlew.bat build
    Assert-NativeSuccess "backend build"
}
finally {
    Pop-Location
}

Write-Host "`n[5/5] Frontend build"
Push-Location frontend
try {
    npm run build
    Assert-NativeSuccess "frontend build"
}
finally {
    Pop-Location
}

Write-Host "`nVerification finished successfully."
