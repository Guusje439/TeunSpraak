/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.guusje.teun_spraak.model.AppSettings
import com.guusje.teun_spraak.model.LabelPosition
import com.guusje.teun_spraak.model.LockMode
import com.guusje.teun_spraak.platform.TeunSpraakPlatform
import com.guusje.teun_spraak.ui.icons.AppIcons
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    settings: AppSettings,
    platform: TeunSpraakPlatform,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onTestVoice: (String?) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit,
) {
    val speechState by platform.speechState.collectAsState()
    val webStatus by platform.webServerStatus.collectAsState()
    var testPhrase by remember {
        mutableStateOf("Hallo! Ik ben ${settings.childName}. Dit is mijn spraakcomputer.")
    }
    var hostnameDraft by remember(settings.webHostname) { mutableStateOf(settings.webHostname) }
    var portDraft by remember(settings.webPort) { mutableStateOf(settings.webPort.toString()) }
    var confirmReset by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .fillMaxHeight(0.90f),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Stem & App-instellingen",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onDismiss) {
                        Icon(AppIcons.Close, contentDescription = "Sluiten")
                        Spacer(Modifier.width(4.dp))
                        Text("Sluiten")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 1. Nederlandse stem (TTS)
                    Text(
                        text = "Nederlandse spraakstem",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (speechState.isDutchAvailable) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = speechState.statusMessage,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { platform.openTtsSettings() }) {
                                    Text("Android steminstellingen openen")
                                }
                                OutlinedButton(onClick = { platform.refreshVoices() }) {
                                    Text("Stemmen vernieuwen")
                                }
                            }
                        }
                    }

                    if (speechState.availableDutchVoices.isNotEmpty()) {
                        Text(
                            text = "Kies een Nederlandse stem op deze tablet:",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = settings.voiceName == null,
                                onClick = {
                                    onUpdateSettings { it.copy(voiceName = null) }
                                    onTestVoice("Standaard Nederlandse stem gekozen")
                                },
                                label = { Text("Automatisch (Nederlands)") },
                            )
                            speechState.availableDutchVoices.forEach { voice ->
                                FilterChip(
                                    selected = settings.voiceName == voice.id,
                                    onClick = {
                                        onUpdateSettings { it.copy(voiceName = voice.id) }
                                        platform.speakDutch(
                                            text = "Hallo ${settings.childName}, zo klinkt deze stem!",
                                            voiceName = voice.id,
                                            speechRate = settings.speechRate,
                                            pitch = settings.pitch,
                                        )
                                    },
                                    label = { Text(voice.displayName) },
                                )
                            }
                        }
                    }

                    // Spreeksnelheid en toonhoogte
                    Text("Spreeksnelheid: ${(settings.speechRate * 100).roundToInt()}%")
                    Slider(
                        value = settings.speechRate,
                        onValueChange = { rate -> onUpdateSettings { it.copy(speechRate = rate) } },
                        valueRange = 0.45f..1.65f,
                    )

                    Text("Toonhoogte: ${(settings.pitch * 100).roundToInt()}%")
                    Slider(
                        value = settings.pitch,
                        onValueChange = { pitch -> onUpdateSettings { it.copy(pitch = pitch) } },
                        valueRange = 0.6f..1.7f,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = testPhrase,
                            onValueChange = { testPhrase = it },
                            label = { Text("Testzin in het Nederlands") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(onClick = { onTestVoice(testPhrase) }) {
                            Icon(AppIcons.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Test stem")
                        }
                    }

                    HorizontalDivider()

                    // 2. Spraakcomputer gedrag
                    Text(
                        text = "Communicatie & Weergave",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    OutlinedTextField(
                        value = settings.childName,
                        onValueChange = { name -> onUpdateSettings { it.copy(childName = name) } },
                        label = { Text("Naam van gebruiker") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    SettingToggleRow(
                        title = "Zinsbalk bovenaan tonen",
                        subtitle = "Zet aangeklikte pictogrammen achter elkaar om hele zinnen uit te spreken",
                        checked = settings.showSentenceBar,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(showSentenceBar = checked) } },
                    )

                    SettingToggleRow(
                        title = "Direct uitspreken bij aanraken",
                        subtitle = "Spreekt elk pictogram meteen uit zodra erop wordt getikt",
                        checked = settings.speakOnTileTap,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(speakOnTileTap = checked) } },
                    )

                    SettingToggleRow(
                        title = "Automatisch terug naar Startbord",
                        subtitle = "Keert na het kiezen van een woord in een map automatisch terug naar het startbord",
                        checked = settings.autoReturnToHome,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(autoReturnToHome = checked) } },
                    )

                    SettingToggleRow(
                        title = "Hoog contrast modus",
                        subtitle = "Donkere achtergrond met extra hoog contrast voor betere zichtbaarheid",
                        checked = settings.highContrastMode,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(highContrastMode = checked) } },
                    )

                    Text("Positie van tekst bij pictogram:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.labelPosition == LabelPosition.BOTTOM,
                            onClick = { onUpdateSettings { it.copy(labelPosition = LabelPosition.BOTTOM) } },
                            label = { Text("Onder") },
                        )
                        FilterChip(
                            selected = settings.labelPosition == LabelPosition.TOP,
                            onClick = { onUpdateSettings { it.copy(labelPosition = LabelPosition.TOP) } },
                            label = { Text("Boven") },
                        )
                        FilterChip(
                            selected = settings.labelPosition == LabelPosition.NONE,
                            onClick = { onUpdateSettings { it.copy(labelPosition = LabelPosition.NONE) } },
                            label = { Text("Geen tekst") },
                        )
                    }

                    Text("Tekstgrootte: ${(settings.fontSizeScale * 100).roundToInt()}%")
                    Slider(
                        value = settings.fontSizeScale,
                        onValueChange = { scale -> onUpdateSettings { it.copy(fontSizeScale = scale) } },
                        valueRange = 0.75f..1.45f,
                    )

                    HorizontalDivider()

                    // 3. Kinderslot voor bewerkmodus
                    Text(
                        text = "Slot voor bewerkmodus (voorkomt per ongeluk wijzigen)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.lockMode == LockMode.LONG_PRESS,
                            onClick = { onUpdateSettings { it.copy(lockMode = LockMode.LONG_PRESS) } },
                            label = { Text("2 sec. ingedrukt houden (Aanbevolen)") },
                        )
                        FilterChip(
                            selected = settings.lockMode == LockMode.PIN,
                            onClick = { onUpdateSettings { it.copy(lockMode = LockMode.PIN) } },
                            label = { Text("Pincode") },
                        )
                        FilterChip(
                            selected = settings.lockMode == LockMode.NONE,
                            onClick = { onUpdateSettings { it.copy(lockMode = LockMode.NONE) } },
                            label = { Text("Geen slot") },
                        )
                    }

                    if (settings.lockMode == LockMode.PIN) {
                        OutlinedTextField(
                            value = settings.pinCode,
                            onValueChange = { pin ->
                                val digits = pin.filter { it.isDigit() }.take(6)
                                onUpdateSettings { it.copy(pinCode = digits) }
                            },
                            label = { Text("Pincode (cijfers, bijv. 1234)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(0.5f),
                        )
                    }

                    HorizontalDivider()

                    // 4. Web-beheer via hostname van de tablet
                    Text(
                        text = "Web-beheer (aanpassen via browser op laptop/telefoon)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    SettingToggleRow(
                        title = "Website op tablet inschakelen",
                        subtitle = "Pas pictogrammen, layout, foto's en geluiden live aan via een webbrowser op hetzelfde Wi-Fi netwerk",
                        checked = settings.webServerEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(webServerEnabled = enabled) }
                        },
                    )

                    if (settings.webServerEnabled) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (webStatus.isRunning) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = if (webStatus.isRunning) {
                                        "Web-beheer actief — open dit adres in een browser op hetzelfde Wi-Fi netwerk:"
                                    } else {
                                        webStatus.errorMessage ?: "Webserver staat niet actief"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                                if (webStatus.isRunning) {
                                    Text(
                                        text = "Hostname:  ${webStatus.mdnsUrl}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    val deviceUrl = webStatus.deviceHostUrl
                                    if (!deviceUrl.isNullOrBlank()) {
                                        Text(
                                            text = "Tabletnaam:  $deviceUrl",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    val ipUrl = webStatus.ipUrl
                                    if (!ipUrl.isNullOrBlank()) {
                                        Text(
                                            text = "IP-adres (alternatief):  $ipUrl",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    } else {
                                        Text(
                                            text = "Geen Wi-Fi IP-adres gevonden — verbind de tablet eerst met Wi-Fi.",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                    Text(
                                        text = if (webStatus.mdnsActive) {
                                            "mDNS (.local) actief — werkt op Windows, Mac, Linux, iOS en Android."
                                        } else {
                                            "Gebruik het IP-adres als .local op dit netwerk geblokkeerd is."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                OutlinedButton(onClick = { platform.refreshWebServerNetwork() }) {
                                    Text("Netwerkadres vernieuwen")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = hostnameDraft,
                                onValueChange = { raw ->
                                    hostnameDraft = raw.lowercase().filter { it.isLetterOrDigit() || it == '-' }.take(40)
                                },
                                label = { Text("Hostname (wordt <naam>.local)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = portDraft,
                                onValueChange = { raw ->
                                    portDraft = raw.filter { it.isDigit() }.take(5)
                                },
                                label = { Text("Poort") },
                                singleLine = true,
                                modifier = Modifier.width(110.dp),
                            )
                            Button(
                                onClick = {
                                    val cleanHost = hostnameDraft.trim('-').ifBlank { "teunspraak" }
                                    val cleanPort = (portDraft.toIntOrNull() ?: 8080).coerceIn(1024, 65535)
                                    hostnameDraft = cleanHost
                                    portDraft = cleanPort.toString()
                                    onUpdateSettings {
                                        it.copy(webHostname = cleanHost, webPort = cleanPort)
                                    }
                                },
                            ) {
                                Text("Toepassen")
                            }
                        }

                        SettingToggleRow(
                            title = "Pincode vragen op de website",
                            subtitle = "Beveilig de beheerwebsite met dezelfde pincode (${settings.pinCode}) op gedeelde netwerken",
                            checked = settings.webRequirePin,
                            onCheckedChange = { req ->
                                onUpdateSettings { it.copy(webRequirePin = req) }
                            },
                        )
                    }

                    HorizontalDivider()

                    // 5. Back-up & Herstel
                    Text(
                        text = "Back-up & Herstel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(onClick = onExportBackup) {
                            Text("Indeling exporteren (JSON)")
                        }
                        OutlinedButton(onClick = onImportBackup) {
                            Text("Indeling importeren (JSON)")
                        }
                        if (!confirmReset) {
                            OutlinedButton(
                                onClick = { confirmReset = true },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                            ) {
                                Text("Standaardborden herstellen")
                            }
                        } else {
                            Button(
                                onClick = {
                                    confirmReset = false
                                    onResetDefaults()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                ),
                            ) {
                                Text("Bevestig: alles resetten")
                            }
                        }
                    }

                    HorizontalDivider()

                    // 5. GNU GPLv3 Open Source vermelding
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "TeunSpraak — Open-Source GNU Project",
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Gemaakt met liefde voor Teun. Vrije software uitgebracht onder de GNU General Public License v3.0 (GPL-3.0-or-later).",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
