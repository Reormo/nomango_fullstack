# V9 Review Runtime / Storage Runbook

## Observed state (2026-10-19)
- V8.4 frontend: 88/88 test suites, 619/619 tests, production build passed in developer's PowerShell logs.
- Browser review empty state and review editor Back navigation were manually confirmed by the developer.
- Local backend read-only diagnostic (unauthenticated): `GET /api/places/489/reviews/paged?page=0&size=5` returned **403**, while legacy `GET /api/places/489/reviews` returned **200**.
- Current uncommitted backend `SecurityConfig` **already permits** unauthenticated GET `/api/places/{placeId}/reviews/paged`. Thus a source-code permission change is not supported by the evidence. The running backend artifact/security chain must be distinguished from the checked-out code.

## Phase 1: non-mutating verification
1. Apply the V9 security regression test patch and run backend tests + bootJar.
2. Run the **read-only** runtime probe supplied with the V9 ZIP. It checks endpoint statuses and the PID/process name on local port 8080; it never sends credentials or restarts the server.
3. If `/paged` is still 403 while the fresh source tests pass, inspect the process startup artifact and JWT filter behavior **before** changing authorization rules. Do not add blanket `permitAll` or disable JWT/CORS.
4. The legacy API remains available temporarily; it should not replace real paged server-side reads permanently.

## Phase 2: local DB backup **before any backend restart**
- Current `application.yml` defaults `JPA_DDL_AUTO` to `update`. A restart with updated entities can create/alter schema. **Do not restart the backend with this default until a verified backup and schema review exist.**
- Back up local MySQL `noman_go` with `mysqldump --single-transaction`; the V9 ZIP includes a separate optional backup script that prompts for the password (no password in arguments/files).
- Confirm backup file exists, nonzero size and SHA-256; store it outside the repository. A backup that cannot be read/restored is not proven sufficient; rehearse restoration in an isolated database before production migration.
- Check whether `review_photo` already exists and compare `backend/docs/sql/2026-10-19-review-photo.sql` to the actual schema. Do not execute DDL twice or run destructive repair.
- Use `JPA_DDL_AUTO=validate` after the reviewed forward migration. The migration is a separate approved DB action; the V9 script does not apply it.

## Phase 3: controlled local backend restart (separate user-approved step)
- Stop only the identified backend process using the operator's normal run/deployment control (not `taskkill /F` blindly).
- Boot using the freshly verified code and explicitly reviewed DB settings.
- Confirm unauthenticated `/reviews/paged` returns a JSON page with HTTP 200; `/reviews` stays 200. Confirm unauthorized POST still receives 403.
- Test a place with zero reviews (`totalElements: 0`) and a place with multiple reviews (5 per page), then confirm frontend empty and page navigation.

## Phase 4: S3-compatible review photos
- A bucket/provider account has **not** been provisioned. Choose Cloudflare R2 or Amazon S3, and configure (via environment/secrets manager, not Git) `REVIEW_MEDIA_BUCKET`, `REVIEW_MEDIA_REGION`, `REVIEW_MEDIA_ENDPOINT`, `REVIEW_MEDIA_PUBLIC_BASE_URL`, `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`.
- Restrict write/delete credentials to `review-photos/*`, block public writes, enable HTTPS public reads only for expected photo keys via a trusted domain; verify bucket CORS/public URL and lifecycle/orphan cleanup policy.
- After local DB migration + endpoint verification + configured bucket, test authenticated **real** JPEG/PNG/WebP upload (1-5 files, <=3MiB each), server storage, review reload and photo URLs; test rejection of excessive/invalid files. Never claim storage is complete from unit tests alone.
- Video uploads remain explicitly deferred.

## Security / rollout rules
- No secrets, database password, access token, connection string with passwords, or process command line should appear in shared logs.
- A 401/403/500 is diagnostic data, not permission to weaken authorization or change existing DB rows.
- No automatic database mutations, backend restart, Git commit/push, production deployment, or object-storage provisioning are part of V9-A.
