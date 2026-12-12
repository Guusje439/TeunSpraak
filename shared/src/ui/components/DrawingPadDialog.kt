/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.guusje.teun_spraak.model.DrawingPoint
import com.guusje.teun_spraak.model.DrawingStroke
import com.guusje.teun_spraak.ui.icons.AppIcons

private val DrawingPalette = listOf(
    Color(0xFF141B24), // Zwart
    Color(0xFFD32F2F), // Rood
    Color(0xFFF57C00), // Oranje
    Color(0xFFFBC02D), // Geel
    Color(0xFF388E3C), // Groen
    Color(0xFF0097A7), // Turquoise
    Color(0xFF1976D2), // Blauw
    Color(0xFF7B1FA2), // Paars
    Color(0xFFE91E63), // Roze
    Color(0xFF795548), // Bruin
    Color(0xFFFFFFFF), // Gum (wit)
)

@Composable
fun DrawingPadDialog(
    onDismiss: () -> Unit,
    onSaveDrawing: (strokes: List<DrawingStroke>, backgroundColorArgb: Int) -> Unit,
) {
    val strokes = remember { mutableStateListOf<DrawingStroke>() }
    var currentPoints by remember { mutableStateOf<List<DrawingPoint>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(DrawingPalette.first()) }
    var brushSizeIndex by remember { mutableIntStateOf(1) }
    val brushNormalizedSizes = remember { listOf(0.015f, 0.030f, 0.055f) }
    var strokeWidthNormalized by remember { mutableFloatStateOf(brushNormalizedSizes[1]) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Zelf een pictogram tekenen",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onDismiss) {
                        Icon(AppIcons.Close, contentDescription = "Sluiten")
                        Spacer(Modifier.width(4.dp))
                        Text("Sluiten")
                    }
                }

                // Kleurenpalet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DrawingPalette.forEachIndexed { idx, color ->
                        val isSelected = selectedColor == color
                        val isEraser = idx == DrawingPalette.lastIndex
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 38.dp else 32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                    shape = CircleShape,
                                )
                                .clickable { selectedColor = color },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isEraser) {
                                Text("Gum", style = MaterialTheme.typography.labelSmall, color = Color.DarkGray)
                            }
                        }
                    }
                }

                // Lijndikte + Ongedaan maken / Wissen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Dikte:", style = MaterialTheme.typography.labelLarge)
                        listOf("Dun", "Normaal", "Dik").forEachIndexed { index, label ->
                            val selected = brushSizeIndex == index
                            OutlinedButton(
                                onClick = {
                                    brushSizeIndex = index
                                    strokeWidthNormalized = brushNormalizedSizes[index]
                                },
                                border = if (selected) {
                                    androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                },
                            ) {
                                Text(label)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                            enabled = strokes.isNotEmpty(),
                        ) {
                            Icon(AppIcons.Undo, contentDescription = "Ongedaan maken", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Terug")
                        }
                        OutlinedButton(
                            onClick = { strokes.clear() },
                            enabled = strokes.isNotEmpty(),
                        ) {
                            Text("Wissen")
                        }
                    }
                }

                // Tekenveld (vierkant voor strakke pictogrammen)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                            .onSizeChanged { size ->
                                if (size.width > 0 && size.height > 0) canvasSize = size
                            }
                            .pointerInput(selectedColor, strokeWidthNormalized) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                        currentPoints = listOf(
                                            DrawingPoint(
                                                x = (offset.x / w).coerceIn(0f, 1f),
                                                y = (offset.y / h).coerceIn(0f, 1f),
                                            ),
                                        )
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                        val pt = DrawingPoint(
                                            x = (change.position.x / w).coerceIn(0f, 1f),
                                            y = (change.position.y / h).coerceIn(0f, 1f),
                                        )
                                        currentPoints = currentPoints + pt
                                    },
                                    onDragEnd = {
                                        if (currentPoints.isNotEmpty()) {
                                            strokes.add(
                                                DrawingStroke(
                                                    points = currentPoints,
                                                    colorArgb = selectedColor.toArgb(),
                                                    strokeWidth = strokeWidthNormalized,
                                                ),
                                            )
                                            currentPoints = emptyList()
                                        }
                                    },
                                    onDragCancel = {
                                        currentPoints = emptyList()
                                    },
                                )
                            },
                    ) {
                        val drawStroke: (DrawingStroke) -> Unit = { stroke ->
                            val pts = stroke.points
                            if (pts.size == 1) {
                                drawCircle(
                                    color = Color(stroke.colorArgb),
                                    radius = (stroke.strokeWidth * size.width) / 2f,
                                    center = Offset(pts[0].x * size.width, pts[0].y * size.height),
                                )
                            } else if (pts.size > 1) {
                                val path = Path().apply {
                                    moveTo(pts[0].x * size.width, pts[0].y * size.height)
                                    for (i in 1 until pts.size) {
                                        lineTo(pts[i].x * size.width, pts[i].y * size.height)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = Color(stroke.colorArgb),
                                    style = Stroke(
                                        width = stroke.strokeWidth * size.width,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                    ),
                                )
                            }
                        }

                        strokes.forEach(drawStroke)
                        if (currentPoints.isNotEmpty()) {
                            drawStroke(
                                DrawingStroke(
                                    points = currentPoints,
                                    colorArgb = selectedColor.toArgb(),
                                    strokeWidth = strokeWidthNormalized,
                                ),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuleren")
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = {
                            onSaveDrawing(strokes.toList(), Color.White.toArgb())
                        },
                        enabled = strokes.isNotEmpty(),
                    ) {
                        Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tekening gebruiken")
                    }
                }
            }
        }
    }
}
