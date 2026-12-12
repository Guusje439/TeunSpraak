/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import com.guusje.teun_spraak.model.DrawingStroke
import com.guusje.teun_spraak.model.SpeechEngineState
import com.guusje.teun_spraak.model.TeunSpraakData
import com.guusje.teun_spraak.model.WebServerStatus
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface TeunSpraakPlatform {
    val speechState: StateFlow<SpeechEngineState>
    val isRecording: StateFlow<Boolean>
    val webServerStatus: StateFlow<WebServerStatus>
    val externalDataUpdates: SharedFlow<TeunSpraakData>

    // Nederlandse spraaksynthese (TTS)
    fun speakDutch(
        text: String,
        voiceName: String? = null,
        speechRate: Float = 0.92f,
        pitch: Float = 1.05f,
        queue: Boolean = false,
    )

    fun stopSpeech()

    suspend fun synthesizeDutchToWav(
        text: String,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
        outputFileName: String,
    ): Result<String>

    fun refreshVoices()
    fun openTtsSettings()

    // Eigen geluiden opnemen & afspelen
    fun startRecording(
        fileName: String,
        onResult: (Result<Unit>) -> Unit,
    )

    fun stopRecording(): Result<String>
    fun playAudioFile(fileName: String, onCompleted: () -> Unit = {})
    fun stopAudio()
    fun playBuiltInEffect(effectId: String)

    // Ingebouwde Web-beheer server (benaderbaar via hostname van de tablet)
    fun configureWebServer(
        enabled: Boolean,
        hostname: String,
        port: Int,
        requirePin: Boolean,
        pinCode: String,
    )

    fun updateWebServerSnapshot(data: TeunSpraakData)
    fun refreshWebServerNetwork()

    // Opslag voor indeling (JSON), foto's, tekeningen en audiobestanden
    fun loadConfigJson(): String?
    fun saveConfigJson(json: String)
    fun loadImageBitmap(fileName: String): ImageBitmap?
    fun saveDrawingPng(
        fileName: String,
        strokes: List<DrawingStroke>,
        backgroundColorArgb: Int,
    ): Result<String>

    fun pickImageFromGallery(onPicked: (String?) -> Unit)
    fun pickAudioFromDevice(onPicked: (String?) -> Unit)
    fun exportJsonBackup(
        suggestedFileName: String,
        jsonContent: String,
        onResult: (Boolean, String) -> Unit,
    )

    fun importJsonBackup(onResult: (String?) -> Unit)
    fun generateUniqueId(prefix: String): String
    fun release()
}

@Composable
expect fun rememberTeunSpraakPlatform(): TeunSpraakPlatform
