/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.data

import kotlinx.serialization.Serializable

@Serializable
data class PictogramEntry(
    val symbol: String,
    val label: String,
    val category: String,
    val keywords: String = "",
)

object PictogramCatalog {
    val categories: List<String> = listOf(
        "Alles",
        "Basis & Sociaal",
        "Mensen",
        "Acties",
        "Eten & Drinken",
        "Gevoelens",
        "Spelen & Hobby",
        "Plekken",
        "Lichaam & Zorg",
        "Dieren",
        "Vervoer & Weer",
    )

    val entries: List<PictogramEntry> = listOf(
        // Basis & Sociaal
        PictogramEntry("✅", "Ja", "Basis & Sociaal", "ok goed akkoord"),
        PictogramEntry("❌", "Nee", "Basis & Sociaal", "niet stop fout"),
        PictogramEntry("👋", "Hallo", "Basis & Sociaal", "hoi dag doei zwaaien"),
        PictogramEntry("🙏", "Alsjeblieft", "Basis & Sociaal", "dank je bedankt graag"),
        PictogramEntry("💐", "Dank je", "Basis & Sociaal", "bedankt lief"),
        PictogramEntry("➕", "Meer", "Basis & Sociaal", "nog extra opnieuw"),
        PictogramEntry("🏁", "Klaar", "Basis & Sociaal", "op einde gedaan"),
        PictogramEntry("🛑", "Stop", "Basis & Sociaal", "ho wacht stil"),
        PictogramEntry("🆘", "Help", "Basis & Sociaal", "hulp nodig probleem"),
        PictogramEntry("⏳", "Wacht even", "Basis & Sociaal", "tijd straks geduld"),
        PictogramEntry("❓", "Wat / Vraag", "Basis & Sociaal", "wie waar waarom"),
        PictogramEntry("🔔", "Aandacht", "Basis & Sociaal", "bel kijk luister"),
        PictogramEntry("🤫", "Stil", "Basis & Sociaal", "rustig zacht geluid"),
        PictogramEntry("🔄", "Nog een keer", "Basis & Sociaal", "opnieuw herhalen"),
        PictogramEntry("👍", "Goed zo", "Basis & Sociaal", "top leuk prima"),
        PictogramEntry("👎", "Niet leuk", "Basis & Sociaal", "stom nee slecht"),
        PictogramEntry("💬", "Praten", "Basis & Sociaal", "zeggen spraak stem"),
        PictogramEntry("📁", "Map", "Basis & Sociaal", "categorie groep"),

        // Mensen
        PictogramEntry("🧒", "Ik", "Mensen", "mijzelf kind jongen teun"),
        PictogramEntry("👉", "Jij", "Mensen", "jij jou ander"),
        PictogramEntry("👩", "Mama", "Mensen", "moeder vrouw"),
        PictogramEntry("👨", "Papa", "Mensen", "vader man"),
        PictogramEntry("👦", "Broer", "Mensen", "broertje jongen"),
        PictogramEntry("👧", "Zus", "Mensen", "zusje meisje"),
        PictogramEntry("👵", "Oma", "Mensen", "grootmoeder"),
        PictogramEntry("👴", "Opa", "Mensen", "grootvader"),
        PictogramEntry("🧑‍🏫", "Juf / Meester", "Mensen", "school leraar begeleider"),
        PictogramEntry("🧑‍⚕️", "Dokter", "Mensen", "arts ziekenhuis zorg"),
        PictogramEntry("🤝", "Vriend", "Mensen", "samen spelen maatje"),
        PictogramEntry("👨‍👩‍👧‍👦", "Familie", "Mensen", "gezin thuis iedereen"),

        // Acties
        PictogramEntry("🙋", "Ik wil", "Acties", "willen graag vragen"),
        PictogramEntry("👀", "Kijken", "Acties", "zien ogen kijk eens"),
        PictogramEntry("👂", "Luisteren", "Acties", "horen geluid muziek"),
        PictogramEntry("🍽️", "Eten", "Acties", "honger maaltijd hapje"),
        PictogramEntry("🥤", "Drinken", "Acties", "dorst slokje beker"),
        PictogramEntry("🚶", "Lopen", "Acties", "wandelen gaan stappen"),
        PictogramEntry("🏃", "Rennen", "Acties", "snel spelen sport"),
        PictogramEntry("🪑", "Zitten", "Acties", "stoel rusten"),
        PictogramEntry("🛌", "Slapen", "Acties", "bed moe rusten nacht"),
        PictogramEntry("🧼", "Wassen", "Acties", "handen zeep schoon"),
        PictogramEntry("🎁", "Geven", "Acties", "krijgen pakken cadeau"),
        PictogramEntry("🤗", "Knuffelen", "Acties", "lief troost vastpakken"),
        PictogramEntry("📖", "Lezen", "Acties", "boek voorlezen verhaal"),
        PictogramEntry("🎨", "Tekenen", "Acties", "verven kleuren knutselen"),
        PictogramEntry("🎵", "Zingen", "Acties", "muziek liedje dansen"),
        PictogramEntry("🏊", "Zwemmen", "Acties", "water zwembad bad"),

        // Eten & Drinken
        PictogramEntry("💧", "Water", "Eten & Drinken", "drinken glas dorst"),
        PictogramEntry("🥛", "Melk", "Eten & Drinken", "beker zuivel drinken"),
        PictogramEntry("🧃", "Sap", "Eten & Drinken", "pakje appelsap ranja limonade"),
        PictogramEntry("🍞", "Brood", "Eten & Drinken", "boterham ontbijt lunch"),
        PictogramEntry("🧀", "Kaas", "Eten & Drinken", "beleg brood"),
        PictogramEntry("🍎", "Appel", "Eten & Drinken", "fruit gezond rood"),
        PictogramEntry("🍌", "Banaan", "Eten & Drinken", "fruit geel"),
        PictogramEntry("🍓", "Aardbei", "Eten & Drinken", "fruit rood zoet"),
        PictogramEntry("🍪", "Koekje", "Eten & Drinken", "tussendoortje lekkers"),
        PictogramEntry("🥣", "Yoghurt", "Eten & Drinken", "vla pap ontbijt toetje"),
        PictogramEntry("🍝", "Avondeten", "Eten & Drinken", "pasta warm eten bord"),
        PictogramEntry("🍕", "Pizza", "Eten & Drinken", "eten lekker"),
        PictogramEntry("🍟", "Patat", "Eten & Drinken", "frietjes lekker"),
        PictogramEntry("🍦", "IJsje", "Eten & Drinken", "koud zoet toetje"),
        PictogramEntry("😋", "Lekker", "Eten & Drinken", "jammie smullen"),
        PictogramEntry("🤢", "Niet lekker", "Eten & Drinken", "vies bah vol"),

        // Gevoelens
        PictogramEntry("😄", "Blij", "Gevoelens", "vrolijk lachen fijn leuk"),
        PictogramEntry("😢", "Verdrietig", "Gevoelens", "huilen jammer pijn"),
        PictogramEntry("😠", "Boos", "Gevoelens", "kwaad frustratie mopperen"),
        PictogramEntry("😨", "Bang", "Gevoelens", "eng schrikken spannend"),
        PictogramEntry("😴", "Moe", "Gevoelens", "slaperig rusten gapen"),
        PictogramEntry("🤕", "Pijn", "Gevoelens", "auw zeer ziek"),
        PictogramEntry("😂", "Grappig", "Gevoelens", "lachen grapje gek"),
        PictogramEntry("🥰", "Trots", "Gevoelens", "liefde fijn gelukkig"),
        PictogramEntry("😌", "Rustig", "Gevoelens", "kalm ontspannen stil"),
        PictogramEntry("🤯", "Te druk", "Gevoelens", "prikkels lawaai vol hoofd"),
        PictogramEntry("❤️", "Ik hou van jou", "Gevoelens", "hartje lief knuffel"),
        PictogramEntry("😮", "Verrast", "Gevoelens", "wow oeh bijzonder"),

        // Spelen & Hobby
        PictogramEntry("📱", "Tablet", "Spelen & Hobby", "ipad scherm spelletje"),
        PictogramEntry("📺", "Filmpje", "Spelen & Hobby", "tv youtube kijken"),
        PictogramEntry("🎧", "Muziek", "Spelen & Hobby", "koptelefoon liedjes luisteren"),
        PictogramEntry("⚽", "Bal", "Spelen & Hobby", "voetbal gooien spelen"),
        PictogramEntry("🚗", "Auto's", "Spelen & Hobby", "speelgoed rijden racen"),
        PictogramEntry("🧱", "Blokken", "Spelen & Hobby", "lego duplo bouwen"),
        PictogramEntry("🧩", "Puzzel", "Spelen & Hobby", "spelletje maken"),
        PictogramEntry("🚲", "Fietsen", "Spelen & Hobby", "buiten rijden"),
        PictogramEntry("🪁", "Buiten spelen", "Spelen & Hobby", "tuin speeltuin park"),
        PictogramEntry("🎮", "Gamen", "Spelen & Hobby", "spelletje controller spelen"),
        PictogramEntry("🧸", "Knuffelbeer", "Spelen & Hobby", "speelgoed zacht"),
        PictogramEntry("🎈", "Feest", "Spelen & Hobby", "ballon jarig hoera"),

        // Plekken
        PictogramEntry("🏠", "Thuis", "Plekken", "huis kamer binnen"),
        PictogramEntry("🏫", "School", "Plekken", "klas opvang leren"),
        PictogramEntry("🌳", "Tuin / Buiten", "Plekken", "park bos natuur"),
        PictogramEntry("🛏️", "Slaapkamer", "Plekken", "bed slapen kamer"),
        PictogramEntry("🚽", "WC", "Plekken", "toilet plassen poepen"),
        PictogramEntry("🛁", "Badkamer", "Plekken", "douche bad wassen"),
        PictogramEntry("🍳", "Keuken", "Plekken", "koken eten tafel"),
        PictogramEntry("🛝", "Speeltuin", "Plekken", "glijbaan schommel buiten"),
        PictogramEntry("🛒", "Winkel", "Plekken", "supermarkt boodschappen"),
        PictogramEntry("🏊‍♂️", "Zwembad", "Plekken", "water spetteren"),
        PictogramEntry("🛋️", "Woonkamer", "Plekken", "bank zitten samen"),
        PictogramEntry("🏥", "Ziekenhuis", "Plekken", "dokter controle"),

        // Lichaam & Zorg
        PictogramEntry("🥶", "Koud", "Lichaam & Zorg", "jas deken brrr"),
        PictogramEntry("🥵", "Warm", "Lichaam & Zorg", "heet zweten jas uit"),
        PictogramEntry("🩹", "Pleister / Auw", "Lichaam & Zorg", "wondje pijn verzorgen"),
        PictogramEntry("🪥", "Tanden poetsen", "Lichaam & Zorg", "mond schoon avond"),
        PictogramEntry("👕", "Kleren", "Lichaam & Zorg", "aankleden trui broek"),
        PictogramEntry("👟", "Schoenen", "Lichaam & Zorg", "aan uit naar buiten"),
        PictogramEntry("🧥", "Jas", "Lichaam & Zorg", "koud buiten aankleden"),
        PictogramEntry("🤧", "Neus snuiten", "Lichaam & Zorg", "zakdoek verkouden"),

        // Dieren
        PictogramEntry("🐶", "Hond", "Dieren", "puppy blaffen huisdier"),
        PictogramEntry("🐱", "Kat", "Dieren", "poes miauw huisdier"),
        PictogramEntry("🐰", "Konijn", "Dieren", "nijntje wortel"),
        PictogramEntry("🐴", "Paard", "Dieren", "pony boerderij"),
        PictogramEntry("🐮", "Koe", "Dieren", "boe melk boerderij"),
        PictogramEntry("🦆", "Eend", "Dieren", "kwak water vogel"),
        PictogramEntry("🐠", "Vis", "Dieren", "zwemmen water"),
        PictogramEntry("🦁", "Leeuw", "Dieren", "dierentuin brul"),

        // Vervoer & Weer
        PictogramEntry("🚙", "Auto", "Vervoer & Weer", "rijden weg gaan"),
        PictogramEntry("🚌", "Bus", "Vervoer & Weer", "schoolbus taxi rijden"),
        PictogramEntry("🚂", "Trein", "Vervoer & Weer", "spoor station rijden"),
        PictogramEntry("✈️", "Vliegtuig", "Vervoer & Weer", "vliegen vakantie lucht"),
        PictogramEntry("☀️", "Zon", "Vervoer & Weer", "mooi weer zomer licht"),
        PictogramEntry("🌧️", "Regen", "Vervoer & Weer", "nat paraplu weer"),
        PictogramEntry("❄️", "Sneeuw", "Vervoer & Weer", "koud winter"),
        PictogramEntry("🌙", "Nacht", "Vervoer & Weer", "maan donker slapen"),
    )
}
