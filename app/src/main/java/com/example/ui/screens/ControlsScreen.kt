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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RemoteCapabilities
import com.example.ui.DeckLinkUiState
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.StudioStatusPill
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun ControlsScreen(
    state: DeckLinkUiState,
    onBack: () -> Unit,
    onUpdateCapability: ((RemoteCapabilities) -> RemoteCapabilities) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onToggleTorch: () -> Unit,
    onRunMacro: (String) -> Unit,
    onStopFinderRing: () -> Unit,
    onPushClipboard: (String) -> Unit,
    onCopyClipboard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    var clipboardDraft by remember { mutableStateOf("") }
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
                        modifier = Modifier.testTag("actions_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.ink
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Actions & Gestures",
                        color = palette.ink,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    )
                }
            }

            // Remote Touch & Accessibility
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Remote Touch & Input")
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Accessibility Service", color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    Text(
                                        "Enables mouse taps, inverse-rotated swipes, keyboard input, and Back/Home keys.",
                                        color = palette.inkMuted,
                                        fontSize = 12.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                StudioStatusPill(
                                    label = if (state.readiness.accessibilityConnected) "Active" else "Off",
                                    active = state.readiness.accessibilityConnected
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onOpenAccessibilitySettings,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.sky.fg.copy(alpha = 0.35f)),
                                    modifier = Modifier.testTag("open_accessibility_settings")
                                ) {
                                    Text("Open System Settings", color = palette.sky.fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Switch(
                                    checked = caps.remoteTouchAndInput,
                                    onCheckedChange = { v -> onUpdateCapability { it.copy(remoteTouchAndInput = v) } },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = palette.sky.fg,
                                        uncheckedTrackColor = palette.surfaceSubtle,
                                        uncheckedBorderColor = palette.borderStrong
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Notification Bridge
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Notification Bridge")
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Mirror Phone Alerts", color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    Text(
                                        "Read live notifications in your desktop browser and dismiss them remotely.",
                                        color = palette.inkMuted,
                                        fontSize = 12.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                StudioStatusPill(
                                    label = if (state.readiness.notificationListenerConnected) "Active" else "Off",
                                    active = state.readiness.notificationListenerConnected
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onOpenNotificationSettings,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.amber.fg.copy(alpha = 0.38f)),
                                    modifier = Modifier.testTag("open_notification_settings")
                                ) {
                                    Text("Notification Access", color = palette.amber.fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Switch(
                                    checked = caps.notificationBridge,
                                    onCheckedChange = { v -> onUpdateCapability { it.copy(notificationBridge = v) } },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = palette.amber.fg,
                                        uncheckedTrackColor = palette.surfaceSubtle,
                                        uncheckedBorderColor = palette.borderStrong
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Hardware & Automation Macros
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Hardware & Macros")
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
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onToggleTorch,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (state.readiness.torchEnabled) palette.amber.fg else palette.amber.soft,
                                        contentColor = if (state.readiness.torchEnabled) PureWhite else palette.amber.fg
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("actions_torch_button")
                                ) {
                                    Text(if (state.readiness.torchEnabled) "Flashlight: ON" else "Flashlight: OFF", fontWeight = FontWeight.Bold)
                                }

                                if (state.readiness.finderRingActive) {
                                    Button(
                                        onClick = onStopFinderRing,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = PureWhite),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Stop Ringing", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            HorizontalDivider(color = palette.border)

                            state.macros.forEachIndexed { idx, macro ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(macro.title, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text(macro.subtitle, color = palette.inkMuted, fontSize = 12.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { onRunMacro(macro.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, palette.violet.fg.copy(alpha = 0.35f))
                                    ) {
                                        Text("Run", color = palette.violet.fg, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (idx < state.macros.lastIndex) {
                                    HorizontalDivider(color = palette.border.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
            }

            // Clipboard Sync
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Shared Clipboard")
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = clipboardDraft,
                                onValueChange = { clipboardDraft = it },
                                placeholder = { Text("Paste text or URL to push to laptop...", color = palette.inkMuted) },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = palette.accent,
                                    unfocusedBorderColor = palette.border,
                                    focusedContainerColor = palette.surfaceSubtle,
                                    unfocusedContainerColor = palette.surfaceSubtle,
                                    focusedTextColor = palette.ink,
                                    unfocusedTextColor = palette.ink
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (clipboardDraft.isNotBlank()) {
                                        onPushClipboard(clipboardDraft)
                                        clipboardDraft = ""
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.accentOn),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text("Sync to Shared Clipboard", fontWeight = FontWeight.SemiBold)
                            }

                            state.clipboardHistory.take(4).forEach { entry ->
                                Surface(
                                    onClick = { onCopyClipboard(entry.text) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.surfaceSubtle,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(entry.source.uppercase(), color = palette.teal.fg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text(entry.text, color = palette.ink, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
