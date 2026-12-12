# 🗣️ TeunSpraak

> 🇳🇱 **Nederlands** | 🇬🇧 **[English README](./README.en.md)**  
> 📖 [Gebruikershandleiding (NL)](./docs/nl/GEBRUIKERSHANDLEIDING.md) • [User Guide (EN)](./docs/en/USER_GUIDE.md) • [Ontwikkelaars (NL)](./docs/nl/ONTWIKKELAARS.md) • [Developer Guide (EN)](./docs/en/DEVELOPER_GUIDE.md) • 🤖 [Agent Handoff](./AGENTS.md)

**TeunSpraak** is een gratis, open-source **Nederlandse spraakcomputer (AAC / Ondersteunde Communicatie)** speciaal ontworpen voor **Android tablets**, gemaakt voor **Teun** en voor iedereen die baat heeft bij communiceren met pictogrammen en geluid.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](./LICENSE)

---

## ✨ Belangrijkste functies

- **🖼️ Communiceren met pictogrammen & zinsbalk**
  - Groot, overzichtelijk raster dat het hele tabletscherm benut.
  - Vaste posities in het raster (*motor planning*), zodat pictogrammen altijd op dezelfde plek blijven staan.
  - Zinsbalk bovenaan om losse woorden of hele zinnen in het Nederlands achter elkaar uit te spreken (optioneel aan/uit te zetten).
  - Direct klaar voor gebruik met 6 Nederlandse startborden (*Startbord, Eten & Drinken, Gevoelens, Spelen, Plekken, Lichaam & Hulp*) met het bekende **Fitzgerald Key** AAC-kleurensysteem.

- **🎨 Zelf pictogrammen en indelingen maken**
  - Pas per bord het aantal **rijen (1–6)** en **kolommen (1–8)** aan.
  - Maak nieuwe borden (mappen/categorieën) aan en koppel knoppen aan mappen.
  - Verplaats of ruil knoppen eenvoudig op het scherm.
  - Kies uit **120+ ingebouwde Nederlandse pictogrammen**, gebruik een **eigen foto** uit de galerij van de tablet, of **teken zelf een pictogram** op het ingebouwde tekenbord!

- **🔊 Nederlandse stem & eigen geluiden maken**
  - **Nederlandse spraaksynthese (TTS):** Laat elke zelf geschreven Nederlandse tekst offline uitspreken met de Nederlandse stem op de tablet (`nl-NL` / `nl-BE`), met instelbare spreeksnelheid en toonhoogte (algemeen én per knop).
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

## 📥 Downloaden & Installeren (Android Tablet)

De kant-en-klare Android APK wordt automatisch gebouwd en geplaatst bij **GitHub Releases**:

1. Ga naar het tabblad **Releases** op GitHub.
2. Download het nieuwste bestand **`TeunSpraak-vX.Y.Z.apk`** op de Android tablet.
3. Open het bestand en tik op **Installeren**.

Zie de volledige [Gebruikershandleiding (Nederlands)](./docs/nl/GEBRUIKERSHANDLEIDING.md) voor stap-voor-stap uitleg over steminstellingen, eigen pictogrammen en het web-beheer.

---

## 🛠️ Zelf bouwen & Releasen

```bash
# Unit-tests uitvoeren
./kotlin test -m shared -p android          # macOS / Linux
.\kotlin.bat test -m shared -p android      # Windows

# Android APK bouwen (debug / release)
./kotlin build -m androidApp                # Debug
./kotlin build -m androidApp -v release     # Release
```

Elke push naar `main` (of een `v*`-tag / handmatige GitHub Actions run) bouwt automatisch een nieuwe versie met **ondertekende Android APK**, bijgewerkte `versionName`/`versionCode`, en een automatisch gegenereerde **changelog inclusief mogelijke bugs & aandachtspunten** onder **GitHub Releases** (en in [`CHANGELOG.md`](./CHANGELOG.md)). Voeg `[no release]` toe aan een commitbericht om een release over te slaan, of tag handmatig:
```bash
git tag v1.0.0
git push origin v1.0.0
```

Lees meer in de [Ontwikkelaarshandleiding (NL)](./docs/nl/ONTWIKKELAARS.md), de [Developer Guide (EN)](./docs/en/DEVELOPER_GUIDE.md) of het overdrachtsdocument voor ontwikkelaars & AI-agents ([`AGENTS.md`](./AGENTS.md) & [`docs/HANDOFF.md`](./docs/HANDOFF.md)).

---

## 🤝 Bijdragen (Open Source)

TeunSpraak is een open-source project. Ideeën, extra pictogrammen, verbeteringen en pull requests zijn van harte welkom! Zie [CONTRIBUTING.md](./CONTRIBUTING.md).

## 📄 Licentie

TeunSpraak is vrije software uitgebracht onder de **GNU General Public License v3.0 (GPL-3.0-or-later)**.  
Zie het bestand [LICENSE](./LICENSE) voor de volledige licentietekst.
