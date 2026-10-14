# Google login verification

## Google Cloud setup

- In Google Cloud Console, configure the Google Auth Platform branding and
  audience as **External** for the Noman-Go project.
- The backend requests only the basic identity scopes `openid`, `profile`, and
  `email`. Google documents an exception for this exact subset: even while the
  app publishing status is **Testing**, a Google account does not need to be
  added to the test-user list before signing in.
- Do not add Calendar, Drive, or other sensitive/restricted scopes unless the
  application actually needs them. Requesting another scope removes the basic
  identity exception and can require test-user registration or verification.
- Create an OAuth 2.0 client with application type **Web application**.
- Register the callback URI for every environment under **Authorized redirect
  URIs**. The currently used values are:

  `http://localhost:3000/oauth/google/callback`

  `https://noman-go.netlify.app/oauth/google/callback`

- Supply `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, and
  `GOOGLE_REDIRECT_URI` through the backend process environment. Keep the
  downloaded client configuration and every secret outside the repository.
- Use `http://localhost:3000/oauth/google/callback` as
  `GOOGLE_REDIRECT_URI` for this local verification.
- Use `https://noman-go.netlify.app/oauth/google/callback` as
  `GOOGLE_REDIRECT_URI` for the deployed frontend flow.

The backend requests only `openid profile email`. These scopes are sufficient
to identify the Google account and read its basic profile. The redirect URI in
the authorization request must exactly match the URI registered for the OAuth
client, including scheme, host, port, path, and trailing slash behavior.

See Google's official
[web-server OAuth guide](https://developers.google.com/identity/protocols/oauth2/web-server)
and [app audience guide](https://support.google.com/cloud/answer/15549945).

## Deployed redirect URI mismatch diagnosis

On 2026-09-28, the deployed backend returned `200` from
`GET /api/auth/google/authorize` with a valid client ID, state, and this exact
redirect URI:

`https://noman-go.netlify.app/oauth/google/callback`

Google rejected the following authorization step with `redirect_uri_mismatch`
because that full callback URI was not registered for the OAuth client used by
the backend. This is a Google Cloud client configuration issue, not a test-user
or backend authorization-endpoint failure.

Add the exact production callback under **Authorized redirect URIs** for the
OAuth 2.0 **Web application** client that matches the deployed
`GOOGLE_CLIENT_ID`. Do not add only the Netlify origin, do not add a trailing
slash, and do not put the callback only under **Authorized JavaScript origins**.
Keep the localhost callback registered separately when local login must remain
available. After saving, allow time for the setting to propagate and start a
new authorization request instead of reusing an earlier URL or state.

## Signup without test-user registration

No separate Noman-Go signup is required. On the first successful Google login,
the backend creates a social user identified by `GOOGLE + providerId` and
returns a Noman-Go JWT with `newUser: true`. A later login for the same Google
account reuses that user and returns `newUser: false`.

To verify the Google basic-scope exception, use a Google account that is not in
the project's test-user list:

1. Confirm that the authorization URL contains exactly the basic scopes
   `openid profile email`.
2. Complete the normal authorization and callback flow with the unlisted
   account.
3. Post the returned code and state to `POST /api/auth/google/login`.
4. Confirm a Noman-Go Bearer JWT and `newUser: true` are returned.
5. Start a fresh authorization and confirm the same account returns
   `newUser: false` without creating a duplicate `GOOGLE + providerId` row.

If an unlisted account is rejected with `access_denied`, first inspect the
scopes in the actual authorization URL and the Google Auth Platform Data Access
configuration. An additional requested scope means the exception no longer
applies.

## Local prerequisites

- Java 17 and a local MySQL database.
- Supply `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`,
  `MAIL_USERNAME`, and `MAIL_PASSWORD` through the backend process environment.
- Run the current backend code rather than a previously compiled or long-lived
  server process.

The frontend does not need to be running for this backend verification. After
Google redirects to port 3000, copy `code` and `state` from the browser address
bar or the callback request in browser developer tools. A connection error is
expected when no frontend process is listening on port 3000.

## Manual verification

1. Run `./gradlew test`, then start the backend (`.\gradlew.bat bootRun` on
   Windows PowerShell is supported). Keep environment values and tokens out of
   shared logs.
2. Request `GET /api/auth/google/authorize`. Confirm that the returned URL uses
   `accounts.google.com`, the registered redirect URI, scopes
   `openid profile email`, and the same `state` value as the response body.
3. Open the authorization URL and complete Google login and consent. Google
   redirects to
   `http://localhost:3000/oauth/google/callback?code=...&state=...`.
4. Use Postman or another HTTP client to POST those values once to
   `/api/auth/google/login` as JSON containing `code` and `state`. Expect a
   Noman-Go token, `tokenType: "Bearer"`, and `newUser: true` for a Google
   identity not previously registered in the test database.
5. Inspect the user row locally. Expect `provider: GOOGLE` and Google's `sub`
   claim as `providerId`. A verified Google email may be used as the account
   email. Without a usable verified email, expect
   `google_{providerId}@nomango.local`; do not send mail to this address.
6. Start a fresh authorization flow with the same Google account. Expect
   `newUser: false`, the same user row, and no duplicate social user.
7. Reuse the consumed state and confirm HTTP 400. Also confirm that an unknown,
   expired, Kakao-issued, or already consumed state is rejected.
8. If the verified Google email already belongs to another local or social
   account, expect a conflict instead of automatic account linking.

Record only pass/fail and sanitized error descriptions. Never paste
authorization codes, states, access tokens, Noman-Go JWTs, credentials, or
private profile values into commits, pull requests, or shared logs.

## Verified result

Real provider verification completed on 2026-09-25 against the configured
Google Cloud OAuth client and the local MySQL-backed backend. The backend ran
on temporary port `18080`; the registered provider callback remained
`http://localhost:3000/oauth/google/callback`.

- The authorization endpoint returned an `accounts.google.com` URL and a
  non-empty state.
- Google consent redirected to the exact registered localhost callback, and
  the backend exchanged the returned code successfully.
- The first login returned a non-empty Noman-Go `token`, `tokenType: "Bearer"`,
  and `newUser: true`.
- A fresh flow for the same Google account returned a non-empty Noman-Go
  `token`, `tokenType: "Bearer"`, and `newUser: false`.
- Reusing a consumed code/state pair returned HTTP 400.
- The database contained one `GOOGLE` user row, one distinct non-empty
  `providerId`, and no duplicate social identity row after both logins.
- The full Gradle test suite passed from a clean temporary copy after the live
  verification.
- The final client credentials were accepted by Google's token endpoint and
  were stored only in the ignored IntelliJ run configuration. The backend then
  started successfully from that saved configuration on port `8081`.
- Superseded client secrets were disabled and deleted, leaving one enabled
  secret in Google Cloud.

Authorization codes, states, provider tokens, Noman-Go JWTs, profile values,
and client credentials were not recorded in this document.

## Verification boundary

Unit and mock tests cover authorization URL construction, token exchange,
UserInfo parsing, verified-email handling, provider identity lookup, state
expiry and single use, email conflict behavior, and Noman-Go JWT orchestration.
The manual steps above additionally verify the real Google OAuth client, exact
redirect URI, provider callback, and local database persistence. Verifying the
separate frontend callback implementation remains a later frontend integration
task.
