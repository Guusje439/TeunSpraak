/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guusje.teun_spraak.model.AudioMode
import com.guusje.teun_spraak.model.LabelPosition
import com.guusje.teun_spraak.model.Tile
import com.guusje.teun_spraak.model.TileType
import com.guusje.teun_spraak.model.VisualKind
import com.guusje.teun_spraak.ui.icons.AppIcons
import com.guusje.teun_spraak.ui.theme.contrastingTextColor
import com.guusje.teun_spraak.ui.theme.darkenColor
import com.guusje.teun_spraak.ui.theme.parseHexColor

@Composable
fun PictogramTileCard(
    tile: Tile,
    isActive: Boolean,
    isEditMode: Boolean,
    isMoveSelected: Boolean,
    labelPosition: LabelPosition,
    fontSizeScale: Float,
    loadImage: (String) -> ImageBitmap?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val baseColor = remember(tile.colorHex) { parseHexColor(tile.colorHex, Color.White) }
    val borderColor = when {
        isMoveSelected -> Color(0xFFEF6C00)
        isActive -> Color(0xFF1565C0)
        else -> darkenColor(baseColor, 0.72f)
    }
    val textColor = remember(baseColor) { contrastingTextColor(baseColor) }
    val scale by animateFloatAsState(
        targetValue = when {
            isActive -> 0.95f
            isMoveSelected -> 0.96f
            else -> 1.0f
        },
        label = "tileScale",
    )

    val bitmap = remember(tile.visual.kind, tile.visual.imageFileName) {
        if (tile.visual.kind == VisualKind.IMAGE_FILE && !tile.visual.imageFileName.isNullOrBlank()) {
            loadImage(tile.visual.imageFileName)
        } else {
            null
        }
    }

    val isFolder = tile.type == TileType.FOLDER

    Column(
        modifier = modifier
            .scale(scale)
            .fillMaxSize(),
    ) {
        // Herkenbare map-tab bovenaan voor categorie-mappen
        if (isFolder) {
            Box(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .width(56.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(darkenColor(baseColor, 0.82f)),
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(
                    RoundedCornerShape(
                        topStart = if (isFolder) 6.dp else 18.dp,
                        topEnd = 18.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp,
                    ),
                )
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(
                topStart = if (isFolder) 6.dp else 18.dp,
                topEnd = 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp,
            ),
            color = baseColor,
            border = BorderStroke(
                width = when {
                    isMoveSelected -> 4.dp
                    isActive -> 4.dp
                    else -> 2.dp
                },
                color = borderColor,
            ),
            shadowElevation = if (isActive) 1.dp else 4.dp,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                val minSide = minOf(maxWidth, maxHeight)
                val symbolFontSp = (minSide.value * 0.44f).coerceIn(22f, 76f).sp
                val labelFontSp = ((minSide.value * 0.145f) * fontSizeScale).coerceIn(12f, 24f).sp

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (labelPosition == LabelPosition.TOP) {
                        TileLabelText(
                            text = tile.label,
                            fontSizeSp = labelFontSp,
                            color = textColor,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = tile.label,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        } else {
                            Text(
                                text = tile.visual.symbol.ifBlank { "💬" },
                                fontSize = symbolFontSp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    if (labelPosition == LabelPosition.BOTTOM) {
                        TileLabelText(
                            text = tile.label,
                            fontSizeSp = labelFontSp,
                            color = textColor,
                        )
                    }
                }

                // Badges rechtsboven (map / eigen geluid / bewerk-icoon)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    if (isFolder) {
                        SmallTileBadge(
                            background = Color(0xCC1565C0),
                            iconTint = Color.White,
                            icon = AppIcons.Folder,
                        )
                    } else if (tile.audio.mode != AudioMode.DUTCH_TTS) {
                        val badgeIcon = when (tile.audio.mode) {
                            AudioMode.RECORDED_AUDIO -> AppIcons.Mic
                            AudioMode.BUILT_IN_EFFECT -> AppIcons.Bell
                            else -> AppIcons.VolumeUp
                        }
                        SmallTileBadge(
                            background = Color(0xCC2E7D32),
                            iconTint = Color.White,
                            icon = badgeIcon,
                        )
                    }

                    if (isEditMode) {
                        SmallTileBadge(
                            background = if (isMoveSelected) Color(0xFFEF6C00) else Color(0xDD1E293B),
                            iconTint = Color.White,
                            icon = if (isMoveSelected) AppIcons.Swap else AppIcons.Edit,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TileLabelText(
    text: String,
    fontSizeSp: androidx.compose.ui.unit.TextUnit,
    color: Color,
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSizeSp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = fontSizeSp * 1.12f,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
    )
}

@Composable
private fun SmallTileBadge(
    background: Color,
    iconTint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(13.dp),
        )
    }
}

@Composable
fun EmptyGridSlotCard(
    isEditMode: Boolean,
    isMoveTargetReady: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isEditMode) {
        // Vaste lege plek voor motor-planning in spreekmodus
        Spacer(modifier = modifier.fillMaxSize())
        return
    }

    val borderCol = if (isMoveTargetReady) Color(0xFFEF6C00) else MaterialTheme.colorScheme.outlineVariant
    val bgCol = if (isMoveTargetReady) {
        Color(0x22EF6C00)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp))
            .background(bgCol)
            .border(2.dp, borderCol, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (isMoveTargetReady) AppIcons.Swap else AppIcons.Add,
                contentDescription = "Pictogram toevoegen",
                tint = if (isMoveTargetReady) Color(0xFFEF6C00) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = if (isMoveTargetReady) "Hier plaatsen" else "Toevoegen",
                style = MaterialTheme.typography.labelSmall,
                color = if (isMoveTargetReady) Color(0xFFEF6C00) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
