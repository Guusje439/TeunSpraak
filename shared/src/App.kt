/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.guusje.teun_spraak.ui.TeunSpraakScreen
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    TeunSpraakScreen()
}
