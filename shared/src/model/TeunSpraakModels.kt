/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.model

import kotlinx.serialization.Serializable

@Serializable
data class TeunSpraakData(
    val version: Int = 1,
    val homeBoardId: String = "board_home",
    val boards: List<Board> = emptyList(),
    val settings: AppSettings = AppSettings(),
)

@Serializable
data class Board(
    val id: String,
    val title: String,
    val rows: Int = 4,
    val columns: Int = 5,
    val backgroundColorHex: String = "#F4F7FB",
    val tiles: List<Tile> = emptyList(),
)

@Serializable
data class Tile(
    val id: String,
    val row: Int,
    val col: Int,
    val label: String,
    val spokenText: String = label,
    val type: TileType = TileType.SPEAK,
    val targetBoardId: String? = null,
    val visual: TileVisual = TileVisual(),
    val audio: TileAudio = TileAudio(),
    val colorHex: String = "#FFFFFF",
)

@Serializable
enum class TileType {
    SPEAK,
    FOLDER,
}

@Serializable
data class TileVisual(
    val kind: VisualKind = VisualKind.SYMBOL,
    val symbol: String = "💬",
    val imageFileName: String? = null,
)

@Serializable
enum class VisualKind {
    SYMBOL,
    IMAGE_FILE,
}

@Serializable
data class TileAudio(
    val mode: AudioMode = AudioMode.DUTCH_TTS,
    val audioFileName: String? = null,
    val effectId: String? = null,
    val customSpeechRate: Float? = null,
    val customPitch: Float? = null,
)

@Serializable
enum class AudioMode {
    DUTCH_TTS,
    GENERATED_TTS_FILE,
    RECORDED_AUDIO,
    IMPORTED_AUDIO,
    BUILT_IN_EFFECT,
}

@Serializable
enum class LabelPosition {
    BOTTOM,
    TOP,
    NONE,
}

@Serializable
enum class LockMode {
    LONG_PRESS,
    PIN,
    NONE,
}

@Serializable
data class AppSettings(
    val childName: String = "Teun",
    val voiceName: String? = null,
    val speechRate: Float = 0.92f,
    val pitch: Float = 1.05f,
    val showSentenceBar: Boolean = true,
    val speakOnTileTap: Boolean = true,
    val autoReturnToHome: Boolean = false,
    val labelPosition: LabelPosition = LabelPosition.BOTTOM,
    val fontSizeScale: Float = 1.0f,
    val lockMode: LockMode = LockMode.LONG_PRESS,
    val pinCode: String = "1234",
    val highContrastMode: Boolean = false,
    val webServerEnabled: Boolean = true,
    val webHostname: String = "teunspraak",
    val webPort: Int = 8080,
    val webRequirePin: Boolean = false,
)

data class GridPosition(
    val row: Int,
    val col: Int,
)

@Serializable
data class VoiceOption(
    val id: String,
    val displayName: String,
    val localeTag: String,
    val isOffline: Boolean,
)

data class SpeechEngineState(
    val isReady: Boolean = false,
    val isDutchAvailable: Boolean = false,
    val isSpeaking: Boolean = false,
    val availableDutchVoices: List<VoiceOption> = emptyList(),
    val statusMessage: String = "Nederlandse stem wordt geladen...",
)

data class WebServerStatus(
    val isRunning: Boolean = false,
    val hostname: String = "teunspraak",
    val port: Int = 8080,
    val localIpAddress: String? = null,
    val deviceHostname: String? = null,
    val mdnsActive: Boolean = false,
    val errorMessage: String? = null,
) {
    val mdnsUrl: String
        get() = "http://${hostname}.local:$port"

    val ipUrl: String?
        get() = localIpAddress?.let { "http://$it:$port" }

    val deviceHostUrl: String?
        get() = deviceHostname
            ?.takeIf { it.isNotBlank() && !it.equals(hostname, ignoreCase = true) }
            ?.let { "http://$it.local:$port" }
}

@Serializable
data class SoundEffectPreset(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
)

data class DrawingPoint(
    val x: Float,
    val y: Float,
)

data class DrawingStroke(
    val points: List<DrawingPoint>,
    val colorArgb: Int,
    val strokeWidth: Float,
)

@Serializable
data class AacColorPreset(
    val name: String,
    val categoryHint: String,
    val hex: String,
)

object TeunSpraakPresets {
    // Fitzgerald Key kleurenpalet (standaard in ondersteunde communicatie / AAC)
    val aacColors: List<AacColorPreset> = listOf(
        AacColorPreset("Geel", "Mensen & ik/jij", "#FFF59D"),
        AacColorPreset("Groen", "Acties & doen", "#C8E6C9"),
        AacColorPreset("Oranje", "Dingen & eten", "#FFE0B2"),
        AacColorPreset("Blauw", "Gevoel & uitleg", "#BBDEFB"),
        AacColorPreset("Roze", "Sociaal & beleefd", "#F8BBD0"),
        AacColorPreset("Paars", "Plekken & vragen", "#E1BEE7"),
        AacColorPreset("Rood", "Belangrijk / Stop", "#FFCDD2"),
        AacColorPreset("Turquoise", "Spelen & hobby", "#B2EBF2"),
        AacColorPreset("Lichtgrijs", "Mappen & algemeen", "#E8EEF5"),
        AacColorPreset("Wit", "Neutraal", "#FFFFFF"),
    )

    val soundEffects: List<SoundEffectPreset> = listOf(
        SoundEffectPreset("bell", "Aandacht-bel", "🔔", "Heldere bel om aandacht te vragen"),
        SoundEffectPreset("happy", "Blij deuntje", "🎵", "Vrolijk kort melodietje"),
        SoundEffectPreset("cheer", "Hoera!", "🎉", "Feestelijk geluidje bij succes"),
        SoundEffectPreset("pop", "Plop", "🫧", "Grappig bubbelgeluid"),
        SoundEffectPreset("yes", "Ja-toon", "✅", "Vriendelijk bevestigend geluid"),
        SoundEffectPreset("no", "Nee-toon", "❌", "Zacht ontkennend geluid"),
    )
}
