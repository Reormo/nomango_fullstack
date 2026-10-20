# V14 follow-up: search sort, folder rename, review UI, ranking activity

## Current schema and no-guess policy

- **City Top 10:** Currently counts existing trips joined by an exact destination-name
  match. If only 2 cities have trip records, only 2 REAL ranks exist. Do not pad
  a real API response with fictional counts.
- **Hot places:** 30-day activity count = FAVORITES folder unique-user LIKE
  events (new `saved_place.created_at`) + authored review events (new
  `review.created_at`). Count only currently saved favorites and existing
  reviews. Removed likes/reviews do not count. Legacy NULL timestamps do not
  imply they happened recently. Timestamps are UTC.
- This means the first 30 days after migration may have a small real sample.
  This is accurate, not a ranking bug.
- **Developer-only visual verification:** The frontend's
  `homePreviewData.js` contains 10 *synthetic* cities and 7 *synthetic* hot
  places with independently labeled demo counts and deterministic ordering.
  It does NOT write to tables, merge into live API totals or forge historical
  timestamps. Demo hotspot cards are non-actionable.

## Local demo mode — no database writes

In a NEW PowerShell window:

```powershell
cd C:\Users\q9622\nomango_fullstack\frontend
$env:REACT_APP_RANKINGS_DEMO = "true"
npm start
```

Then visit http://localhost:3000/home and verify the visible **샘플** labels.
To return to real data, stop the server with Ctrl+C, run:

```powershell
$env:REACT_APP_RANKINGS_DEMO = "false"
npm start
```

The switch is ignored in NODE_ENV=production even if the environment
variable is mistakenly set.

## Schema migration — distinct, high-risk DB action, NOT automatically performed

This repository includes
`backend/docs/sql/2026-10-20-home-engagement-timestamps.sql`.
Before restarting any backend against valuable data:

1. Confirm which database/schema is targeted. Never apply to production or a
   shared database without a separate rollout and explicit approval.
2. Obtain and VERIFY a restorable backup; do not expose credentials in logs.
3. Compare `information_schema.columns` with the SQL file. Columns or index
   collisions require reconciliation, not blindly running ALTER again.
4. Only with the user's explicit migration approval apply SQL to an isolated
   local/test DB. It adds nullable `created_at` columns and performance indexes.
   Do **not** backfill legacy records to NOW().
5. Set `JPA_DDL_AUTO=validate`, then start backend and check
   `GET /api/home/rankings` and `GET /api/places/engagement`.
6. Verify real new likes and reviews appear in the 30-day breakdown and
   revoked events disappear; verify another user's data cannot be written.
7. No production deployment, DB restart, or migration is part of this source
   commit. Backend cannot be claimed runtime-verified before the migration.

## Review photos diagnostic — no fabricated media

The authored reviews API `GET /api/mypage/reviews?page=0&size=10` returns
`photos` and `photosUnavailable`. If `photos` is empty and unavailable=false,
there are no photo URLs to show. If unavailable=true, verify the backend's
`REVIEW_MEDIA_PUBLIC_BASE_URL` and existing photo metadata. If URLs exist but
browser images fail, inspect sanitized HTTP 403/404, bucket policy, domain, and
CORS; the frontend now displays an explicit warning. Never share tokens,
storage keys, personal emails, or passwords in screenshots/logs.

## Verification

Source changes and regression test source were committed to
`feat/destination-place-model`. Backend Gradle, frontend Jest, build, real
database migrations, R2 and browser checks for THESE changes are NOT_RUN yet.
The previous 136 backend/701 frontend passing suite is the earlier baseline,
not proof this follow-up is green.
