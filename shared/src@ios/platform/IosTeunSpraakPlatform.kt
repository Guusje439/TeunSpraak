/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import com.guusje.teun_spraak.model.DrawingStroke
import com.guusje.teun_spraak.model.SpeechEngineState
import com.guusje.teun_spraak.model.TeunSpraakData
import com.guusje.teun_spraak.model.VoiceOption
import com.guusje.teun_spraak.model.WebServerStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults

class IosTeunSpraakPlatform : TeunSpraakPlatform {
    private val synthesizer = AVSpeechSynthesizer()
    private val defaults = NSUserDefaults.standardUserDefaults
    private val configKey = "teunspraak_config_json"

    private val _speechState = MutableStateFlow(
        SpeechEngineState(
            isReady = true,
            isDutchAvailable = true,
            availableDutchVoices = listOf(
                VoiceOption("nl-NL", "Nederlandse stem (iOS)", "nl-NL", isOffline = true),
            ),
            statusMessage = "Nederlandse stem klaar",
        ),
    )
    override val speechState: StateFlow<SpeechEngineState> = _speechState.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    override val webServerStatus: StateFlow<WebServerStatus> = MutableStateFlow(WebServerStatus())
    override val externalDataUpdates: SharedFlow<TeunSpraakData> = MutableSharedFlow<TeunSpraakData>().asSharedFlow()

    override fun speakDutch(
        text: String,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
        queue: Boolean,
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        if (!queue) {
            synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        }
        val utterance = AVSpeechUtterance(string = trimmed)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage("nl-NL")
        utterance.rate = (0.5f * speechRate).coerceIn(0.15f, 0.75f)
        utterance.pitchMultiplier = pitch.coerceIn(0.5f, 2.0f)
        synthesizer.speakUtterance(utterance)
    }

    override fun stopSpeech() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }

    override suspend fun synthesizeDutchToWav(
        text: String,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
        outputFileName: String,
    ): Result<String> = Result.failure(UnsupportedOperationException("Bestandssynthese is voor Android tablets"))

    override fun refreshVoices() = Unit
    override fun openTtsSettings() = Unit
    override fun startRecording(fileName: String, onResult: (Result<Unit>) -> Unit) {
        onResult(Result.failure(UnsupportedOperationException("Microfoonopname is primair voor Android tablets")))
    }

    override fun stopRecording(): Result<String> = Result.failure(IllegalStateException("Geen actieve opname"))
    override fun playAudioFile(fileName: String, onCompleted: () -> Unit) = onCompleted()
    override fun stopAudio() = Unit
    override fun playBuiltInEffect(effectId: String) = Unit
    override fun configureWebServer(enabled: Boolean, hostname: String, port: Int, requirePin: Boolean, pinCode: String) = Unit
    override fun updateWebServerSnapshot(data: TeunSpraakData) = Unit
    override fun refreshWebServerNetwork() = Unit
    override fun loadConfigJson(): String? = defaults.stringForKey(configKey)
    override fun saveConfigJson(json: String) {
        defaults.setObject(json, forKey = configKey)
    }

    override fun loadImageBitmap(fileName: String): ImageBitmap? = null
    override fun saveDrawingPng(fileName: String, strokes: List<DrawingStroke>, backgroundColorArgb: Int): Result<String> =
        Result.failure(UnsupportedOperationException("Tekenopslag is voor Android tablets"))

    override fun pickImageFromGallery(onPicked: (String?) -> Unit) = onPicked(null)
    override fun pickAudioFromDevice(onPicked: (String?) -> Unit) = onPicked(null)
    override fun exportJsonBackup(suggestedFileName: String, jsonContent: String, onResult: (Boolean, String) -> Unit) =
        onResult(false, "Niet ondersteund op dit platform")

    override fun importJsonBackup(onResult: (String?) -> Unit) = onResult(null)
    override fun generateUniqueId(prefix: String): String = "${prefix}_${NSUUID().UUIDString.take(8)}"
    override fun release() {
        stopSpeech()
    }
}

@Composable
actual fun rememberTeunSpraakPlatform(): TeunSpraakPlatform {
    return remember { IosTeunSpraakPlatform() }
}
