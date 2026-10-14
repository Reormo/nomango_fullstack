# Noman-Go Codex Handoff

## 1. Purpose

Noman-Go is a graduation project for building travel plans, organizing places, optimizing visit order, handling fixed-time schedules, and providing route/timeline information.

This repository currently contains the Spring Boot backend. The React frontend is separate and is not present in this repository.

Codex should treat this document as a handoff summary, not as a replacement for inspecting the current code. If the code and this document disagree, inspect the code first and report the mismatch to the user.

---

## 2. Current Stack

- Java 17
- Spring Boot 3.x
- Spring Security
- Spring Data JPA
- MySQL
- JWT authentication
- Gradle
- GitHub Actions
- JUnit 5 / Mockito

Main repository:
- `Reormo/noman-go`

Primary local IDE:
- IntelliJ IDEA on Windows

Default branch:
- `main`

---

## 3. Completed Work

The following work has already been implemented and merged into `main`.

### Core access control
- TripPlace APIs verify trip ownership.
- Folder place APIs verify folder ownership.
- Other users must not be able to access or mutate another user's Trip/TripPlace/Folder data.

### TripPlace scheduling
- Added schedule PATCH API.
- Added memo PATCH API.
- Added `isNextDay` to the backend model.
- Overnight fixed-time schedules are calculated using date-aware logic.
- Fixed places without `arrivalTime` are rejected.
- Timeline calculation prevents time reversal.
- Start-place reordering avoids duplicate `visitOrder`.
- Optimization and timeline travel assumptions were made consistent.
- Haversine calculation was centralized in `MapRoutingUtil`.
- When no explicit start place exists, travel from Trip start coordinates to the first place is included.

### Folder behavior
- Duplicate place saves are prevented.
- Blank folder names are rejected.
- Ownership checks are enforced.

### Configuration hardening
Important settings are environment-driven instead of hardcoded:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_TIME`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`

### Roles / admin authorization
- Added `Role.USER` and `Role.ADMIN`.
- New users default to USER.
- JWT-authenticated requests receive Spring Security authorities based on the DB user's role.
- Admin inquiry endpoints are ADMIN-only.
- Place mutation APIs are ADMIN-only.
- Deleted users are not authenticated merely because they still possess an otherwise valid JWT.

### Email verification security
- Uses `SecureRandom`.
- Verification code expires after 5 minutes.
- Resend cooldown is 60 seconds.
- Verification attempts are limited.
- Verified state expires.
- Verification is consumed after successful signup.
- Emails are normalized with trim + lowercase.
- This state is still in-memory and is not yet Redis-backed.

### Kakao OAuth backend
- Added common social provider model:
  - LOCAL
  - KAKAO
  - GOOGLE
- User stores `provider` and `providerId`.
- Local password login is restricted to LOCAL accounts.
- Kakao OAuth state is short-lived and single-use.
- Kakao authorization URL endpoint exists.
- Kakao authorization code can be exchanged for a Kakao token.
- Kakao user profile is queried.
- Existing Kakao users are identified by KAKAO + providerId.
- New Kakao users can be created automatically.
- Noman-Go issues its own JWT after successful Kakao login.
- Same-email accounts are not silently linked.

### Kakao email policy
Kakao email permission is NOT required for this graduation-project flow.

If a valid, verified Kakao email is available:
- use the normalized real email.

If Kakao email is unavailable, inaccessible, or unsuitable:
- generate an internal compatibility email:
  `kakao_{providerId}@nomango.local`

This compatibility email exists only because the current backend still uses email as the JWT subject and authenticated principal.

Important:
- The internal `@nomango.local` value is not a real contact email.
- Do not send mail to it.
- The durable external social identity is `provider + providerId`.

### Google OAuth backend
- Google authorization URL and code-login endpoints exist.
- The authorization request uses `openid profile email` scopes.
- Because these are Google's basic identity scopes, external Google accounts do
  not need to be added to the OAuth test-user list, including while the app is
  in Testing status. Adding another scope can remove this exception.
- Authorization codes are exchanged at Google's token endpoint.
- Google OpenID Connect UserInfo supplies `sub` as `providerId`.
- Only a Google email marked as verified is used as the account email.
- Existing Google users are identified by `GOOGLE + providerId`.
- Same-email accounts are not linked automatically.
- Noman-Go issues its own JWT after successful Google login.
- Kakao and Google share provider-aware, short-lived, single-use OAuth state
  handling and common social-user persistence logic.
- Automated tests use mocked Google HTTP responses and require no Google secret.
- Real Google OAuth end-to-end verification was completed on 2026-09-25.

---

## 4. Current Kakao Local Development Setup

Configured redirect URI for local frontend flow:

