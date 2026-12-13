# LUMI — The Little Light Companion

*A little light. A lot of magic.*

LUMI is an offline-first, privacy-first Android flashlight application featuring **Nima**, an original anime-inspired companion. Touching Nima's offered hand activates your phone's real rear camera LED flashlight, followed by a celebratory falling light bulb that serves as the immediate OFF control.

> **Hardware Note:** LUMI uses your Android phone's built-in rear camera LED flash via `CameraManager.setTorchMode`. It is not an external light device, and it never opens a camera preview, takes photos, or records video.

## Key Features
- **Hardware-Truthful Flashlight Control:** Uses `CameraManager` and `CameraManager.TorchCallback` so the UI never celebrates ON before Android confirms the hardware state, and reconciles external Quick Settings or camera-busy changes automatically.
- **Original Companion (Nima):** Custom Compose `Canvas` illustration with multiple expressions (welcoming, anticipating, celebrating, goodnight, permission-denied, unavailable) and an accessible hand hit target (`>= 48dp`) plus a conventional labelled button.
- **Falling Bulb & Pop-Off Burst:** Spring-damped bulb descent on confirmed ON and a non-flashing pop-and-sparkle burst on confirmed OFF.
- **4 Curated Themes:** Midnight Mint (default), Lavender Dream, Warm Cream (light mode), and Soft Monochrome.
- **Accessibility & Comfort:** Full TalkBack semantics, system font scaling support, system reduced-motion awareness, Full / Gentle / Minimal animation modes, and a **Show companion character** toggle for a simple torch button mode.
- **Optional Sensory Feedback & Auto-Off:** In-memory synthesized UI chimes (off by default), hardware-checked haptics, foreground-scoped auto-off timer (Off, 1, 5, 10, 15, 30 min), and hardware torch strength slider on supported Android 13+ devices.
- **Offline Help, Privacy & Diagnostics:** Built-in troubleshooting guide, transparent permission list, on-device diagnostics, and creator credits (**The Fat L0RD** — *Crafted with code*).

## Toolchain & Configuration
- **Package / Application ID:** `com.thefatl0rd.lumi` (debug: `com.thefatl0rd.lumi.debug`)
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 36 (Android 16)
- **Compile SDK:** 37
- **JDK:** 17
- **Android Gradle Plugin:** `9.1.1` (built-in Kotlin `2.2.10`)
- **Gradle:** `9.3.1`
- **Jetpack Compose BOM:** `2026.09.00`
- **Persistence:** AndroidX DataStore Preferences `1.3.0`
- **Navigation:** Navigation Compose `2.10.1`

## Permissions
| Permission | Purpose |
| --- | --- |
| `android.permission.CAMERA` | Required by Android to control the rear LED flash via `CameraManager.setTorchMode`. Requested in context only when the user taps to turn the flashlight on. |

LUMI declares **no** `INTERNET`, location, microphone, storage, contacts, or notification permissions, and includes **no** analytics, ads, or backend.

## Architecture & Docs
- **Single-module clean package structure:** `core.model`, `core.designsystem`, `core.preferences`, `core.audio`, `domain.torch`, `data.torch.android`, `feature.home`, `feature.settings`, `feature.help`, `feature.about`, and `testing.fakes`.
- [Architecture Decision Records](docs/ARCHITECTURE_DECISIONS.md)
- [Asset Register & Licenses](ASSETS_AND_LICENSES.md)
- [Manual Physical-Device QA Checklist](docs/MANUAL_QA_CHECKLIST.md)

## Building Locally
1. Open `lumi-android` in Android Studio (or ensure JDK 17, Android SDK, and Gradle 9.3.1 are installed).
2. Run unit tests, lint, and debug APK build:
   ```bash
   gradle testDebugUnitTest lintDebug assembleDebug
   ```
   *(If generating a local Gradle wrapper first, run `gradle wrapper --gradle-version 9.3.1`, then use `./gradlew`.)*
3. The debug APK will be generated at:
   `app/build/outputs/apk/debug/app-debug.apk`

## Getting the APK from GitHub Actions
1. Push this project to a GitHub repository (or trigger **LUMI Android CI** manually from the **Actions** tab via `workflow_dispatch`).
2. Wait for the **Test, Lint & Build Debug APK** job in `.github/workflows/android-ci.yml` to finish.
3. Scroll to **Artifacts** at the bottom of the workflow run summary and download **`lumi-debug-apk`**.
4. Extract the `.zip` archive to locate `app-debug.apk`.
5. Transfer `app-debug.apk` to your Android phone, tap it to install (allow installation from your browser/files app if Android prompts), and test!

> **Note:** `app-debug.apk` is a debug build intended for testing and is not signed for public Play Store distribution.

## Known Limitations
- **Auto-Off Scope:** Auto-off runs while LUMI is active in the foreground; if Android stops the process in the background, LUMI reconciles the hardware state on next launch.
- **Physical Hardware Verification:** Real rear-LED toggling requires a physical Android phone with a flash unit and cannot be verified on an emulator or headless CI runner.
