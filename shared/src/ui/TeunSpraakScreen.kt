/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guusje.teun_spraak.model.Board
import com.guusje.teun_spraak.model.GridPosition
import com.guusje.teun_spraak.model.LockMode
import com.guusje.teun_spraak.model.Tile
import com.guusje.teun_spraak.model.VisualKind
import com.guusje.teun_spraak.platform.rememberTeunSpraakPlatform
import com.guusje.teun_spraak.state.TeunSpraakController
import com.guusje.teun_spraak.ui.components.BoardManagerDialog
import com.guusje.teun_spraak.ui.components.EmptyGridSlotCard
import com.guusje.teun_spraak.ui.components.PictogramTileCard
import com.guusje.teun_spraak.ui.components.PinLockDialog
import com.guusje.teun_spraak.ui.components.SettingsDialog
import com.guusje.teun_spraak.ui.components.TileEditorDialog
import com.guusje.teun_spraak.ui.icons.AppIcons
import com.guusje.teun_spraak.ui.theme.TeunSpraakTheme
import com.guusje.teun_spraak.ui.theme.darkenColor
import com.guusje.teun_spraak.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TeunSpraakScreen() {
    val platform = rememberTeunSpraakPlatform()
    val scope = rememberCoroutineScope()
    val controller = remember(platform) { TeunSpraakController(platform, scope) }

    val data by controller.data.collectAsState()
    val boardStack by controller.boardStack.collectAsState()
    val sentenceTiles by controller.sentenceTiles.collectAsState()
    val activeTileId by controller.activeTileId.collectAsState()
    val isEditMode by controller.isEditMode.collectAsState()
    val isMoveMode by controller.isMoveMode.collectAsState()
    val selectedMoveSlot by controller.selectedMoveSlot.collectAsState()
    val statusMessage by controller.statusMessage.collectAsState()
    val webStatus by platform.webServerStatus.collectAsState()

    val currentBoard = remember(data, boardStack) { controller.currentBoard() }
    val settings = data.settings

    var editingSlot by remember { mutableStateOf<GridPosition?>(null) }
    var showBoardManager by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    TeunSpraakTheme(highContrast = settings.highContrastMode) {
        val boardBackground = if (settings.highContrastMode) {
            MaterialTheme.colorScheme.background
        } else {
            parseHexColor(currentBoard.backgroundColorHex, MaterialTheme.colorScheme.background)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(boardBackground)
                .safeDrawingPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // 1. Bovenbalk: Navigatie + Zinsbalk + Beheer-slot
                TopCommunicationBar(
                    currentBoard = currentBoard,
                    canGoBack = boardStack.size > 1,
                    showSentenceBar = settings.showSentenceBar,
                    sentenceTiles = sentenceTiles,
                    isEditMode = isEditMode,
                    lockMode = settings.lockMode,
                    loadImage = platform::loadImageBitmap,
                    onBack = controller::navigateBack,
                    onHome = controller::navigateHome,
                    onSpeakSentence = controller::speakSentence,
                    onBackspace = controller::removeLastFromSentence,
                    onClearSentence = controller::clearSentence,
                    onRingBell = controller::ringAttentionBell,
                    onRequestUnlockEdit = {
                        when (settings.lockMode) {
                            LockMode.NONE -> controller.setEditMode(true)
                            LockMode.PIN -> showPinDialog = true
                            LockMode.LONG_PRESS -> controller.setEditMode(true)
                        }
                    },
                    onLockHint = {
                        controller.showStatus("Houd het slotje 2 seconden vast om de bewerkmodus te openen")
                    },
                    onLockEdit = { controller.setEditMode(false) },
                )

                // 2. Bewerkbalk (alleen zichtbaar in bewerkmodus voor ouders/begeleiders)
                AnimatedVisibility(visible = isEditMode) {
                    EditModeToolbar(
                        currentBoard = currentBoard,
                        isMoveMode = isMoveMode,
                        hasSelectedMoveTile = selectedMoveSlot != null,
                        webUrlHint = if (webStatus.isRunning) webStatus.mdnsUrl else null,
                        onOpenBoardManager = { showBoardManager = true },
                        onToggleMoveMode = controller::toggleMoveMode,
                        onOpenSettings = { showSettings = true },
                        onDoneEditing = { controller.setEditMode(false) },
                    )
                }

                // 3. Hoofdraster met aanpasbare pictogrammen (vult hele tabletscherm!)
                PictogramGrid(
                    board = currentBoard,
                    activeTileId = activeTileId,
                    isEditMode = isEditMode,
                    isMoveMode = isMoveMode,
                    selectedMoveSlot = selectedMoveSlot,
                    labelPosition = settings.labelPosition,
                    fontSizeScale = settings.fontSizeScale,
                    loadImage = platform::loadImageBitmap,
                    onTileClick = { tile ->
                        if (isEditMode) {
                            if (isMoveMode) {
                                controller.handleMoveSlotTap(currentBoard.id, GridPosition(tile.row, tile.col))
                            } else {
                                editingSlot = GridPosition(tile.row, tile.col)
                            }
                        } else {
                            controller.onTileTappedInSpeakMode(tile)
                        }
                    },
                    onEmptySlotClick = { pos ->
                        if (isEditMode) {
                            if (isMoveMode && selectedMoveSlot != null) {
                                controller.handleMoveSlotTap(currentBoard.id, pos)
                            } else if (!isMoveMode) {
                                editingSlot = pos
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }

            // Statusmelding onderaan (bijv. "Pictogram opgeslagen", "Houd slotje 2 sec. vast")
            AnimatedVisibility(
                visible = !statusMessage.isNullOrBlank(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xEE1E293B),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = statusMessage.orEmpty(),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }
            }
        }

        // Dialoog: Tegel bewerken / nieuw pictogram + eigen geluid maken
        val activeSlot = editingSlot
        if (activeSlot != null) {
            val existing = currentBoard.tiles.firstOrNull {
                it.row == activeSlot.row && it.col == activeSlot.col
            }
            TileEditorDialog(
                boardId = currentBoard.id,
                position = activeSlot,
                existingTile = existing,
                allBoards = data.boards,
                settings = settings,
                platform = platform,
                onCreateNewBoard = { name -> controller.createBoard(name) },
                onSave = { tile ->
                    controller.saveTile(currentBoard.id, tile)
                    editingSlot = null
                },
                onDelete = if (existing != null) {
                    {
                        controller.deleteTile(currentBoard.id, existing.id)
                        editingSlot = null
                    }
                } else {
                    null
                },
                onDismiss = { editingSlot = null },
            )
        }

        // Dialoog: Indeling & Borden beheren
        if (showBoardManager) {
            BoardManagerDialog(
                currentBoard = currentBoard,
                allBoards = data.boards,
                homeBoardId = data.homeBoardId,
                onUpdateCurrentBoard = { title, rows, cols, bgHex ->
                    controller.updateBoardLayout(currentBoard.id, title, rows, cols, bgHex)
                },
                onSelectBoard = { id -> controller.switchToBoardRoot(id) },
                onCreateBoard = { title, rows, cols ->
                    val created = controller.createBoard(title, rows, cols)
                    controller.switchToBoardRoot(created.id)
                },
                onDeleteBoard = { id -> controller.deleteBoard(id) },
                onDismiss = { showBoardManager = false },
            )
        }

        // Dialoog: Nederlandse stem & App-instellingen
        if (showSettings) {
            SettingsDialog(
                settings = settings,
                platform = platform,
                onUpdateSettings = controller::updateSettings,
                onTestVoice = controller::testDutchVoice,
                onExportBackup = controller::exportBackup,
                onImportBackup = controller::importBackup,
                onResetDefaults = controller::resetToDefaultBoards,
                onDismiss = { showSettings = false },
            )
        }

        // Dialoog: Pincode voor bewerkmodus
        if (showPinDialog) {
            PinLockDialog(
                expectedPin = settings.pinCode,
                onUnlocked = {
                    showPinDialog = false
                    controller.setEditMode(true)
                },
                onDismiss = { showPinDialog = false },
            )
        }
    }
}

@Composable
private fun TopCommunicationBar(
    currentBoard: Board,
    canGoBack: Boolean,
    showSentenceBar: Boolean,
    sentenceTiles: List<Tile>,
    isEditMode: Boolean,
    lockMode: LockMode,
    loadImage: (String) -> ImageBitmap?,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSpeakSentence: () -> Unit,
    onBackspace: () -> Unit,
    onClearSentence: () -> Unit,
    onRingBell: () -> Unit,
    onRequestUnlockEdit: () -> Unit,
    onLockHint: () -> Unit,
    onLockEdit: () -> Unit,
) {
    val barHeight = if (showSentenceBar) 82.dp else 60.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Terug / Start knoppen wanneer je in een map zit
            if (canGoBack) {
                ActionSquareButton(
                    label = "Terug",
                    icon = AppIcons.ArrowBack,
                    containerColor = Color(0xFF1565C0),
                    contentColor = Color.White,
                    onClick = onBack,
                )
                ActionSquareButton(
                    label = "Start",
                    icon = AppIcons.Home,
                    containerColor = Color(0xFF00838F),
                    contentColor = Color.White,
                    onClick = onHome,
                )
            }

            if (showSentenceBar) {
                // Zinsbalk met aangeklikte pictogrammen
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = sentenceTiles.isNotEmpty(), onClick = onSpeakSentence),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    if (sentenceTiles.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = "${currentBoard.title} — Tik op pictogrammen om te praten",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            sentenceTiles.forEach { tile ->
                                SentenceChip(tile = tile, loadImage = loadImage)
                            }
                        }
                    }
                }

                // Spreek hele zin uit
                ActionSquareButton(
                    label = "Spreek",
                    icon = AppIcons.Play,
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White,
                    enabled = sentenceTiles.isNotEmpty(),
                    onClick = onSpeakSentence,
                )
                // Laatste woord weg
                ActionSquareButton(
                    label = "Wis 1",
                    icon = AppIcons.Backspace,
                    containerColor = Color(0xFFEF6C00),
                    contentColor = Color.White,
                    enabled = sentenceTiles.isNotEmpty(),
                    onClick = onBackspace,
                )
                // Alles wissen
                ActionSquareButton(
                    label = "Leeg",
                    icon = AppIcons.Delete,
                    containerColor = Color(0xFFC62828),
                    contentColor = Color.White,
                    enabled = sentenceTiles.isNotEmpty(),
                    onClick = onClearSentence,
                )
            } else {
                // Compacte titel als zinsbalk uit staat
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currentBoard.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Snelle aandacht-bel
            ActionSquareButton(
                label = "Bel",
                icon = AppIcons.Bell,
                containerColor = Color(0xFFFFB300),
                contentColor = Color(0xFF1A1A1A),
                onClick = onRingBell,
            )

            // Beheer / Bewerkmodus knop (met kinderslot)
            ParentLockEditButton(
                isEditMode = isEditMode,
                lockMode = lockMode,
                onUnlock = onRequestUnlockEdit,
                onHint = onLockHint,
                onLock = onLockEdit,
            )
        }
    }
}