`http://localhost:3000/oauth/kakao/callback`

Backend environment variables:

- `KAKAO_CLIENT_ID`
- `KAKAO_CLIENT_SECRET`
- `KAKAO_REDIRECT_URI`

Expected local value:

`KAKAO_REDIRECT_URI=http://localhost:3000/oauth/kakao/callback`

Never commit real Kakao keys or secrets.

Relevant backend endpoints:

### Request authorization information

`GET /api/auth/kakao/authorize`

Expected response contains:
- authorization URL
- OAuth state

### Complete Kakao login

`POST /api/auth/kakao/login`

Request body contains:
- authorization code
- state

Successful response contains the Noman-Go JWT and whether the user was newly created.

The backend-to-Kakao flow was manually verified with the real Kakao Developers
application on 2026-09-19. The verification confirmed authorization, callback
code exchange, Noman-Go JWT issuance, first-user creation, provider identity
reuse on a fresh login, and rejection of a reused state. The separate frontend
callback implementation was not part of this verification.

The authorization URL uses the app's configured consent items without an explicit
`scope` parameter. See [Kakao verification checklist](KAKAO_LOGIN_VERIFICATION.md)
for prerequisites, verified results, and the frontend verification boundary.

### Current Google local development setup

Backend environment variables:

- `GOOGLE_CLIENT_ID`
- `GOOGLE_CLIENT_SECRET`
- `GOOGLE_REDIRECT_URI`

Default local redirect URI:

`http://localhost:3000/oauth/google/callback`

Relevant backend endpoints:

- `GET /api/auth/google/authorize`
- `POST /api/auth/google/login`

The request and response JSON shapes match the Kakao authorization and social
login endpoints. Real Google credentials are not required by unit tests.

---

## 5. Important Existing Architecture Notes

### User identity
The current backend still commonly uses email as the JWT subject and `@AuthenticationPrincipal String email`.

This is why social users currently receive an internal compatibility email when the provider does not return a usable real email.

A future architectural cleanup could move the JWT subject and authenticated principal to the internal numeric User ID. That is NOT required before finishing the graduation project.

### Routing
The handoff that preceded this work claimed `RouteServiceFactory`, `KakaoRouteService`, and `GoogleRouteService` already existed. They did not.

Current routing support is still mainly:
- Haversine distance
- domestic/overseas detection
- map/directions links

Real server-side routing API integration remains unfinished.

### Frontend
The React frontend is not present in this repository.
Do not claim frontend behavior has been verified unless the frontend repository/files are actually available.

---

## 6. Existing Test Coverage

The repository has regression/unit tests covering important areas such as:

- Trip ownership access
- Folder ownership access
- overnight / `isNextDay` scheduling
- missing fixed arrival time
- first travel leg from Trip coordinates
- duplicate saved places
- blank folder names
- Haversine behavior
- JWT role authority
- admin API access
- email verification expiry/rate/consume behavior
- Kakao login service behavior
- OAuth state single-use behavior
- Kakao login without email permission
- Google authorization URL and mocked token/UserInfo HTTP behavior
- Google login orchestration and verified-email handling
- shared provider identity lookup, email conflict, internal email, and JWT behavior

GitHub Actions runs:

`./gradlew test`

Do not weaken these tests to make future changes pass.

---

## 7. Current High-Priority Remaining Work

### Completed Priority A: verify Kakao login end-to-end
The real backend flow was verified on 2026-09-19:
1. `GET /api/auth/kakao/authorize` returned an authorization URL and state.
2. Kakao authentication redirected with a code and the matching state.
3. `POST /api/auth/kakao/login` returned a Noman-Go Bearer JWT.
4. The first login returned `newUser: true`.
5. Reusing the consumed state was rejected with HTTP 400.
6. A fresh authorization for the same Kakao account returned `newUser: false`,
   confirming lookup by the persisted `KAKAO + providerId` identity without a
   duplicate social user.

The React callback behavior remains a Priority F frontend integration item.

### Completed Priority B: Google OAuth backend
The backend implementation and mock-based regression coverage were completed on
2026-09-20. The real provider flow was verified on 2026-09-25, including first
login, repeat login by `GOOGLE + providerId`, Noman-Go JWT issuance, single-use
state rejection, and duplicate-user prevention. The separate frontend callback
implementation remains outside this repository.

### Completed Priority C: place dataset
The seed dataset audit was completed on 2026-09-23. The preceding handoff was
stale: `places_insert.sql` already contained 375 places across 15 regions, well
above the roughly 100-place target.

The audit corrected the Tokyo subset by:
- replacing a retired Odaiba hot-spring facility with the operating Tokyo
  Toyosu Manyo Club
