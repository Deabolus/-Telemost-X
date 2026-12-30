# Telemost X contributor guide

## Project goal

Telemost X is intended to become an independent, native Android client for
Yandex Telemost. It must not be a WebView, wrapper around the official app, or
an add-on to it. The long-term goals are authorized sign-in, real chat lists
and history, new-message delivery, sending, accurate privacy controls where
officially supported, and an installable APK.

Do not represent a goal as an implemented capability. The current app is a
local UI MVP with demo data; it is not connected to Telemost.

## Current architecture

- The Android project is in `TelemostX/TelemostX/`.
- The app uses Kotlin and native Android Views. `MainActivity` hosts navigation,
`ui/` contains the list and conversation screens, and `ui/demo/` supplies
in-memory demo content.
- `core/model/ChatMessage.kt` is a protocol-neutral model.
- `core/session/SessionRepository.kt`,
  `core/transport/TelemostTransport.kt`, and
  `core/privacy/PrivacyPolicy.kt` are design boundaries/preferences, not
  working implementations. Keep these interfaces stable unless dependency
  analysis justifies a documented change.
- Demo messages are local, volatile, and never evidence of server behavior.
  Outgoing demo messages must remain explicitly marked as not sent.

## Verified capabilities and limits

- The native UI has a demo chat list, a conversation view, phone navigation,
  and a two-pane layout at widths of at least 600dp.
- There is no implemented sign-in, session persistence, network transport,
  real chat/message source, synchronization, push delivery, or server send.
- Privacy fields do not affect server-side ReadMarker, SeenMarker, typing, or
  online status.
- Publicly documented Telemost REST functionality reviewed so far covers
  meetings and organization settings. The official preview MCP documents
  read-only chat/message operations for an external MCP client; it is not a
  native Android SDK or a documented direct Xiva contract.
- A supported third-party chat OAuth client/scopes, message-send operation,
  guaranteed real-time API, and server-side privacy controls have not been
  established. Check `docs/PROJECT-STATUS.md` and
  `experiments/network-gate/` for the latest evidence.

## API and security rules

- Use only documented, authorized integrations and permissions. Verify the
  provider contract before implementing or claiming a network capability.
- Never invent endpoints, OAuth scopes, payloads, delivery guarantees, or
  privacy effects. Clearly label unknowns and distinguish static analysis of
  the official app from supported public APIs.
- Do not bypass authentication or protections, impersonate/sign as the
  official app, use private providers through restriction bypasses, or extract
  credentials from the official app.
- Never request or commit another person's credentials, tokens, cookies,
  private messages, or secrets. Keep authorized test credentials outside the
  repository.
- Do not add a UI control that suggests a server-side effect unless a
  supported implementation exists and that effect has been verified.

## Development and verification

- Preserve the existing native UI and architecture. Avoid new dependencies
  unless required and justified; do not introduce WebView or a second app
  architecture.
- The project currently has no Gradle Wrapper or checked-in test suite.
  Existing versions are JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3,
  Kotlin 2.0.21, and compileSdk 35. Do not change versions without checking
  compatibility.
- Build from the Android project directory:

  ```sh
  cd TelemostX/TelemostX
  gradle --no-daemon assembleDebug
  ```

- GitHub Actions uses JDK 17, provisions Gradle 8.9 and Android SDK, records
  the complete build log, and uploads a debug APK only after a successful
  `assembleDebug`. Read the build result and saved diagnostics; do not turn a
  failed or inconclusive build into success-shaped status.
- Run the smallest relevant tests/checks available. Add focused tests for new
  local behavior. If build tooling is unavailable, state that explicitly;
  never claim source correctness based only on an environment failure.
- Do not require contributors to install Android Studio or keep Codespaces
  running; CI should remain a no-secret, free GitHub Actions build.

## Documentation and Git

- Update `docs/PROJECT-STATUS.md` whenever implementation or verification
  status changes. Update API/network evidence when new official documentation
  is verified; retain dated historical research and do not silently rewrite
  its meaning.
- Any architecture, build, or supported-capability change must update the
  relevant documentation and this guide when its instructions become stale.
- Work on the existing repository and branch history. Prefer small,
  reviewable changes. Do not rewrite history, force-push, or merge to `main`
  automatically. Do not remove research artifacts without a clear need.
- Before handing off, inspect the diff, run available checks, and report
  exactly what passed, failed, was skipped, or could not be run.
