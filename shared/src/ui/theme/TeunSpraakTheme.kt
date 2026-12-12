/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private val LightColors = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4FF),
    onPrimaryContainer = Color(0xFF0A2E5C),
    secondary = Color(0xFF2E7D32),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8E6C9),
    onSecondaryContainer = Color(0xFF0E3B12),
    tertiary = Color(0xFFEF6C00),
    onTertiary = Color.White,
    background = Color(0xFFF4F7FB),
    onBackground = Color(0xFF141B24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141B24),
    surfaceVariant = Color(0xFFE7EEF6),
    onSurfaceVariant = Color(0xFF425163),
    error = Color(0xFFC62828),
    onError = Color.White,
)

private val HighContrastColors = darkColorScheme(
    primary = Color(0xFF64B5F6),
    onPrimary = Color(0xFF001B3A),
    primaryContainer = Color(0xFF0D47A1),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF81C784),
    onSecondary = Color(0xFF002906),
    background = Color(0xFF10141A),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1A2029),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF27313F),
    onSurfaceVariant = Color(0xFFDCE4EF),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3E0002),
)

@Composable
fun TeunSpraakTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (highContrast) HighContrastColors else LightColors,
        content = content,
    )
}

fun parseHexColor(hex: String, fallback: Color = Color.White): Color {
    val clean = hex.trim().removePrefix("#")
    return try {
        when (clean.length) {
            6 -> Color(0xFF000000L or clean.toLong(16))
            8 -> Color(clean.toLong(16))
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

fun darkenColor(color: Color, factor: Float = 0.78f): Color {
    return Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = color.alpha,
    )
}

fun contrastingTextColor(background: Color): Color {
    return if (background.luminance() > 0.35f) Color(0xFF141B24) else Color.White
}
