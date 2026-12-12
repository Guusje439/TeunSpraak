/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.guusje.teun_spraak.data.DefaultBoards
import com.guusje.teun_spraak.model.DrawingStroke
import com.guusje.teun_spraak.model.SpeechEngineState
import com.guusje.teun_spraak.model.TeunSpraakData
import com.guusje.teun_spraak.model.VoiceOption
import com.guusje.teun_spraak.model.WebServerStatus
import com.guusje.teun_spraak.web.TeunSpraakWebServer
import com.guusje.teun_spraak.web.WebServerBridge
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object AndroidPlatformHolder {
    private var platform: AndroidTeunSpraakPlatform? = null

    fun attachActivity(activity: ComponentActivity): AndroidTeunSpraakPlatform {
        val instance = AndroidTeunSpraakPlatform(activity)
        platform = instance
        return instance
    }

    fun getOrNull(): AndroidTeunSpraakPlatform? = platform

    fun detach() {
        platform?.release()
        platform = null
    }
}

class AndroidTeunSpraakPlatform(
    private val activity: ComponentActivity,
) : TeunSpraakPlatform {

    private val appContext: Context = activity.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val rootDir: File = File(appContext.filesDir, "teunspraak").apply { mkdirs() }
    private val imagesDir: File = File(rootDir, "images").apply { mkdirs() }
    private val audioDir: File = File(rootDir, "audio").apply { mkdirs() }
    private val configFile: File = File(rootDir, "teunspraak_config.json")

    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()

    private val _speechState = MutableStateFlow(SpeechEngineState())
    override val speechState: StateFlow<SpeechEngineState> = _speechState.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _externalDataUpdates = MutableSharedFlow<TeunSpraakData>(extraBufferCapacity = 8)
    override val externalDataUpdates: SharedFlow<TeunSpraakData> = _externalDataUpdates.asSharedFlow()

    private val webDataSnapshot = AtomicReference<TeunSpraakData>(DefaultBoards.createDefaultData())

    private val webServer: TeunSpraakWebServer = TeunSpraakWebServer(
        context = appContext,
        imagesDir = imagesDir,
        audioDir = audioDir,
        scope = scope,
        bridge = object : WebServerBridge {
            override fun getCurrentData(): TeunSpraakData = webDataSnapshot.get()

            override fun getSpeechState(): SpeechEngineState = _speechState.value

            override fun onDataUpdatedFromWeb(newData: TeunSpraakData) {
                webDataSnapshot.set(newData)
                _externalDataUpdates.tryEmit(newData)
            }

            override fun speakDutchFromWeb(text: String, speechRate: Float?, pitch: Float?) {
                val s = webDataSnapshot.get().settings
                speakDutch(
                    text = text,
                    voiceName = s.voiceName,
                    speechRate = speechRate ?: s.speechRate,
                    pitch = pitch ?: s.pitch,
                    queue = false,
                )
            }

            override fun playAudioFileFromWeb(fileName: String) {
                playAudioFile(fileName)
            }

            override fun playEffectFromWeb(effectId: String) {
                playBuiltInEffect(effectId)
            }

            override suspend fun synthesizeDutchWavFromWeb(
                text: String,
                speechRate: Float?,
                pitch: Float?,
            ): Result<String> {
                val s = webDataSnapshot.get().settings
                return synthesizeDutchToWav(
                    text = text,
                    voiceName = s.voiceName,
                    speechRate = speechRate ?: s.speechRate,
                    pitch = pitch ?: s.pitch,
                    outputFileName = generateUniqueId("web_tts"),
                )
            }

            override fun generateId(prefix: String): String = generateUniqueId(prefix)

            override fun invalidateImageCache(fileName: String) {
                bitmapCache.remove(fileName)
            }
        },
    )

    override val webServerStatus: StateFlow<WebServerStatus> = webServer.status

    private var tts: TextToSpeech? = null
    private val synthesisWaiters = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()

    private var mediaRecorder: MediaRecorder? = null
    private var currentRecordingFileName: String? = null
    private var mediaPlayer: MediaPlayer? = null

    // Pending ActivityResult callbacks
    private var pendingMicPermissionCallback: ((Boolean) -> Unit)? = null
    private var pendingImagePickedCallback: ((String?) -> Unit)? = null
    private var pendingAudioPickedCallback: ((String?) -> Unit)? = null
    private var pendingExportJsonContent: String? = null
    private var pendingExportCallback: ((Boolean, String) -> Unit)? = null
    private var pendingImportCallback: ((String?) -> Unit)? = null

    private val micPermissionLauncher: ActivityResultLauncher<String> =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            pendingMicPermissionCallback?.invoke(granted)
            pendingMicPermissionCallback = null
        }

    private val pickImageLauncher: ActivityResultLauncher<String> =
        activity.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            val callback = pendingImagePickedCallback
            pendingImagePickedCallback = null
            if (uri == null) {
                callback?.invoke(null)
                return@registerForActivityResult
            }
            val savedName = importImageUri(uri)
            callback?.invoke(savedName)
        }

    private val pickAudioLauncher: ActivityResultLauncher<String> =
        activity.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            val callback = pendingAudioPickedCallback
            pendingAudioPickedCallback = null
            if (uri == null) {
                callback?.invoke(null)
                return@registerForActivityResult
            }
            val savedName = importAudioUri(uri)
            callback?.invoke(savedName)
        }

    private val exportDocumentLauncher: ActivityResultLauncher<String> =
        activity.registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            val content = pendingExportJsonContent
            val callback = pendingExportCallback
            pendingExportJsonContent = null
            pendingExportCallback = null
            if (uri == null || content == null) {
                callback?.invoke(false, "Exporteren geannuleerd")
                return@registerForActivityResult
            }
            try {
                appContext.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
                callback?.invoke(true, "Back-up opgeslagen!")
            } catch (e: Exception) {
                callback?.invoke(false, "Opslaan mislukt: ${e.message}")
            }
        }

    private val importDocumentLauncher: ActivityResultLauncher<Array<String>> =
        activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val callback = pendingImportCallback
            pendingImportCallback = null
            if (uri == null) {
                callback?.invoke(null)
                return@registerForActivityResult
            }
            try {
                val json = appContext.contentResolver.openInputStream(uri)?.use { input ->
                    input.readBytes().toString(Charsets.UTF_8)
                }
                callback?.invoke(json)
            } catch (_: Exception) {
                callback?.invoke(null)
            }
        }

    init {
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureDutchLanguage()
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _speechState.update { it.copy(isSpeaking = true) }
                    }

                    override fun onDone(utteranceId: String?) {
                        _speechState.update { it.copy(isSpeaking = false) }
                        if (utteranceId != null) {
                            synthesisWaiters.remove(utteranceId)?.complete(true)
                        }
                    }

                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        _speechState.update { it.copy(isSpeaking = false) }
                        if (utteranceId != null) {
                            synthesisWaiters.remove(utteranceId)?.complete(false)
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _speechState.update { it.copy(isSpeaking = false) }
                        if (utteranceId != null) {
                            synthesisWaiters.remove(utteranceId)?.complete(false)
                        }
                    }
                })
            } else {
                _speechState.value = SpeechEngineState(
                    isReady = false,
                    isDutchAvailable = false,
                    statusMessage = "Spraakengine kon niet starten. Controleer Android TTS-instellingen.",
                )
            }
        }
    }

    private fun configureDutchLanguage() {
        val engine = tts ?: return
        val nlNL = Locale.forLanguageTag("nl-NL")
        val nlBE = Locale.forLanguageTag("nl-BE")
        val nl = Locale.forLanguageTag("nl")

        val result = when {
            isLangSupported(engine.setLanguage(nlNL)) -> TextToSpeech.LANG_COUNTRY_AVAILABLE
            isLangSupported(engine.setLanguage(nl)) -> TextToSpeech.LANG_AVAILABLE
            isLangSupported(engine.setLanguage(nlBE)) -> TextToSpeech.LANG_COUNTRY_AVAILABLE
            else -> TextToSpeech.LANG_MISSING_DATA
        }

        val dutchVoices = loadDutchVoices(engine)
        val available = isLangSupported(result) || dutchVoices.isNotEmpty()

        val message = if (available) {
            if (dutchVoices.isNotEmpty()) {
                "Nederlandse stem klaar (${dutchVoices.size} stemmen beschikbaar)"
            } else {
                "Nederlandse stem actief"
            }
        } else {
            "Nederlandse stem nog niet gedownload. Tik op 'Android steminstellingen' om Nederlands te installeren."
        }

        _speechState.value = SpeechEngineState(
            isReady = true,
            isDutchAvailable = available,
            isSpeaking = false,
            availableDutchVoices = dutchVoices,
            statusMessage = message,
        )
    }

    private fun isLangSupported(code: Int): Boolean {
        return code == TextToSpeech.LANG_AVAILABLE ||
            code == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
            code == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
    }

    private fun loadDutchVoices(engine: TextToSpeech): List<VoiceOption> {
        val rawVoices = try {
            engine.voices.orEmpty()
        } catch (_: Exception) {
            emptySet()
        }
        return rawVoices
            .filter { voice ->
                voice.locale?.language?.equals("nl", ignoreCase = true) == true
            }
            .sortedWith(
                compareBy<android.speech.tts.Voice>(
                    { it.isNetworkConnectionRequired },
                    { !it.locale.country.equals("NL", ignoreCase = true) },
                    { -it.quality },
                    { it.name },
                ),
            )
            .mapIndexed { index, voice ->
                val region = when (voice.locale.country.uppercase(Locale.ROOT)) {
                    "NL" -> "Nederland"
                    "BE" -> "België (Vlaams)"
                    else -> "Nederlands"
                }
                val mode = if (voice.isNetworkConnectionRequired) "Online" else "Offline"
                VoiceOption(
                    id = voice.name,
                    displayName = "Nederlandse stem ${index + 1} ($region • $mode)",
                    localeTag = voice.locale.toLanguageTag(),
                    isOffline = !voice.isNetworkConnectionRequired,
                )
            }
    }

    private fun applyVoiceSettings(
        engine: TextToSpeech,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
    ) {
        val clampedRate = speechRate.coerceIn(0.35f, 2.0f)
        val clampedPitch = pitch.coerceIn(0.5f, 2.0f)
        engine.setSpeechRate(clampedRate)
        engine.setPitch(clampedPitch)

        if (!voiceName.isNullOrBlank()) {
            val matched = try {
                engine.voices?.firstOrNull { it.name == voiceName }
            } catch (_: Exception) {
                null
            }
            if (matched != null) {
                engine.voice = matched
                return
            }
        }
        val nlNL = Locale.forLanguageTag("nl-NL")
        if (!isLangSupported(engine.setLanguage(nlNL))) {
            engine.setLanguage(Locale.forLanguageTag("nl"))
        }
    }

    override fun speakDutch(
        text: String,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
        queue: Boolean,
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        stopAudio()
        val engine = tts ?: return
        applyVoiceSettings(engine, voiceName, speechRate, pitch)
        val mode = if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        val utteranceId = "speak_${UUID.randomUUID()}"
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(trimmed, mode, params, utteranceId)
    }

    override fun stopSpeech() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _speechState.update { it.copy(isSpeaking = false) }
    }

    override suspend fun synthesizeDutchToWav(
        text: String,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
        outputFileName: String,
    ): Result<String> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Vul eerst Nederlandse tekst in"))
        }
        val engine = tts ?: return Result.failure(IllegalStateException("Nederlandse spraakengine is niet gereed"))
        applyVoiceSettings(engine, voiceName, speechRate, pitch)

        val safeName = if (outputFileName.endsWith(".wav")) outputFileName else "$outputFileName.wav"
        val outFile = File(audioDir, safeName)
        val utteranceId = "synth_${UUID.randomUUID()}"
        val waiter = CompletableDeferred<Boolean>()
        synthesisWaiters[utteranceId] = waiter

        val params = Bundle()
        val res = engine.synthesizeToFile(trimmed, params, outFile, utteranceId)
        if (res != TextToSpeech.SUCCESS) {
            synthesisWaiters.remove(utteranceId)
            return Result.failure(IllegalStateException("Kon geen Nederlands geluid genereren"))
        }

        val completed = withTimeoutOrNull(12_000L) { waiter.await() } ?: false
        synthesisWaiters.remove(utteranceId)

        return if (completed && outFile.exists() && outFile.length() > 44) {
            Result.success(safeName)
        } else {
            Result.failure(IllegalStateException("Geluid genereren duurde te lang of mislukte"))
        }
    }

    override fun refreshVoices() {
        configureDutchLanguage()
    }

    override fun openTtsSettings() {
        try {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallback = Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(fallback)
            } catch (_: Exception) {
            }
        }
    }

    override fun startRecording(
        fileName: String,
        onResult: (Result<Unit>) -> Unit,
    ) {
        val hasPerm = activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (!hasPerm) {
            pendingMicPermissionCallback = { granted ->
                if (granted) {
                    beginRecorder(fileName, onResult)
                } else {
                    onResult(Result.failure(SecurityException("Microfoontoestemming is nodig om geluid op te nemen")))
                }
            }
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            beginRecorder(fileName, onResult)
        }
    }

    private fun beginRecorder(
        fileName: String,
        onResult: (Result<Unit>) -> Unit,
    ) {
        try {
            stopSpeech()
            stopAudio()
            releaseRecorder()

            val safeName = if (fileName.endsWith(".m4a")) fileName else "$fileName.m4a"
            val targetFile = File(audioDir, safeName)
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44_100)
                setAudioEncodingBitRate(128_000)
                setOutputFile(targetFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            currentRecordingFileName = safeName
            _isRecording.value = true
            onResult(Result.success(Unit))
        } catch (e: Exception) {
            releaseRecorder()
            _isRecording.value = false
            onResult(Result.failure(e))
        }
    }

    override fun stopRecording(): Result<String> {
        val fileName = currentRecordingFileName
            ?: return Result.failure(IllegalStateException("Geen actieve opname"))
        return try {
            mediaRecorder?.stop()
            releaseRecorder()
            _isRecording.value = false
            val file = File(audioDir, fileName)
            if (file.exists() && file.length() > 0) {
                Result.success(fileName)
            } else {
                Result.failure(IllegalStateException("Opname was leeg"))
            }
        } catch (e: Exception) {
            releaseRecorder()
            _isRecording.value = false
            Result.failure(e)
        }
    }

    private fun releaseRecorder() {
        try {
            mediaRecorder?.reset()
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
        currentRecordingFileName = null
    }

    override fun playAudioFile(fileName: String, onCompleted: () -> Unit) {
        stopSpeech()
        stopAudio()
        val file = File(audioDir, fileName)
        if (!file.exists()) {
            onCompleted()
            return
        }
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener { mp ->
                    mp.release()
                    if (mediaPlayer === mp) mediaPlayer = null
                    onCompleted()
                }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    if (mediaPlayer === mp) mediaPlayer = null
                    onCompleted()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            onCompleted()
        }
    }

    override fun stopAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    override fun playBuiltInEffect(effectId: String) {
        stopSpeech()
        stopAudio()
        scope.launch {
            try {
                val samples = SoundSynthesizer.generate(effectId)
                val byteSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SoundSynthesizer.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteSize)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SoundSynthesizer.SAMPLE_RATE + 120L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            } catch (_: Exception) {
            }
        }
    }

    override fun loadConfigJson(): String? {
        return try {
            if (configFile.exists()) configFile.readText(Charsets.UTF_8) else null
        } catch (_: Exception) {
            null
        }
    }

    override fun saveConfigJson(json: String) {
        try {
            val tmp = File(rootDir, "teunspraak_config.tmp")
            tmp.writeText(json, Charsets.UTF_8)
            tmp.copyTo(configFile, overwrite = true)
            tmp.delete()
        } catch (_: Exception) {
        }
    }

    override fun loadImageBitmap(fileName: String): ImageBitmap? {
        bitmapCache[fileName]?.let { return it }
        val file = File(imagesDir, fileName)
        if (!file.exists()) return null
        return try {
            val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val imageBitmap = bmp.asImageBitmap()
            bitmapCache[fileName] = imageBitmap
            imageBitmap
        } catch (_: Exception) {
            null
        }
    }

    override fun saveDrawingPng(
        fileName: String,
        strokes: List<DrawingStroke>,
        backgroundColorArgb: Int,
    ): Result<String> {
        return try {
            val size = 512
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(backgroundColorArgb)

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }

            for (stroke in strokes) {
                if (stroke.points.isEmpty()) continue
                paint.color = stroke.colorArgb
                paint.strokeWidth = stroke.strokeWidth * size
                if (stroke.points.size == 1) {
                    val p = stroke.points[0]
                    canvas.drawPoint(p.x * size, p.y * size, paint)
                } else {
                    val path = Path()
                    path.moveTo(stroke.points[0].x * size, stroke.points[0].y * size)
                    for (i in 1 until stroke.points.size) {
                        val p = stroke.points[i]
                        path.lineTo(p.x * size, p.y * size)
                    }
                    canvas.drawPath(path, paint)
                }
            }

            val safeName = if (fileName.endsWith(".png")) fileName else "$fileName.png"
            val outFile = File(imagesDir, safeName)
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmapCache[safeName] = bitmap.asImageBitmap()
            Result.success(safeName)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun pickImageFromGallery(onPicked: (String?) -> Unit) {
        pendingImagePickedCallback = onPicked
        pickImageLauncher.launch("image/*")
    }

    override fun pickAudioFromDevice(onPicked: (String?) -> Unit) {
        pendingAudioPickedCallback = onPicked
        pickAudioLauncher.launch("audio/*")
    }

    override fun exportJsonBackup(
        suggestedFileName: String,
        jsonContent: String,
        onResult: (Boolean, String) -> Unit,
    ) {
        pendingExportJsonContent = jsonContent
        pendingExportCallback = onResult
        exportDocumentLauncher.launch(suggestedFileName)
    }

    override fun importJsonBackup(onResult: (String?) -> Unit) {
        pendingImportCallback = onResult
        importDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
    }

    private fun importImageUri(uri: Uri): String? {
        return try {
            val rawBitmap = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val maxDim = 512
            val scale = min(1.0f, maxDim.toFloat() / max(rawBitmap.width, rawBitmap.height).toFloat())
            val finalBitmap = if (scale < 1.0f) {
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    max(1, (rawBitmap.width * scale).toInt()),
                    max(1, (rawBitmap.height * scale).toInt()),
                    true,
                )
            } else {
                rawBitmap
            }

            val fileName = "${generateUniqueId("img")}.png"
            val outFile = File(imagesDir, fileName)
            FileOutputStream(outFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            bitmapCache[fileName] = finalBitmap.asImageBitmap()
            fileName
        } catch (_: Exception) {
            null
        }
    }

    private fun importAudioUri(uri: Uri): String? {
        return try {
            val mime = appContext.contentResolver.getType(uri).orEmpty()
            val ext = when {
                mime.contains("wav") -> "wav"
                mime.contains("ogg") -> "ogg"
                mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
                else -> "m4a"
            }
            val fileName = "${generateUniqueId("aud")}.$ext"
            val outFile = File(audioDir, fileName)
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            fileName
        } catch (_: Exception) {
            null
        }
    }

    override fun configureWebServer(
        enabled: Boolean,
        hostname: String,
        port: Int,
        requirePin: Boolean,
        pinCode: String,
    ) {
        webServer.configure(enabled, hostname, port, requirePin, pinCode)
    }

    override fun updateWebServerSnapshot(data: TeunSpraakData) {
        webDataSnapshot.set(data)
    }

    override fun refreshWebServerNetwork() {
        webServer.refreshNetworkStatus()
    }

    override fun generateUniqueId(prefix: String): String {
        return "${prefix}_${UUID.randomUUID().toString().take(8)}"
    }

    override fun release() {
        webServer.stop()
        stopSpeech()
        stopAudio()
        releaseRecorder()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        scope.cancel()
    }
}

