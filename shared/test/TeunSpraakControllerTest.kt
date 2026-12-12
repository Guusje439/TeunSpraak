/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak

import androidx.compose.ui.graphics.ImageBitmap
import com.guusje.teun_spraak.data.DefaultBoards
import com.guusje.teun_spraak.model.AudioMode
import com.guusje.teun_spraak.model.DrawingStroke
import com.guusje.teun_spraak.model.GridPosition
import com.guusje.teun_spraak.model.SpeechEngineState
import com.guusje.teun_spraak.model.TeunSpraakData
import com.guusje.teun_spraak.model.Tile
import com.guusje.teun_spraak.model.TileAudio
import com.guusje.teun_spraak.model.TileType
import com.guusje.teun_spraak.model.TileVisual
import com.guusje.teun_spraak.model.WebServerStatus
import com.guusje.teun_spraak.platform.TeunSpraakPlatform
import com.guusje.teun_spraak.state.TeunSpraakController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private class FakeTeunSpraakPlatform : TeunSpraakPlatform {
    override val speechState: StateFlow<SpeechEngineState> = MutableStateFlow(
        SpeechEngineState(isReady = true, isDutchAvailable = true),
    )
    override val isRecording: StateFlow<Boolean> = MutableStateFlow(false)
    override val webServerStatus: StateFlow<WebServerStatus> = MutableStateFlow(WebServerStatus())

    val incomingWebUpdates = MutableSharedFlow<TeunSpraakData>(extraBufferCapacity = 4)
    override val externalDataUpdates: SharedFlow<TeunSpraakData> = incomingWebUpdates.asSharedFlow()

    val spokenUtterances = mutableListOf<String>()
    val playedAudioFiles = mutableListOf<String>()
    val playedEffects = mutableListOf<String>()
    var storedJson: String? = null
    var lastConfiguredHost: String? = null
    var lastWebSnapshot: TeunSpraakData? = null
    private var idCounter = 0

    override fun speakDutch(text: String, voiceName: String?, speechRate: Float, pitch: Float, queue: Boolean) {
        spokenUtterances.add(text)
    }

    override fun stopSpeech() = Unit

    override suspend fun synthesizeDutchToWav(
        text: String,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
        outputFileName: String,
    ): Result<String> = Result.success("$outputFileName.wav")

    override fun refreshVoices() = Unit
    override fun openTtsSettings() = Unit
    override fun startRecording(fileName: String, onResult: (Result<Unit>) -> Unit) = onResult(Result.success(Unit))
    override fun stopRecording(): Result<String> = Result.success("rec.m4a")

    override fun playAudioFile(fileName: String, onCompleted: () -> Unit) {
        playedAudioFiles.add(fileName)
        onCompleted()
    }

    override fun stopAudio() = Unit

    override fun playBuiltInEffect(effectId: String) {
        playedEffects.add(effectId)
    }

    override fun configureWebServer(enabled: Boolean, hostname: String, port: Int, requirePin: Boolean, pinCode: String) {
        lastConfiguredHost = hostname
    }

    override fun updateWebServerSnapshot(data: TeunSpraakData) {
        lastWebSnapshot = data
    }

    override fun refreshWebServerNetwork() = Unit

    override fun loadConfigJson(): String? = storedJson

    override fun saveConfigJson(json: String) {
        storedJson = json
    }

    override fun loadImageBitmap(fileName: String): ImageBitmap? = null
    override fun saveDrawingPng(fileName: String, strokes: List<DrawingStroke>, backgroundColorArgb: Int): Result<String> =
        Result.success("$fileName.png")

    override fun pickImageFromGallery(onPicked: (String?) -> Unit) = onPicked(null)
    override fun pickAudioFromDevice(onPicked: (String?) -> Unit) = onPicked(null)
    override fun exportJsonBackup(suggestedFileName: String, jsonContent: String, onResult: (Boolean, String) -> Unit) =
        onResult(true, "OK")

    override fun importJsonBackup(onResult: (String?) -> Unit) = onResult(null)
    override fun generateUniqueId(prefix: String): String = "${prefix}_${++idCounter}"
    override fun release() = Unit
}

