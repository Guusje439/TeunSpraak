# 🛠️ TeunSpraak — Ontwikkelaarshandleiding (Nederlands)

> **English version:** [Developer Guide (English)](../en/DEVELOPER_GUIDE.md)  
> **Overdracht voor AI-agents & ontwikkelaars:** [AGENTS.md](../../AGENTS.md) • [docs/HANDOFF.md](../HANDOFF.md)

---

## 1. Technische Stack

- **Taal & UI:** Kotlin Multiplatform + Jetpack Compose / Compose Multiplatform (Material 3)
- **Build-systeem:** [Kotlin Toolchain (Amper)](https://kotlin-toolchain.org/) — geconfigureerd via `project.yaml`, `libs.versions.toml` en `<module>/module.yaml` (geen `build.gradle.kts`)
- **Serialisatie:** `kotlinx.serialization` (JSON)
- **Android-functies:**
  - `android.speech.tts.TextToSpeech` (live `nl-NL` / `nl-BE` spraak + `synthesizeToFile` naar `.wav`)
  - `MediaRecorder` / `MediaPlayer` / `AudioTrack` (opname, afspelen en offline PCM geluidseffecten)
  - Ingebouwde HTTP/1.1 webserver (`TeunSpraakWebServer`) + RFC 6762 mDNS `.local` responder & `NsdManager` (`MdnsHostnameAdvertiser`)
- **Licentie:** GNU General Public License v3.0 of nieuwer (`GPL-3.0-or-later`)

---

## 2. Projectstructuur

```text
TeunSpraak/
├── androidApp/                   # Android-app wrapper (MainActivity, Manifest, launcher-iconen, ProGuard)
├── iosApp/                       # iOS KMP-wrapper
├── shared/
│   ├── src/                      # Gedeelde Compose UI, modellen, catalogus, TeunSpraakController
│   ├── src@android/              # Android platform: TTS, audio, opslag, HTTP-webserver, mDNS, Web Studio HTML
│   ├── src@ios/                  # iOS platform (AVSpeechSynthesizer + stubs)
│   ├── test/                     # Gedeelde unit-tests (TeunSpraakControllerTest)
│   └── test@android/             # Android unit-tests (WebServerAndMdnsTest)
├── .github/workflows/
│   ├── ci.yml                    # Automatische tests + debug APK bij elke push/PR
│   └── release-apk.yml           # Automatische release APK build, ondertekening & GitHub Release
├── docs/
│   ├── HANDOFF.md                # Uitgebreide overdracht voor ontwikkelaars & AI-agents
│   ├── nl/                       # Nederlandse handleidingen
│   └── en/                       # Engelse handleidingen
├── AGENTS.md                     # Instructies voor AI-codeeragents
└── LICENSE                       # GNU GPLv3
```

---

## 3. Lokaal bouwen & testen

De wrappers `./kotlin` (macOS/Linux) en `.\kotlin.bat` (Windows) downloaden automatisch de juiste Kotlin Toolchain, JDK en Android SDK-onderdelen.

```bash
# Unit-tests uitvoeren (Android JVM)
./kotlin test -m shared -p android

# Debug APK bouwen
./kotlin build -m androidApp

# Release APK bouwen
./kotlin build -m androidApp -v release

# Direct draaien op een aangesloten Android tablet of emulator
./kotlin run -m androidApp
```

De gebouwde APK's verschijnen in:
- Debug: `build/tasks/_androidApp_buildAndroidDebug/`
- Release: `build/tasks/_androidApp_buildAndroidRelease/`

---

## 4. Automatisch APK releasen via GitHub Actions

De workflow [`.github/workflows/release-apk.yml`](../../.github/workflows/release-apk.yml) bouwt en publiceert automatisch een installeerbare **Android APK** bij elke GitHub Release.

### Een nieuwe release uitbrengen
1. **Via een Git-tag (aanbevolen):**
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
2. **Of handmatig op GitHub:** ga naar **Actions → Release Android APK → Run workflow**, vul een versienummer in (bijv. `v1.0.0`) en start de workflow.

De workflow voert automatisch uit:
1. Alle unit-tests (`./kotlin test -m shared -p android`)
2. Release APK build (`./kotlin build -m androidApp -v release`)
3. `zipalign` + `apksigner` ondertekening en handtekening-verificatie
4. SHA-256 checksum (`TeunSpraak-v1.0.0.apk.sha256`)
5. Aanmaken van een **GitHub Release** met de APK en tweetalige release-notes.

### Optioneel (aanbevolen): Vaste Release Keystore instellen
Zodat gebruikers nieuwe versies over een oude versie heen kunnen installeren zonder data te verliezen, stel je éénmalig een eigen release-keystore in via **GitHub Repository → Settings → Secrets and variables → Actions**:

1. Maak lokaal een keystore aan:
   ```bash
   keytool -genkey -v -keystore teunspraak-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias teunspraak
   ```
2. Zet de keystore om naar Base64:
   - PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("teunspraak-release.jks")) | Set-Clipboard`
   - macOS/Linux: `base64 -w 0 teunspraak-release.jks`
3. Voeg deze 4 secrets toe op GitHub:
   - `ANDROID_KEYSTORE_BASE64` — de Base64-string van je `.jks` bestand
   - `ANDROID_KEYSTORE_PASSWORD` — het wachtwoord van je keystore
   - `ANDROID_KEY_ALIAS` — bijv. `teunspraak`
   - `ANDROID_KEY_PASSWORD` — het wachtwoord van de sleutel

*(Zonder deze secrets werkt de workflow ook meteen: hij genereert dan automatisch een tijdelijke ondertekensleutel zodat de APK toch installeerbaar is op Android tablets.)*
