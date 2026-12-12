/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.data

import com.guusje.teun_spraak.model.AppSettings
import com.guusje.teun_spraak.model.AudioMode
import com.guusje.teun_spraak.model.Board
import com.guusje.teun_spraak.model.TeunSpraakData
import com.guusje.teun_spraak.model.Tile
import com.guusje.teun_spraak.model.TileAudio
import com.guusje.teun_spraak.model.TileType
import com.guusje.teun_spraak.model.TileVisual

object DefaultBoards {
    const val HOME_BOARD_ID = "board_home"
    const val FOOD_BOARD_ID = "board_food"
    const val FEELINGS_BOARD_ID = "board_feelings"
    const val PLAY_BOARD_ID = "board_play"
    const val PLACES_BOARD_ID = "board_places"
    const val HELP_BOARD_ID = "board_help"

    private const val YELLOW = "#FFF59D"   // Mensen / Voornaamwoorden
    private const val GREEN = "#C8E6C9"    // Acties / Werkwoorden
    private const val ORANGE = "#FFE0B2"   // Eten / Dingen
    private const val BLUE = "#BBDEFB"     // Gevoelens / Beschrijvingen
    private const val PINK = "#F8BBD0"     // Sociaal
    private const val PURPLE = "#E1BEE7"   // Plekken
    private const val RED = "#FFCDD2"      // Stop / Belangrijk / Hulp
    private const val TEAL = "#B2EBF2"     // Spelen & Activiteiten
    private const val FOLDER = "#DCE8F7"   // Mappen

    fun createDefaultData(childName: String = "Teun"): TeunSpraakData {
        return TeunSpraakData(
            version = 1,
            homeBoardId = HOME_BOARD_ID,
            settings = AppSettings(childName = childName),
            boards = listOf(
                createHomeBoard(childName),
                createFoodBoard(),
                createFeelingsBoard(),
                createPlayBoard(),
                createPlacesBoard(),
                createHelpBoard(),
            ),
        )
    }

    private fun createHomeBoard(childName: String): Board = Board(
        id = HOME_BOARD_ID,
        title = "Startbord van $childName",
        rows = 4,
        columns = 5,
        backgroundColorHex = "#F4F7FB",
        tiles = listOf(
            // Rij 0: Kernwoorden Mensen & Sociaal
            speakTile("home_ik", 0, 0, "Ik", "Ik", "🧒", YELLOW),
            speakTile("home_wil", 0, 1, "Wil", "wil", "🙋", GREEN),
            speakTile("home_ja", 0, 2, "Ja", "Ja", "✅", PINK),
            speakTile("home_nee", 0, 3, "Nee", "Nee", "❌", RED),
            speakTile("home_hallo", 0, 4, "Hallo", "Hallo!", "👋", PINK),

            // Rij 1: Belangrijke mensen & acties
            speakTile("home_mama", 1, 0, "Mama", "Mama", "👩", YELLOW),
            speakTile("home_papa", 1, 1, "Papa", "Papa", "👨", YELLOW),
            speakTile("home_meer", 1, 2, "Meer", "Meer alsjeblieft", "➕", GREEN),
            speakTile("home_klaar", 1, 3, "Klaar", "Ik ben klaar", "🏁", GREEN),
            speakTile("home_stop", 1, 4, "Stop", "Stop alsjeblieft", "🛑", RED),

            // Rij 2: Acties & beleefdheid
            speakTile("home_kijken", 2, 0, "Kijk eens", "Kijk eens!", "👀", GREEN),
            speakTile("home_help", 2, 1, "Help", "Kun je mij helpen?", "🆘", RED),
            speakTile("home_dankje", 2, 2, "Dank je", "Dank je wel", "💐", PINK),
            speakTile("home_alsjeblieft", 2, 3, "Alsjeblieft", "Alsjeblieft", "🙏", PINK),
            effectTile("home_bel", 2, 4, "Aandacht!", "bell", "🔔", "#FFE082"),

            // Rij 3: Mappen (Categorieën)
            folderTile("home_folder_food", 3, 0, "Eten & Drinken", "🍽️", FOOD_BOARD_ID, ORANGE),
            folderTile("home_folder_feelings", 3, 1, "Gevoelens", "😄", FEELINGS_BOARD_ID, BLUE),
            folderTile("home_folder_play", 3, 2, "Spelen", "🎨", PLAY_BOARD_ID, TEAL),
            folderTile("home_folder_places", 3, 3, "Plekken", "🏠", PLACES_BOARD_ID, PURPLE),
            folderTile("home_folder_help", 3, 4, "Lichaam & Hulp", "🩹", HELP_BOARD_ID, FOLDER),
        ),
    )

