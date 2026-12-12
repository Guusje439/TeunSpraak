# 🛠️ TeunSpraak — Developer Guide (English)

> **Nederlandse versie:** [Ontwikkelaarshandleiding (Nederlands)](../nl/ONTWIKKELAARS.md)  
> **AI Agent & Engineering Handoff:** [AGENTS.md](../../AGENTS.md) • [docs/HANDOFF.md](../HANDOFF.md)

---

## 1. Tech Stack

- **Language & UI:** Kotlin Multiplatform + Jetpack Compose / Compose Multiplatform (Material 3)
- **Build System:** [Kotlin Toolchain (Amper)](https://kotlin-toolchain.org/) — configured via `project.yaml`, `libs.versions.toml`, and `<module>/module.yaml` (no `build.gradle.kts`)
- **Serialization:** `kotlinx.serialization` (JSON)
- **Android Platform Services:**
  - `android.speech.tts.TextToSpeech` (live `nl-NL` / `nl-BE` speech + `synthesizeToFile` to `.wav`)
  - `MediaRecorder` / `MediaPlayer` / `AudioTrack` (voice recording, playback, and offline PCM sound effects)
  - Embedded HTTP/1.1 Web Server (`TeunSpraakWebServer`) + RFC 6762 mDNS `.local` responder & `NsdManager` (`MdnsHostnameAdvertiser`)
- **License:** GNU General Public License v3.0 or later (`GPL-3.0-or-later`)

---

## 2. Project Structure

```text
TeunSpraak/
├── androidApp/                   # Android application entry point (MainActivity, Manifest, icons, ProGuard)
├── iosApp/                       # iOS KMP wrapper
├── shared/
│   ├── src/                      # Shared Compose UI, models, Dutch pictogram catalog, TeunSpraakController
│   ├── src@android/              # Android platform: TTS, audio, storage, HTTP server, mDNS, Web Studio HTML
│   ├── src@ios/                  # iOS platform (AVSpeechSynthesizer + stubs)
│   ├── test/                     # Common unit tests (TeunSpraakControllerTest)
│   └── test@android/             # Android unit tests (WebServerAndMdnsTest)
├── .github/workflows/
│   ├── ci.yml                    # Automated tests + debug APK build on push/PR
│   └── release-apk.yml           # Automated signed release APK build & GitHub Release publishing
├── docs/
│   ├── HANDOFF.md                # Full engineering & AI agent handoff
│   ├── nl/                       # Dutch documentation
│   └── en/                       # English documentation
├── AGENTS.md                     # Instructions for AI coding agents
└── LICENSE                       # GNU GPLv3
```

---

## 3. Building & Testing Locally

The `./kotlin` (macOS/Linux) and `.\kotlin.bat` (Windows) wrappers automatically bootstrap the pinned Kotlin Toolchain, JDK, and Android SDK tools.

```bash
# Run unit tests (Android JVM)
./kotlin test -m shared -p android

# Build debug APK
./kotlin build -m androidApp

# Build release APK
./kotlin build -m androidApp -v release

# Run directly on a connected Android tablet or emulator
./kotlin run -m androidApp
```

Generated APK locations:
- Debug: `build/tasks/_androidApp_buildAndroidDebug/`
- Release: `build/tasks/_androidApp_buildAndroidRelease/`

---

## 4. Automated GitHub Release APK Deployment

The workflow [`.github/workflows/release-apk.yml`](../../.github/workflows/release-apk.yml) automatically builds, signs, verifies, and publishes an installable **Android APK** to GitHub Releases.

### Triggering a Release
1. **Push a version tag (recommended):**
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
2. **Or run manually on GitHub:** open **Actions → Release Android APK → Run workflow**, enter a version tag (e.g., `v1.0.0`), and click **Run workflow**.

The workflow automatically:
1. Runs all unit tests (`./kotlin test -m shared -p android`).
2. Builds the release APK (`./kotlin build -m androidApp -v release`).
3. Runs `zipalign` + `apksigner` signing and verifies the APK signature.
4. Generates a SHA-256 checksum (`TeunSpraak-v1.0.0.apk.sha256`).
5. Publishes a **GitHub Release** with bilingual Dutch/English release notes and the attached APK.

### Optional (Recommended): Configure a Persistent Release Keystore
To allow tablets to upgrade smoothly between releases without uninstalling first, configure these 4 secrets in **GitHub Repository → Settings → Secrets and variables → Actions**:

1. Generate a keystore locally:
   ```bash
   keytool -genkey -v -keystore teunspraak-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias teunspraak
   ```
2. Encode to Base64:
   - PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("teunspraak-release.jks")) | Set-Clipboard`
   - macOS/Linux: `base64 -w 0 teunspraak-release.jks`
3. Add these GitHub Actions secrets:
   - `ANDROID_KEYSTORE_BASE64` — Base64 content of your `.jks` file
   - `ANDROID_KEYSTORE_PASSWORD` — keystore password
   - `ANDROID_KEY_ALIAS` — key alias (e.g. `teunspraak`)
   - `ANDROID_KEY_PASSWORD` — key password

*(If these secrets are not yet configured, the workflow automatically generates a temporary signing key so your first release still produces an installable APK out of the box.)*
