# 📖 TeunSpraak — User Guide (English)

> **Nederlandse versie:** [Gebruikershandleiding (Nederlands)](../nl/GEBRUIKERSHANDLEIDING.md)

Welcome to **TeunSpraak**, a free, open-source Dutch AAC (Augmentative and Alternative Communication) speech computer for Android tablets. This guide explains how parents, siblings, teachers, and therapists can install, customize, and use TeunSpraak.

---

## 1. Installing on an Android Tablet

### Option A — Download Ready-to-Install APK from GitHub Releases (Recommended)
1. On the Android tablet, open the **Releases** page of this GitHub repository.
2. Download the latest **`TeunSpraak-vX.Y.Z.apk`** file.
3. Tap the downloaded APK. If Android prompts you to allow *Install unknown apps*, enable it for your browser.
4. Tap **Install**, then launch **TeunSpraak**.

### Option B — Build from Source
See the [Developer Guide](./DEVELOPER_GUIDE.md).

---

## 2. Setting Up the Dutch Voice (TTS)

TeunSpraak uses Android's built-in Text-to-Speech engine configured for **Dutch (`nl-NL` / `nl-BE`)**, allowing it to speak **completely offline**.

1. Unlock **Edit Mode** by holding the **Beheer** (lock) button in the top-right corner for 2 seconds.
2. Tap **Stem & Instellingen** (*Voice & Settings*).
3. At the top you can see the Dutch voice status:
   - If multiple Dutch voices are installed, pick the voice that sounds clearest (prefer *Offline* voices).
   - If Dutch voice data is not downloaded yet, tap **Android steminstellingen openen** (*Open Android TTS settings*), select *Speech Recognition & Synthesis from Google*, download **Dutch (Netherlands)**, return to TeunSpraak, and tap **Stemmen vernieuwen** (*Refresh voices*).
4. Adjust **Spreeksnelheid** (*Speech rate*) and **Toonhoogte** (*Pitch*) and tap **Test stem** to preview.

---

## 3. Communicating in Speak Mode

- **Tap any pictogram:** TeunSpraak immediately speaks the Dutch word/phrase and appends it to the top sentence bar (when enabled).
- **Sentence Bar (*Zinsbalk*):**
  - **▶ Spreek:** speaks the entire composed sentence (works seamlessly even when mixing Dutch TTS tiles, recorded voice clips, and sound effects).
  - **⌫ Wis 1:** removes the last pictogram from the sentence.
  - **🗑️ Leeg:** clears the sentence and stops current speech.
- **🔔 Bel:** plays an instant attention bell.
- **📁 Folders:** tiles with a folder tab open sub-boards (*Eten & Drinken*, *Gevoelens*, *Spelen*, *Plekken*, *Lichaam & Hulp*). Use **← Terug** (*Back*) or **🏠 Start** (*Home*) to return.

### Color Coding (Fitzgerald Key)
Starter boards follow the standard AAC Fitzgerald Key color convention:
- **Yellow:** People (*Ik, Mama, Papa*)
- **Green:** Actions / verbs (*Wil, Meer, Klaar*)
- **Orange:** Food, drink & nouns (*Water, Appel, Brood*)
- **Blue:** Feelings & descriptions (*Blij, Moe, Koud*)
- **Pink:** Social & polite words (*Ja, Hallo, Dank je*)
- **Purple:** Places (*Thuis, School, Tuin*)
- **Red:** Important / Stop / Help (*Nee, Stop, WC, Pijn*)

---

## 4. Customizing Pictograms, Layouts & Sounds on the Tablet

1. Hold the **Beheer** lock button for **2 seconds** (or enter your PIN if PIN lock is active).
2. The orange **Edit Toolbar** appears.

### Grid Layout & Boards
- Tap **Indeling & Borden** (*Layout & Boards*).
- Adjust **Rows (1–6)** and **Columns (1–8)** or choose a preset (`2×3`, `3×4`, `3×5`, `4×5`, `4×6`).
- Change the board background color or create new category boards.

### Moving / Swapping Tiles
- Tap **Verplaatsen** (*Move*).
- Tap a tile, then tap any destination slot (empty slot or another tile to swap). Empty slots stay empty in Speak Mode to preserve motor planning.

### Creating or Editing a Pictogram Tile
Tap any `+` slot or existing tile to customize:
- **Type:** *Spreekknop* (Speak tile) or *Map* (Folder linking to another board).
- **Label & Spoken Phrase:** short button label (e.g., `Water`) with an optional longer Dutch sentence to speak (e.g., `Ik wil graag water drinken`).
- **Visual:**
  - Pick from **120+ searchable Dutch pictograms**.
  - Tap **Foto uit galerij** to pick any personal photo from the tablet.
  - Tap **Zelf tekenen** to draw a custom pictogram with your finger on the built-in drawing pad.
- **Audio:**
  - **Nederlandse stem (live):** live Dutch TTS (with optional per-tile speed & pitch).
  - **NL-stem opslaan als geluid:** generates and saves a permanent `.wav` audio file using the tablet's Dutch TTS voice.
  - **Zelf opnemen (microfoon):** record a voice or custom sound using the tablet microphone.
  - **Eigen geluidsbestand:** import `.mp3`, `.wav`, or `.m4a` files from the tablet.
  - **Geluidseffect:** choose from 6 built-in offline sound effects.

3. Tap the green **Klaar** (*Done*) button to re-lock Edit Mode.

---

## 5. Customizing via the Tablet Website (Web Studio via Hostname) 🌐

You can manage all boards comfortably from a **laptop, desktop, or phone** on the same Wi-Fi network.

1. Make sure both the tablet and your computer/phone are on the **same Wi-Fi network** and **TeunSpraak** is open on the tablet.
2. Open a web browser and go to:
   - **`http://teunspraak.local:8080`**
   - Or the tablet device hostname / IP URL shown in **Beheer → Stem & Instellingen → Web-beheer**.
3. In the browser Web Studio you can:
   - Create, rename, resize (`1–6` × `1–8`), and delete boards.
   - **Drag & drop** pictograms to reorganize layouts.
   - Upload photos from your computer, draw custom pictograms in the browser canvas, or pick from the built-in catalog.
   - Upload custom audio files or generate offline Dutch `.wav` clips using the tablet's Dutch TTS engine.
   - Click **🔊 Test op tablet** to hear any tile or voice test directly on the tablet.
   - All changes sync **instantly live** to the tablet screen.

### Custom Hostname & PIN Protection
- Under **Stem & Instellingen → Web-beheer**, customize the hostname (e.g., `teun-tablet` → `http://teun-tablet.local:8080`) and port.
- Enable **Pincode vragen op de website** to require the PIN before anyone on a shared school/care Wi-Fi network can make edits.

---

## 6. Backup & Restore

- **On the tablet:** **Beheer → Stem & Instellingen → Back-up & Herstel** → Export or Import JSON.
- **In the Web Studio:** click **💾 Back-up** in the top bar to download `TeunSpraak_backup.json`.

---

## 7. Troubleshooting

- **No Dutch speech audio:** check tablet media volume and verify the Dutch voice pack is installed under **Stem & Instellingen → Android steminstellingen openen**.
- **`http://teunspraak.local:8080` cannot be reached:**
  - Verify both devices are on the same Wi-Fi network (not a guest network with AP/client isolation).
  - Keep TeunSpraak open in the foreground on the tablet.
  - Try the fallback **IP address URL** (e.g., `http://192.168.1.42:8080`) shown in **Web-beheer** settings if `.local` (mDNS) is blocked by your router.