    private fun createFoodBoard(): Board = Board(
        id = FOOD_BOARD_ID,
        title = "Eten & Drinken",
        rows = 3,
        columns = 5,
        backgroundColorHex = "#FFF9F2",
        tiles = listOf(
            speakTile("food_water", 0, 0, "Water", "Ik wil water drinken", "💧", ORANGE),
            speakTile("food_melk", 0, 1, "Melk", "Ik wil melk", "🥛", ORANGE),
            speakTile("food_sap", 0, 2, "Sap", "Ik wil sap", "🧃", ORANGE),
            speakTile("food_brood", 0, 3, "Brood", "Ik wil een boterham", "🍞", ORANGE),
            speakTile("food_appel", 0, 4, "Appel", "Ik wil een appel", "🍎", ORANGE),

            speakTile("food_banaan", 1, 0, "Banaan", "Ik wil een banaan", "🍌", ORANGE),
            speakTile("food_koekje", 1, 1, "Koekje", "Mag ik een koekje?", "🍪", ORANGE),
            speakTile("food_yoghurt", 1, 2, "Yoghurt", "Ik wil yoghurt", "🥣", ORANGE),
            speakTile("food_avondeten", 1, 3, "Avondeten", "Avondeten", "🍝", ORANGE),
            speakTile("food_ijsje", 1, 4, "IJsje", "Mag ik een ijsje?", "🍦", ORANGE),

            speakTile("food_honger", 2, 0, "Ik heb honger", "Ik heb honger", "🍽️", BLUE),
            speakTile("food_dorst", 2, 1, "Ik heb dorst", "Ik heb dorst", "🥤", BLUE),
            speakTile("food_lekker", 2, 2, "Lekker!", "Mmm, dat is lekker!", "😋", PINK),
            speakTile("food_nietlekker", 2, 3, "Niet lekker", "Dat vind ik niet lekker", "🤢", RED),
            speakTile("food_nogmeer", 2, 4, "Nog een beetje", "Mag ik nog een beetje?", "➕", GREEN),
        ),
    )

    private fun createFeelingsBoard(): Board = Board(
        id = FEELINGS_BOARD_ID,
        title = "Gevoelens",
        rows = 3,
        columns = 4,
        backgroundColorHex = "#F3F8FE",
        tiles = listOf(
            speakTile("feel_blij", 0, 0, "Blij", "Ik ben blij!", "😄", BLUE),
            speakTile("feel_verdrietig", 0, 1, "Verdrietig", "Ik ben verdrietig", "😢", BLUE),
            speakTile("feel_boos", 0, 2, "Boos", "Ik ben boos", "😠", RED),
            speakTile("feel_bang", 0, 3, "Bang", "Ik vind het een beetje spannend", "😨", BLUE),

            speakTile("feel_moe", 1, 0, "Moe", "Ik ben moe", "😴", BLUE),
            speakTile("feel_pijn", 1, 1, "Pijn", "Ik heb pijn", "🤕", RED),
            speakTile("feel_grappig", 1, 2, "Grappig!", "Hahaha, wat grappig!", "😂", PINK),
            speakTile("feel_trots", 1, 3, "Trots", "Ik ben trots op mezelf!", "🥰", PINK),

            speakTile("feel_rustig", 2, 0, "Rustig", "Ik wil even rustig zitten", "😌", GREEN),
            speakTile("feel_druk", 2, 1, "Te druk", "Het is mij even te druk", "🤯", RED),
            speakTile("feel_knuffel", 2, 2, "Knuffel", "Mag ik een knuffel?", "🤗", PINK),
            speakTile("feel_lief", 2, 3, "Ik hou van jou", "Ik hou van jou!", "❤️", PINK),
        ),
    )

    private fun createPlayBoard(): Board = Board(
        id = PLAY_BOARD_ID,
        title = "Spelen & Activiteiten",
        rows = 3,
        columns = 4,
        backgroundColorHex = "#F2FBFD",
        tiles = listOf(
            speakTile("play_tablet", 0, 0, "Tablet", "Ik wil op de tablet", "📱", TEAL),
            speakTile("play_filmpje", 0, 1, "Filmpje", "Ik wil een filmpje kijken", "📺", TEAL),
            speakTile("play_muziek", 0, 2, "Muziek", "Zet muziek aan alsjeblieft", "🎧", TEAL),
            speakTile("play_boek", 0, 3, "Boek lezen", "Wil je een boekje voorlezen?", "📖", TEAL),

            speakTile("play_tekenen", 1, 0, "Tekenen", "Ik wil tekenen", "🎨", TEAL),
            speakTile("play_bal", 1, 1, "Bal", "Zullen we met de bal spelen?", "⚽", TEAL),
            speakTile("play_autos", 1, 2, "Auto's", "Ik wil met de auto's spelen", "🚗", TEAL),
            speakTile("play_blokken", 1, 3, "Blokken", "Ik wil bouwen met blokken", "🧱", TEAL),

            speakTile("play_buiten", 2, 0, "Buiten spelen", "Ik wil buiten spelen", "🪁", GREEN),
            speakTile("play_wandelen", 2, 1, "Wandelen", "Gaan we wandelen?", "🚶", GREEN),
            speakTile("play_samen", 2, 2, "Samen spelen", "Wil je met mij spelen?", "🤝", PINK),
            effectTile("play_hoera", 2, 3, "Hoera!", "cheer", "🎉", "#FFE082"),
        ),
    )

