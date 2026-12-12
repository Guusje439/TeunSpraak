/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.web

import java.io.ByteArrayOutputStream
import java.net.Inet4Address
import java.net.InetAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MdnsAndHostnameTest {

    @Test
    fun `sanitizeHostname normalizes spaces, uppercase and local suffix`() {
        assertEquals("teunspraak", NetworkHelper.sanitizeHostname("TeunSpraak.local"))
        assertEquals("tablet-van-teun", NetworkHelper.sanitizeHostname("Tablet van Teun!"))
        assertEquals("teunspraak", NetworkHelper.sanitizeHostname("   "))
    }

    @Test
    fun `parseQueryNames extracts requested local hostname from mDNS query packet`() {
        val out = ByteArrayOutputStream()
        // DNS query header: ID=0, Flags=0 (standard query), QD=1, AN=0, NS=0, AR=0
        out.write(byteArrayOf(0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0))
        // Question: teunspraak.local (QTYPE=A (1), QCLASS=IN (1))
        out.write(10); out.write("teunspraak".toByteArray(Charsets.UTF_8))
        out.write(5); out.write("local".toByteArray(Charsets.UTF_8))
        out.write(0)
        out.write(byteArrayOf(0, 1, 0, 1))

        val packet = out.toByteArray()
        val names = MdnsHostnameAdvertiser.parseQueryNames(packet, packet.size)
        assertEquals(listOf("teunspraak.local"), names)
    }

    @Test
    fun `buildMdnsAResponse encodes authoritative A record with IPv4 bytes`() {
        val ip = InetAddress.getByAddress(byteArrayOf(192.toByte(), 168.toByte(), 1, 42)) as Inet4Address
        val response = MdnsHostnameAdvertiser.buildMdnsAResponse("teunspraak.local", ip)

        // Flags 0x8400 (QR=1, AA=1) and ANCOUNT=1
        assertEquals(0x84.toByte(), response[2])
        assertEquals(0x00.toByte(), response[3])
        assertEquals(0x01.toByte(), response[7])

        // Last 4 bytes must be the IPv4 address
        val tail = response.copyOfRange(response.size - 4, response.size)
        assertEquals(listOf(192.toByte(), 168.toByte(), 1.toByte(), 42.toByte()), tail.toList())
    }

    @Test
    fun `web studio HTML contains Dutch editor and API endpoints`() {
        val html = TeunSpraakWebUi.buildHtml()
        assertTrue(html.contains("TeunSpraak — Web Beheer"))
        assertTrue(html.contains("/api/state"))
        assertTrue(html.contains("/api/data"))
        assertTrue(html.contains("/api/tts/generate"))
        assertTrue(html.contains("/api/media/image"))
        assertTrue(html.contains("/api/media/audio"))
    }
}
