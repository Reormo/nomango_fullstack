# Kakao login verification

## Local prerequisites

- Java 17 and a local MySQL database.
- Supply `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`,
  `MAIL_USERNAME`, and `MAIL_PASSWORD` through the backend process environment.
- Supply `KAKAO_CLIENT_ID`, `KAKAO_REDIRECT_URI`, and, when enabled in the
  Kakao application, `KAKAO_CLIENT_SECRET` through the same environment.
- Register `http://localhost:3000/oauth/kakao/callback` in Kakao Developers
  and use that exact value for `KAKAO_REDIRECT_URI`.

The frontend does not need to be running for this backend verification. After
Kakao redirects to port 3000, copy `code` and `state` from the browser address
bar or the callback request in browser developer tools.

The authorization URL should omit `scope` so Kakao uses the application's
configured consent items. Email permission is optional for this backend.
Do not enable email collection solely to work around an authorization error.
See [Kakao consent documentation](https://developers.kakao.com/docs/ko/kakaologin/utilize).

## Manual verification

1. Run `./gradlew test`, then `./gradlew bootRun` (PowerShell can also use
   `.\gradlew.bat`). Keep environment values and tokens out of shared logs.
2. Request `GET /api/auth/kakao/authorize`. Confirm the returned URL uses the
   registered redirect URI and contains the same `state` as the response.
3. Open the authorization URL and complete Kakao login and consent. Kakao then
   redirects to `http://localhost:3000/oauth/kakao/callback?code=...&state=...`.
   A connection error is expected when no frontend is running. Copy `code` and
   `state` from the address bar or the callback request under DevTools Network.
4. Use Postman or another HTTP client to POST those values to
   `/api/auth/kakao/login` once.
   Expect a Noman-Go token, `tokenType: "Bearer"`, and `newUser: true`
   for an account not previously registered in the test database.
5. Inspect the user row locally. Expect `provider: KAKAO` and Kakao's user ID
   as `providerId`. Without a usable verified email, expect
   `kakao_{providerId}@nomango.local`. Do not send mail to this address.
6. Start a fresh authorization flow. Expect `newUser: false`, the same user
   row, and no additional user. Do not reuse the previous code or state.
7. Check that an unknown or reused state is rejected. If a usable verified
   email belongs to an existing local account, expect a conflict rather
   than automatic account linking.

Record only pass/fail and sanitized error descriptions. Never paste codes,
tokens, credentials, or private user data into commits or pull requests.

## Verified result

The backend-to-Kakao flow was manually verified against the real Kakao
Developers application and a local MySQL-backed backend on 2026-09-19.

- The authorization endpoint returned a usable Kakao URL and matching state.
- Kakao authentication returned a callback code and state.
- The login endpoint exchanged the code and returned a Noman-Go Bearer JWT.
- The first login reported `newUser: true`.
- Reusing the consumed state was rejected with HTTP 400.
- A fresh login for the same Kakao account reported `newUser: false`. Because
  that response is produced only after a `KAKAO + providerId` repository lookup,
  it confirms the persisted social identity was reused without creating a
  duplicate user.

No authorization code, state, token, credential, or private profile value is
recorded in this document.

## Verification boundary

Unit tests cover service behavior, state single-use, and authorization URL
construction. The verified result above additionally covers the real Kakao
application and application-level MySQL persistence through the first-login and
repeat-login behavior. The database row was not inspected directly. The manual
steps require only the configured Kakao application, local backend environment,
and local database. Verifying the separate frontend callback implementation
remains a later frontend integration task.
