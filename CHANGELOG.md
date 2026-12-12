# 📋 Changelog — TeunSpraak

All notable changes, automated Android APK releases, and potential bug/risk notes for **TeunSpraak** are documented in this file.

> This file is automatically updated on every release by [`.github/workflows/release-apk.yml`](./.github/workflows/release-apk.yml) and [`.github/scripts/generate_release_notes.py`](./.github/scripts/generate_release_notes.py).

---

## [v1.0.0] — 2026-12-12

**Android Version:** `1.0.0` (`versionCode: 10000`) • **Tests:** 12/12 unit tests passed (0 failed) • **Changed files:** 78

### ✨ New Features / Nieuwe functies
- Add CI/CD workflows, ProGuard rules, and bilingual documentation (`dc457a8`)

### 🔧 Maintenance & Other Changes
- Automate versioned Android APK releases and changelog generation (`d2f1b48`)
- Initial commit: TeunSpraak AAC app (`02ad56b`)

### ⚠️ Potential Bugs & Risk Areas / Mogelijke bugs & aandachtspunten
- **APK upgrade signing conflict:** This APK was signed with a temporary GitHub Actions key. Installing over a previous release on a tablet may fail with *App not installed* until the old build is uninstalled (configure persistent keystore secrets to avoid this).
- **Saved JSON compatibility (`TeunSpraakModels.kt`):** Data models changed. Verify existing saved `teunspraak_config.json` files and exported JSON backups still load cleanly without missing required fields (all new fields must keep default values).
- **Android permissions & manifest (`AndroidManifest.xml`):** Manifest changed. Test fresh installation and runtime permission prompts (microphone / network / TTS discovery) on Android 11+ tablets.
- **Local Wi-Fi Web Studio & mDNS (`.local`):** Network/web files changed. On guest Wi-Fi networks with AP/client isolation or routers blocking UDP 5353 multicast, `http://teunspraak.local:8080` may not resolve — test the LAN IP fallback and live tablet sync.
- **Dutch TTS / Audio / MediaRecorder (`AndroidTeunSpraakPlatform.kt`):** Platform audio code changed. Test Dutch TTS offline voice playback, WAV generation (`synthesizeToFile`), microphone recording permissions, and audio cleanup on activity pause/destroy.
- **Tablet AAC grid & motor planning (`TeunSpraakScreen.kt`):** UI layout changed. Verify empty slots do NOT reflow in Speak Mode, touch targets stay large on landscape & portrait tablets, and the 2-second parent lock still unlocks Edit Mode reliably.
- **Release minification / serialization (`module.yaml` / `proguard-rules.pro`):** Build config changed. Smoke-test saving/loading boards and opening the Web Studio on the signed release APK (not just debug).
- **Potential `NullPointerException` (`!!` operator) in Kotlin code:** Detected non-null assertions in `TileEditorDialog.kt` (5×). Verify null paths on real devices.
- **Silently swallowed exceptions (`catch {}`):** Found in `TeunSpraakWebUi.kt` (1×). Failures in I/O, audio, or networking may be hidden from users.
- **Compiler/build warnings (1 detected):** `WARNING: Local package `cmdline-tools;latest` doesn't have `package.xml` at /usr/local/lib/android/sdk/cmdline-tools/latest. Trying to redow`.

---