private object SoundSynthesizer {
    const val SAMPLE_RATE = 44_100

    fun generate(effectId: String): ShortArray {
        return when (effectId) {
            "bell" -> renderNotes(
                listOf(
                    NoteSpec(880.0, 0.0, 0.55, 0.45, harmonic = true),
                    NoteSpec(1318.5, 0.02, 0.50, 0.25, harmonic = true),
                ),
                totalSeconds = 0.65,
            )
            "happy" -> renderNotes(
                listOf(
                    NoteSpec(523.25, 0.00, 0.14, 0.35),
                    NoteSpec(659.25, 0.13, 0.14, 0.35),
                    NoteSpec(783.99, 0.26, 0.24, 0.40),
                ),
                totalSeconds = 0.55,
            )
            "cheer" -> renderNotes(
                listOf(
                    NoteSpec(523.25, 0.00, 0.12, 0.32),
                    NoteSpec(659.25, 0.11, 0.12, 0.32),
                    NoteSpec(783.99, 0.22, 0.12, 0.35),
                    NoteSpec(1046.50, 0.33, 0.34, 0.42, harmonic = true),
                ),
                totalSeconds = 0.72,
            )
            "pop" -> renderSweep(260.0, 760.0, 0.14)
            "yes" -> renderNotes(
                listOf(
                    NoteSpec(587.33, 0.00, 0.12, 0.35),
                    NoteSpec(880.00, 0.11, 0.22, 0.40),
                ),
                totalSeconds = 0.36,
            )
            "no" -> renderNotes(
                listOf(
                    NoteSpec(392.00, 0.00, 0.14, 0.32),
                    NoteSpec(311.13, 0.14, 0.22, 0.32),
                ),
                totalSeconds = 0.40,
            )
            else -> renderNotes(
                listOf(NoteSpec(784.0, 0.0, 0.35, 0.40, harmonic = true)),
                totalSeconds = 0.40,
            )
        }
    }