    private fun createPlacesBoard(): Board = Board(
        id = PLACES_BOARD_ID,
        title = "Plekken",
        rows = 3,
        columns = 4,
        backgroundColorHex = "#F8F3FC",
        tiles = listOf(
            speakTile("place_thuis", 0, 0, "Thuis", "Ik wil naar huis", "🏠", PURPLE),
            speakTile("place_school", 0, 1, "School", "School", "🏫", PURPLE),
            speakTile("place_tuin", 0, 2, "Tuin", "Ik wil naar de tuin", "🌳", PURPLE),
            speakTile("place_kamer", 0, 3, "Mijn kamer", "Ik ga naar mijn kamer", "🛏️", PURPLE),

            speakTile("place_wc", 1, 0, "WC", "Ik moet naar de wc", "🚽", RED),
            speakTile("place_woonkamer", 1, 1, "Woonkamer", "Woonkamer", "🛋️", PURPLE),
            speakTile("place_keuken", 1, 2, "Keuken", "Keuken", "🍳", PURPLE),
            speakTile("place_badkamer", 1, 3, "Badkamer", "Badkamer", "🛁", PURPLE),

            speakTile("place_auto", 2, 0, "Auto", "Gaan we met de auto?", "🚙", PURPLE),
            speakTile("place_speeltuin", 2, 1, "Speeltuin", "Ik wil naar de speeltuin", "🛝", PURPLE),
            speakTile("place_winkel", 2, 2, "Winkel", "Gaan we naar de winkel?", "🛒", PURPLE),
            speakTile("place_omaopa", 2, 3, "Oma & Opa", "Naar oma en opa", "👵", YELLOW),
        ),
    )

    private fun createHelpBoard(): Board = Board(
        id = HELP_BOARD_ID,
        title = "Lichaam & Hulp",
        rows = 3,
        columns = 4,
        backgroundColorHex = "#FFF5F5",
        tiles = listOf(
            speakTile("help_wc", 0, 0, "Naar de WC", "Ik moet naar de wc!", "🚽", RED),
            speakTile("help_pijn", 0, 1, "Ik heb pijn", "Ik heb pijn, kun je kijken?", "🩹", RED),
            speakTile("help_koud", 0, 2, "Ik heb het koud", "Ik heb het koud", "🥶", BLUE),
            speakTile("help_warm", 0, 3, "Ik heb het warm", "Ik heb het warm", "🥵", ORANGE),

            speakTile("help_wacht", 1, 0, "Wacht even", "Wacht even alsjeblieft", "⏳", GREEN),
            speakTile("help_nietbegrijp", 1, 1, "Begrijp ik niet", "Ik begrijp het niet zo goed", "❓", BLUE),
            speakTile("help_nogeenkeer", 1, 2, "Nog een keer", "Kun je dat nog een keer zeggen?", "🔄", GREEN),
            speakTile("help_stil", 1, 3, "Even stil", "Mag het geluid wat zachter?", "🤫", BLUE),

            speakTile("help_wassen", 2, 0, "Handen wassen", "Ik wil mijn handen wassen", "🧼", GREEN),
            speakTile("help_jas", 2, 1, "Jas aan/uit", "Kun je helpen met mijn jas?", "🧥", ORANGE),
            speakTile("help_schoenen", 2, 2, "Schoenen", "Kun je helpen met mijn schoenen?", "👟", ORANGE),
            effectTile("help_bel", 2, 3, "Bel!", "bell", "🔔", "#FFE082"),
        ),
    )

    private fun speakTile(
        id: String,
        row: Int,
        col: Int,
        label: String,
        spoken: String,
        symbol: String,
        colorHex: String,
    ): Tile = Tile(
        id = id,
        row = row,
        col = col,
        label = label,
        spokenText = spoken,
        type = TileType.SPEAK,
        visual = TileVisual(symbol = symbol),
        audio = TileAudio(mode = AudioMode.DUTCH_TTS),
        colorHex = colorHex,
    )

    private fun effectTile(
        id: String,
        row: Int,
        col: Int,
        label: String,
        effectId: String,
        symbol: String,
        colorHex: String,
    ): Tile = Tile(
        id = id,
        row = row,
        col = col,
        label = label,
        spokenText = label,
        type = TileType.SPEAK,
        visual = TileVisual(symbol = symbol),
        audio = TileAudio(mode = AudioMode.BUILT_IN_EFFECT, effectId = effectId),
        colorHex = colorHex,
    )

    private fun folderTile(
        id: String,
        row: Int,
        col: Int,
        label: String,
        symbol: String,
        targetBoardId: String,
        colorHex: String,
    ): Tile = Tile(
        id = id,
        row = row,
        col = col,
        label = label,
        spokenText = label,
        type = TileType.FOLDER,
        targetBoardId = targetBoardId,
        visual = TileVisual(symbol = symbol),
        audio = TileAudio(mode = AudioMode.DUTCH_TTS),
        colorHex = colorHex,
    )
}
