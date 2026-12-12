/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.guusje.teun_spraak.data.PictogramCatalog
import com.guusje.teun_spraak.model.AppSettings
import com.guusje.teun_spraak.model.AudioMode
import com.guusje.teun_spraak.model.Board
import com.guusje.teun_spraak.model.GridPosition
import com.guusje.teun_spraak.model.TeunSpraakPresets
import com.guusje.teun_spraak.model.Tile
import com.guusje.teun_spraak.model.TileAudio
import com.guusje.teun_spraak.model.TileType
import com.guusje.teun_spraak.model.TileVisual
import com.guusje.teun_spraak.model.VisualKind
import com.guusje.teun_spraak.platform.TeunSpraakPlatform
import com.guusje.teun_spraak.ui.icons.AppIcons
import com.guusje.teun_spraak.ui.theme.darkenColor
import com.guusje.teun_spraak.ui.theme.parseHexColor
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TileEditorDialog(
    boardId: String,
    position: GridPosition,
    existingTile: Tile?,
    allBoards: List<Board>,
    settings: AppSettings,
    platform: TeunSpraakPlatform,
    onCreateNewBoard: (String) -> Board,
    onSave: (Tile) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val isRecording by platform.isRecording.collectAsState()

    var label by remember { mutableStateOf(existingTile?.label ?: "") }
    var spokenText by remember { mutableStateOf(existingTile?.spokenText ?: "") }
    var tileType by remember { mutableStateOf(existingTile?.type ?: TileType.SPEAK) }
    var targetBoardId by remember {
        mutableStateOf(
            existingTile?.targetBoardId
                ?: allBoards.firstOrNull { it.id != boardId }?.id,
        )
    }
    var newFolderBoardName by remember { mutableStateOf("") }

    var visualKind by remember { mutableStateOf(existingTile?.visual?.kind ?: VisualKind.SYMBOL) }
    var symbol by remember { mutableStateOf(existingTile?.visual?.symbol ?: "💬") }
    var imageFileName by remember { mutableStateOf(existingTile?.visual?.imageFileName) }
    var colorHex by remember { mutableStateOf(existingTile?.colorHex ?: "#FFF59D") }

    var audioMode by remember { mutableStateOf(existingTile?.audio?.mode ?: AudioMode.DUTCH_TTS) }
    var audioFileName by remember { mutableStateOf(existingTile?.audio?.audioFileName) }
    var effectId by remember { mutableStateOf(existingTile?.audio?.effectId ?: "bell") }
    var useCustomVoiceTuning by remember {
        mutableStateOf(
            existingTile?.audio?.customSpeechRate != null || existingTile?.audio?.customPitch != null,
        )
    }
    var customRate by remember { mutableFloatStateOf(existingTile?.audio?.customSpeechRate ?: settings.speechRate) }
    var customPitch by remember { mutableFloatStateOf(existingTile?.audio?.customPitch ?: settings.pitch) }

    var soundStatus by remember { mutableStateOf<String?>(null) }
    var isGeneratingWav by remember { mutableStateOf(false) }

    var selectedPictoCategory by remember { mutableStateOf("Alles") }
    var pictoSearch by remember { mutableStateOf("") }
    var showDrawingPad by remember { mutableStateOf(false) }

    val filteredPictograms = remember(selectedPictoCategory, pictoSearch) {
        val query = pictoSearch.trim().lowercase()
        PictogramCatalog.entries.filter { entry ->
            val catMatch = selectedPictoCategory == "Alles" || entry.category == selectedPictoCategory
            val textMatch = query.isEmpty() ||
                entry.label.lowercase().contains(query) ||
                entry.keywords.lowercase().contains(query)
            catMatch && textMatch
        }
    }

    Dialog(
        onDismissRequest = {
            if (isRecording) platform.stopRecording()
            platform.stopSpeech()
            platform.stopAudio()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (existingTile == null) "Nieuw pictogram maken" else "Pictogram bewerken",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onDelete != null) {
                            OutlinedButton(
                                onClick = {
                                    if (isRecording) platform.stopRecording()
                                    onDelete()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                            ) {
                                Icon(AppIcons.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Verwijderen")
                            }
                        }
                        TextButton(onClick = {
                            if (isRecording) platform.stopRecording()
                            onDismiss()
                        }) {
                            Icon(AppIcons.Close, contentDescription = "Sluiten")
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Scrollable body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Bovenste rij: Voorbeeld + Type + Tekstvelden
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        // Live voorbeeld van het pictogram
                        val previewBg = parseHexColor(colorHex, Color.White)
                        val previewBitmap = remember(visualKind, imageFileName) {
                            if (visualKind == VisualKind.IMAGE_FILE && !imageFileName.isNullOrBlank()) {
                                platform.loadImageBitmap(imageFileName!!)
                            } else {
                                null
                            }
                        }
                        Surface(
                            modifier = Modifier.size(132.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = previewBg,
                            border = BorderStroke(2.5.dp, darkenColor(previewBg, 0.72f)),
                            shadowElevation = 4.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (previewBitmap != null) {
                                        Image(
                                            bitmap = previewBitmap,
                                            contentDescription = label,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(78.dp)
                                                .clip(RoundedCornerShape(10.dp)),
                                        )
                                    } else {
                                        Text(symbol, fontSize = 52.sp)
                                    }
                                }
                                Text(
                                    text = label.ifBlank { "Voorbeeld" },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    color = Color(0xFF141B24),
                                )
                            }
                        }

                        // Type & Tekst invoer
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = tileType == TileType.SPEAK,
                                    onClick = { tileType = TileType.SPEAK },
                                    label = { Text("Spreekknop") },
                                )
                                FilterChip(
                                    selected = tileType == TileType.FOLDER,
                                    onClick = { tileType = TileType.FOLDER },
                                    label = { Text("Map (opent ander bord)") },
                                )
                            }

                            OutlinedTextField(
                                value = label,
                                onValueChange = { newVal ->
                                    val prevSame = spokenText == label || spokenText.isBlank()
                                    label = newVal
                                    if (prevSame) spokenText = newVal
                                },
                                label = { Text("Tekst op knop (bijv. Water, Mama)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = spokenText,
                                onValueChange = { spokenText = it },
                                label = { Text("Nederlandse zin om uit te spreken (mag langer zijn)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            if (tileType == TileType.FOLDER) {
                                Text(
                                    "Welk bord opent deze map?",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    allBoards.filter { it.id != boardId }.forEach { b ->
                                        FilterChip(
                                            selected = targetBoardId == b.id,
                                            onClick = { targetBoardId = b.id },
                                            label = { Text(b.title) },
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = newFolderBoardName,
                                        onValueChange = { newFolderBoardName = it },
                                        label = { Text("Of maak direct nieuw bord") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val name = newFolderBoardName.trim().ifBlank {
                                                label.ifBlank { "Nieuwe map" }
                                            }
                                            val created = onCreateNewBoard(name)
                                            targetBoardId = created.id
                                            newFolderBoardName = ""
                                        },
                                    ) {
                                        Icon(AppIcons.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Aanmaken")
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    // SECTIE 1: Kleur (Fitzgerald Key)
                    Text(
                        text = "Kleur van de knop (AAC kleurensysteem)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TeunSpraakPresets.aacColors.forEach { preset ->
                            val selected = colorHex.equals(preset.hex, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = parseHexColor(preset.hex),
                                border = BorderStroke(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                ),
                                modifier = Modifier.clickable { colorHex = preset.hex },
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF141B24),
                                    )
                                    Text(
                                        text = preset.categoryHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF334155),
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    // SECTIE 2: Pictogram kiezen of zelf maken
                    Text(
                        text = "Pictogram kiezen, foto gebruiken of zelf tekenen",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = {
                                platform.pickImageFromGallery { saved ->
                                    if (saved != null) {
                                        imageFileName = saved
                                        visualKind = VisualKind.IMAGE_FILE
                                    }
                                }
                            },
                        ) {
                            Icon(AppIcons.Photo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto uit galerij")
                        }

                        OutlinedButton(onClick = { showDrawingPad = true }) {
                            Icon(AppIcons.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Zelf tekenen")
                        }

                        if (visualKind == VisualKind.IMAGE_FILE) {
                            TextButton(onClick = { visualKind = VisualKind.SYMBOL }) {
                                Text("Terug naar symbool")
                            }
                        }
                    }

                    // Zoeken & categorieën voor ingebouwde pictogrammen
                    OutlinedTextField(
                        value = pictoSearch,
                        onValueChange = { pictoSearch = it },
                        label = { Text("Zoek pictogram (bijv. appel, blij, hond, spelen)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PictogramCatalog.categories.forEach { cat ->
                            FilterChip(
                                selected = selectedPictoCategory == cat,
                                onClick = { selectedPictoCategory = cat },
                                label = { Text(cat) },
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 84.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 210.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(filteredPictograms) { entry ->
                            val isSelected = visualKind == VisualKind.SYMBOL && symbol == entry.symbol
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = if (isSelected) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                },
                                modifier = Modifier.clickable {
                                    symbol = entry.symbol
                                    visualKind = VisualKind.SYMBOL
                                    if (label.isBlank()) {
                                        label = entry.label
                                        spokenText = entry.label
                                    }
                                },
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(entry.symbol, fontSize = 28.sp)
                                    Text(
                                        text = entry.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    // SECTIE 3: Geluid & Nederlandse stem studio
                    Text(
                        text = "Geluid & Nederlandse stem",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = audioMode == AudioMode.DUTCH_TTS,
                            onClick = { audioMode = AudioMode.DUTCH_TTS },
                            label = { Text("Nederlandse stem (live)") },
                        )
                        FilterChip(
                            selected = audioMode == AudioMode.GENERATED_TTS_FILE,
                            onClick = { audioMode = AudioMode.GENERATED_TTS_FILE },
                            label = { Text("NL-stem opslaan als geluid") },
                        )
                        FilterChip(
                            selected = audioMode == AudioMode.RECORDED_AUDIO,
                            onClick = { audioMode = AudioMode.RECORDED_AUDIO },
                            label = { Text("Zelf opnemen (microfoon)") },
                        )
                        FilterChip(
                            selected = audioMode == AudioMode.IMPORTED_AUDIO,
                            onClick = { audioMode = AudioMode.IMPORTED_AUDIO },
                            label = { Text("Eigen geluidsbestand") },
                        )
                        FilterChip(
                            selected = audioMode == AudioMode.BUILT_IN_EFFECT,
                            onClick = { audioMode = AudioMode.BUILT_IN_EFFECT },
                            label = { Text("Geluidseffect") },
                        )
                    }

                    // Specifieke bediening per geluidsmodus
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            when (audioMode) {
                                AudioMode.DUTCH_TTS -> {
                                    Text(
                                        "De Nederlandse spraakcomputer spreekt automatisch de tekst hierboven uit.",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Button(
                                            onClick = {
                                                val txt = spokenText.ifBlank { label.ifBlank { "Hallo Teun" } }
                                                platform.speakDutch(
                                                    text = txt,
                                                    voiceName = settings.voiceName,
                                                    speechRate = if (useCustomVoiceTuning) customRate else settings.speechRate,
                                                    pitch = if (useCustomVoiceTuning) customPitch else settings.pitch,
                                                )
                                            },
                                        ) {
                                            Icon(AppIcons.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Beluister Nederlandse stem")
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Switch(
                                            checked = useCustomVoiceTuning,
                                            onCheckedChange = { useCustomVoiceTuning = it },
                                        )
                                        Text("Eigen snelheid / toonhoogte voor deze knop")
                                    }
                                    if (useCustomVoiceTuning) {
                                        Text("Snelheid: ${(customRate * 100).roundToInt()}%")
                                        Slider(
                                            value = customRate,
                                            onValueChange = { customRate = it },
                                            valueRange = 0.45f..1.8f,
                                        )
                                        Text("Toonhoogte: ${(customPitch * 100).roundToInt()}%")
                                        Slider(
                                            value = customPitch,
                                            onValueChange = { customPitch = it },
                                            valueRange = 0.6f..1.8f,
                                        )
                                    }
                                }

                                AudioMode.GENERATED_TTS_FILE -> {
                                    Text(
                                        "Laat de Nederlandse stem de tekst genereren en sla dit op als een vast geluidsbestand (.wav) voor deze knop.",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Text("Snelheid: ${(customRate * 100).roundToInt()}%  •  Toonhoogte: ${(customPitch * 100).roundToInt()}%")
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Snelheid", style = MaterialTheme.typography.labelSmall)
                                            Slider(
                                                value = customRate,
                                                onValueChange = { customRate = it },
                                                valueRange = 0.45f..1.8f,
                                            )
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text("Toonhoogte", style = MaterialTheme.typography.labelSmall)
                                            Slider(
                                                value = customPitch,
                                                onValueChange = { customPitch = it },
                                                valueRange = 0.6f..1.8f,
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            enabled = !isGeneratingWav,
                                            onClick = {
                                                val txt = spokenText.ifBlank { label }
                                                if (txt.isBlank()) {
                                                    soundStatus = "Vul eerst een Nederlandse tekst in."
                                                    return@Button
                                                }
                                                isGeneratingWav = true
                                                soundStatus = "Nederlands geluid wordt gegenereerd..."
                                                scope.launch {
                                                    val outName = platform.generateUniqueId("nl_tts")
                                                    val res = platform.synthesizeDutchToWav(
                                                        text = txt,
                                                        voiceName = settings.voiceName,
                                                        speechRate = customRate,
                                                        pitch = customPitch,
                                                        outputFileName = outName,
                                                    )
                                                    isGeneratingWav = false
                                                    res.onSuccess { file ->
                                                        audioFileName = file
                                                        soundStatus = "Gegenereerd en opgeslagen: $file"
                                                        platform.playAudioFile(file)
                                                    }.onFailure { err ->
                                                        soundStatus = err.message ?: "Genereren mislukt"
                                                    }
                                                }
                                            },
                                        ) {
                                            Icon(AppIcons.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (isGeneratingWav) "Bezig..." else "Genereer Nederlands geluid")
                                        }

                                        if (!audioFileName.isNullOrBlank()) {
                                            OutlinedButton(onClick = { platform.playAudioFile(audioFileName!!) }) {
                                                Icon(AppIcons.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Afspelen")
                                            }
                                        }
                                    }
                                }

                                AudioMode.RECORDED_AUDIO -> {
                                    Text(
                                        "Neem met de microfoon van de tablet zelf een stem, woord of grappig geluid op voor Teun!",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (!isRecording) {
                                            Button(
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFC62828),
                                                ),
                                                onClick = {
                                                    val fileName = platform.generateUniqueId("rec")
                                                    platform.startRecording(fileName) { result ->
                                                        result.onSuccess {
                                                            soundStatus = "Opname loopt... Spreek nu in!"
                                                        }.onFailure { err ->
                                                            soundStatus = err.message ?: "Kan niet opnemen"
                                                        }
                                                    }
                                                },
                                            ) {
                                                Icon(AppIcons.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Start opname")
                                            }
                                        } else {
                                            Button(
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF1565C0),
                                                ),
                                                onClick = {
                                                    platform.stopRecording()
                                                        .onSuccess { savedFile ->
                                                            audioFileName = savedFile
                                                            soundStatus = "Opname opgeslagen!"
                                                        }
                                                        .onFailure { err ->
                                                            soundStatus = err.message ?: "Opname mislukt"
                                                        }
                                                },
                                            ) {
                                                Icon(AppIcons.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Stop opname")
                                            }
                                        }

                                        if (!audioFileName.isNullOrBlank() && !isRecording) {
                                            OutlinedButton(onClick = { platform.playAudioFile(audioFileName!!) }) {
                                                Icon(AppIcons.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Beluister opname")
                                            }
                                        }
                                    }
                                }

                                AudioMode.IMPORTED_AUDIO -> {
                                    Text(
                                        "Kies een geluidsbestand (.mp3, .wav, .m4a) vanaf de tablet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = {
                                                platform.pickAudioFromDevice { saved ->
                                                    if (saved != null) {
                                                        audioFileName = saved
                                                        soundStatus = "Geluid geladen: $saved"
                                                    }
                                                }
                                            },
                                        ) {
                                            Text("Kies geluidsbestand")
                                        }
                                        if (!audioFileName.isNullOrBlank()) {
                                            OutlinedButton(onClick = { platform.playAudioFile(audioFileName!!) }) {
                                                Icon(AppIcons.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Afspelen")
                                            }
                                        }
                                    }
                                }

                                AudioMode.BUILT_IN_EFFECT -> {
                                    Text(
                                        "Kies een ingebouwd geluidseffect (werkt direct zonder internet):",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        TeunSpraakPresets.soundEffects.forEach { fx ->
                                            FilterChip(
                                                selected = effectId == fx.id,
                                                onClick = {
                                                    effectId = fx.id
                                                    platform.playBuiltInEffect(fx.id)
                                                },
                                                label = { Text("${fx.emoji} ${fx.name}") },
                                            )
                                        }
                                    }
                                }
                            }

                            if (!soundStatus.isNullOrBlank()) {
                                Text(
                                    text = soundStatus!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Footer buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isRecording) platform.stopRecording()
                            onDismiss()
                        },
                    ) {
                        Text("Annuleren")
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (isRecording) {
                                platform.stopRecording().onSuccess { audioFileName = it }
                            }
                            val finalLabel = label.trim().ifBlank { "Knop" }
                            val finalSpoken = spokenText.trim().ifBlank { finalLabel }
                            val savedTile = Tile(
                                id = existingTile?.id ?: platform.generateUniqueId("tile"),
                                row = position.row,
                                col = position.col,
                                label = finalLabel,
                                spokenText = finalSpoken,
                                type = tileType,
                                targetBoardId = if (tileType == TileType.FOLDER) targetBoardId else null,
                                visual = TileVisual(
                                    kind = visualKind,
                                    symbol = symbol,
                                    imageFileName = imageFileName,
                                ),
                                audio = TileAudio(
                                    mode = audioMode,
                                    audioFileName = audioFileName,
                                    effectId = effectId,
                                    customSpeechRate = if (useCustomVoiceTuning) customRate else null,
                                    customPitch = if (useCustomVoiceTuning) customPitch else null,
                                ),
                                colorHex = colorHex,
                            )
                            onSave(savedTile)
                        },
                    ) {
                        Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Opslaan")
                    }
                }
            }
        }
    }

    if (showDrawingPad) {
        DrawingPadDialog(
            onDismiss = { showDrawingPad = false },
            onSaveDrawing = { strokes, bgArgb ->
                val name = platform.generateUniqueId("draw")
                platform.saveDrawingPng(name, strokes, bgArgb)
                    .onSuccess { savedFile ->
                        imageFileName = savedFile
                        visualKind = VisualKind.IMAGE_FILE
                        showDrawingPad = false
                    }
            },
        )
    }
}
