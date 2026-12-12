# TeunSpraak — Engineering & AI Agent Handoff

> **Last updated:** 2026-12-12  
> **License:** GNU General Public License v3.0 or later (`GPL-3.0-or-later`)  
> **Target platform:** Android Tablets (primary), Kotlin Multiplatform / Compose Multiplatform (`shared` + `androidApp` + `iosApp`)  
> **Build tool:** Kotlin Toolchain (Amper) `0.14.1` via `./kotlin` and `.\kotlin.bat`

This document gives human developers and AI coding agents everything needed to pick up work on **TeunSpraak** cleanly without reverse-engineering the codebase.

---

## 1. Mission & Product Summary

**TeunSpraak** is a free, open-source Dutch AAC (Augmentative and Alternative Communication / *spraakcomputer*) app built for **Teun** and other children/adults who communicate using pictograms and sound on an Android tablet.

### Implemented Feature Set (Current State)
- **Speak Mode (AAC Communication):**
  - Full-screen proportional pictogram grid with fixed `(row, col)` motor-planning slots.
  - Optional top **sentence strip** (*zinsbalk*) that composes multiple tiles and speaks the full Dutch sentence or mixed TTS + custom audio sequence.
  - Quick attention bell button (`🔔`) and folder navigation (`Terug` / `Start`).
  - 6 pre-populated Dutch AAC starter boards (*Startbord van Teun, Eten & Drinken, Gevoelens, Spelen, Plekken, Lichaam & Hulp*) using **Fitzgerald Key** AAC colors.
  - **Parent/caregiver lock** on Edit Mode (default: 1.6s long-press on the lock button; optional PIN code or unlocked).
- **On-Tablet Customization (Edit Mode):**
  - Per-board grid sizing (**1–6 rows × 1–8 columns**), board background colors, create/delete boards, and tile move/swap mode.
  - **Tile Editor:** speak button vs. folder button, label + separate longer Dutch spoken phrase, Fitzgerald Key color swatches, **120+ searchable Dutch pictograms**, gallery photo picker (downscaled to 512px PNG), and an **integrated finger-drawing pad** (`DrawingPadDialog`).
- **Dutch Voice & Audio Studio:**
  - Live **Dutch TTS (`nl-NL` / `nl-BE`)** via Android `TextToSpeech` with voice picker, global & per-tile speech rate and pitch, and shortcut to Android TTS settings.
  - **Dutch TTS-to-WAV generator** (`synthesizeToFile`) so Dutch speech can be baked into an offline `.wav` sound clip per tile.
  - **Microphone voice/sound recorder** (`MediaRecorder` AAC `.m4a` with runtime `RECORD_AUDIO` permission).
  - **Device audio file importer** (`.mp3`, `.wav`, `.m4a`, `.ogg`).
  - **6 offline synthesized PCM sound effects** (`AudioTrack` via `SoundSynthesizer`: bell, happy, cheer, pop, yes, no).
- **Local Web Studio (Accessible via Tablet Hostname):**
  - Embedded zero-dependency HTTP/1.1 server (`TeunSpraakWebServer`) running inside the Android app (default port `8080`, fallback ports if busy).
  - **mDNS `.local` Hostname Responder + Android NsdManager** (`MdnsHostnameAdvertiser`): advertises both the configured hostname (default `http://teunspraak.local:8080`) and the Android tablet's device hostname (`http://<tablet-name>.local:8080`), plus displays the LAN IP fallback.
  - Full single-page Dutch Web Studio (`TeunSpraakWebUi`) supporting drag-and-drop grid editing, board creation/resizing, photo uploads, browser drawing pad, audio uploads, remote Dutch WAV synthesis on the tablet, live **"Test op tablet"** playback, JSON backup/restore, and optional PIN protection.
  - **Live two-way sync:** changes saved in the browser immediately update the tablet UI via `externalDataUpdates: SharedFlow<TeunSpraakData>`.
- **Persistence & Backups:**
  - Atomic JSON save/load to `<appFilesDir>/teunspraak/teunspraak_config.json`.
  - Media files stored locally in `<appFilesDir>/teunspraak/images/` and `audio/`.
  - JSON export/import via Android Storage Access Framework (SAF) and via the Web Studio.
- **CI & Automated GitHub Releases:**
  - `.github/workflows/ci.yml` runs unit tests + builds debug APK on push/PR.
  - `.github/workflows/release-apk.yml` builds, signs, checksums, and attaches the installable Android APK to a GitHub Release on `v*` tags or manual dispatch.

---

## 2. Architecture Overview

```mermaid
flowchart LR
    subgraph Tablet["Android Tablet (TeunSpraak App)"]
        UI["Compose UI\n(TeunSpraakScreen + Dialogs)"]
        CTRL["TeunSpraakController\n(StateFlow + JSON Persistence)"]
        PLAT["AndroidTeunSpraakPlatform\n(TTS, WAV Synth, Mic, AudioTrack, Storage)"]
        WEB["TeunSpraakWebServer\n(HTTP/1.1 REST + Embedded HTML)"]
        MDNS["MdnsHostnameAdvertiser\n(mDNS 224.0.0.251:5353 + NsdManager)"]
    end

    Browser["Caregiver Browser\nhttp://teunspraak.local:8080"]

    UI <--> CTRL
    CTRL <--> PLAT
    PLAT <--> WEB
    WEB --> MDNS
    Browser <-->|"HTTP + JSON + Media\n(Same Wi-Fi LAN)"| WEB
    Browser -.->|"mDNS Query (*.local)"| MDNS
```

