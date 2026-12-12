/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.web

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.guusje.teun_spraak.data.DefaultBoards
import com.guusje.teun_spraak.data.PictogramCatalog
import com.guusje.teun_spraak.data.PictogramEntry
import com.guusje.teun_spraak.model.AacColorPreset
import com.guusje.teun_spraak.model.AudioMode
import com.guusje.teun_spraak.model.SoundEffectPreset
import com.guusje.teun_spraak.model.SpeechEngineState
import com.guusje.teun_spraak.model.TeunSpraakData
import com.guusje.teun_spraak.model.TeunSpraakPresets
import com.guusje.teun_spraak.model.VoiceOption
import com.guusje.teun_spraak.model.WebServerStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

interface WebServerBridge {
    fun getCurrentData(): TeunSpraakData
    fun getSpeechState(): SpeechEngineState
    fun onDataUpdatedFromWeb(newData: TeunSpraakData)
    fun speakDutchFromWeb(text: String, speechRate: Float?, pitch: Float?)
    fun playAudioFileFromWeb(fileName: String)
    fun playEffectFromWeb(effectId: String)
    suspend fun synthesizeDutchWavFromWeb(text: String, speechRate: Float?, pitch: Float?): Result<String>
    fun generateId(prefix: String): String
    fun invalidateImageCache(fileName: String)
}

@Serializable
private data class WebSpeechDto(
    val isReady: Boolean,
    val isDutchAvailable: Boolean,
    val availableDutchVoices: List<VoiceOption>,
    val statusMessage: String,
)

@Serializable
private data class WebPresetsDto(
    val aacColors: List<AacColorPreset>,
    val soundEffects: List<SoundEffectPreset>,
)

@Serializable
private data class WebServerInfoDto(
    val hostname: String,
    val port: Int,
    val mdnsUrl: String,
    val ipUrl: String?,
    val deviceHostUrl: String?,
)

@Serializable
private data class WebStateResponse(
    val authRequired: Boolean,
    val authenticated: Boolean,
    val data: TeunSpraakData? = null,
    val speechState: WebSpeechDto? = null,
    val presets: WebPresetsDto? = null,
    val catalog: List<PictogramEntry>? = null,
    val serverInfo: WebServerInfoDto? = null,
)

@Serializable
private data class AuthCheckRequest(val pin: String = "")

@Serializable
private data class AuthCheckResponse(val ok: Boolean)

@Serializable
private data class SpeakRequest(
    val text: String? = null,
    val boardId: String? = null,
    val tileId: String? = null,
    val audioFileName: String? = null,
    val effectId: String? = null,
    val speechRate: Float? = null,
    val pitch: Float? = null,
)

@Serializable
private data class TtsGenerateRequest(
    val text: String = "",
    val speechRate: Float? = null,
    val pitch: Float? = null,
)

@Serializable
private data class FileSavedResponse(
    val fileName: String? = null,
    val error: String? = null,
)

@Serializable
private data class SimpleOkResponse(
    val ok: Boolean,
    val error: String? = null,
)

