# 🗣️ TeunSpraak

> 🇳🇱 **[Nederlandse README](./README.md)** | 🇬🇧 **English**  
> 📖 [User Guide (EN)](./docs/en/USER_GUIDE.md) • [Gebruikershandleiding (NL)](./docs/nl/GEBRUIKERSHANDLEIDING.md) • [Developer Guide (EN)](./docs/en/DEVELOPER_GUIDE.md) • [Ontwikkelaars (NL)](./docs/nl/ONTWIKKELAARS.md) • 🤖 [Agent Handoff](./AGENTS.md)

**TeunSpraak** is a free, open-source **Dutch AAC (Augmentative and Alternative Communication) speech computer** designed for **Android tablets** — created for **Teun** and for anyone who communicates using pictograms and sound.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](./LICENSE)

---

## ✨ Key Features

- **🖼️ Pictogram Communication & Sentence Strip**
  - Large, full-screen tablet grid with fixed `(row, col)` positions (*motor planning*) so pictograms never shift unexpectedly.
  - Optional top **sentence strip** (*zinsbalk*) to combine multiple pictograms and speak complete Dutch sentences (including mixed TTS + custom audio clips).
  - Ships ready-to-use with 6 Dutch starter boards (*Home, Food & Drink, Feelings, Play, Places, Body & Help*) styled with the **Fitzgerald Key** AAC color system.

- **🎨 Fully Customizable Layouts & Pictograms**
  - Customize grid size per board (**1–6 rows × 1–8 columns**), background colors, and category folders.
  - Move or swap tiles cleanly in Edit Mode.
  - Choose from **120+ searchable Dutch pictograms**, import **personal photos** from the tablet gallery, or **draw custom pictograms** directly on the built-in drawing pad.

- **🔊 Dutch Voice (TTS) & Custom Audio Studio**
  - **Live Dutch Text-to-Speech (`nl-NL` / `nl-BE`):** offline-capable Dutch voices with configurable global and per-tile speech rate and pitch.
  - **Dutch TTS-to-WAV Sound Generator:** synthesize any Dutch phrase into a saved `.wav` file attached to a button.
  - **Built-in Microphone Recorder:** record family voices or fun custom sounds directly on the tablet.
  - **Audio File Importer:** attach `.mp3`, `.wav`, or `.m4a` clips from device storage.
  - **Offline Built-in Sound Effects:** attention bell 🔔, happy chime 🎵, cheer 🎉, pop 🫧, yes and no tones.

- **🌐 Browser-Based Web Studio via Tablet Hostname**
  - TeunSpraak runs an embedded HTTP web server with **mDNS (`.local`)** hostname advertising directly on the tablet.
  - From any laptop, PC, or phone on the same Wi-Fi network, open **`http://teunspraak.local:8080`** (or your custom hostname / tablet hostname / LAN IP).
  - Edit boards, drag & drop tiles, upload photos/audio, draw pictograms, generate Dutch WAVs, and test speech directly on the tablet — **all changes sync live to Teun's tablet screen**.
  - Optional PIN protection for shared school or care Wi-Fi networks.

- **🔒 Caregiver Lock & Backups**
  - Protected Edit Mode (2-second long-press lock or optional PIN) prevents accidental edits while communicating.
  - **JSON Export & Import** for easy backups and sharing board layouts.
  - **High-Contrast Mode** built in.

---

## 📥 Download & Install (Android Tablet)

Installable Android APKs are built and published automatically via **GitHub Releases**:

1. Open the **Releases** tab on GitHub.
2. Download the latest **`TeunSpraak-vX.Y.Z.apk`** onto the Android tablet.
3. Tap the downloaded APK and choose **Install**.

See the complete [User Guide (English)](./docs/en/USER_GUIDE.md) for step-by-step instructions on Dutch voice setup, editing boards, and using the Web Studio.

---

## 🛠️ Building & Releasing

```bash
# Run unit tests
./kotlin test -m shared -p android          # macOS / Linux
.\kotlin.bat test -m shared -p android      # Windows

# Build Android APK (debug / release)
./kotlin build -m androidApp                # Debug
./kotlin build -m androidApp -v release     # Release
```

Every push to `main` (as well as `v*` tag pushes or manual GitHub Actions runs) automatically bumps the semantic version (`versionName` & `versionCode`), builds and signs the Android release APK, generates a **changelog including automated potential bugs & risk areas** in **GitHub Releases** and [`CHANGELOG.md`](./CHANGELOG.md). Include `[no release]` in a commit message to skip a release, or push a tag explicitly:
```bash
git tag v1.0.0
git push origin v1.0.0
```

See the [Developer Guide (English)](./docs/en/DEVELOPER_GUIDE.md) and the AI Agent & Engineering Handoff ([`AGENTS.md`](./AGENTS.md) & [`docs/HANDOFF.md`](./docs/HANDOFF.md)) for architecture details, API docs, and signing setup.

---

## 🤝 Contributing

Contributions, ideas, new pictograms, and bug fixes are very welcome! See [CONTRIBUTING.md](./CONTRIBUTING.md).

## 📄 License

TeunSpraak is free software released under the **GNU General Public License v3.0 (GPL-3.0-or-later)**.  
See [LICENSE](./LICENSE) for the full license text.
