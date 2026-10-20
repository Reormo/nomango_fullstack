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
- **Clearly marked visual filler:** The frontend's `homePreviewData.js`
  supplies 10 synthetic city cards and 7 synthetic hot-place cards. In normal
  mode, real API ranks are rendered first; if fewer than 10 cities or 7 hot
  places are available, missing visual cards are filled with individually
  labelled **샘플** examples. Sample cities do not receive numeric real ranking
  badges; sample hot places show no synthetic engagement counts and cannot
  navigate to unverified place IDs. No sample data is written to the DB,
  counted in the genuine metrics or presented as user activity.
- **Development-only full demo override:** `REACT_APP_RANKINGS_DEMO=true`
  replaces real items with the labelled preview set in development.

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

## V14 UI/UX refinements after local DB/API smoke test

- Single boarding-pass tickets now center in their rail; the clipped notch outline
  uses a subtler color and sub-pixel radial band to match the outer 1px stroke.
- Pointer dragging uses a wider threshold; native image/text selection on rails
  is suppressed while scrollbar, keyboard, touch and card click behavior remain.
- Search sort icon now shows the active default/likes/reviews label immediately
  to its left.
- Favorite hearts display a local pending toggle immediately; they still require
  API mutation and server read-back, roll back on definite failure, and retain
  errors/uncertain-state notices. Favorite success banners no longer shift cards.
- Saved-place folder names expose a small pencil on hover/focus; clicking a
  normal folder title opens an inline keyboard-accessible edit field with
  Enter/save, Escape/cancel. Folder icon/chevron keep opening the folder.
- Refreshed frontend test sources for these interactions. Local Windows Jest
  and production build **have NOT been rerun after these changes**, nor has
  the user completed browser/mobile acceptance. No further DB schema changes
  or user data mutation were performed by source edits.

## Verification

Source changes and regression test source were committed to
`feat/destination-place-model`. Backend Gradle, frontend Jest, build, real
database migrations, R2 and browser checks for THESE changes are NOT_RUN yet.
The previous 136 backend/701 frontend passing suite is the earlier baseline,
not proof this follow-up is green.
