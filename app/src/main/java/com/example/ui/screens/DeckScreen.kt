package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CastConnected
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ScreenRotationAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MirrorQuality
import com.example.model.RemoteCapabilities
import com.example.ui.DeckLinkUiState
import com.example.ui.components.DeckLinkBrandMark
import com.example.ui.components.StudioLiveDot
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SpaceGroteskFontFamily

private enum class HomeSheet {
    NONE,
    APP_STREAMING,
    MOBILE_DESKTOP,
    SECURITY_PIN,
    DISPLAY_CONTROL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckScreen(
    state: DeckLinkUiState,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {},
    onOpenDrawer: () -> Unit,
    onStartHost: () -> Unit,
    onStopHost: () -> Unit,
    onRequestScreenMirror: () -> Unit,
    onStopScreenMirror: () -> Unit,
    onStartAudioForwarding: () -> Unit,
    onStopAudioForwarding: () -> Unit,
    onSetMirrorRotation: (Int) -> Unit,
    onUpdateMirrorQuality: (MirrorQuality) -> Unit,
    onUpdateCapability: ((RemoteCapabilities) -> RemoteCapabilities) -> Unit,
    onOpenActions: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String, String) -> Unit,
    onRotatePin: () -> Unit,
    onCopyUrl: () -> Unit,
    onCopyPin: () -> Unit,
    onCopyUsbCommand: () -> Unit,
    onRevokeSession: (String) -> Unit,
    onRevokeAllSessions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    var activeSheet by remember { mutableStateOf(HomeSheet.NONE) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val hostRunning = state.readiness.serverRunning
    val mirrorLive = state.readiness.screenMirrorActive
    val audioLive = state.readiness.audioForwardingActive
    val activeLaptopName = state.sessions.firstOrNull()?.clientLabel
    val formattedPin = remember(state.pairingPin) {
        if (state.pairingPin.length == 6) "${state.pairingPin.substring(0, 3)} ${state.pairingPin.substring(3)}"
        else state.pairingPin
    }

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
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Clean Minimal Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("home_open_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Menu,
                                contentDescription = "Open navigation menu",
                                tint = palette.ink
                            )
                        }
                        DeckLinkBrandMark(size = 30.dp)
                        Text(
                            text = "DeckLink",
                            color = palette.ink,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.4).sp
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (hostRunning) palette.liveSoft else palette.surfaceSubtle
                        ) {
                            Text(
                                text = ":${state.settings.port}",
                                color = if (hostRunning) palette.live else palette.inkMuted,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (audioLive) onStopAudioForwarding() else onStartAudioForwarding()
                            },
                            modifier = Modifier.testTag("home_top_audio_button")
                        ) {
                            Icon(
                                imageVector = if (audioLive) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Toggle phone audio to laptop",
                                tint = if (audioLive) palette.violet.fg else palette.inkMuted,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("home_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Toggle theme",
                                tint = if (isDarkTheme) palette.amber.fg else palette.inkSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("home_overflow_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "More options",
                                    tint = palette.inkSecondary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                containerColor = palette.surfaceElevated
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (hostRunning) "Stop Host Server" else "Start Host Server", color = palette.ink) },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (hostRunning) onStopHost() else onStartHost()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Rotate Pairing PIN", color = palette.ink) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onRotatePin()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Activity & Audit Log", color = palette.ink) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onOpenActivity()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings", color = palette.ink) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onOpenSettings()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Hero Host Control Card (Clean white/slate card with soft vibrant status wash)
            item {
                val heroAccent = if (hostRunning) palette.emerald.fg else palette.blue.fg
                val heroWash = if (hostRunning) {
                    listOf(
                        palette.emerald.fg.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                        palette.teal.fg.copy(alpha = if (palette.isDark) 0.08f else 0.04f),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        palette.blue.fg.copy(alpha = if (palette.isDark) 0.16f else 0.08f),
                        palette.sky.fg.copy(alpha = if (palette.isDark) 0.06f else 0.03f),
                        Color.Transparent
                    )
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface,
                    shadowElevation = if (palette.isDark) 0.dp else 2.dp,
                    border = BorderStroke(
                        1.dp,
                        if (hostRunning) palette.emerald.fg.copy(alpha = 0.28f) else palette.border
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = heroWash,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, size.height * 0.85f)
                                    )
                                )
                            }
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (hostRunning) palette.liveSoft else palette.accentSoft
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        StudioLiveDot(
                                            active = hostRunning,
                                            activeColor = palette.live,
                                            size = 6.dp
                                        )
                                        Text(
                                            text = when {
                                                activeLaptopName != null -> "Connected · ${state.telemetry.networkType}"
                                                hostRunning -> "Online · ${state.telemetry.networkType}"
                                                else -> "Ready to connect"
                                            },
                                            color = heroAccent,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = activeLaptopName ?: if (hostRunning) "Ready for browser link" else "Start Local Bridge",
                                    color = palette.ink,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.4).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = state.serverUrl,
                                    color = palette.inkSecondary,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = onCopyUrl)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Surface(
                                onClick = { if (hostRunning) onStopHost() else onStartHost() },
                                shape = RoundedCornerShape(14.dp),
                                color = if (hostRunning) palette.dangerSoft else palette.accent,
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("home_wifi_host_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PowerSettingsNew,
                                        contentDescription = if (hostRunning) "Stop host" else "Start host",
                                        tint = if (hostRunning) palette.danger else palette.accentOn,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (hostRunning) "Stop" else "Start",
                                        color = if (hostRunning) palette.danger else palette.accentOn,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Compact Colorful Summary Strip
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (palette.isDark) palette.canvas.copy(alpha = 0.7f) else palette.surfaceSubtle.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TelemetryMetricCell(
                                    label = "Pairing PIN",
                                    value = formattedPin,
                                    valueColor = palette.blue.fg,
                                    useMonoValue = true,
                                    onClick = onCopyPin,
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .testTag("home_host_status_pill")
                                )
                                VerticalDivider(modifier = Modifier.height(26.dp), color = palette.borderStrong.copy(alpha = 0.55f))
                                TelemetryMetricCell(
                                    label = "Battery",
                                    value = "${state.telemetry.batteryPercent}%",
                                    valueColor = palette.emerald.fg,
                                    useMonoValue = false,
                                    onClick = null,
                                    modifier = Modifier.weight(0.9f)
                                )
                                VerticalDivider(modifier = Modifier.height(26.dp), color = palette.borderStrong.copy(alpha = 0.55f))
                                TelemetryMetricCell(
                                    label = "Clients",
                                    value = "${state.sessions.size} paired",
                                    valueColor = if (state.sessions.isNotEmpty()) palette.violet.fg else palette.inkSecondary,
                                    useMonoValue = false,
                                    onClick = { activeSheet = HomeSheet.SECURITY_PIN },
                                    modifier = Modifier.weight(0.95f)
                                )
                            }
                        }
                    }
                }
            }

            // Full-Width Primary Strip: App Streaming (warm orange accent badge)
            item {
                Surface(
                    onClick = {
                        if (!hostRunning) onStartHost()
                        activeSheet = HomeSheet.APP_STREAMING
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
                    border = BorderStroke(
                        1.dp,
                        if (hostRunning) palette.orange.fg.copy(alpha = 0.28f) else palette.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tile_app_streaming")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = palette.orange.soft,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Apps,
                                    contentDescription = "App streaming",
                                    tint = palette.orange.fg,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "App Streaming",
                                color = palette.ink,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.installedApps.size} installed apps ready to launch from desktop",
                                color = palette.inkMuted,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = palette.surfaceSubtle,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = palette.inkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(2.dp))
                StudioSectionHeader(
                    title = "Bridge Controls",
                    trailing = if (mirrorLive || audioLive) "Live" else "Ready"
                )
            }

            // Row 1: Mobile Desktop (Blue) | Screen Share (Emerald)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StudioBentoTile(
                        title = "Mobile Desktop",
                        meta = if (hostRunning) "Port ${state.settings.port}" else "Offline",
                        icon = Icons.Outlined.DesktopWindows,
                        isActive = hostRunning,
                        accent = palette.blue.fg,
                        accentSoft = palette.blue.soft,
                        onClick = {
                            if (!hostRunning) onStartHost()
                            activeSheet = HomeSheet.MOBILE_DESKTOP
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_mobile_desktop")
                    )

                    StudioBentoTile(
                        title = "Screen Share",
                        meta = if (mirrorLive) "Live · ${state.readiness.mirrorRotationDegrees}°" else "Tap to cast",
                        icon = Icons.Outlined.CastConnected,
                        isActive = mirrorLive,
                        accent = palette.emerald.fg,
                        accentSoft = palette.emerald.soft,
                        onClick = {
                            if (mirrorLive) onStopScreenMirror() else onRequestScreenMirror()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_screen_share")
                    )
                }
            }

            // Row 2: Phone Audio (Violet) | Remote Touch (Sky)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StudioBentoTile(
                        title = "Phone Audio",
                        meta = if (audioLive) "Streaming PCM" else "Standby",
                        icon = Icons.Outlined.GraphicEq,
                        isActive = audioLive,
                        accent = palette.violet.fg,
                        accentSoft = palette.violet.soft,
                        onClick = {
                            if (audioLive) onStopAudioForwarding() else onStartAudioForwarding()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_phone_audio")
                    )

                    StudioBentoTile(
                        title = "Remote Touch",
                        meta = if (state.readiness.accessibilityConnected) "Active" else "Setup needed",
                        icon = Icons.Outlined.TouchApp,
                        isActive = state.readiness.accessibilityConnected,
                        accent = palette.sky.fg,
                        accentSoft = palette.sky.soft,
                        onClick = onOpenActions,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_remote_touch")
                    )
                }
            }

            // Row 3: Security & PIN (Rose) | Display & Rotate (Amber)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StudioBentoTile(
                        title = "Security & PIN",
                        meta = if (state.sessions.isNotEmpty()) "${state.sessions.size} active" else "PIN protected",
                        icon = Icons.Outlined.Lock,
                        isActive = state.sessions.isNotEmpty(),
                        accent = palette.rose.fg,
                        accentSoft = palette.rose.soft,
                        onClick = { activeSheet = HomeSheet.SECURITY_PIN },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_security_pin")
                    )

                    StudioBentoTile(
                        title = "Display & Rotate",
                        meta = "${state.readiness.mirrorRotationDegrees}° · ${state.settings.mirrorFps} FPS",
                        icon = Icons.Outlined.ScreenRotationAlt,
                        isActive = state.readiness.mirrorRotationDegrees != 0,
                        accent = palette.amber.fg,
                        accentSoft = palette.amber.soft,
                        onClick = { activeSheet = HomeSheet.DISPLAY_CONTROL },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_display_control")
                    )
                }
            }
        }
    }

    if (activeSheet != HomeSheet.NONE) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = HomeSheet.NONE },
            sheetState = sheetState,
            containerColor = palette.surface,
            contentColor = palette.ink
        ) {
            when (activeSheet) {
                HomeSheet.APP_STREAMING -> AppStreamingSheetContent(
                    state = state,
                    onCopyUrl = onCopyUrl,
                    onCopyPin = onCopyPin,
                    onLaunchApp = onLaunchApp
                )

                HomeSheet.MOBILE_DESKTOP -> MobileDesktopSheetContent(
                    state = state,
                    onStartHost = onStartHost,
                    onStopHost = onStopHost,
                    onCopyUrl = onCopyUrl,
                    onCopyPin = onCopyPin,
                    onRotatePin = onRotatePin,
                    onCopyUsbCommand = onCopyUsbCommand
                )

                HomeSheet.SECURITY_PIN -> SecurityPinSheetContent(
                    state = state,
                    onCopyPin = onCopyPin,
                    onRotatePin = onRotatePin,
                    onRevokeSession = onRevokeSession,
                    onRevokeAllSessions = onRevokeAllSessions,
                    onUpdateCapability = onUpdateCapability
                )

                HomeSheet.DISPLAY_CONTROL -> DisplayControlSheetContent(
                    state = state,
                    onRequestScreenMirror = onRequestScreenMirror,
                    onStopScreenMirror = onStopScreenMirror,
                    onSetMirrorRotation = onSetMirrorRotation,
                    onUpdateMirrorQuality = onUpdateMirrorQuality
                )

                HomeSheet.NONE -> Unit
            }
        }
    }
}

