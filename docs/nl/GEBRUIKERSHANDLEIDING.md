# 📖 TeunSpraak — Gebruikershandleiding (Nederlands)

> **English version:** [User Guide (English)](../en/USER_GUIDE.md)

Welkom bij **TeunSpraak**, de gratis open-source Nederlandse spraakcomputer voor Android tablets. Deze handleiding is geschreven voor ouders, broers/zussen, begeleiders en logopedisten.

---

## 1. Installeren op een Android tablet

### Optie A — Direct via GitHub Releases (makkelijkst)
1. Open op de Android tablet de pagina **Releases** van deze GitHub-repository.
2. Download het nieuwste bestand **`TeunSpraak-vX.Y.Z.apk`**.
3. Tik op het gedownloade bestand. Als Android vraagt om toestemming voor *Onbekende apps installeren*, sta dit dan éénmalig toe voor je browser.
4. Tik op **Installeren** en open daarna **TeunSpraak**.

### Optie B — Zelf bouwen met Android Studio
Zie de [Ontwikkelaarshandleiding](./ONTWIKKELAARS.md).

---

## 2. De Nederlandse stem instellen

TeunSpraak gebruikt de Nederlandse spraaksynthese (TTS) van je Android tablet, zodat de stem ook **volledig offline** werkt.

1. Open in TeunSpraak de **Bewerkmodus** (houd het slotje **Beheer** rechtsboven 2 seconden vast).
2. Tik op **Stem & Instellingen**.
3. Bovenaan zie je of de Nederlandse stem actief is.
   - Zie je meerdere Nederlandse stemmen? Kies de stem die het prettigst klinkt voor Teun (bijv. Nederlands of Vlaams, bij voorkeur *Offline*).
   - Staat er dat Nederlands nog niet is gedownload? Tik op **Android steminstellingen openen**, kies *Spraakherkenning en -synthese van Google* → taal **Nederlands (Nederland)** en download de stemgegevens. Keer daarna terug naar TeunSpraak en tik op **Stemmen vernieuwen**.
4. Pas **Spreeksnelheid** en **Toonhoogte** aan met de schuifbalken en druk op **Test stem** om het direct te horen.

---

## 3. Praten met TeunSpraak (Spreekmodus)

- **Tik op een pictogram:** het woord of de zin wordt direct in het Nederlands uitgesproken en (als de zinsbalk aan staat) bovenaan toegevoegd.
- **Zinsbalk bovenaan:**
  - **▶ Spreek:** spreekt alle gekozen pictogrammen achter elkaar uit als één zin (werkt ook als je eigen opnames en Nederlandse stem door elkaar gebruikt!).
  - **⌫ Wis 1:** haalt het laatste pictogram weg.
  - **🗑️ Leeg:** maakt de zinsbalk in één keer leeg en stopt eventuele spraak.
- **🔔 Bel:** laat direct een duidelijke aandacht-bel horen.
- **📁 Mappen:** pictogrammen met een map-lipje bovenaan (zoals *Eten & Drinken*, *Gevoelens*, *Spelen*) openen een nieuw bord. Met **← Terug** en **🏠 Start** ga je weer terug.

### Kleurensysteem (Fitzgerald Key)
De standaardborden volgen het bekende AAC-kleurensysteem:
- **Geel:** Mensen (*Ik, Mama, Papa*)
- **Groen:** Acties & doen (*Wil, Meer, Klaar*)
- **Oranje:** Eten, drinken & dingen (*Water, Appel, Brood*)
- **Blauw:** Gevoelens & uitleg (*Blij, Moe, Koud*)
- **Roze:** Sociaal & beleefd (*Ja, Hallo, Dank je*)
- **Paars:** Plekken (*Thuis, School, Tuin*)
- **Rood:** Belangrijk / Stop / Hulp (*Nee, Stop, WC, Pijn*)

---

## 4. Zelf pictogrammen, indelingen en geluiden maken (op de tablet)

1. Houd rechtsboven het slotje **Beheer** **2 seconden ingedrukt** (of voer je pincode in als je die hebt gekozen).
2. De oranje **Bewerkbalk** verschijnt bovenaan.

### Indeling aanpassen & nieuwe borden maken
- Tik op **Indeling & Borden**.
- Pas het aantal **Rijen (1–6)** en **Kolommen (1–8)** aan of kies een snelle knop (`2×3`, `3×4`, `3×5`, `4×5`, `4×6`).
- Pas de achtergrondkleur van het bord aan of maak onderaan een **nieuw bord** (bijv. *School* of *Favorieten*).

### Pictogrammen verplaatsen of ruilen
- Tik in de bewerkbalk op **Verplaatsen**.
- Tik eerst op het pictogram dat je wilt verplaatsen, en daarna op het doelvakje (leeg vakje of ander pictogram om te ruilen).

