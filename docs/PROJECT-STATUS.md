# Telemost X project status

**Last audited:** 2026-12-30

## Current state

Telemost X is an experimental native Android UI MVP, not yet a working
Telemost messaging client. The Android project is located at
`TelemostX/TelemostX/`.

The app is written in Kotlin and uses native Android Views. It currently has:

- A local demo chat list and conversation screen.
- Phone navigation and a two-pane layout on screens at least 600dp wide.
- In-memory demo messages; locally added outgoing messages are marked
  **«Не отправлено»**.
- Neutral `ChatMessage` model and design boundaries for session, transport,
  and privacy preferences.

Demo data is not synchronized, persisted, or sent to Telemost. The session,
transport, and privacy types have no production implementations.

## Not implemented

- Authorized sign-in, a session repository implementation, or credential
  storage.
- Real chat list, message history, message receipt, notifications, or
  guaranteed real-time delivery.
- Sending messages or delivery acknowledgements.
- Server-side ReadMarker/SeenMarker control, typing suppression, or online
  status hiding.
- A confirmed standalone Android API/SDK for Telemost chats.

## API and privacy blockers

- The reviewed public Telemost REST API documents meetings and organization
  settings, not general chat reading or sending.
- The official preview MCP documents reading chats and messages for an
  external MCP client. It is read-only and documents no guaranteed
  real-time subscription. It is not a native Android API contract.
- Supported OAuth registration/scopes for a third-party chat client, direct
  Xiva access, sending, and server-side privacy controls remain unconfirmed.
- Static analysis of the official app is historical evidence only. It does
  not authorize use of internal endpoints or prove server behavior.

See [the capability matrix](../experiments/network-gate/CAPABILITY-MATRIX.md),
[official integration research](../experiments/network-gate/research.md),
[MCP capabilities](../experiments/network-gate/mcp-capabilities.md), and
[network-gate evidence](../experiments/network-gate/EVIDENCE.md).

## Build and verification status

**Last confirmed successful build: none found.** No successful APK build or
device installation is evidenced in the repository history reviewed for this
status.

The latest saved build attempt, dated 2026-11-13, failed when the Gradle daemon
disappeared during `:app:compileDebugKotlin`. The saved log does not identify a
Kotlin source error or establish the daemon's root cause. Diagnostics recorded
no OOM event or JVM crash file, so the failure cannot be confidently assigned
to either application code or the build environment. An earlier invocation
from the repository root failed because that directory is not the Gradle
project root.

The project uses AGP 8.7.3, Kotlin 2.0.21, Gradle 8.9, JDK 17, compileSdk 35,
and minSdk 26. There is no Gradle Wrapper or checked-in test suite. Build from
`TelemostX/TelemostX/`, not the repository root.

For the Android Gradle Plugin 8.7 line, Gradle 8.9 and JDK 17 are the matching
minimum toolchain requirements; the app's Java/Kotlin bytecode target is also
17. The configured versions were retained rather than upgraded. The combined
AGP/Kotlin/Gradle setup still needs a successful CI build before it can be
reported as verified.

The discoverable CI workflow is
`.github/workflows/android-build.yml`. Its first run must be checked before
reporting a new build result. On failure, use the uploaded full log and
diagnostic summary; do not report an APK as available unless the build and
artifact upload succeed.

## Next tasks

1. Establish a successful CI debug build and keep its full log/artifact.
2. Add focused local tests for demo/UI state behavior without presenting
   fixtures as real Telemost data.
3. Keep the network gate closed until a supported third-party chat API,
   OAuth permissions, and behavior contracts are documented.
4. If an official contract becomes available, implement and verify read,
   real-time, send, and privacy capabilities as separate, explicit stages.
