package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EmulatorSettingsEntity
import com.example.model.DeviceDiagnostics
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LeftCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RightCoral
import com.example.ui.theme.SignalMint
import com.example.ui.theme.SignalMintContainer

@Composable
fun SettingsScreen(
    settings: EmulatorSettingsEntity,
    diagnostics: DeviceDiagnostics,
    udpPacketsCount: Long,
    udpStatusMessage: String?,
    onUpdateSettings: ((EmulatorSettingsEntity) -> EmulatorSettingsEntity) -> Unit,
    onSendTestPacket: () -> Unit,
    modifier: Modifier = Modifier
) {
    var hostDraft by remember(settings.udpHost) { mutableStateOf(settings.udpHost) }
    var portDraft by remember(settings.udpPort) { mutableStateOf(settings.udpPort.toString()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Real LAN UDP OpenXR Input Bridge Card
            item {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (settings.udpEnabled) SignalMint.copy(alpha = 0.7f) else HairlineBorder,
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(SignalMintContainer, RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WifiTethering,
                                    contentDescription = null,
                                    tint = SignalMint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_udp_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (settings.udpEnabled) {
                                        "${stringResource(R.string.settings_udp_status_on)} • $udpPacketsCount pct"
                                    } else {
                                        stringResource(R.string.settings_udp_status_off)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (settings.udpEnabled) SignalMint else InkSecondary
                                )
                            }
                            Switch(
                                checked = settings.udpEnabled,
                                onCheckedChange = { enabled ->
                                    val portInt = portDraft.toIntOrNull()?.coerceIn(1, 65535) ?: 7878
                                    onUpdateSettings {
                                        it.copy(
                                            udpEnabled = enabled,
                                            udpHost = hostDraft.trim(),
                                            udpPort = portInt
                                        )
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = SignalMint
                                ),
                                modifier = Modifier.testTag("udp_enable_switch")
                            )
                        }

                        Text(
                            text = stringResource(R.string.settings_udp_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = hostDraft,
                                onValueChange = { value ->
                                    hostDraft = value
                                    onUpdateSettings { it.copy(udpHost = value.trim()) }
                                },
                                label = { Text(stringResource(R.string.settings_udp_host)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = LeftCyan,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = InkPrimary,
                                    unfocusedTextColor = InkPrimary
                                ),
                                modifier = Modifier
                                    .weight(1.7f)
                                    .testTag("udp_host_input")
                            )
                            OutlinedTextField(
                                value = portDraft,
                                onValueChange = { value ->
                                    val clean = value.filter { it.isDigit() }.take(5)
                                    portDraft = clean
                                    clean.toIntOrNull()?.takeIf { it in 1..65535 }?.let { valid ->
                                        onUpdateSettings { it.copy(udpPort = valid) }
                                    }
                                },
                                label = { Text(stringResource(R.string.settings_udp_port)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RightCoral,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = InkPrimary,
                                    unfocusedTextColor = InkPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("udp_port_input")
                            )
                        }

                        Button(
                            onClick = onSendTestPacket,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LeftCyan,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("udp_test_button")
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.settings_udp_test))
                        }

                        udpStatusMessage?.let { status ->
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (status.startsWith("Pacote")) SignalMint else ErrorCrimson
                            )
                        }
                    }
                }
            }

            // Real Device Sensor & ABI Diagnostics
            item {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = LeftCyan)
                            Text(
                                text = stringResource(R.string.settings_device_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary
                            )
                        }

                        DiagRow(
                            label = "Sistema",
                            value = diagnostics.androidVersionLabel,
                            ok = true
                        )
                        DiagRow(
                            label = "ABIs Suportadas",
                            value = diagnostics.supportedAbis.joinToString(", "),
                            ok = diagnostics.supportedAbis.isNotEmpty()
                        )
                        DiagRow(
                            label = "Sensor Game Rotation Vector",
                            value = if (diagnostics.hasGameRotationSensor) "Disponível" else "Ausente",
                            ok = diagnostics.hasGameRotationSensor
                        )
                        DiagRow(
                            label = "Sensor Rotation Vector",
                            value = if (diagnostics.hasRotationSensor) "Disponível" else "Ausente",
                            ok = diagnostics.hasRotationSensor
                        )
                        DiagRow(
                            label = "Motor Háptico (Vibrator)",
                            value = if (diagnostics.hasVibrator) "Disponível" else "Ausente",
                            ok = diagnostics.hasVibrator
                        )
                    }
                }
            }

            // Technical & Policy Transparency Card
            item {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = RightCoral)
                            Text(
                                text = stringResource(R.string.settings_compat_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = stringResource(R.string.settings_compat_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Protocolo UDP JSON: flatvr-openxr-v1",
                            style = MaterialTheme.typography.labelSmall,
                            color = LeftCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagRow(
    label: String,
    value: String,
    ok: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = if (ok) SignalMint else RightCoral,
                modifier = Modifier.size(16.dp)
            )
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = value, style = MaterialTheme.typography.labelSmall, color = Color(0xFFF1F5F9))
    }
}
