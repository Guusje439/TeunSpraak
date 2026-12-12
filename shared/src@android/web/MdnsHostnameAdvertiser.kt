/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.web

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.net.DatagramPacket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.MulticastSocket
import java.net.NetworkInterface
import java.util.Locale

object NetworkHelper {
    fun sanitizeHostname(raw: String, fallback: String = "teunspraak"): String {
        val cleaned = raw
            .lowercase(Locale.ROOT)
            .removeSuffix(".local")
            .replace(Regex("[^a-z0-9-]"), "-")
            .replace(Regex("-+"), "-")
            .trim('-')
            .take(48)
        return cleaned.ifBlank { fallback }
    }

    fun getDeviceHostname(context: Context): String? {
        val raw = try {
            Settings.Global.getString(context.contentResolver, Settings.Global.DEVICE_NAME)
        } catch (_: Exception) {
            null
        } ?: try {
            Settings.Secure.getString(context.contentResolver, "bluetooth_name")
        } catch (_: Exception) {
            null
        } ?: Build.MODEL

        val sanitized = sanitizeHostname(raw.orEmpty(), fallback = "")
        return sanitized.takeIf { it.isNotBlank() }
    }

    fun getLocalIpv4Address(): Inet4Address? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            val candidates = mutableListOf<Pair<Int, Inet4Address>>()
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback || iface.isVirtual) continue
                val name = iface.name.lowercase(Locale.ROOT)
                val priority = when {
                    name.startsWith("wlan") -> 0
                    name.startsWith("eth") -> 1
                    name.startsWith("ap") || name.startsWith("swlan") -> 2
                    name.startsWith("rmnet") || name.startsWith("ccmni") -> 10
                    else -> 5
                }
                for (addr in iface.inetAddresses.toList()) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                        candidates.add(priority to addr)
                    }
                }
            }
            candidates.minByOrNull { it.first }?.second
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Adverteert de hostname van de tablet op het lokale Wi-Fi netwerk via:
 * 1. RFC 6762 mDNS A-record responder (224.0.0.251:5353) voor `<hostname>.local` en `<tabletnaam>.local`
 * 2. Android NsdManager DNS-SD service (`_http._tcp.`)
 */