class TeunSpraakWebServer(
    private val context: Context,
    private val imagesDir: File,
    private val audioDir: File,
    private val bridge: WebServerBridge,
    private val scope: CoroutineScope,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val mdnsAdvertiser = MdnsHostnameAdvertiser(context, scope)

    private val _status = MutableStateFlow(WebServerStatus())
    val status: StateFlow<WebServerStatus> = _status.asStateFlow()

    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null

    @Volatile
    private var activeEnabled = false
    @Volatile
    private var activeHostname = "teunspraak"
    @Volatile
    private var activePort = 8080
    @Volatile
    private var requirePin = false
    @Volatile
    private var pinCode = "1234"

    @Synchronized
    fun configure(
        enabled: Boolean,
        hostname: String,
        port: Int,
        requirePin: Boolean,
        pinCode: String,
    ) {
        val cleanHost = NetworkHelper.sanitizeHostname(hostname)
        val cleanPort = port.coerceIn(1024, 65535)
        this.requirePin = requirePin
        this.pinCode = pinCode.ifBlank { "1234" }

        val needsRestart = !enabled ||
            !activeEnabled ||
            activeHostname != cleanHost ||
            activePort != cleanPort ||
            serverSocket == null ||
            serverSocket?.isClosed == true

        activeEnabled = enabled
        activeHostname = cleanHost
        activePort = cleanPort

        if (!enabled) {
            stop()
            _status.value = WebServerStatus(
                isRunning = false,
                hostname = cleanHost,
                port = cleanPort,
                localIpAddress = NetworkHelper.getLocalIpv4Address()?.hostAddress,
                deviceHostname = NetworkHelper.getDeviceHostname(context),
                mdnsActive = false,
            )
            return
        }

        if (needsRestart) {
            startInternal(cleanHost, cleanPort)
        } else {
            refreshNetworkStatus()
        }
    }

    @Synchronized
    fun refreshNetworkStatus() {
        val ip = NetworkHelper.getLocalIpv4Address()?.hostAddress
        val deviceHost = NetworkHelper.getDeviceHostname(context)
        val running = serverSocket != null && serverSocket?.isClosed == false
        _status.value = _status.value.copy(
            isRunning = running,
            localIpAddress = ip,
            deviceHostname = deviceHost,
            mdnsActive = running && mdnsAdvertiser.isActive,
        )
    }

    private fun startInternal(hostname: String, requestedPort: Int) {
        stop()

        val deviceHost = NetworkHelper.getDeviceHostname(context)
        val boundSocket = bindSocketWithFallback(requestedPort)
        if (boundSocket == null) {
            _status.value = WebServerStatus(
                isRunning = false,
                hostname = hostname,
                port = requestedPort,
                localIpAddress = NetworkHelper.getLocalIpv4Address()?.hostAddress,
                deviceHostname = deviceHost,
                mdnsActive = false,
                errorMessage = "Kon webserver niet starten op poort $requestedPort",
            )
            return
        }

        serverSocket = boundSocket
        val actualPort = boundSocket.localPort
        activePort = actualPort

        val mdnsOk = mdnsAdvertiser.start(
            primaryHostname = hostname,
            deviceHostname = deviceHost,
            port = actualPort,
            ipProvider = { NetworkHelper.getLocalIpv4Address() },
        )

        _status.value = WebServerStatus(
            isRunning = true,
            hostname = hostname,
            port = actualPort,
            localIpAddress = NetworkHelper.getLocalIpv4Address()?.hostAddress,
            deviceHostname = deviceHost,
            mdnsActive = mdnsOk,
            errorMessage = null,
        )

        acceptJob = scope.launch(Dispatchers.IO) {
            while (isActive && !boundSocket.isClosed) {
                try {
                    val client = boundSocket.accept()
                    scope.launch(Dispatchers.IO) {
                        handleClient(client)
                    }
                } catch (_: Exception) {
                    if (boundSocket.isClosed) break
                }
            }
        }
    }

    private fun bindSocketWithFallback(preferredPort: Int): ServerSocket? {
        val candidates = listOf(preferredPort, 8080, 8081, 8888, 0).distinct()
        for (port in candidates) {
            try {
                return ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress("0.0.0.0", port))
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    @Synchronized
    fun stop() {
        acceptJob?.cancel()
        acceptJob = null
        mdnsAdvertiser.stop()
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }
        serverSocket = null
    }

    private suspend fun handleClient(socket: Socket) {
        socket.use { client ->
            try {
                client.soTimeout = 15_000
                val input = BufferedInputStream(client.getInputStream())
                val output = client.getOutputStream()

                val request = parseHttpRequest(input) ?: return
                routeRequest(request, output)
            } catch (_: Exception) {
            }
        }
    }

    private data class HttpRequest(
        val method: String,
        val path: String,
        val headers: Map<String, String>,
        val body: ByteArray,
    )

    private fun parseHttpRequest(input: InputStream): HttpRequest? {
        val requestLine = readLineCrLf(input) ?: return null
        val parts = requestLine.trim().split(" ")
        if (parts.size < 2) return null
        val method = parts[0].uppercase(Locale.ROOT)
        val rawPath = parts[1].substringBefore('?')

        val headers = mutableMapOf<String, String>()
        while (true) {
            val line = readLineCrLf(input) ?: break
            if (line.isEmpty()) break
            val colon = line.indexOf(':')
            if (colon > 0) {
                val key = line.substring(0, colon).trim().lowercase(Locale.ROOT)
                val value = line.substring(colon + 1).trim()
                headers[key] = value
            }
        }

        val contentLength = headers["content-length"]?.toIntOrNull()?.coerceIn(0, MAX_BODY_BYTES) ?: 0
        val body = if (contentLength > 0) readExactBytes(input, contentLength) else ByteArray(0)
        return HttpRequest(method, rawPath, headers, body)
    }

    private fun readLineCrLf(input: InputStream): String? {
        val buf = ByteArrayOutputStream()
        var prev = -1
        while (true) {
            val b = input.read()
            if (b == -1) {
                return if (buf.size() == 0) null else buf.toString("UTF-8")
            }
            if (b == '\n'.code) {
                val bytes = buf.toByteArray()
                val len = if (prev == '\r'.code && bytes.isNotEmpty()) bytes.size - 1 else bytes.size
                return String(bytes, 0, len, Charsets.UTF_8)
            }
            buf.write(b)
            prev = b
        }
    }

    private fun readExactBytes(input: InputStream, count: Int): ByteArray {
        val out = ByteArray(count)
        var offset = 0
        while (offset < count) {
            val read = input.read(out, offset, count - offset)
            if (read <= 0) break
            offset += read
        }
        return if (offset == count) out else out.copyOf(offset)
    }

    private fun isAuthorized(req: HttpRequest): Boolean {
        if (!requirePin) return true
        val provided = req.headers["x-teunspraak-pin"].orEmpty().trim()
        return provided == pinCode
    }

    private suspend fun routeRequest(req: HttpRequest, out: OutputStream) {
        val path = req.path

        if (req.method == "OPTIONS") {
            sendResponse(out, 204, "No Content", "text/plain", ByteArray(0))
            return
        }

        // Hoofdpagina (Web Studio)
        if (req.method == "GET" && (path == "/" || path == "/index.html")) {
            val htmlBytes = TeunSpraakWebUi.buildHtml().toByteArray(Charsets.UTF_8)
            sendResponse(out, 200, "OK", "text/html; charset=utf-8", htmlBytes)
            return
        }

        // PIN controle
        if (req.method == "POST" && path == "/api/auth/check") {
            val bodyStr = req.body.toString(Charsets.UTF_8)
            val parsed = runCatching { json.decodeFromString<AuthCheckRequest>(bodyStr) }.getOrNull()
            val ok = !requirePin || parsed?.pin?.trim() == pinCode
            sendJson(out, 200, json.encodeToString(AuthCheckResponse(ok)))
            return
        }

        // Huidige status + alle borden + stemmen + pictogramcatalogus
        if (req.method == "GET" && path == "/api/state") {
            if (!isAuthorized(req)) {
                sendJson(out, 200, json.encodeToString(WebStateResponse(authRequired = true, authenticated = false)))
                return
            }
            val speech = bridge.getSpeechState()
            val st = _status.value
            val response = WebStateResponse(
                authRequired = requirePin,
                authenticated = true,
                data = bridge.getCurrentData(),
                speechState = WebSpeechDto(
                    isReady = speech.isReady,
                    isDutchAvailable = speech.isDutchAvailable,
                    availableDutchVoices = speech.availableDutchVoices,
                    statusMessage = speech.statusMessage,
                ),
                presets = WebPresetsDto(
                    aacColors = TeunSpraakPresets.aacColors,
                    soundEffects = TeunSpraakPresets.soundEffects,
                ),
                catalog = PictogramCatalog.entries,
                serverInfo = WebServerInfoDto(
                    hostname = st.hostname,
                    port = st.port,
                    mdnsUrl = st.mdnsUrl,
                    ipUrl = st.ipUrl,
                    deviceHostUrl = st.deviceHostUrl,
                ),
            )
            sendJson(out, 200, json.encodeToString(response))
            return
        }

        // Media ophalen (afbeeldingen & geluiden)
        if (req.method == "GET" && path.startsWith("/api/media/image/")) {
            val fileName = sanitizeFileName(path.removePrefix("/api/media/image/"))
            if (fileName == null) {
                sendJson(out, 400, json.encodeToString(SimpleOkResponse(false, "Ongeldige bestandsnaam")))
                return
            }
            val file = File(imagesDir, fileName)
            if (!file.exists()) {
                sendResponse(out, 404, "Not Found", "text/plain", "Niet gevonden".toByteArray())
                return
            }
            val mime = if (fileName.endsWith(".jpg", true) || fileName.endsWith(".jpeg", true)) {
                "image/jpeg"
            } else {
                "image/png"
            }
            sendResponse(out, 200, "OK", mime, file.readBytes(), cacheSeconds = 3600)
            return
        }

        if (req.method == "GET" && path.startsWith("/api/media/audio/")) {
            val fileName = sanitizeFileName(path.removePrefix("/api/media/audio/"))
            if (fileName == null) {
                sendJson(out, 400, json.encodeToString(SimpleOkResponse(false, "Ongeldige bestandsnaam")))
                return
            }
            val file = File(audioDir, fileName)
            if (!file.exists()) {
                sendResponse(out, 404, "Not Found", "text/plain", "Niet gevonden".toByteArray())
                return
            }
            val mime = when {
                fileName.endsWith(".wav", true) -> "audio/wav"
                fileName.endsWith(".mp3", true) -> "audio/mpeg"
                fileName.endsWith(".ogg", true) -> "audio/ogg"
                fileName.endsWith(".webm", true) -> "audio/webm"
                else -> "audio/mp4"
            }
            sendResponse(out, 200, "OK", mime, file.readBytes(), cacheSeconds = 3600)
            return
        }

        // Vanaf hier is authenticatie vereist als webRequirePin aan staat
        if (!isAuthorized(req)) {
            sendJson(out, 401, json.encodeToString(SimpleOkResponse(false, "Pincode vereist")))
            return
        }

        // Alle borden & instellingen opslaan + direct naar tablet pushen
        if (req.method == "POST" && path == "/api/data") {
            try {
                val parsed = json.decodeFromString<TeunSpraakData>(req.body.toString(Charsets.UTF_8))
                if (parsed.boards.isEmpty()) {
                    sendJson(out, 400, json.encodeToString(SimpleOkResponse(false, "Minimaal 1 bord vereist")))
                    return
                }
                bridge.onDataUpdatedFromWeb(parsed)
                sendJson(out, 200, json.encodeToString(SimpleOkResponse(true)))
            } catch (e: Exception) {
                sendJson(out, 400, json.encodeToString(SimpleOkResponse(false, e.message)))
            }
            return
        }

        // Live uitspreken of geluid afspelen op de tablet
        if (req.method == "POST" && path == "/api/speak") {
            val parsed = runCatching {
                json.decodeFromString<SpeakRequest>(req.body.toString(Charsets.UTF_8))
            }.getOrNull()
            if (parsed != null) {
                when {
                    !parsed.effectId.isNullOrBlank() -> bridge.playEffectFromWeb(parsed.effectId)
                    !parsed.audioFileName.isNullOrBlank() -> {
                        val safe = sanitizeFileName(parsed.audioFileName)
                        if (safe != null) bridge.playAudioFileFromWeb(safe)
                    }
                    !parsed.boardId.isNullOrBlank() && !parsed.tileId.isNullOrBlank() -> {
                        val data = bridge.getCurrentData()
                        val tile = data.boards.firstOrNull { it.id == parsed.boardId }
                            ?.tiles?.firstOrNull { it.id == parsed.tileId }
                        if (tile != null) {
                            when (tile.audio.mode) {
                                AudioMode.DUTCH_TTS -> bridge.speakDutchFromWeb(
                                    tile.spokenText.ifBlank { tile.label },
                                    tile.audio.customSpeechRate,
                                    tile.audio.customPitch,
                                )
                                AudioMode.BUILT_IN_EFFECT -> bridge.playEffectFromWeb(tile.audio.effectId ?: "bell")
                                else -> {
                                    val file = tile.audio.audioFileName
                                    if (!file.isNullOrBlank()) {
                                        bridge.playAudioFileFromWeb(file)
                                    } else {
                                        bridge.speakDutchFromWeb(tile.spokenText.ifBlank { tile.label }, null, null)
                                    }
                                }
                            }
                        }
                    }
                    !parsed.text.isNullOrBlank() -> bridge.speakDutchFromWeb(
                        parsed.text,
                        parsed.speechRate,
                        parsed.pitch,
                    )
                }
            }
            sendJson(out, 200, json.encodeToString(SimpleOkResponse(true)))
            return
        }

        // Nederlandse stem genereren als WAV-bestand op de tablet
        if (req.method == "POST" && path == "/api/tts/generate") {
            val parsed = runCatching {
                json.decodeFromString<TtsGenerateRequest>(req.body.toString(Charsets.UTF_8))
            }.getOrNull()
            if (parsed == null || parsed.text.isBlank()) {
                sendJson(out, 400, json.encodeToString(FileSavedResponse(error = "Vul eerst Nederlandse tekst in")))
                return
            }
            val result = bridge.synthesizeDutchWavFromWeb(parsed.text, parsed.speechRate, parsed.pitch)
            result.onSuccess { fileName ->
                sendJson(out, 200, json.encodeToString(FileSavedResponse(fileName = fileName)))
            }.onFailure { err ->
                sendJson(out, 500, json.encodeToString(FileSavedResponse(error = err.message ?: "Genereren mislukt")))
            }
            return
        }

        // Foto of tekening uploaden naar de tablet
        if (req.method == "POST" && path == "/api/media/image") {
            if (req.body.isEmpty()) {
                sendJson(out, 400, json.encodeToString(FileSavedResponse(error = "Leeg bestand")))
                return
            }
            val saved = saveUploadedImage(req.body)
            if (saved != null) {
                bridge.invalidateImageCache(saved)
                sendJson(out, 200, json.encodeToString(FileSavedResponse(fileName = saved)))
            } else {
                sendJson(out, 400, json.encodeToString(FileSavedResponse(error = "Kon afbeelding niet lezen")))
            }
            return
        }

        // Eigen geluidsbestand uploaden naar de tablet
        if (req.method == "POST" && path == "/api/media/audio") {
            if (req.body.isEmpty()) {
                sendJson(out, 400, json.encodeToString(FileSavedResponse(error = "Leeg geluidsbestand")))
                return
            }
            val rawExt = req.headers["x-file-ext"]?.lowercase(Locale.ROOT).orEmpty()
            val safeExt = when (rawExt) {
                "mp3", "wav", "m4a", "ogg", "aac", "webm" -> rawExt
                else -> "m4a"
            }
            val fileName = "${bridge.generateId("web_aud")}.$safeExt"
            try {
                File(audioDir, fileName).writeBytes(req.body)
                sendJson(out, 200, json.encodeToString(FileSavedResponse(fileName = fileName)))
            } catch (e: Exception) {
                sendJson(out, 500, json.encodeToString(FileSavedResponse(error = e.message)))
            }
            return
        }

        // Standaard Nederlandse borden herstellen
        if (req.method == "POST" && path == "/api/reset") {
            val currentSettings = bridge.getCurrentData().settings
            val fresh = DefaultBoards.createDefaultData(currentSettings.childName)
                .copy(settings = currentSettings)
            bridge.onDataUpdatedFromWeb(fresh)
            sendJson(out, 200, json.encodeToString(SimpleOkResponse(true)))
            return
        }

        sendResponse(out, 404, "Not Found", "text/plain; charset=utf-8", "Niet gevonden".toByteArray())
    }

    private fun saveUploadedImage(bytes: ByteArray): String? {
        return try {
            val rawBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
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
            val fileName = "${bridge.generateId("web_img")}.png"
            val outFile = File(imagesDir, fileName)
            FileOutputStream(outFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            fileName
        } catch (_: Exception) {
            null
        }
    }

    private fun sanitizeFileName(raw: String): String? {
        val decoded = try {
            URLDecoder.decode(raw, "UTF-8")
        } catch (_: Exception) {
            return null
        }
        if (decoded.isBlank() || decoded.contains("..") || decoded.contains('/') || decoded.contains('\\')) {
            return null
        }
        return decoded
    }

    private fun sendJson(out: OutputStream, code: Int, jsonBody: String) {
        val statusText = when (code) {
            200 -> "OK"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            404 -> "Not Found"
            else -> "Internal Server Error"
        }
        sendResponse(out, code, statusText, "application/json; charset=utf-8", jsonBody.toByteArray(Charsets.UTF_8))
    }

    private fun sendResponse(
        out: OutputStream,
        code: Int,
        statusText: String,
        contentType: String,
        body: ByteArray,
        cacheSeconds: Int = 0,
    ) {
        val cacheHeader = if (cacheSeconds > 0) "public, max-age=$cacheSeconds" else "no-store"
        val headers = buildString {
            append("HTTP/1.1 $code $statusText\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${body.size}\r\n")
            append("Cache-Control: $cacheHeader\r\n")
            append("Connection: close\r\n")
            append("\r\n")
        }
        out.write(headers.toByteArray(Charsets.US_ASCII))
        if (body.isNotEmpty()) {
            out.write(body)
        }
        out.flush()
    }

    private companion object {
        const val MAX_BODY_BYTES = 20 * 1024 * 1024 // 20 MB
    }
}