@Composable
private fun SentenceChip(
    tile: Tile,
    loadImage: (String) -> ImageBitmap?,
) {
    val bg = parseHexColor(tile.colorHex, Color.White)
    val bmp = remember(tile.visual.kind, tile.visual.imageFileName) {
        if (tile.visual.kind == VisualKind.IMAGE_FILE && !tile.visual.imageFileName.isNullOrBlank()) {
            loadImage(tile.visual.imageFileName)
        } else {
            null
        }
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.5.dp, darkenColor(bg, 0.72f)),
        modifier = Modifier.fillMaxHeight(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = tile.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(6.dp)),
                )
            } else {
                Text(tile.visual.symbol, fontSize = 24.sp)
            }
            Text(
                text = tile.label,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF141B24),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ActionSquareButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val bg = if (enabled) containerColor else containerColor.copy(alpha = 0.30f)
    val fg = if (enabled) contentColor else contentColor.copy(alpha = 0.65f)

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bg,
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
            Text(
                text = label,
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ParentLockEditButton(
    isEditMode: Boolean,
    lockMode: LockMode,
    onUnlock: () -> Unit,
    onHint: () -> Unit,
    onLock: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var isHolding by remember { mutableStateOf(false) }

    val bgColor = when {
        isEditMode -> Color(0xFF2E7D32)
        isHolding -> Color(0xFFEF6C00)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fgColor = if (isEditMode || isHolding) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(68.dp)
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(isEditMode, lockMode) {
                detectTapGestures(
                    onPress = {
                        if (isEditMode) {
                            tryAwaitRelease()
                            onLock()
                            return@detectTapGestures
                        }
                        if (lockMode != LockMode.LONG_PRESS) {
                            tryAwaitRelease()
                            onUnlock()
                            return@detectTapGestures
                        }
                        isHolding = true
                        var unlocked = false
                        val holdJob = scope.launch {
                            delay(1600L)
                            unlocked = true
                            isHolding = false
                            onUnlock()
                        }
                        tryAwaitRelease()
                        holdJob.cancel()
                        isHolding = false
                        if (!unlocked) {
                            onHint()
                        }
                    },
                )
            },
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (isEditMode) AppIcons.LockOpen else AppIcons.Lock,
                contentDescription = "Beheer",
                tint = fgColor,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = when {
                    isEditMode -> "Klaar"
                    isHolding -> "Vasthouden"
                    else -> "Beheer"
                },
                color = fgColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EditModeToolbar(
    currentBoard: Board,
    isMoveMode: Boolean,
    hasSelectedMoveTile: Boolean,
    webUrlHint: String?,
    onOpenBoardManager: () -> Unit,
    onToggleMoveMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onDoneEditing: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFF3E0),
        border = BorderStroke(1.5.dp, Color(0xFFFB8C00)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = if (isMoveMode) {
                        if (hasSelectedMoveTile) "Tik nu op de nieuwe plek om te verplaatsen/ruilen"
                        else "Verplaatsen actief: tik eerst op een pictogram"
                    } else {
                        "Bewerkmodus — ${currentBoard.title} (${currentBoard.rows}×${currentBoard.columns})"
                    },
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D2900),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!isMoveMode) {
                    Text(
                        text = if (!webUrlHint.isNullOrBlank()) {
                            "Web-beheer actief op $webUrlHint  •  Of tik hier op een pictogram"
                        } else {
                            "Tik op een pictogram om aan te passen, of op '+' voor een nieuwe knop."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF7A3E08),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = onOpenBoardManager) {
                    Icon(AppIcons.Grid, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Indeling & Borden")
                }

                if (isMoveMode) {
                    Button(
                        onClick = onToggleMoveMode,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF6C00)),
                    ) {
                        Icon(AppIcons.Swap, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verplaatsen: AAN")
                    }
                } else {
                    OutlinedButton(onClick = onToggleMoveMode) {
                        Icon(AppIcons.Swap, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verplaatsen")
                    }
                }

                OutlinedButton(onClick = onOpenSettings) {
                    Icon(AppIcons.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Stem & Instellingen")
                }

                Button(
                    onClick = onDoneEditing,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                ) {
                    Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Klaar")
                }
            }
        }
    }
}

@Composable
private fun PictogramGrid(
    board: Board,
    activeTileId: String?,
    isEditMode: Boolean,
    isMoveMode: Boolean,
    selectedMoveSlot: GridPosition?,
    labelPosition: com.guusje.teun_spraak.model.LabelPosition,
    fontSizeScale: Float,
    loadImage: (String) -> ImageBitmap?,
    onTileClick: (Tile) -> Unit,
    onEmptySlotClick: (GridPosition) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tileLookup = remember(board.tiles) {
        board.tiles.associateBy { GridPosition(it.row, it.col) }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for (r in 0 until board.rows) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (c in 0 until board.columns) {
                    val pos = GridPosition(r, c)
                    val tile = tileLookup[pos]
                    val isMoveSelected = isMoveMode && selectedMoveSlot == pos

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        if (tile != null) {
                            PictogramTileCard(
                                tile = tile,
                                isActive = activeTileId == tile.id,
                                isEditMode = isEditMode,
                                isMoveSelected = isMoveSelected,
                                labelPosition = labelPosition,
                                fontSizeScale = fontSizeScale,
                                loadImage = loadImage,
                                onClick = { onTileClick(tile) },
                            )
                        } else {
                            EmptyGridSlotCard(
                                isEditMode = isEditMode,
                                isMoveTargetReady = isMoveMode && selectedMoveSlot != null,
                                onClick = { onEmptySlotClick(pos) },
                            )
                        }
                    }
                }
            }
        }
    }
}