### Lifecycle Wiring on Android
- `androidApp/src/MainActivity.kt` attaches `AndroidTeunSpraakPlatform` via `AndroidPlatformHolder.attachActivity(this)` in `onCreate` (before `setContent`, so `ActivityResultLauncher` registrations happen safely before `STARTED`).
- `onResume()` calls `refreshVoices()` and `refreshWebServerNetwork()` (handles user returning from Android TTS settings or switching Wi-Fi networks).
- `onDestroy()` detaches and stops TTS, audio, recorder, HTTP server, and mDNS responder when `isFinishing` is true.

---

## 3. Detailed File Map

### Shared Module (`shared/src/`)
| File | Responsibility |
|---|---|
| `App.kt` | Compose entry point delegating to `TeunSpraakScreen()` |
| `model/TeunSpraakModels.kt` | All `@Serializable` models (`TeunSpraakData`, `Board`, `Tile`, `TileVisual`, `TileAudio`, `AppSettings`, `VoiceOption`, `SoundEffectPreset`, `AacColorPreset`) + runtime models (`WebServerStatus`, `SpeechEngineState`, `GridPosition`, `DrawingStroke`) + `TeunSpraakPresets` |
| `data/PictogramCatalog.kt` | 120+ Dutch pictograms organized into 10 categories with Dutch search keywords |
| `data/DefaultBoards.kt` | Default 6 Dutch AAC starter boards |
| `platform/TeunSpraakPlatform.kt` | Multiplatform platform abstraction (`expect fun rememberTeunSpraakPlatform()`) |
| `state/TeunSpraakController.kt` | Central controller: speak mode, sentence strip sequencing, folder stack navigation, edit/move mode, board & tile CRUD, JSON persistence, and two-way web server sync |
| `ui/TeunSpraakScreen.kt` | Main tablet layout: top communication/sentence bar, parent-lock edit button, edit toolbar (with active web URL), proportional `PictogramGrid` |
| `ui/components/PictogramTileCard.kt` | Individual AAC tile card (folder tab, adaptive emoji/image sizing, audio badges, Fitzgerald Key border) & `EmptyGridSlotCard` |
| `ui/components/TileEditorDialog.kt` | Full tile editor (symbol catalog, gallery photo, drawing pad, Dutch TTS/WAV/mic/import/effect studio) |
| `ui/components/DrawingPadDialog.kt` | Touch drawing canvas exporting normalized strokes to 512×512 PNG |
| `ui/components/BoardManagerDialog.kt` | Row/column steppers (1–6 × 1–8), grid presets, background colors, board switcher & creation/deletion |
| `ui/components/SettingsDialog.kt` | Dutch TTS voice selection, speed/pitch, communication toggles, high contrast, parent lock, **Web-beheer (hostname/port/PIN)**, JSON backup/restore, GPLv3 notice |
| `ui/components/PinLockDialog.kt` | PIN entry dialog for caregiver edit mode |
| `ui/icons/AppIcons.kt` | Lightweight custom Compose `ImageVector` icons (avoids heavy Material extended icons artifact) |
| `ui/theme/TeunSpraakTheme.kt` | Light & High-Contrast Material 3 themes + hex color parsing/contrast helpers |

### Android Platform (`shared/src@android/`)
| File | Responsibility |
|---|---|
| `platform/AndroidTeunSpraakPlatform.kt` | Android implementation of `TeunSpraakPlatform`, `AndroidPlatformHolder`, `SoundSynthesizer`, and `PreviewTeunSpraakPlatform` |
| `web/TeunSpraakWebServer.kt` | Multi-threaded coroutine HTTP/1.1 server on `ServerSocket` with REST API, binary media upload/download, and optional PIN header auth (`X-TeunSpraak-Pin`) |
| `web/TeunSpraakWebUi.kt` | Self-contained Dutch HTML/CSS/JS Web Studio UI (zero external CDNs) |
| `web/MdnsHostnameAdvertiser.kt` | `NetworkHelper` (hostname sanitization, device name & Wi-Fi IPv4 discovery) + RFC 6762 mDNS A-record responder + `NsdManager` `_http._tcp.` advertisement |

### Tests
| File | What It Tests |
|---|---|
| `shared/test/TeunSpraakControllerTest.kt` | Default boards, Dutch TTS speaking, sentence bar composition, folder navigation, custom board/tile CRUD, tile swapping, JSON reload persistence, and live web-update synchronization |
| `shared/test@android/WebServerAndMdnsTest.kt` | Hostname sanitization, mDNS DNS query packet parsing, mDNS authoritative A-record packet generation, and Web Studio HTML endpoint integrity |