@Composable
private fun TelemetryMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    useMonoValue: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    Column(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = palette.inkMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            color = valueColor,
            fontFamily = if (useMonoValue) JetBrainsMonoFontFamily else com.example.ui.theme.PlusJakartaFontFamily,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun StudioBentoTile(
    title: String,
    meta: String,
    icon: ImageVector,
    isActive: Boolean,
    accent: Color,
    accentSoft: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) accent.copy(alpha = 0.42f) else palette.border
        ),
        modifier = modifier.height(118.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(15.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isActive) accent else accentSoft,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isActive) Color.White else accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isActive) accent else palette.borderStrong.copy(alpha = 0.6f))
                )
            }

            Column {
                Text(
                    text = title,
                    color = palette.ink,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = meta,
                    color = if (isActive) accent else palette.inkMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AppStreamingSheetContent(
    state: DeckLinkUiState,
    onCopyUrl: () -> Unit,
    onCopyPin: () -> Unit,
    onLaunchApp: (String, String) -> Unit
) {
    val palette = DeckLinkTokens.palette
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(query, state.installedApps) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) state.installedApps.take(24)
        else state.installedApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }.take(24)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "App Streaming",
            color = palette.ink,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Open ${state.serverUrl} on your laptop with PIN ${state.pairingPin} to stream & launch apps.",
            color = palette.inkSecondary,
            fontSize = 13.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onCopyUrl,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = palette.inkSecondary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy URL", color = palette.ink)
            }
            OutlinedButton(
                onClick = onCopyPin,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.weight(1f)
            ) {
                Text("PIN ${state.pairingPin}", color = palette.accent, fontFamily = JetBrainsMonoFontFamily)
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search installed apps...", color = palette.inkMuted) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.inkMuted) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.border,
                focusedContainerColor = palette.canvas,
                unfocusedContainerColor = palette.canvas,
                focusedTextColor = palette.ink,
                unfocusedTextColor = palette.ink
            ),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                Surface(
                    onClick = { onLaunchApp(app.packageName, app.label) },
                    shape = RoundedCornerShape(12.dp),
                    color = palette.canvas,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.label, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                app.packageName,
                                color = palette.inkMuted,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("Launch", color = palette.accent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileDesktopSheetContent(
    state: DeckLinkUiState,
    onStartHost: () -> Unit,
    onStopHost: () -> Unit,
    onCopyUrl: () -> Unit,
    onCopyPin: () -> Unit,
    onRotatePin: () -> Unit,
    onCopyUsbCommand: () -> Unit
) {
    val palette = DeckLinkTokens.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Mobile Desktop Bridge",
            color = palette.ink,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Open the local endpoint below in any browser on your Mac, Windows, or Linux machine on the same Wi-Fi.",
            color = palette.inkSecondary,
            fontSize = 13.sp
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.canvas,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("LOCAL ENDPOINT", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                Text(
                    state.serverUrl,
                    color = palette.ink,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                HorizontalDivider(color = palette.border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("6-DIGIT PAIRING PIN", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                        Text(
                            state.pairingPin,
                            color = palette.accent,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            letterSpacing = 4.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = onCopyPin) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy PIN", tint = palette.accent)
                        }
                        IconButton(onClick = onRotatePin) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Rotate PIN", tint = palette.inkSecondary)
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = if (state.readiness.serverRunning) onStopHost else onStartHost,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.readiness.serverRunning) palette.danger else palette.accent,
                    contentColor = palette.accentOn
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Text(if (state.readiness.serverRunning) "Stop Host" else "Start Host", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onCopyUrl,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Text("Copy URL", color = palette.ink, fontWeight = FontWeight.SemiBold)
            }
        }

        Surface(
            onClick = onCopyUsbCommand,
            shape = RoundedCornerShape(12.dp),
            color = palette.canvas,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("USB ADB BRIDGE · TAP TO COPY", color = palette.accent, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                Text(state.adbForwardCommand, color = palette.ink, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.5.sp)
                Text("Then open http://127.0.0.1:${state.settings.port}", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SecurityPinSheetContent(
    state: DeckLinkUiState,
    onCopyPin: () -> Unit,
    onRotatePin: () -> Unit,
    onRevokeSession: (String) -> Unit,
    onRevokeAllSessions: () -> Unit,
    onUpdateCapability: ((RemoteCapabilities) -> RemoteCapabilities) -> Unit
) {
    val palette = DeckLinkTokens.palette
    val caps = state.settings.capabilities
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Security & Sessions", color = palette.ink, fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.canvas,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ACTIVE PIN", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                    Text(
                        state.pairingPin,
                        color = palette.ink,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        letterSpacing = 4.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onCopyPin, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border)) {
                        Text("Copy", color = palette.ink)
                    }
                    OutlinedButton(onClick = onRotatePin, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border)) {
                        Text("Rotate", color = palette.accent)
                    }
                }
            }
        }

        if (state.sessions.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("PAIRED CLIENTS (${state.sessions.size})", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = onRevokeAllSessions, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.4f))) {
                    Text("Revoke All", color = palette.danger, fontSize = 12.sp)
                }
            }
            state.sessions.forEach { session ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.canvas,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.clientLabel, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(session.clientIp, color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { onRevokeSession(session.sessionId) }, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border)) {
                            Text("Revoke", color = palette.danger, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.canvas,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                CapabilityRow("Screen share", caps.screenMirror) { v -> onUpdateCapability { it.copy(screenMirror = v) } }
                HorizontalDivider(color = palette.border)
                CapabilityRow("Phone audio to laptop", caps.audioForwarding) { v -> onUpdateCapability { it.copy(audioForwarding = v) } }
                HorizontalDivider(color = palette.border)
                CapabilityRow("Remote touch & keyboard", caps.remoteTouchAndInput) { v -> onUpdateCapability { it.copy(remoteTouchAndInput = v) } }
                HorizontalDivider(color = palette.border)
                CapabilityRow("File vault & clipboard", caps.fileVault) { v -> onUpdateCapability { it.copy(fileVault = v, clipboardSync = v) } }
            }
        }
    }
}

