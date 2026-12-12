# AGENTS.md — AI Agent Instructions for TeunSpraak

> **Project:** TeunSpraak — Open-source Dutch AAC (Augmentative and Alternative Communication) speech computer for Android tablets, licensed under **GNU GPLv3 (`GPL-3.0-or-later`)**.
>
> **Detailed handoff:** Read [`docs/HANDOFF.md`](./docs/HANDOFF.md) before making architectural changes.

---

## 1. Build System & Verification Commands

This project uses the **Kotlin Toolchain (Amper)** — **NOT** standard Gradle (`build.gradle.kts` does not exist; configuration lives in `project.yaml`, `libs.versions.toml`, and `<module>/module.yaml`).

Always use the bundled wrapper script (`./kotlin` on macOS/Linux, `.\kotlin.bat` on Windows):

```bash
# Run Android unit tests in shared module (fast, ~1s after warm cache)
./kotlin test -m shared -p android

# Build debug Android APK
./kotlin build -m androidApp

# Build release Android APK
./kotlin build -m androidApp -v release

# Run directly on a connected Android tablet or emulator
./kotlin run -m androidApp
```

**Expected APK output locations:**
- Debug: `build/tasks/_androidApp_buildAndroidDebug/` (`*.apk`)
- Release: `build/tasks/_androidApp_buildAndroidRelease/` (`*.apk`)

**Before finishing any code change**, always run both:
1. `./kotlin test -m shared -p android`
2. `./kotlin build -m androidApp`

---

## 2. Repository Map

| Path | Purpose |
|---|---|
| `project.yaml`, `libs.versions.toml` | Root Kotlin Toolchain (Amper) module list & shared dependency catalog |
| `androidApp/` | Android application entry point (`MainActivity.kt`, `AndroidManifest.xml`, adaptive launcher icons, `proguard-rules.pro`, `module.yaml`) |
| `iosApp/` | iOS KMP wrapper (must stay compilable against `shared` expect/actual contracts) |
| `shared/src/` | Common KMP + Compose Multiplatform code (`App.kt`, domain models, Dutch pictogram catalog, default AAC boards, `TeunSpraakController`, platform interface, Material 3 UI) |
| `shared/src@android/` | Android implementations: Dutch `TextToSpeech` + `synthesizeToFile` WAV generator, `MediaRecorder`/`MediaPlayer`, PCM sound synthesizer, storage, **embedded HTTP Web Studio server** (`TeunSpraakWebServer.kt`, `TeunSpraakWebUi.kt`), and **mDNS `.local` hostname advertiser** (`MdnsHostnameAdvertiser.kt`) |
| `shared/src@ios/` | iOS `TeunSpraakPlatform` implementation (`AVSpeechSynthesizer` + stubs for Android-only features) |
| `shared/test/` & `shared/test@android/` | Unit tests (`TeunSpraakControllerTest.kt`, `WebServerAndMdnsTest.kt`, platform tests) |
| `.github/workflows/` | Automated CI (`ci.yml`) and APK GitHub Release deployment (`release-apk.yml`) |
| `docs/` | `HANDOFF.md`, Dutch docs (`docs/nl/`), and English docs (`docs/en/`) |

---

## 3. Core Product & Engineering Invariants

1. **Accessibility & Motor Planning First:**
   - The AAC pictogram grid (`PictogramGrid` in `shared/src/ui/TeunSpraakScreen.kt`) uses **explicit `(row, col)` coordinates**. Never reflow empty slots in speak mode—empty slots must stay blank placeholders so Teun's muscle memory is preserved.
   - Keep touch targets large, high-contrast, and clear. Never hide primary communication behind complex menus.
2. **Dutch-First UX:**
   - All user-facing UI strings inside the Android app and the embedded Web Studio (`TeunSpraakWebUi.kt`) must be in natural, friendly **Dutch** (`nl-NL`).
   - All TTS defaults must prioritize `nl-NL` (with `nl` / `nl-BE` fallback).
3. **Offline-First & Local-Only Privacy:**
   - Zero cloud dependencies, zero telemetry, zero external CDN requests (including inside `TeunSpraakWebUi.kt` — all CSS/JS must remain self-contained inline so it works on offline local Wi-Fi networks).
4. **Live Two-Way Tablet ↔ Web Sync:**
   - Any state change in `TeunSpraakController` must persist JSON (`saveConfigJson`), push the snapshot to `platform.updateWebServerSnapshot(...)`, and sync `configureWebServer(...)`.
   - Any `POST /api/data` update from the web server emits on `platform.externalDataUpdates`, which `TeunSpraakController` collects to update Compose UI immediately.
5. **KMP Expect/Actual Parity:**
   - Whenever you add a method or property to `TeunSpraakPlatform` (`shared/src/platform/TeunSpraakPlatform.kt`), you **must** update all four implementations:
     1. `AndroidTeunSpraakPlatform` (`shared/src@android/platform/AndroidTeunSpraakPlatform.kt`)
     2. `PreviewTeunSpraakPlatform` (bottom of `AndroidTeunSpraakPlatform.kt`)
     3. `IosTeunSpraakPlatform` (`shared/src@ios/platform/IosTeunSpraakPlatform.kt`)
     4. `FakeTeunSpraakPlatform` (`shared/test/TeunSpraakControllerTest.kt`)
6. **Amper `module.yaml` Rules:**
   - Use `serialization: enabled` under `settings.kotlin` and `- $kotlin.serialization.json` under `dependencies` (do not use deprecated `serialization: json`).
   - Keep `androidApp/proguard-rules.pro` updated if you add new `@Serializable` packages.
7. **GNU GPLv3 License Compliance:**
   - Include the `SPDX-License-Identifier: GPL-3.0-or-later` header on all new source files.
   - Only add dependencies compatible with GNU GPLv3.

---

## 4. Safe Testing Tips for Agents

- Do not start blocking long-running daemons in tests without closing sockets cleanly.
- `TeunSpraakControllerTest` uses `FakeTeunSpraakPlatform` + `Dispatchers.Unconfined` so tests run fast on JVM without needing an Android emulator.
- `WebServerAndMdnsTest` tests mDNS packet parsing/encoding and Web Studio HTML integrity directly on JVM.
