# LUMI Architecture Decision Records

## ADR-001: Use `CameraManager.setTorchMode` Instead of Camera Preview
- **Decision**: Control the rear LED via `CameraManager.setTorchMode(cameraId, enabled)` and `CameraManager.TorchCallback`.
- **Rationale**: Opening a camera capture session or preview consumes unnecessary battery, blocks other camera apps, and is not required to toggle the flash unit on Android API 23+.
- **Consequences**: `CAMERA` permission is still requested at runtime in context (before first activation) for consistent OEM compatibility, and LUMI never opens a camera preview or captures frames.

## ADR-002: Hardware Callback as Single Source of Truth
- **Decision**: `TorchStateReducer` reconciles all user commands with `CameraManager.TorchCallback`.
- **Rationale**: Another app or Android Quick Settings can turn the torch off or make it unavailable at any time. The UI must never display `ON` or play the celebratory bulb drop before hardware confirmation.
- **Consequences**: Returning from background or rotating the screen reconciles state silently (`isInitialReconciliation = true`) without replaying the celebration animation.

## ADR-003: Single-Module Package Architecture
- **Decision**: Use a single `:app` Gradle module with strict package boundaries (`core.model`, `core.designsystem`, `core.preferences`, `core.audio`, `domain.torch`, `data.torch.android`, `feature.*`, `testing.fakes`).
- **Rationale**: Keeps build times fast and configuration clean for a focused utility without unnecessary multi-module boilerplate.

## ADR-004: No Backend, No Network, No Analytics
- **Decision**: Omit `INTERNET` permission and all third-party analytics/telemetry SDKs.
- **Rationale**: LUMI is an offline-first, privacy-first utility. Preferences are stored locally in DataStore with corruption recovery.

## ADR-005: Foreground-Scoped Auto-Off Timer & No Foreground Service in v1
- **Decision**: Auto-off uses a monotonic `SystemClock.elapsedRealtime()` coroutine in `LumiViewModel` and stores the deadline locally to reconcile on resume, without running a foreground service.
- **Rationale**: Android 14+ restricts camera-related foreground services, and a foreground service solely for a character or timer would add persistent notification overhead. This limitation is disclosed transparently in Settings and Help.

## ADR-006: Original Code-Drawn Character & Synthesized Audio
- **Decision**: Nima is drawn with original Compose `Canvas` vector paths, and UI chimes are synthesized in-memory via `AudioTrack`.
- **Rationale**: Guarantees 100% original IP, zero external asset licensing ambiguity, small APK size, and full responsiveness to state changes and reduced-motion settings.