@Composable
private fun CapabilityRow(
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

@Composable
private fun DisplayControlSheetContent(
    state: DeckLinkUiState,
    onRequestScreenMirror: () -> Unit,
    onStopScreenMirror: () -> Unit,
    onSetMirrorRotation: (Int) -> Unit,
    onUpdateMirrorQuality: (MirrorQuality) -> Unit
) {
    val palette = DeckLinkTokens.palette
    val currentDeg = state.readiness.mirrorRotationDegrees
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Display & Stream Control", color = palette.ink, fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            "Rotate the mirrored phone display on your laptop and calibrate video clarity.",
            color = palette.inkSecondary,
            fontSize = 13.sp
        )

        Button(
            onClick = if (state.readiness.screenMirrorActive) onStopScreenMirror else onRequestScreenMirror,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.readiness.screenMirrorActive) palette.danger else palette.accent,
                contentColor = palette.accentOn
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (state.readiness.screenMirrorActive) "Stop Screen Share" else "Start Screen Share", fontWeight = FontWeight.SemiBold)
        }

        Text("ORIENTATION ANGLE", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0 to "0°", 90 to "90°", 180 to "180°", 270 to "270°").forEach { (deg, label) ->
                val selected = currentDeg == deg
                Surface(
                    onClick = { onSetMirrorRotation(deg) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) palette.accentSoft else palette.canvas,
                    border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("sheet_rotate_$deg")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = if (selected) palette.accent else palette.ink,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { onSetMirrorRotation(currentDeg - 90) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.weight(1f)
            ) {
                Text("Rotate -90°", color = palette.ink)
            }
            OutlinedButton(
                onClick = { onSetMirrorRotation(currentDeg + 90) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.weight(1f)
            ) {
                Text("Rotate +90°", color = palette.ink)
            }
        }

        Text("STREAM QUALITY", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MirrorQuality.entries.forEach { quality ->
                val selected = state.settings.mirrorQuality == quality
                Surface(
                    onClick = { onUpdateMirrorQuality(quality) },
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
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
