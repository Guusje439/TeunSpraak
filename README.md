# 🗣️ TeunSpraak

**TeunSpraak** is een gratis, open-source **Nederlandse spraakcomputer (AAC / Ondersteunde Communicatie)** speciaal ontworpen voor **Android tablets**, gemaakt voor **Teun** en voor iedereen die baat heeft bij communiceren met pictogrammen en geluid.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](./LICENSE)

---

## ✨ Belangrijkste functies

- **🖼️ Communiceren met pictogrammen & zinsbalk**
  - Groot, overzichtelijk raster dat het hele tabletscherm benut.
  - Vaste posities in het raster (*motor planning*), zodat pictogrammen altijd op dezelfde plek blijven staan.
  - Zinsbalk bovenaan om losse woorden of hele zinnen in het Nederlands achter elkaar uit te spreken (optioneel aan/uit te zetten).
  - Direct klaar voor gebruik met Nederlandse startborden (*Startbord, Eten & Drinken, Gevoelens, Spelen, Plekken, Lichaam & Hulp*) met het bekende **Fitzgerald Key** AAC-kleurensysteem.

- **🎨 Zelf pictogrammen en indelingen maken**
  - Pas per bord het aantal **rijen (1–6)** en **kolommen (1–8)** aan.
  - Maak nieuwe borden (mappen/categorieën) aan en koppel knoppen aan mappen.
  - Verplaats of ruil knoppen eenvoudig op het scherm.
  - Kies uit **120+ ingebouwde Nederlandse pictogrammen**, kies een **eigen foto** uit de galerij van de tablet, of **teken zelf een pictogram** op het ingebouwde tekenbord!

- **🔊 Nederlandse stem & eigen geluiden maken**
  - **Nederlandse spraaksynthese (TTS):** Laat elke zelf geschreven Nederlandse tekst uitspreken met de Nederlandse stem op de tablet (keuze uit geïnstalleerde `nl-NL` / `nl-BE` stemmen, plus instelbare spreeksnelheid en toonhoogte — zowel algemeen als per knop!).
  - **Nederlandse stem opslaan als geluid (`.wav`):** Genereer direct een Nederlands geluidsbestand vanuit tekst en koppel het aan een knop.
  - **Zelf opnemen met de microfoon:** Neem je eigen stem, familieleden of grappige geluiden op.
  - **Eigen geluidsbestanden importeren:** Kies `.mp3`, `.wav` of `.m4a` bestanden vanaf de tablet.
  - **Ingebouwde geluidseffecten:** Inclusief aandacht-bel 🔔, blij deuntje 🎵, hoera 🎉, plop 🫧, ja- en nee-toon (volledig offline).

- **🌐 Aanpassen via eigen website op de tablet (via hostname)**
  - TeunSpraak start automatisch een ingebouwde webserver op de tablet met **mDNS (`.local`)** hostname-ondersteuning.
  - Open op een laptop, pc of telefoon (op hetzelfde Wi-Fi netwerk) eenvoudig **`http://teunspraak.local:8080`** (of de eigen gekozen tablet-hostname / het IP-adres).
  - Pas pictogrammen, indelingen (ook via drag & drop), foto's, tekeningen, geluidsbestanden, Nederlandse stem-generatie en instellingen comfortabel aan vanuit je browser — **alle wijzigingen verschijnen direct live op het scherm van de tablet**!
  - Optioneel te beveiligen met een pincode op gedeelde netwerken.

- **🔒 Kinderslot & Back-up**
  - Beveiligde bewerkmodus (2 seconden ingedrukt houden of optionele pincode) zodat knoppen tijdens het praten niet per ongeluk worden aangepast.
  - **Exporteren & importeren (JSON):** Maak eenvoudig een back-up van de indeling of zet hem over naar een andere tablet.
  - **Hoog contrast modus** beschikbaar in de instellingen.

---

## 📱 Installeren & Bouwen

Dit project is gebouwd met **Kotlin Multiplatform**, **Jetpack Compose** en de **Kotlin Toolchain (Amper)**.

### Vereisten
- Android Studio (of de command-line via `./kotlin` / `kotlin.bat`)
- Android tablet (of emulator) met Android 8.0+ (aanbevolen: Android 11+)
- Voor de beste Nederlandse stem: zorg dat *Spraakherkenning en -synthese van Google* (Nederlands) is geïnstalleerd op de tablet. Je kunt deze direct vanuit **Instellingen → Android steminstellingen openen** in TeunSpraak instellen.

### Bouwen vanaf de command-line
```bash
# Windows
.\kotlin.bat build -m androidApp

# macOS / Linux
./kotlin build -m androidApp
```

### Direct starten op een aangesloten Android tablet
```bash
# Windows
.\kotlin.bat run -m androidApp

# macOS / Linux
./kotlin run -m androidApp
```

### Tests uitvoeren
```bash
# Windows
.\kotlin.bat test -m shared

# macOS / Linux
./kotlin test -m shared
```

---

## 🧭 Snelstartgids voor ouders & begeleiders

1. **Praten (Spreekmodus):** Tik op pictogrammen om ze direct te horen en op te bouwen in de zinsbalk. Tik op de groene **Spreek**-knop om de hele zin uit te spreken.
2. **Bewerken openen:** Houd het slotje **Beheer** rechtsboven **2 seconden ingedrukt** om de bewerkmodus te openen.
3. **Knop toevoegen of aanpassen:** Tik in de bewerkmodus op een `+`-vakje of een bestaande knop om tekst, Nederlandse uitspraak, foto/tekening, kleur en geluid aan te passen.
4. **Indeling wijzigen:** Tik op **Indeling & Borden** om rijen/kolommen aan te passen of nieuwe categorie-borden te maken.
5. **Terug naar Teun:** Tik op de groene knop **Klaar** om het slot er weer op te zetten.

---

## 🤝 Bijdragen (Open Source)

TeunSpraak is een open-source project. Ideeën, vertalingen, extra pictogrammen en verbeteringen zijn van harte welkom! Zie [CONTRIBUTING.md](./CONTRIBUTING.md).

### English Summary
**TeunSpraak** is a free, open-source Dutch AAC (Augmentative and Alternative Communication) speech computer app for Android tablets built with Kotlin & Compose. It combines customizable pictogram grids (built-in catalog, custom photos, and an integrated drawing pad) with Dutch Text-to-Speech, Dutch TTS-to-WAV sound generation, microphone recording, audio file import, and built-in offline sound effects.

---

## 📄 Licentie

TeunSpraak is vrije software uitgebracht onder de **GNU General Public License v3.0 (GPL-3.0-or-later)**.
Zie het bestand [LICENSE](./LICENSE) voor de volledige licentietekst.