    private data class NoteSpec(
        val freqHz: Double,
        val startSec: Double,
        val durationSec: Double,
        val amp: Double,
        val harmonic: Boolean = false,
    )

    private fun renderNotes(notes: List<NoteSpec>, totalSeconds: Double): ShortArray {
        val count = (SAMPLE_RATE * totalSeconds).toInt()
        val mix = DoubleArray(count)
        for (note in notes) {
            val startIdx = (note.startSec * SAMPLE_RATE).toInt()
            val len = (note.durationSec * SAMPLE_RATE).toInt()
            for (i in 0 until len) {
                val idx = startIdx + i
                if (idx >= count) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = min(1.0, t / 0.01)
                val decay = exp(-4.5 * (t / note.durationSec))
                val env = attack * decay
                var wave = sin(2.0 * PI * note.freqHz * t)
                if (note.harmonic) {
                    wave = 0.7 * wave + 0.3 * sin(2.0 * PI * note.freqHz * 2.0 * t)
                }
                mix[idx] += wave * note.amp * env
            }
        }
        return ShortArray(count) { i ->
            (mix[i].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun renderSweep(startHz: Double, endHz: Double, durationSec: Double): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt()
        var phase = 0.0
        return ShortArray(count) { i ->
            val progress = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * progress)
            val sample = sin(phase) * 0.45 * env
            (sample.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
    }
}

private class PreviewTeunSpraakPlatform : TeunSpraakPlatform {
    override val speechState: StateFlow<SpeechEngineState> = MutableStateFlow(
        SpeechEngineState(
            isReady = true,
            isDutchAvailable = true,
            statusMessage = "Voorbeeldmodus (Nederlandse stem actief)",
        ),
    )
    override val isRecording: StateFlow<Boolean> = MutableStateFlow(false)
    override val webServerStatus: StateFlow<WebServerStatus> = MutableStateFlow(
        WebServerStatus(
            isRunning = true,
            hostname = "teunspraak",
            port = 8080,
            localIpAddress = "192.168.1.42",
            mdnsActive = true,
        ),
    )
    override val externalDataUpdates: SharedFlow<TeunSpraakData> = MutableSharedFlow<TeunSpraakData>().asSharedFlow()

    override fun speakDutch(text: String, voiceName: String?, speechRate: Float, pitch: Float, queue: Boolean) = Unit
    override fun stopSpeech() = Unit
    override suspend fun synthesizeDutchToWav(
        text: String,
        voiceName: String?,
        speechRate: Float,
        pitch: Float,
        outputFileName: String,
    ): Result<String> = Result.success("$outputFileName.wav")

    override fun refreshVoices() = Unit
    override fun openTtsSettings() = Unit
    override fun startRecording(fileName: String, onResult: (Result<Unit>) -> Unit) = onResult(Result.success(Unit))
    override fun stopRecording(): Result<String> = Result.success("preview.m4a")
    override fun playAudioFile(fileName: String, onCompleted: () -> Unit) = onCompleted()
    override fun stopAudio() = Unit
    override fun playBuiltInEffect(effectId: String) = Unit
    override fun configureWebServer(enabled: Boolean, hostname: String, port: Int, requirePin: Boolean, pinCode: String) = Unit
    override fun updateWebServerSnapshot(data: TeunSpraakData) = Unit
    override fun refreshWebServerNetwork() = Unit
    override fun loadConfigJson(): String? = null
    override fun saveConfigJson(json: String) = Unit
    override fun loadImageBitmap(fileName: String): ImageBitmap? = null
    override fun saveDrawingPng(fileName: String, strokes: List<DrawingStroke>, backgroundColorArgb: Int): Result<String> =
        Result.success("$fileName.png")

    override fun pickImageFromGallery(onPicked: (String?) -> Unit) = onPicked(null)
    override fun pickAudioFromDevice(onPicked: (String?) -> Unit) = onPicked(null)
    override fun exportJsonBackup(suggestedFileName: String, jsonContent: String, onResult: (Boolean, String) -> Unit) =
        onResult(false, "Niet beschikbaar in voorbeeld")

    override fun importJsonBackup(onResult: (String?) -> Unit) = onResult(null)
    override fun generateUniqueId(prefix: String): String = "${prefix}_preview"
    override fun release() = Unit
}

@Composable
actual fun rememberTeunSpraakPlatform(): TeunSpraakPlatform {
    return remember {
        AndroidPlatformHolder.getOrNull() ?: PreviewTeunSpraakPlatform()
    }
}