---

## 4. Web API Contract (`TeunSpraakWebServer`)

All write endpoints and `/api/state` check the `X-TeunSpraak-Pin` header when `settings.webRequirePin == true`.

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/` | Serves the embedded Dutch Web Studio HTML (`TeunSpraakWebUi.buildHtml()`) |
| `GET` | `/api/state` | Returns `{ authRequired, authenticated, data, speechState, presets, catalog, serverInfo }` |
| `POST` | `/api/auth/check` | Verifies `{ "pin": "1234" }` → `{ "ok": true/false }` |
| `POST` | `/api/data` | Replaces `TeunSpraakData`, persists JSON, and live-updates tablet UI |
| `POST` | `/api/speak` | Plays `{ text, speechRate, pitch }`, `{ boardId, tileId }`, `{ audioFileName }`, or `{ effectId }` directly on the tablet |
| `POST` | `/api/tts/generate` | Synthesizes Dutch TTS on tablet to WAV → `{ "fileName": "web_tts_xxxx.wav" }` |
| `GET` | `/api/media/image/<name>` | Streams saved PNG/JPG image from `teunspraak/images/` |
| `POST` | `/api/media/image` | Raw image bytes → downscales to max 512px PNG → `{ "fileName": "web_img_xxxx.png" }` |
| `GET` | `/api/media/audio/<name>` | Streams saved audio from `teunspraak/audio/` |
| `POST` | `/api/media/audio` | Raw audio bytes (extension via `X-File-Ext` header) → `{ "fileName": "web_aud_xxxx.<ext>" }` |
| `POST` | `/api/reset` | Restores default Dutch starter boards while keeping user settings |

---

## 5. Known Limitations & High-Value Next Steps (Backlog)

Future contributors and AI agents can pick up any of these cleanly:

1. **Full ZIP Backup (JSON + Images + Audio):**
   - Currently JSON export/import saves board structure, text, colors, and filenames, while custom images and recordings live in `filesDir/teunspraak/{images,audio}`. Packaging them into a `.teunspraak.zip` archive would allow complete cross-tablet transfers including photos and recordings.
2. **ARASAAC / Open-Source Pictogram Pack Import:**
   - Currently uses 120+ built-in symbols/emojis + user photos + finger drawings. Integrating optional offline ARASAAC (CC BY-NC-SA) or Mulberry Symbols (CC BY-SA — GPLv3-compatible!) vector packs would be a huge AAC upgrade.
3. **Foreground Service for Background Web Server:**
   - Currently `TeunSpraakWebServer` runs while the app is open in the foreground. Adding an optional Android Foreground Service (`connectedDevice` / `specialUse`) with a persistent notification would keep the Web Studio reachable even if the tablet screen dims.
4. **Browser Microphone Recording in Web Studio:**
   - Currently the Web Studio supports uploading audio files and generating Dutch TTS WAVs; recording directly in the browser via `MediaRecorder` API is restricted by browsers on plain HTTP (`http://*.local`), though works on `localhost`. Adding an optional self-signed HTTPS mode or companion recorder flow could unlock direct browser mic recording.
5. **Switch Scanning / Dwell Time Accessibility:**
   - Adding optional dwell-to-click delay or accidental double-tap debounce (configurable in `AppSettings`) for children with motor challenges.
6. **Multiple User Profiles:**
   - Support switching between profiles (e.g., *Thuis* vs. *School*, or multiple children) with separate board sets.
7. **Automated Instrumented UI Tests:**
   - Add Compose UI tests (`androidTest`) verifying grid tap-to-speak and edit-mode unlock flows on an Android emulator.

---

## 6. Release & Signing Notes

- See `.github/workflows/release-apk.yml` and `.github/scripts/generate_release_notes.py` for the automated GitHub Release pipeline.
- Every push to `main`/`master` (unless marked `[skip ci]` / `[no release]`), every `v*` tag push, or manual `workflow_dispatch` automatically:
  1. Computes the next semantic version (`v1.0.0`, `v1.0.1`, etc.) and stamps `versionName` + monotonic `versionCode` into `androidApp/module.yaml`.
  2. Runs unit tests, builds & aligns & signs the Android release APK, and computes `.sha256`.
  3. Generates categorized release notes **including an automated Potential Bugs & Risk Areas analysis** from the git diff, touched subsystems, static code checks, and build/test logs, and prepends it to `CHANGELOG.md`.
  4. Publishes a versioned **GitHub Release** with `TeunSpraak-vX.Y.Z.apk`, `.sha256`, and `CHANGELOG-vX.Y.Z.md`.
- For **consistent app upgrades without uninstalling**, configure these four optional GitHub Repository Secrets:
  - `ANDROID_KEYSTORE_BASE64`
  - `ANDROID_KEYSTORE_PASSWORD`
  - `ANDROID_KEY_ALIAS`
  - `ANDROID_KEY_PASSWORD`
- If those secrets are not yet set, the workflow automatically generates an ephemeral signing keystore so the release APK is still immediately installable on Android tablets (and flags the upgrade caveat in the Potential Bugs section).
