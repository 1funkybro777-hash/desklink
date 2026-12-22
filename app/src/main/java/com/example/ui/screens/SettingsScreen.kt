package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MirrorQuality
import com.example.model.RemoteCapabilities
import com.example.ui.DeckLinkUiState
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: DeckLinkUiState,
    onBack: () -> Unit,
    onUpdatePort: (String) -> Unit,
    onUpdateQuality: (MirrorQuality) -> Unit,
    onUpdateFps: (Int) -> Unit,
    onUpdateKeepAwake: (Boolean) -> Unit,
    onUpdateCapability: ((RemoteCapabilities) -> RemoteCapabilities) -> Unit,
    onRevokeAllSessions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    var portInput by remember(state.settings.port) { mutableStateOf(state.settings.port.toString()) }
    val caps = state.settings.capabilities

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.ink
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Settings",
                        color = palette.ink,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    )
                }
            }

            // Network & Server Port
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Host Server")
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = portInput,
                                    onValueChange = { portInput = it.filter { ch -> ch.isDigit() }.take(5) },
                                    label = { Text("Local Port (1024-65535)", color = palette.inkMuted) },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.ink
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = palette.accent,
                                        unfocusedBorderColor = palette.border,
                                        focusedContainerColor = palette.surfaceSubtle,
                                        unfocusedContainerColor = palette.surfaceSubtle
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onUpdatePort(portInput) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.accentOn),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("settings_save_port_button")
                                ) {
                                    Text("Apply", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            HorizontalDivider(color = palette.border)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Keep screen awake", color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("Prevents standby drops during active mirror sessions", color = palette.inkMuted, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Switch(
                                    checked = state.settings.keepAwakeWhileHosting,
                                    onCheckedChange = onUpdateKeepAwake,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = palette.accent,
                                        uncheckedTrackColor = palette.surfaceSubtle,
                                        uncheckedBorderColor = palette.borderStrong
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Stream Quality & FPS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Stream Engine", trailing = "${state.settings.mirrorFps} FPS")
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MirrorQuality.entries.forEach { quality ->
                                    val selected = state.settings.mirrorQuality == quality
                                    Surface(
                                        onClick = { onUpdateQuality(quality) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) palette.accentSoft else palette.canvas,
                                        border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = quality.label,
                                                color = if (selected) palette.accent else palette.ink,
                                                fontSize = 13.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Target Frame Rate", color = palette.inkSecondary, fontSize = 13.sp)
                                    Text(
                                        "${state.settings.mirrorFps} FPS",
                                        color = palette.accent,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Slider(
                                    value = state.settings.mirrorFps.toFloat(),
                                    onValueChange = { onUpdateFps(it.roundToInt()) },
                                    valueRange = 3f..20f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = palette.accent,
                                        activeTrackColor = palette.accent,
                                        inactiveTrackColor = palette.border
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Remote Capability Matrix
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Capability Kill-Switches")
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            SettingSwitchRow("Screen share & rotation", caps.screenMirror) { v -> onUpdateCapability { it.copy(screenMirror = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("Phone audio to laptop", caps.audioForwarding) { v -> onUpdateCapability { it.copy(audioForwarding = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("Remote touch & keyboard", caps.remoteTouchAndInput) { v -> onUpdateCapability { it.copy(remoteTouchAndInput = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("Volume, ringer & media", caps.audioAndMedia) { v -> onUpdateCapability { it.copy(audioAndMedia = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("App streaming launcher", caps.appLauncher) { v -> onUpdateCapability { it.copy(appLauncher = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("File vault transfers", caps.fileVault) { v -> onUpdateCapability { it.copy(fileVault = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("Clipboard sync", caps.clipboardSync) { v -> onUpdateCapability { it.copy(clipboardSync = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("Notifications bridge", caps.notificationBridge) { v -> onUpdateCapability { it.copy(notificationBridge = v) } }
                            HorizontalDivider(color = palette.border)
                            SettingSwitchRow("Hardware actions & macros", caps.hardwareActions) { v -> onUpdateCapability { it.copy(hardwareActions = v) } }
                        }
                    }
                }
            }

            // Security Reset
            item {
                OutlinedButton(
                    onClick = onRevokeAllSessions,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_revoke_all_button")
                ) {
                    Text("Revoke All Paired Sessions", color = palette.danger, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = DeckLinkTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.ink, fontSize = 13.5.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = palette.accent,
                uncheckedTrackColor = palette.surfaceSubtle,
                uncheckedBorderColor = palette.borderStrong
            )
        )
    }
}
