/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun PinLockDialog(
    expectedPin: String,
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit,
) {
    var entered by remember { mutableStateOf("") }
    var isWrong by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Bewerkmodus ontgrendelen",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Voer de pincode in om pictogrammen en geluiden aan te passen.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = entered,
                    onValueChange = {
                        entered = it.filter { ch -> ch.isDigit() }.take(6)
                        isWrong = false
                    },
                    label = { Text("Pincode") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = isWrong,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (isWrong) {
                    Text(
                        text = "Onjuiste pincode. Probeer het opnieuw.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuleren")
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = {
                            if (entered == expectedPin) {
                                onUnlocked()
                            } else {
                                isWrong = true
                            }
                        },
                    ) {
                        Text("Ontgrendelen")
                    }
                }
            }
        }
    }
}
