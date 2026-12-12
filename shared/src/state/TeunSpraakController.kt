/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.state

import com.guusje.teun_spraak.data.DefaultBoards
import com.guusje.teun_spraak.model.AppSettings
import com.guusje.teun_spraak.model.AudioMode
import com.guusje.teun_spraak.model.Board
import com.guusje.teun_spraak.model.GridPosition
import com.guusje.teun_spraak.model.TeunSpraakData
import com.guusje.teun_spraak.model.Tile
import com.guusje.teun_spraak.model.TileType
import com.guusje.teun_spraak.platform.TeunSpraakPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class TeunSpraakController(
    val platform: TeunSpraakPlatform,
    private val scope: CoroutineScope,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _data = MutableStateFlow(loadInitialData())
    val data: StateFlow<TeunSpraakData> = _data.asStateFlow()

    private val _boardStack = MutableStateFlow(listOf(_data.value.homeBoardId))
    val boardStack: StateFlow<List<String>> = _boardStack.asStateFlow()

    private val _sentenceTiles = MutableStateFlow<List<Tile>>(emptyList())
    val sentenceTiles: StateFlow<List<Tile>> = _sentenceTiles.asStateFlow()

    private val _activeTileId = MutableStateFlow<String?>(null)
    val activeTileId: StateFlow<String?> = _activeTileId.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _isMoveMode = MutableStateFlow(false)
    val isMoveMode: StateFlow<Boolean> = _isMoveMode.asStateFlow()

    private val _selectedMoveSlot = MutableStateFlow<GridPosition?>(null)
    val selectedMoveSlot: StateFlow<GridPosition?> = _selectedMoveSlot.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var activeTileJob: Job? = null
    private var statusClearJob: Job? = null

    init {
        val initial = _data.value
        platform.updateWebServerSnapshot(initial)
        syncWebServerConfig(initial.settings)

        scope.launch {
            platform.externalDataUpdates.collect { incoming ->
                if (incoming.boards.isEmpty()) return@collect
                _data.value = incoming
                persistData(incoming, notifyWebSnapshot = false)
                _boardStack.update { stack ->
                    val valid = stack.filter { id -> incoming.boards.any { it.id == id } }
                    valid.ifEmpty { listOf(incoming.homeBoardId) }
                }
                showStatus("Bijgewerkt via web-beheer")
            }
        }
    }

    private fun loadInitialData(): TeunSpraakData {
        val raw = platform.loadConfigJson()
        if (!raw.isNullOrBlank()) {
            try {
                val parsed = json.decodeFromString<TeunSpraakData>(raw)
                if (parsed.boards.isNotEmpty()) {
                    return parsed
                }
            } catch (_: Exception) {
            }
        }
        return DefaultBoards.createDefaultData()
    }

    fun currentBoard(): Board {
        val currentId = _boardStack.value.lastOrNull() ?: _data.value.homeBoardId
        return _data.value.boards.firstOrNull { it.id == currentId }
            ?: _data.value.boards.firstOrNull { it.id == _data.value.homeBoardId }
            ?: _data.value.boards.first()
    }

    private fun updateAndPersist(transform: (TeunSpraakData) -> TeunSpraakData) {
        val updated = transform(_data.value)
        _data.value = updated
        persistData(updated)
    }

    private fun persistData(value: TeunSpraakData, notifyWebSnapshot: Boolean = true) {
        try {
            platform.saveConfigJson(json.encodeToString(value))
        } catch (_: Exception) {
        }
        if (notifyWebSnapshot) {
            platform.updateWebServerSnapshot(value)
        }
        syncWebServerConfig(value.settings)
    }

    private fun syncWebServerConfig(settings: AppSettings) {
        platform.configureWebServer(
            enabled = settings.webServerEnabled,
            hostname = settings.webHostname,
            port = settings.webPort,
            requirePin = settings.webRequirePin,
            pinCode = settings.pinCode,
        )
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
        statusClearJob?.cancel()
        statusClearJob = scope.launch {
            delay(3200L)
            _statusMessage.value = null
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    // --- Spreekmodus (Communicatie voor Teun) ---

    fun onTileTappedInSpeakMode(tile: Tile) {
        highlightTileBriefly(tile.id)
        if (tile.type == TileType.FOLDER) {
            val targetId = tile.targetBoardId
            if (targetId != null && _data.value.boards.any { it.id == targetId }) {
                if (_data.value.settings.speakOnTileTap && tile.spokenText.isNotBlank()) {
                    playTileAudio(tile)
                }
                openBoard(targetId)
            } else {
                showStatus("Deze map heeft nog geen gekoppeld bord")
            }
            return
        }

        val settings = _data.value.settings
        if (settings.showSentenceBar) {
            _sentenceTiles.update { current ->
                if (current.size < 16) current + tile else current
            }
        }
        if (settings.speakOnTileTap || !settings.showSentenceBar) {
            playTileAudio(tile)
        }
        if (settings.autoReturnToHome && _boardStack.value.size > 1) {
            navigateHome()
        }
    }

    fun playTileAudio(tile: Tile) {
        val settings = _data.value.settings
        val rate = tile.audio.customSpeechRate ?: settings.speechRate
        val pitch = tile.audio.customPitch ?: settings.pitch

        when (tile.audio.mode) {
            AudioMode.DUTCH_TTS -> {
                val textToSpeak = tile.spokenText.ifBlank { tile.label }
                platform.speakDutch(
                    text = textToSpeak,
                    voiceName = settings.voiceName,
                    speechRate = rate,
                    pitch = pitch,
                    queue = false,
                )
            }

            AudioMode.GENERATED_TTS_FILE,
            AudioMode.RECORDED_AUDIO,
            AudioMode.IMPORTED_AUDIO -> {
                val file = tile.audio.audioFileName
                if (!file.isNullOrBlank()) {
                    platform.playAudioFile(file)
                } else {
                    val fallback = tile.spokenText.ifBlank { tile.label }
                    platform.speakDutch(
                        text = fallback,
                        voiceName = settings.voiceName,
                        speechRate = rate,
                        pitch = pitch,
                    )
                }
            }

            AudioMode.BUILT_IN_EFFECT -> {
                val effectId = tile.audio.effectId ?: "bell"
                platform.playBuiltInEffect(effectId)
            }
        }
    }

    fun speakSentence() {
        val tiles = _sentenceTiles.value
        if (tiles.isEmpty()) return
        val settings = _data.value.settings

        val hasCustomAudio = tiles.any {
            it.audio.mode == AudioMode.RECORDED_AUDIO ||
                it.audio.mode == AudioMode.IMPORTED_AUDIO ||
                it.audio.mode == AudioMode.GENERATED_TTS_FILE ||
                it.audio.mode == AudioMode.BUILT_IN_EFFECT
        }

        if (!hasCustomAudio) {
            val fullSentence = tiles.joinToString(" ") {
                it.spokenText.ifBlank { it.label }.trim()
            }
            platform.speakDutch(
                text = fullSentence,
                voiceName = settings.voiceName,
                speechRate = settings.speechRate,
                pitch = settings.pitch,
                queue = false,
            )
            return
        }

        // Speel gemengde zin (TTS + eigen geluiden) netjes achter elkaar af
        scope.launch {
            platform.stopSpeech()
            platform.stopAudio()
            for (tile in tiles) {
                highlightTileBriefly(tile.id, 650L)
                when (tile.audio.mode) {
                    AudioMode.DUTCH_TTS -> {
                        val txt = tile.spokenText.ifBlank { tile.label }
                        platform.speakDutch(
                            text = txt,
                            voiceName = settings.voiceName,
                            speechRate = tile.audio.customSpeechRate ?: settings.speechRate,
                            pitch = tile.audio.customPitch ?: settings.pitch,
                            queue = false,
                        )
                        val approxMs = (txt.length * 70L).coerceIn(550L, 2800L)
                        delay(approxMs)
                    }

                    AudioMode.GENERATED_TTS_FILE,
                    AudioMode.RECORDED_AUDIO,
                    AudioMode.IMPORTED_AUDIO -> {
                        val file = tile.audio.audioFileName
                        if (!file.isNullOrBlank()) {
                            val done = kotlinx.coroutines.CompletableDeferred<Unit>()
                            platform.playAudioFile(file) { done.complete(Unit) }
                            done.await()
                            delay(120L)
                        }
                    }

                    AudioMode.BUILT_IN_EFFECT -> {
                        platform.playBuiltInEffect(tile.audio.effectId ?: "bell")
                        delay(650L)
                    }
                }
            }
        }
    }

    fun removeLastFromSentence() {
        _sentenceTiles.update { list -> if (list.isNotEmpty()) list.dropLast(1) else list }
    }

    fun clearSentence() {
        _sentenceTiles.value = emptyList()
        platform.stopSpeech()
        platform.stopAudio()
    }

    fun ringAttentionBell() {
        platform.playBuiltInEffect("bell")
    }

    private fun highlightTileBriefly(tileId: String, durationMs: Long = 500L) {
        _activeTileId.value = tileId
        activeTileJob?.cancel()
        activeTileJob = scope.launch {
            delay(durationMs)
            if (_activeTileId.value == tileId) {
                _activeTileId.value = null
            }
        }
    }

    // --- Navigatie ---

    fun openBoard(boardId: String) {
        if (_data.value.boards.none { it.id == boardId }) return
        _selectedMoveSlot.value = null
        _boardStack.update { stack ->
            if (stack.lastOrNull() == boardId) stack else stack + boardId
        }
    }

    fun switchToBoardRoot(boardId: String) {
        if (_data.value.boards.none { it.id == boardId }) return
        _selectedMoveSlot.value = null
        if (boardId == _data.value.homeBoardId) {
            _boardStack.value = listOf(boardId)
        } else {
            _boardStack.value = listOf(_data.value.homeBoardId, boardId)
        }
    }

    fun navigateBack() {
        _selectedMoveSlot.value = null
        _boardStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else stack
        }
    }

    fun navigateHome() {
        _selectedMoveSlot.value = null
        _boardStack.value = listOf(_data.value.homeBoardId)
    }

    // --- Bewerkmodus & Layout aanpassen ---

    fun setEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
        if (!enabled) {
            _isMoveMode.value = false
            _selectedMoveSlot.value = null
        }
    }

    fun toggleMoveMode() {
        _isMoveMode.update { !it }
        _selectedMoveSlot.value = null
    }

    fun handleMoveSlotTap(boardId: String, position: GridPosition) {
        val currentSelection = _selectedMoveSlot.value
        if (currentSelection == null) {
            _selectedMoveSlot.value = position
            return
        }
        if (currentSelection == position) {
            _selectedMoveSlot.value = null
            return
        }
        moveOrSwapTiles(boardId, currentSelection, position)
        _selectedMoveSlot.value = null
    }

    fun moveOrSwapTiles(boardId: String, from: GridPosition, to: GridPosition) {
        updateAndPersist { state ->
            val updatedBoards = state.boards.map { board ->
                if (board.id != boardId) return@map board
                val tileFrom = board.tiles.firstOrNull { it.row == from.row && it.col == from.col }
                val tileTo = board.tiles.firstOrNull { it.row == to.row && it.col == to.col }
                val remaining = board.tiles.filterNot {
                    (it.row == from.row && it.col == from.col) ||
                        (it.row == to.row && it.col == to.col)
                }.toMutableList()

                if (tileFrom != null) {
                    remaining.add(tileFrom.copy(row = to.row, col = to.col))
                }
                if (tileTo != null) {
                    remaining.add(tileTo.copy(row = from.row, col = from.col))
                }
                board.copy(tiles = remaining)
            }
            state.copy(boards = updatedBoards)
        }
        showStatus("Pictogram verplaatst")
    }

    fun saveTile(boardId: String, tile: Tile) {
        updateAndPersist { state ->
            val updatedBoards = state.boards.map { board ->
                if (board.id != boardId) return@map board
                val filtered = board.tiles.filterNot {
                    it.id == tile.id || (it.row == tile.row && it.col == tile.col)
                }
                board.copy(tiles = filtered + tile)
            }
            state.copy(boards = updatedBoards)
        }
        showStatus("Pictogram '${tile.label}' opgeslagen")
    }

    fun deleteTile(boardId: String, tileId: String) {
        updateAndPersist { state ->
            val updatedBoards = state.boards.map { board ->
                if (board.id != boardId) return@map board
                board.copy(tiles = board.tiles.filterNot { it.id == tileId })
            }
            state.copy(boards = updatedBoards)
        }
        showStatus("Pictogram verwijderd")
    }

    fun updateBoardLayout(
        boardId: String,
        title: String,
        rows: Int,
        columns: Int,
        backgroundColorHex: String? = null,
    ) {
        val safeRows = rows.coerceIn(1, 6)
        val safeCols = columns.coerceIn(1, 8)
        updateAndPersist { state ->
            val updatedBoards = state.boards.map { board ->
                if (board.id != boardId) return@map board
                board.copy(
                    title = title.ifBlank { board.title },
                    rows = safeRows,
                    columns = safeCols,
                    backgroundColorHex = backgroundColorHex ?: board.backgroundColorHex,
                )
            }
            state.copy(boards = updatedBoards)
        }
        showStatus("Indeling aangepast naar $safeRows × $safeCols")
    }

    fun createBoard(title: String, rows: Int = 3, columns: Int = 4): Board {
        val newBoard = Board(
            id = platform.generateUniqueId("board"),
            title = title.ifBlank { "Nieuw bord" },
            rows = rows.coerceIn(1, 6),
            columns = columns.coerceIn(1, 8),
            backgroundColorHex = "#F4F7FB",
            tiles = emptyList(),
        )
        updateAndPersist { state ->
            state.copy(boards = state.boards + newBoard)
        }
        showStatus("Bord '${newBoard.title}' aangemaakt")
        return newBoard
    }

    fun deleteBoard(boardId: String) {
        if (boardId == _data.value.homeBoardId) {
            showStatus("Het startbord kan niet worden verwijderd")
            return
        }
        updateAndPersist { state ->
            val remainingBoards = state.boards
                .filterNot { it.id == boardId }
                .map { board ->
                    // Losse folder-verwijzingen opruimen
                    board.copy(
                        tiles = board.tiles.map { tile ->
                            if (tile.targetBoardId == boardId) {
                                tile.copy(targetBoardId = null)
                            } else {
                                tile
                            }
                        },
                    )
                }
            state.copy(boards = remainingBoards)
        }
        _boardStack.update { stack ->
            val cleaned = stack.filterNot { it == boardId }
            cleaned.ifEmpty { listOf(_data.value.homeBoardId) }
        }
        showStatus("Bord verwijderd")
    }

    // --- Instellingen, stem & back-up ---

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        updateAndPersist { state ->
            state.copy(settings = transform(state.settings))
        }
    }

    fun testDutchVoice(sampleText: String? = null) {
        val settings = _data.value.settings
        val text = sampleText?.takeIf { it.isNotBlank() }
            ?: "Hallo! Ik ben ${settings.childName}. Dit is mijn spraakcomputer."
        platform.speakDutch(
            text = text,
            voiceName = settings.voiceName,
            speechRate = settings.speechRate,
            pitch = settings.pitch,
            queue = false,
        )
    }

    fun exportBackup() {
        val encoded = json.encodeToString(_data.value)
        val name = "TeunSpraak_backup.json"
        platform.exportJsonBackup(name, encoded) { _, msg ->
            showStatus(msg)
        }
    }

    fun importBackup() {
        platform.importJsonBackup { rawJson ->
            if (rawJson.isNullOrBlank()) {
                showStatus("Importeren geannuleerd")
                return@importJsonBackup
            }
            try {
                val parsed = json.decodeFromString<TeunSpraakData>(rawJson)
                if (parsed.boards.isEmpty()) {
                    showStatus("Bestand bevat geen borden")
                    return@importJsonBackup
                }
                _data.value = parsed
                persistData(parsed)
                _boardStack.value = listOf(parsed.homeBoardId)
                _sentenceTiles.value = emptyList()
                showStatus("Back-up succesvol hersteld (${parsed.boards.size} borden)")
            } catch (_: Exception) {
                showStatus("Ongeldig TeunSpraak back-upbestand")
            }
        }
    }

    fun resetToDefaultBoards() {
        val currentSettings = _data.value.settings
        val fresh = DefaultBoards.createDefaultData(currentSettings.childName)
            .copy(settings = currentSettings)
        _data.value = fresh
        persistData(fresh)
        _boardStack.value = listOf(fresh.homeBoardId)
        _sentenceTiles.value = emptyList()
        showStatus("Standaard Nederlandse borden hersteld")
    }
}
