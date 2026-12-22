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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LogStatus
import com.example.ui.DeckLinkUiState
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityScreen(
    state: DeckLinkUiState,
    onBack: () -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("activity_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = palette.ink
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Activity & Help",
                            color = palette.ink,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.4).sp
                        )
                    }
                    if (state.logs.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onClearLogs,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Text("Clear", color = palette.inkSecondary, fontSize = 12.5.sp)
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Quick Start")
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
                            SetupStepRow("1", "Join the same Wi-Fi on phone and laptop (or use USB ADB Bridge).", palette.blue.fg, palette.blue.soft)
                            SetupStepRow("2", "Tap Start on Overview to launch the local DeckLink HTTP server.", palette.emerald.fg, palette.emerald.soft)
                            SetupStepRow("3", "Open ${state.serverUrl} in your browser and enter the 6-digit PIN.", palette.violet.fg, palette.violet.soft)
                            SetupStepRow("4", "Toggle Screen Share & Phone Audio to stream display and internal audio.", palette.orange.fg, palette.orange.soft)
                        }
                    }
                }
            }

            item {
                StudioSectionHeader(title = "Command Audit Stream", trailing = "${state.logs.size}")
            }

            if (state.logs.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        shadowElevation = if (palette.isDark) 0.dp else 1.dp,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No remote commands logged yet. Pair a desktop browser to inspect real-time requests.",
                            color = palette.inkMuted,
                            fontSize = 13.5.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(state.logs, key = { it.id }) { entry ->
                    val statusColor = when (entry.status) {
                        LogStatus.ALLOWED -> palette.live
                        LogStatus.BLOCKED -> palette.warning
                        LogStatus.AUTH_FAILED -> palette.danger
                        LogStatus.SYSTEM -> palette.accent
                    }
                    val statusSoft = when (entry.status) {
                        LogStatus.ALLOWED -> palette.liveSoft
                        LogStatus.BLOCKED -> palette.warningSoft
                        LogStatus.AUTH_FAILED -> palette.dangerSoft
                        LogStatus.SYSTEM -> palette.accentSoft
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface,
                        shadowElevation = if (palette.isDark) 0.dp else 1.dp,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.action, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                if (entry.detail.isNotBlank()) {
                                    Text(entry.detail, color = palette.inkMuted, fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = timeFormatter.format(Date(entry.timestampMs)),
                                    color = palette.inkMuted,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = statusSoft
                                ) {
                                    Text(
                                        text = entry.status.name.lowercase().replaceFirstChar { it.uppercase() },
                                        color = statusColor,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupStepRow(
    step: String,
    text: String,
    accent: androidx.compose.ui.graphics.Color,
    accentSoft: androidx.compose.ui.graphics.Color
) {
    val palette = DeckLinkTokens.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = accentSoft,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = step,
                    color = accent,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = text,
            color = palette.inkSecondary,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