class TeunSpraakControllerTest {
    private fun newScope() = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @Test
    fun `default Dutch boards are loaded and start at home`() {
        val platform = FakeTeunSpraakPlatform()
        val controller = TeunSpraakController(platform, newScope())

        assertEquals(DefaultBoards.HOME_BOARD_ID, controller.currentBoard().id)
        assertTrue(controller.data.value.boards.size >= 6)
        assertEquals("Teun", controller.data.value.settings.childName)
        assertEquals("teunspraak", platform.lastConfiguredHost)
    }

    @Test
    fun `tapping speak tile speaks Dutch text and appends to sentence bar`() {
        val platform = FakeTeunSpraakPlatform()
        val controller = TeunSpraakController(platform, newScope())

        val ikTile = controller.currentBoard().tiles.first { it.label == "Ik" }
        val wilTile = controller.currentBoard().tiles.first { it.label == "Wil" }

        controller.onTileTappedInSpeakMode(ikTile)
        controller.onTileTappedInSpeakMode(wilTile)

        assertEquals(listOf("Ik", "wil"), platform.spokenUtterances)
        assertEquals(2, controller.sentenceTiles.value.size)

        controller.speakSentence()
        assertEquals("Ik wil", platform.spokenUtterances.last())
    }

    @Test
    fun `tapping folder tile navigates to target board and back returns home`() {
        val platform = FakeTeunSpraakPlatform()
        val controller = TeunSpraakController(platform, newScope())

        val foodFolder = controller.currentBoard().tiles.first {
            it.type == TileType.FOLDER && it.targetBoardId == DefaultBoards.FOOD_BOARD_ID
        }
        controller.onTileTappedInSpeakMode(foodFolder)

        assertEquals(DefaultBoards.FOOD_BOARD_ID, controller.currentBoard().id)

        controller.navigateBack()
        assertEquals(DefaultBoards.HOME_BOARD_ID, controller.currentBoard().id)
    }

    @Test
    fun `customizing layout, adding tile with custom sound, swapping tiles, and persisting JSON`() {
        val platform = FakeTeunSpraakPlatform()
        val controller = TeunSpraakController(platform, newScope())

        val customBoard = controller.createBoard("Favorieten van Teun", rows = 2, columns = 3)
        val customTile = Tile(
            id = "tile_custom_1",
            row = 0,
            col = 0,
            label = "Trein",
            spokenText = "Ik wil met de trein spelen!",
            type = TileType.SPEAK,
            visual = TileVisual(symbol = "🚂"),
            audio = TileAudio(mode = AudioMode.RECORDED_AUDIO, audioFileName = "trein.m4a"),
            colorHex = "#B2EBF2",
        )
        controller.saveTile(customBoard.id, customTile)
        controller.moveOrSwapTiles(customBoard.id, GridPosition(0, 0), GridPosition(1, 2))
        controller.updateBoardLayout(customBoard.id, "Teun zijn Treinen", rows = 3, columns = 4)

        assertNotNull(platform.storedJson)
        val reloaded = TeunSpraakController(platform, newScope())
        val reloadedBoard = reloaded.data.value.boards.first { it.id == customBoard.id }
        assertEquals("Teun zijn Treinen", reloadedBoard.title)
        assertEquals(3, reloadedBoard.rows)
        assertEquals(4, reloadedBoard.columns)

        val movedTile = reloadedBoard.tiles.first { it.id == "tile_custom_1" }
        assertEquals(1, movedTile.row)
        assertEquals(2, movedTile.col)

        reloaded.playTileAudio(movedTile)
        assertEquals(listOf("trein.m4a"), platform.playedAudioFiles)
    }

    @Test
    fun `external update from web interface updates controller live and persists`() {
        val platform = FakeTeunSpraakPlatform()
        val controller = TeunSpraakController(platform, newScope())

        val updatedFromWeb = controller.data.value.copy(
            settings = controller.data.value.settings.copy(
                childName = "Teun Tablet",
                webHostname = "teun-tablet",
            ),
        )
        platform.incomingWebUpdates.tryEmit(updatedFromWeb)

        assertEquals("Teun Tablet", controller.data.value.settings.childName)
        assertEquals("teun-tablet", platform.lastConfiguredHost)
        assertNotNull(platform.storedJson)
        assertTrue(platform.storedJson!!.contains("Teun Tablet"))
    }
}