- replacing an unverified hotel entry with Hotel Chinzanso Tokyo
- correcting four attractions that had been classified as hotels
- normalizing the Korean names of Ueno Onshi Park and Inokashira Onshi Park

`PlaceSeedSqlTest` now verifies that every INSERT row is parsed, the dataset
contains at least 100 entries, coordinates stay within valid ranges,
region/name pairs are unique, and theme/type values use the supported names.
The final audit found 375 parsed rows, no invalid coordinates, and no duplicate
region/name pairs.

### Priority D: real routing abstraction
Implement a routing abstraction only after verifying current API products and requirements.

Target direction:
- `RouteService`
- Kakao implementation for domestic routes when appropriate
- Google implementation for overseas routes when appropriate
- factory/selection layer
- travel distance and duration result model
- failure/fallback behavior
- Haversine fallback/pre-filter

Do not expose API keys.

### Priority E: timeline day rollover response
Current timeline DTOs primarily expose time-of-day.

For schedules that cross midnight, consider adding:
- day offset, or
- full date-time

Preserve frontend compatibility where possible and add regression tests.

### Priority F: frontend integration
When the frontend repository becomes available, verify:
- API base URL
- Authorization Bearer token handling
- Kakao callback flow
- Google callback flow
- Trip / TripPlace APIs
- optimize startTime
- `isNextDay`
- memo
- folder flows
- recommendation flows
- deployment domains / CORS

### Priority G: production readiness
Still unfinished:
- HTTPS deployment verification
- CORS environment configuration
- DB migration system such as Flyway
- normalized validation/error responses
- integration-test profile
- Redis or persistent email verification store if multiple instances are needed
- final README/API documentation
- demo checklist and fallback scenarios

---

## 8. Known Security / Design Cautions

- Never trust client-provided ownership identity.
- Never expose an admin promotion endpoint casually.
- Never auto-link social and local accounts only because they share an email.
- Never treat `@nomango.local` compatibility addresses as verified contact email.
- Never commit OAuth secrets.
- Keep OAuth state single-use.
- Avoid storing provider access tokens unless a concrete feature requires it.
- If provider access tokens are stored in the future, protect them appropriately and define expiry/refresh behavior.

---

## 9. General ChatGPT and Codex Collaboration Model

### General ChatGPT default workflow

General ChatGPT normally hands changes to the user as an applicable `.patch`
file instead of directly editing the local repository or GitHub.

General ChatGPT should:
- inspect the current code and decide the required change
- create a downloadable `.patch` file
- include regression tests in the patch when appropriate
- analyze build, runtime, and CI errors
- provide commands for Windows PowerShell and IntelliJ workflows

The user normally:
- downloads the patch
- runs `git apply --check some-change.patch` from the IntelliJ project root
- runs `git apply some-change.patch`
- reviews and tests the result locally
- performs commit, push, PR creation, and merge as needed

A GitHub connector does not change this default. General ChatGPT must not edit
remote files unless the user explicitly requests remote modification.

### Codex default workflow

Codex edits the local repository directly, uses a focused branch, runs tests,
commits and opens a PR, and updates `docs/CURRENT_STATE.md`. Do not apply this
direct-repository workflow to General ChatGPT sessions.

### Recovery after Codex interruption

Use `docs/CURRENT_STATE.md` as the first checkpoint. General ChatGPT should then
inspect, in order:
1. `docs/CURRENT_STATE.md`
2. current branch
3. `main` versus current-branch diff
4. recent commits
5. open PR
6. CI status

After recovery, General ChatGPT returns to the patch-file workflow unless the
user explicitly requests direct remote modification.

---

## 10. Recommended Workflow for Every Codex Task

1. Read `AGENTS.md` and this file.
2. Inspect the relevant current code.
3. Check current branch and working tree.
4. Create a focused feature/fix branch.
5. Make the smallest coherent change.
6. Add or update regression tests.
7. Run:
   `./gradlew test`
8. Fix all failures.
9. Summarize exactly what changed and any remaining risk.
10. Open a pull request.
11. Do not put secrets in commits, PR bodies, logs, screenshots, or test fixtures.

---

## 11. Suggested First Codex Prompt

Use a prompt like this when starting a new Codex session:

```
Read AGENTS.md and docs/CODEX_HANDOFF.md first.

Continue the Noman-Go graduation project from the current repository state.
Communicate with me in Korean.

Before editing anything:
1. inspect the repository,
2. confirm the current implementation against the handoff,
3. check the current branch and working tree,
4. run or inspect the existing tests,
5. report any meaningful mismatch.

Then continue with the highest-priority unfinished task.
Do not work directly on main.
Use a focused feature/fix branch.
Run ./gradlew test before opening a PR.
Never commit secrets.
```
