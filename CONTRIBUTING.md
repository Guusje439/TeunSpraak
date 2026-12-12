# Bijdragen aan TeunSpraak / Contributing to TeunSpraak 🤝

---

## 🇳🇱 Nederlands

Bedankt dat je wilt meehelpen aan **TeunSpraak**! Dit is een open-source GNU GPLv3 project om communicatie met pictogrammen en geluid vrij en toegankelijk te maken.

### Hoe kun je bijdragen?
- **Bugs melden of ideeën delen:** Open een *Issue* op GitHub met een duidelijke omschrijving (en vermeld indien mogelijk welk type Android tablet en Android-versie je gebruikt).
- **Code, pictogrammen of documentatie toevoegen:**
  1. Lees eerst [`AGENTS.md`](./AGENTS.md) en [`docs/HANDOFF.md`](./docs/HANDOFF.md) (handig voor zowel mensen als AI-codeeragents!).
  2. Fork deze repository en maak een nieuwe branch aan (`git checkout -b feature/mijn-verbetering`).
  3. Zorg dat alle nieuwe bronbestanden de SPDX-licentieheader `SPDX-License-Identifier: GPL-3.0-or-later` bevatten.
  4. Voer de tests en Android-build uit voordat je een Pull Request opent:
     ```bash
     ./kotlin test -m shared -p android
     ./kotlin build -m androidApp
     ```
  5. Open een *Pull Request* met een korte toelichting.

### Licentie
Door bij te dragen ga je ermee akkoord dat je bijdrage wordt uitgebracht onder de **GNU General Public License v3.0 of nieuwer (`GPL-3.0-or-later`)**, zoals beschreven in [LICENSE](./LICENSE).

---

## 🇬🇧 English

Thank you for helping improve **TeunSpraak**! This is a free, open-source GNU GPLv3 AAC speech computer project.

### How to Contribute
- **Report bugs or suggest features:** Open a GitHub *Issue* with clear steps to reproduce (plus Android tablet model and OS version if applicable).
- **Submit code, pictograms, or documentation:**
  1. Read [`AGENTS.md`](./AGENTS.md) and [`docs/HANDOFF.md`](./docs/HANDOFF.md) first (designed for both human contributors and AI coding agents).
  2. Fork the repository and create a feature branch (`git checkout -b feature/my-improvement`).
  3. Include `SPDX-License-Identifier: GPL-3.0-or-later` at the top of any new source file.
  4. Run tests and verify the Android build before opening a Pull Request:
     ```bash
     ./kotlin test -m shared -p android
     ./kotlin build -m androidApp
     ```
  5. Open a *Pull Request* describing your change.

### License
By contributing, you agree that your contributions will be licensed under the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**. See [LICENSE](./LICENSE).
