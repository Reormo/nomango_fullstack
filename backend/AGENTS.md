# Noman-Go Codex Instructions

## Communication
- Always communicate with the user in Korean unless the user explicitly asks for another language.
- Code, identifiers, commit messages, branch names, and technical documentation may be written in English.
- When giving IntelliJ or terminal instructions, assume the user is on Windows PowerShell unless they say otherwise.

## Project
- Project name: Noman-Go
- This is a graduation project for travel planning, route optimization, and schedule management.
- Backend stack: Java 17, Spring Boot, Spring Security, Spring Data JPA, MySQL, JWT.
- Build system: Gradle.
- Default branch: `main`.
- Repository: `Reormo/noman-go`.

## Git Workflow
- Never develop directly on `main`.
- Create a focused branch such as `feature/*`, `fix/*`, or `docs/*`.
- Keep each pull request scoped to one logical change.
- Run `./gradlew test` before considering a change complete.
- Open a pull request after tests pass.
- Do not merge into `main` unless the user explicitly asks or has clearly authorized the merge workflow.
- Never rewrite shared history or force-push unless the user explicitly requests it.

## Environment-Specific Collaboration Workflow

### General ChatGPT
- General ChatGPT does not normally edit the user's local repository directly.
- Its default workflow is: inspect the supplied/current code, decide the required
  change, generate an applicable `.patch` file, and provide it for download.
- Include related tests in the patch when the change requires them.
- Explain errors and CI failures and provide Windows PowerShell commands when the
  user needs to run a local step.
- The user normally downloads the patch, applies it from the IntelliJ project
  root, reviews it, runs it locally, and performs commit, push, PR, and merge.
- Use these patch application commands:
  - `git apply --check some-change.patch`
  - `git apply some-change.patch`
- Even when a GitHub connector is available, do not switch to direct GitHub file
  edits unless the user explicitly requests remote modification.
- After recovering an interrupted Codex task, return to this patch-first workflow.

### Codex
- Codex may edit the local repository directly within the user's authorized scope.
- Codex uses a focused branch, runs tests, commits and opens a PR, and keeps
  `docs/CURRENT_STATE.md` current.
- Do not confuse this direct-repository workflow with General ChatGPT's
  patch-delivery workflow.

## Security
- Never commit secrets, API keys, passwords, tokens, or private credentials.
- Secrets must be supplied through environment variables.
- Do not log OAuth access tokens, JWT secrets, DB passwords, mail passwords, or client secrets.
- For authenticated resources, never trust a request-supplied email or user ID for ownership checks.
- Use the authenticated principal and verify ownership in the service layer.
- Keep admin-only APIs protected by Spring Security roles.

## Authentication Model
- Local accounts use email + password.
- Social accounts use `provider + providerId` as the external identity.
- Supported provider enum values currently include `LOCAL`, `KAKAO`, and `GOOGLE`.
- Kakao email is optional.
- If Kakao does not provide a usable email, the backend uses an internal compatibility email:
  `kakao_{providerId}@nomango.local`.
- The internal compatibility email is not a real contact email and must not be treated as one.
- Existing account linking is not automatic. Do not silently merge accounts that share an email.
- OAuth `state` must remain short-lived and single-use.
- After successful social authentication, issue the existing Noman-Go JWT.

## Scheduling Rules
- Overnight schedules are represented with `isNextDay`.
- Use `LocalDateTime` internally when date rollover matters.
- A fixed place without an arrival time is invalid.
- Do not allow a generated timeline to move backward in time.
- Keep travel-time assumptions consistent between optimization and timeline generation.
- When there is no explicit start place, include travel from the Trip start coordinates to the first place.
- Preserve ownership checks for Trip and TripPlace APIs.

## Place / Route Rules
- Coordinates use latitude and longitude consistently. Do not swap them.
- Current `MapRoutingUtil` provides domestic/overseas map links and Haversine distance.
- Real Kakao Mobility / Google routing API integration is still unfinished.
- Keep Haversine as a fallback or pre-filter even after real routing APIs are added.
- Do not invent place coordinates. Verify location data before committing seed data.

## Database / Migration
- Current development uses MySQL and environment-driven datasource settings.
- Hibernate `ddl-auto=update` exists for development convenience, but production-ready work should move toward explicit migrations such as Flyway.
- Be careful with schema changes that affect existing local data.
- Social-account changes should preserve compatibility with existing LOCAL users.

## Testing
- Existing CI runs `./gradlew test`.
- Add regression tests whenever fixing a bug.
- Prefer unit tests for service logic and security behavior.
- For future DB integration tests, prefer H2 or Testcontainers rather than requiring a developer's local MySQL instance.
- Do not remove an existing regression test just to make CI green.

## API / Error Handling
- Preserve existing API contracts unless a change is necessary.
- Prefer DTOs over exposing JPA entities directly.
- Validate request input at API boundaries.
- Use clear 4xx errors for invalid requests and authorization failures.
- Avoid leaking implementation details or secrets in error responses.

## Before Starting Any Task
1. Read this file and `docs/CODEX_HANDOFF.md`.
2. Inspect the current repository state instead of assuming the handoff is perfectly current.
3. Run or inspect the existing tests before making broad changes.
4. Confirm the relevant current implementation before editing.
5. Keep the change small enough to review and test.

## Persistent Work State
- Use `docs/CURRENT_STATE.md` as the project checkpoint and keep it short,
  accurate, and safe to commit.
- Update it whenever a meaningful unit of work is completed.
- Update it before stopping work.
- Update it before opening a pull request.
- Update it when progress is blocked on an external environment, a secret, or
  user input.
- During long-running work, update it before Codex usage limits may interrupt the
  task.
- Include at least: Current task, Current branch, Completed work, Important
  decisions, Tests / CI status, Remaining work, and Blockers.
- Never record passwords, API keys, OAuth secrets or codes, access tokens, JWT
  secrets, DB passwords, or other private credentials.
- When General ChatGPT resumes an interrupted Codex task, recover context in this
  order: `docs/CURRENT_STATE.md`, current branch, `main` versus branch diff,
  recent commits, open PR, and CI status.
