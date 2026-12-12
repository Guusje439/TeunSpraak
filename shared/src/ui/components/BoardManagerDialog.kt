/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.guusje.teun_spraak.model.Board
import com.guusje.teun_spraak.ui.icons.AppIcons
import com.guusje.teun_spraak.ui.theme.parseHexColor

private val BoardBgOptions = listOf(
    "#F4F7FB" to "Lichtblauw",
    "#FFF9F2" to "Warm crème",
    "#F2FBFD" to "Fris mint",
    "#F8F3FC" to "Zacht paars",
    "#FFF5F5" to "Zacht roze",
    "#FFFFFF" to "Helder wit",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoardManagerDialog(
    currentBoard: Board,
    allBoards: List<Board>,
    homeBoardId: String,
    onUpdateCurrentBoard: (title: String, rows: Int, columns: Int, bgHex: String) -> Unit,
    onSelectBoard: (boardId: String) -> Unit,
    onCreateBoard: (title: String, rows: Int, columns: Int) -> Unit,
    onDeleteBoard: (boardId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember(currentBoard.id) { mutableStateOf(currentBoard.title) }
    var rows by remember(currentBoard.id) { mutableIntStateOf(currentBoard.rows) }
    var columns by remember(currentBoard.id) { mutableIntStateOf(currentBoard.columns) }
    var bgHex by remember(currentBoard.id) { mutableStateOf(currentBoard.backgroundColorHex) }

    var newBoardTitle by remember { mutableStateOf("") }
    var newBoardRows by remember { mutableIntStateOf(3) }
    var newBoardCols by remember { mutableIntStateOf(4) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Indeling & Borden beheren",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onDismiss) {
                        Icon(AppIcons.Close, contentDescription = "Sluiten")
                    }
                }

                HorizontalDivider()

                // Huidig bord aanpassen
                Text(
                    text = "Huidig bord aanpassen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Naam van dit bord") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NumberStepper(
                        label = "Rijen (hoogte)",
                        value = rows,
                        min = 1,
                        max = 6,
                        onChange = { rows = it },
                    )
                    NumberStepper(
                        label = "Kolommen (breedte)",
                        value = columns,
                        min = 1,
                        max = 8,
                        onChange = { columns = it },
                    )
                }

                Text(
                    text = "Totaal ${rows * columns} vakjes op dit scherm. Snelle keuzes:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2 to 3, 3 to 4, 3 to 5, 4 to 5, 4 to 6).forEach { (r, c) ->
                        OutlinedButton(onClick = {
                            rows = r
                            columns = c
                        }) {
                            Text("$r × $c")
                        }
                    }
                }

                Text("Achtergrondkleur van bord", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BoardBgOptions.forEach { (hex, _) ->
                        val selected = bgHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray,
                                    shape = CircleShape,
                                )
                                .clickable { bgHex = hex },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            onUpdateCurrentBoard(title, rows, columns, bgHex)
                            onDismiss()
                        },
                    ) {
                        Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Indeling opslaan")
                    }

                    if (currentBoard.id != homeBoardId) {
                        OutlinedButton(
                            onClick = {
                                onDeleteBoard(currentBoard.id)
                                onDismiss()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                        ) {
                            Icon(AppIcons.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bord verwijderen")
                        }
                    }
                }

                HorizontalDivider()

                // Alle borden bekijken / wisselen
                Text(
                    text = "Alle borden (${allBoards.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    allBoards.forEach { board ->
                        val isCurrent = board.id == currentBoard.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isCurrent) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            modifier = Modifier.clickable {
                                onSelectBoard(board.id)
                                onDismiss()
                            },
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                Text(board.title, fontWeight = FontWeight.Bold)
                                Text(
                                    "${board.rows}×${board.columns} • ${board.tiles.size} knoppen",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Nieuw bord toevoegen
                Text(
                    text = "Nieuw bord (categorie) aanmaken",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newBoardTitle,
                        onValueChange = { newBoardTitle = it },
                        label = { Text("Naam nieuw bord (bijv. School, Dieren)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            if (newBoardTitle.isNotBlank()) {
                                onCreateBoard(newBoardTitle.trim(), newBoardRows, newBoardCols)
                                newBoardTitle = ""
                                onDismiss()
                            }
                        },
                        enabled = newBoardTitle.isNotBlank(),
                    ) {
                        Icon(AppIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Toevoegen")
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { if (value > min) onChange(value - 1) },
                enabled = value > min,
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            OutlinedButton(
                onClick = { if (value < max) onChange(value + 1) },
                enabled = value < max,
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}