class MdnsHostnameAdvertiser(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var multicastLock: WifiManager.MulticastLock? = null
    private var socket: MulticastSocket? = null
    private var responderJob: Job? = null

    private var nsdManager: NsdManager? = null
    private var registrationListener: NsdManager.RegistrationListener? = null

    @Volatile
    var isActive: Boolean = false
        private set

    fun start(
        primaryHostname: String,
        deviceHostname: String?,
        port: Int,
        ipProvider: () -> Inet4Address?,
    ): Boolean {
        stop()

        val hostnames = buildSet {
            add("${NetworkHelper.sanitizeHostname(primaryHostname)}.local")
            if (!deviceHostname.isNullOrBlank()) {
                add("${NetworkHelper.sanitizeHostname(deviceHostname)}.local")
            }
        }

        registerNsdService(primaryHostname, port)

        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            multicastLock = wifiManager?.createMulticastLock("TeunSpraakMdnsLock")?.apply {
                setReferenceCounted(false)
                acquire()
            }

            val group = InetAddress.getByName(MDNS_ADDRESS)
            val mSocket = MulticastSocket(MDNS_PORT).apply {
                reuseAddress = true
                timeToLive = 255
                @Suppress("DEPRECATION")
                joinGroup(group)
            }
            socket = mSocket
            isActive = true

            responderJob = scope.launch(Dispatchers.IO) {
                // Stuur direct een ongevraagde mDNS-aankondiging zodat routers/pc's de naam meteen kennen
                ipProvider()?.let { ip ->
                    hostnames.forEach { fqdn ->
                        sendMdnsResponse(mSocket, group, fqdn, ip)
                    }
                }

                val buffer = ByteArray(1500)
                while (isActive && !mSocket.isClosed) {
                    try {
                        val packet = DatagramPacket(buffer, buffer.size)
                        mSocket.receive(packet)
                        val queryNames = parseQueryNames(packet.data, packet.length)
                        if (queryNames.isEmpty()) continue

                        val matched = queryNames.filter { q ->
                            hostnames.any { h -> h.equals(q, ignoreCase = true) }
                        }
                        if (matched.isNotEmpty()) {
                            val currentIp = ipProvider() ?: continue
                            matched.distinct().forEach { fqdn ->
                                sendMdnsResponse(mSocket, group, fqdn, currentIp)
                            }
                        }
                    } catch (_: Exception) {
                        if (mSocket.isClosed) break
                    }
                }
            }
            true
        } catch (_: Exception) {
            isActive = false
            false
        }
    }

    fun stop() {
        isActive = false
        responderJob?.cancel()
        responderJob = null

        try {
            socket?.close()
        } catch (_: Exception) {
        }
        socket = null

        try {
            if (multicastLock?.isHeld == true) {
                multicastLock?.release()
            }
        } catch (_: Exception) {
        }
        multicastLock = null

        unregisterNsdService()
    }

    private fun registerNsdService(hostname: String, port: Int) {
        try {
            val manager = context.applicationContext.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return
            val info = NsdServiceInfo().apply {
                serviceName = "TeunSpraak ($hostname)"
                serviceType = "_http._tcp."
                setPort(port)
            }
            val listener = object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(serviceInfo: NsdServiceInfo?) = Unit
                override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) = Unit
                override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) = Unit
                override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) = Unit
            }
            nsdManager = manager
            registrationListener = listener
            manager.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (_: Exception) {
        }
    }

    private fun unregisterNsdService() {
        try {
            val listener = registrationListener
            if (listener != null) {
                nsdManager?.unregisterService(listener)
            }
        } catch (_: Exception) {
        }
        registrationListener = null
        nsdManager = null
    }

    internal companion object {
        const val MDNS_ADDRESS = "224.0.0.251"
        const val MDNS_PORT = 5353

        /**
         * Parst DNS query-namen voor A (1) of ANY (255) vragen.
         */
        fun parseQueryNames(data: ByteArray, length: Int): List<String> {
            if (length < 12) return emptyList()
            val flags = ((data[2].toInt() and 0xFF) shl 8) or (data[3].toInt() and 0xFF)
            val isResponse = (flags and 0x8000) != 0
            if (isResponse) return emptyList()

            val qdCount = ((data[4].toInt() and 0xFF) shl 8) or (data[5].toInt() and 0xFF)
            if (qdCount <= 0 || qdCount > 32) return emptyList()

            val result = mutableListOf<String>()
            var offset = 12
            repeat(qdCount) {
                val decoded = decodeDomainName(data, length, offset) ?: return result
                val name = decoded.first
                offset = decoded.second
                if (offset + 4 > length) return result
                val qType = ((data[offset].toInt() and 0xFF) shl 8) or (data[offset + 1].toInt() and 0xFF)
                offset += 4 // QTYPE + QCLASS
                if (qType == 1 || qType == 255) { // A of ANY
                    result.add(name)
                }
            }
            return result
        }

        private fun decodeDomainName(data: ByteArray, length: Int, startOffset: Int): Pair<String, Int>? {
            val labels = mutableListOf<String>()
            var offset = startOffset
            var jumped = false
            var endOffset = startOffset
            var safety = 0

            while (offset < length && safety < 64) {
                safety++
                val len = data[offset].toInt() and 0xFF
                if (len == 0) {
                    if (!jumped) endOffset = offset + 1
                    return labels.joinToString(".") to endOffset
                }
                if ((len and 0xC0) == 0xC0) {
                    if (offset + 1 >= length) return null
                    val ptr = ((len and 0x3F) shl 8) or (data[offset + 1].toInt() and 0xFF)
                    if (!jumped) endOffset = offset + 2
                    jumped = true
                    offset = ptr
                    continue
                }
                offset++
                if (offset + len > length) return null
                labels.add(String(data, offset, len, Charsets.UTF_8))
                offset += len
            }
            return null
        }

        fun buildMdnsAResponse(fqdn: String, ipAddress: Inet4Address): ByteArray {
            val out = ByteArrayOutputStream()
            // DNS Header (12 bytes): ID=0, Flags=0x8400 (Response + Authoritative), QD=0, AN=1, NS=0, AR=0
            out.write(byteArrayOf(0x00, 0x00, 0x84.toByte(), 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00))

            // Name labels
            fqdn.trimEnd('.').split('.').forEach { label ->
                val bytes = label.toByteArray(Charsets.UTF_8)
                out.write(bytes.size)
                out.write(bytes)
            }
            out.write(0x00) // Terminator

            // TYPE = A (0x0001), CLASS = IN + cache-flush (0x8001)
            out.write(byteArrayOf(0x00, 0x01, 0x80.toByte(), 0x01))
            // TTL = 120 seconds
            out.write(byteArrayOf(0x00, 0x00, 0x00, 0x78))
            // RDLENGTH = 4
            out.write(byteArrayOf(0x00, 0x04))
            // RDATA = IPv4 bytes
            out.write(ipAddress.address)

            return out.toByteArray()
        }

        private fun sendMdnsResponse(
            socket: MulticastSocket,
            group: InetAddress,
            fqdn: String,
            ip: Inet4Address,
        ) {
            try {
                val payload = buildMdnsAResponse(fqdn, ip)
                val packet = DatagramPacket(payload, payload.size, group, MDNS_PORT)
                socket.send(packet)
            } catch (_: Exception) {
            }
        }
    }
}
