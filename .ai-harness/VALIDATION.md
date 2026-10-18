# VALIDATION — Evidence-Gated Development

This file applies to PATCH and DIRECT workflows. A tool or test may itself be wrong.
A passing build, successful patch command, or success banner is **not** interchangeable evidence.

## 1. Mandatory evidence gates

1. **Base:** Record repository, branch, exact base commit SHA, working-tree state, and source revision. For local uncommitted changes, inspect the actual local files; a remote snapshot is insufficient.
2. **Impact:** Search all producers and consumers, including backend controllers/services/repositories/entities/DTOs, frontend callers, security, scripts, tests, migrations, docs, and mock fixtures. Document intentional omissions.
3. **Patch:** Construct a unified patch against real base bytes/text, not reconstructed snippets. In an isolated copy of the same base, run `git apply --check`, `git apply`, `git diff --check`, and inspect the whole diff. Verify new and tracked files. If an exact base snapshot cannot be materialized, report the patch as **unverified**.
4. **Execution:** Stop on *every* nonzero external command exit code. Do not print success after failure. Distinguish shell exceptions, native command exit codes, and application responses.
5. **Testing:** Run targeted tests, broader test/build, and relevant integration smoke tests separately. Check actual endpoints and user-visible contracts; mocks alone do not prove live DB correctness.
6. **Report:** Classify each gate as `PASS` (with evidence), `FAIL`, `BLOCKED`, or `NOT_RUN`. A different environment's test must not be labeled as local or production validation.

Do not modify code or run a migration to repair an unconfirmed test harness failure.

## 2. PowerShell 5.1 and PowerShell 7

- `$ErrorActionPreference = 'Stop'` does **not** universally turn failed native commands (`git`, `gradlew.bat`, `npm`) into exceptions. Always inspect `$LASTEXITCODE` immediately after each external command; in scripts use `throw` to abort.
- For multi-command paste blocks, wrap the **entire** sequence in `& { ... }`; a `throw` on one separately submitted line does not prevent a user from pasting a later line.
- Use `git diff --check` **and** `git diff --cached --check`. `git diff --stat` excludes untracked files; also inspect `git status --short`.
- Never claim success based solely on `Write-Host 'SUCCESS'`. Success requires prior exit-code assertions.
- Test scripts on supported shells; if PowerShell 5.1 was not executed, explicitly report that gap. CRLF conversion warnings are not automatically product errors.

Safe pattern:

```powershell
& {
    $ErrorActionPreference = 'Stop'
    git apply --check $patch
    if ($LASTEXITCODE -ne 0) { throw 'Patch preflight failed' }
    git apply $patch
    if ($LASTEXITCODE -ne 0) { throw 'Patch application failed' }
    git diff --check
    if ($LASTEXITCODE -ne 0) { throw 'Whitespace check failed' }
    Write-Host 'PATCH APPLIED'
}
```

## 3. Unicode, HTTP JSON and arrays

- For non-ASCII (e.g., `서울`, `도쿄`, `홍콩`) verify **actual response bytes and decoded strings**; console mojibake (`ë...`) may be a client decoder issue rather than a corrupt database.
- Windows PowerShell 5.1 may interpret UTF-8 `.ps1` files without a BOM as legacy ANSI; save scripts containing Korean literals with a compatible encoding, or use ASCII-safe Unicode code points in cross-version test fixtures.
- Check `Content-Type` and charset. For diagnostic HTTP checks under Windows PowerShell 5.1, use UTF-8 decoding explicitly instead of relying on `Invoke-RestMethod`'s implicit decoding. Prefer `Invoke-WebRequest` raw bytes or `WebClient.DownloadData` + `[Text.Encoding]::UTF8.GetString(...)` for a temporary diagnostic; don't print auth tokens.
- JSON root array and object are different types. `@(Invoke-RestMethod ...)`, pipeline output flattening, and PowerShell function returns can change observed `.Count`; test the parsed value's `-is [array]` and length directly, and compare representative fields.
- URL-encode query values with `[uri]::EscapeDataString(...)`, but verify that **both request and returned data** preserve Unicode.
- Compare exact expected Korean strings only *after* decoding is verified; do not mutate valid DB rows to satisfy a corrupted console string.

Diagnostic example for a public, unauthenticated GET (no secrets):

```powershell
$client = [System.Net.WebClient]::new()
try {
    $bytes = $client.DownloadData('http://localhost:8080/api/destinations')
    $json = [Text.Encoding]::UTF8.GetString($bytes)
    $payload = ConvertFrom-Json -InputObject $json
    if ($payload -isnot [array]) { throw 'Expected root JSON array' }
    Write-Host "Count: $($payload.Length)"
    if ($payload.Length -ne 15) { throw 'Unexpected destination count' }
} finally {
    $client.Dispose()
}
```

This is only an example; adapt the endpoint, array length, and authentication requirements to the project.

## 4. Diagnose before fixing

Identify which layer failed: product code, database data, deployed artifact, HTTP transport, client decode, test assertions, or shell execution.
For each candidate state **confirmed fact / hypothesis / next discriminating check**.
If the first verification fails, inspect raw outputs and tool assumptions *before* producing another patch.
If a patch fails to apply, stop. Reconfirm exact base and all hunks; do not keep rerunning the broken patch.
Do not run destructive cleanup or reapply non-idempotent migrations to recover from a test error.

## 5. Proof-of-quality regression fixtures

- Valid patch vs. stale base mismatch
- Native command nonzero exit: must abort, never print PASS
- Unstaged and staged whitespace errors
- Unicode payload (`도쿄`, `서울`) roundtrip
- JSON root array and object; expected list count
- Unit tests PASS but live API differs: flag integration as NOT_RUN/FAIL

Use `scripts/tests/test-verify-example.sh` and `scripts/tests/test-verify-example.ps1` from the canonical harness for native fail-fast checks. Platform-dependent tests run in their corresponding environment/CI. The initial runner examples are templates: users must add their actual test/build commands.