### Een pictogram maken of bewerken
Tik op een `+`-vakje of een bestaand pictogram:
- **Type:** kies *Spreekknop* of *Map (opent ander bord)*.
- **Tekst op knop & Uitspraak:** de tekst op het knopje mag kort zijn (bijv. `Water`), terwijl de uitgesproken Nederlandse zin langer mag zijn (bijv. `Ik wil graag wat water drinken`).
- **Beeld kiezen:**
  - Kies uit **120+ doorzoekbare Nederlandse pictogrammen**.
  - Tik op **Foto uit galerij** voor een eigen foto (bijv. van mama, papa, de hond of lievelingsspeelgoed).
  - Tik op **Zelf tekenen** om op het tekenbord zelf een tekening te maken!
- **Geluid kiezen:**
  - **Nederlandse stem (live):** spreekt direct de tekst uit (met optionele eigen snelheid/toonhoogte voor die ene knop).
  - **NL-stem opslaan als geluid:** laat de Nederlandse stem een vast `.wav` geluidsbestand genereren en opslaan.
  - **Zelf opnemen (microfoon):** neem met de microfoon van de tablet je eigen stem of een geluid op.
  - **Eigen geluidsbestand:** kies een `.mp3`, `.wav` of `.m4a` bestand vanaf de tablet.
  - **Geluidseffect:** kies uit 6 ingebouwde offline effecten (*Aandacht-bel, Blij deuntje, Hoera!, Plop, Ja-toon, Nee-toon*).

3. Klaar? Tik op de groene knop **Klaar** zodat Teun veilig kan communiceren zonder iets per ongeluk te veranderen.

---

## 5. Aanpassen via de website (via de hostname van de tablet) 🌐

Je hoeft niet op de tablet zelf te typen! Je kunt TeunSpraak heel gemakkelijk aanpassen vanaf een **laptop, pc of telefoon** op hetzelfde Wi-Fi netwerk.

1. Zorg dat de tablet en je laptop/telefoon op **hetzelfde Wi-Fi netwerk** zitten en dat **TeunSpraak** geopend is op de tablet.
2. Open op je laptop of telefoon een webbrowser (Chrome, Edge, Safari, Firefox) en ga naar:
   - **`http://teunspraak.local:8080`**
   - Of het apparaatadres / IP-adres dat zichtbaar is in de app onder **Beheer → Stem & Instellingen → Web-beheer**.
3. In de **TeunSpraak Web Studio** kun je:
   - Borden maken, hernoemen, verwijderen en het aantal rijen/kolommen wijzigen.
   - Pictogrammen **slepen (drag & drop)** naar een andere plek.
   - Foto's uploaden vanaf je computer, zelf tekenen in de browser of uit de pictogramcatalogus kiezen.
   - Geluidsbestanden uploaden of de **Nederlandse stem op de tablet een `.wav`-geluid laten genereren**.
   - Met **🔊 Test op tablet** het geluid direct op de tablet testen.
   - Alle wijzigingen verschijnen **direct live** op het scherm van Teun!

### Eigen hostname & beveiliging kiezen
- Onder **Stem & Instellingen → Web-beheer** kun je de hostname wijzigen (bijv. `teun-tablet` → `http://teun-tablet.local:8080`).
- Op een school- of groepsnetwerk kun je **Pincode vragen op de website** aanzetten, zodat alleen begeleiders wijzigingen mogen maken.

---

## 6. Back-up maken & herstellen

- **Op de tablet:** ga naar **Beheer → Stem & Instellingen → Back-up & Herstel** → *Indeling exporteren (JSON)* of *Indeling importeren (JSON)*.
- **Via de website:** klik rechtsboven op **💾 Back-up** om direct `TeunSpraak_backup.json` naar je computer te downloaden.

---

## 7. Veelgestelde vragen / Probleemoplossing

- **Ik hoor geen Nederlandse stem:** controleer of het mediavolume van de tablet aan staat en open **Stem & Instellingen → Android steminstellingen openen** om te controleren of het Nederlandse spraakpakket is geïnstalleerd.
- **`http://teunspraak.local:8080` laadt niet:**
  - Controleer of beide apparaten op hetzelfde Wi-Fi netwerk zitten (geen gastnetwerk met client-isolatie).
  - Controleer of TeunSpraak op de voorgrond open staat op de tablet.
  - Gebruik het **IP-adres** (bijv. `http://192.168.1.42:8080`) dat onder **Stem & Instellingen → Web-beheer** staat; sommige routers of oudere Android-telefoons blokkeren `.local` (mDNS).
