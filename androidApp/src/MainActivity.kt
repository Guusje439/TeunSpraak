/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.guusje.teun_spraak.platform.AndroidPlatformHolder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AndroidPlatformHolder.attachActivity(this)
        setContent {
            App()
        }
    }

    override fun onResume() {
        super.onResume()
        AndroidPlatformHolder.getOrNull()?.apply {
            refreshVoices()
            refreshWebServerNetwork()
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            AndroidPlatformHolder.detach()
        }
        super.onDestroy()
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
fun AppAndroidPreview() {
    App()
}
