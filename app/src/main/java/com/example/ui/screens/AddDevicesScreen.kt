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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CastConnected
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TabletMac
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DeckLinkUiState
import com.example.ui.components.ScannableQrCodeCard
import com.example.ui.components.StudioLiveDot
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SpaceGroteskFontFamily

private enum class PairingSheetType {
    NONE,
    QR_CODE,
    PIN_AND_PC,
    USB_BRIDGE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDevicesScreen(
    state: DeckLinkUiState,
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit,
    onStartHost: () -> Unit,
    onRequestScreenMirror: () -> Unit,
    onCopyUrl: () -> Unit,
    onCopyPin: () -> Unit,
    onRotatePin: () -> Unit,
    onCopyUsbCommand: () -> Unit,
    onRevokeSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    var activeSheet by remember { mutableStateOf(PairingSheetType.NONE) }
    val hostRunning = state.readiness.serverRunning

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
            // Minimal Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("add_devices_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Overview",
                                tint = palette.ink
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Pair Device",
                            color = palette.ink,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.4).sp
                        )
                    }

                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("add_devices_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "Open menu",
                            tint = palette.inkSecondary
                        )
                    }
                }
            }

            // Immediate Inline Endpoint + PIN Hero Card (zero friction pairing)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, if (hostRunning) palette.live.copy(alpha = 0.35f) else palette.border),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                StudioLiveDot(active = hostRunning, size = 7.dp)
                                Text(
                                    text = if (hostRunning) "SERVER LISTENING" else "SERVER OFFLINE",
                                    color = if (hostRunning) palette.live else palette.inkMuted,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            if (!hostRunning) {
                                Surface(
                                    onClick = onStartHost,
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.accent
                                ) {
                                    Text(
                                        text = "Start Host",
                                        color = palette.accentOn,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.canvas,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("BROWSER URL", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                                        Text(
                                            text = state.serverUrl,
                                            color = palette.ink,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(onClick = onCopyUrl) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy URL", tint = palette.accent, modifier = Modifier.size(18.dp))
                                    }
                                }
                                HorizontalDivider(color = palette.border)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("6-DIGIT PIN", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                                        Text(
                                            text = state.pairingPin,
                                            color = palette.accent,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 4.sp
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = onCopyPin) {
                                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy PIN", tint = palette.accent, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = onRotatePin) {
                                            Icon(Icons.Outlined.Refresh, contentDescription = "Rotate PIN", tint = palette.inkSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Pairing Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudioSectionHeader(title = "Quick Pairing")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PairMethodCard(
                            icon = Icons.Outlined.Pin,
                            title = "PIN Guide",
                            subtitle = "Browser setup",
                            accent = palette.blue.fg,
                            accentSoft = palette.blue.soft,
                            onClick = {
                                if (!hostRunning) onStartHost()
                                activeSheet = PairingSheetType.PIN_AND_PC
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_pair_pin_tile")
                        )
                        PairMethodCard(
                            icon = Icons.Outlined.QrCode2,
                            title = "QR Code",
                            subtitle = "Instant scan",
                            accent = palette.teal.fg,
                            accentSoft = palette.teal.soft,
                            onClick = {
                                if (!hostRunning) onStartHost()
                                activeSheet = PairingSheetType.QR_CODE
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_pair_qr_tile")
                        )
                    }
                }
            }

            // Connection Modes 2x2 Colorful Minimal Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudioSectionHeader(title = "Connection Modes")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PairMethodCard(
                            icon = Icons.Outlined.LaptopMac,
                            title = "Laptop / PC",
                            subtitle = "Chrome · Edge · Safari",
                            accent = palette.violet.fg,
                            accentSoft = palette.violet.soft,
                            onClick = {
                                if (!hostRunning) onStartHost()
                                activeSheet = PairingSheetType.PIN_AND_PC
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pair_device_pc")
                        )

                        PairMethodCard(
                            icon = Icons.Outlined.TabletMac,
                            title = "Tablet",
                            subtitle = "Scan QR to open",
                            accent = palette.sky.fg,
                            accentSoft = palette.sky.soft,
                            onClick = {
                                if (!hostRunning) onStartHost()
                                activeSheet = PairingSheetType.QR_CODE
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pair_device_tablet")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PairMethodCard(
                            icon = Icons.Outlined.CastConnected,
                            title = "Display Mirror",
                            subtitle = "Start MediaProjection",
                            accent = palette.emerald.fg,
                            accentSoft = palette.emerald.soft,
                            onClick = {
                                if (!hostRunning) onStartHost()
                                onRequestScreenMirror()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pair_device_display")
                        )

                        PairMethodCard(
                            icon = Icons.Outlined.Usb,
                            title = "USB ADB Bridge",
                            subtitle = "Zero-lag cable mode",
                            accent = palette.orange.fg,
                            accentSoft = palette.orange.soft,
                            onClick = {
                                if (!hostRunning) onStartHost()
                                activeSheet = PairingSheetType.USB_BRIDGE
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pair_device_usb")
                        )
                    }
                }
            }

            // Active Connected Sessions
            if (state.sessions.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioSectionHeader(title = "Active Sessions", trailing = "${state.sessions.size}")
                        state.sessions.forEach { session ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(session.clientLabel, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text(session.clientIp, color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onRevokeSession(session.sessionId) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.4f))
                                    ) {
                                        Text("Revoke", color = palette.danger, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeSheet != PairingSheetType.NONE) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = PairingSheetType.NONE },
            sheetState = sheetState,
            containerColor = palette.surface,
            contentColor = palette.ink
        ) {
            when (activeSheet) {
                PairingSheetType.QR_CODE -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Scan QR to Connect", color = palette.ink, fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Scan from your tablet or open the URL on your laptop, then enter the 6-digit PIN.",
                        color = palette.inkSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    ScannableQrCodeCard(content = state.serverUrl, size = 192.dp)
                    Text(
                        text = state.serverUrl,
                        color = palette.ink,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.canvas,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = "PIN ${state.pairingPin}",
                            color = palette.accent,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 3.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onCopyUrl, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.weight(1f)) {
                            Text("Copy URL", color = palette.ink)
                        }
                        Button(
                            onClick = onCopyPin,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.accentOn),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Copy PIN")
                        }
                    }
                }

                PairingSheetType.PIN_AND_PC -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Connect from Browser", color = palette.ink, fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "1. Connect phone and laptop to the same Wi-Fi.\n2. Open the local URL below in Chrome, Edge, Firefox, or Safari.\n3. Enter the 6-digit PIN.",
                        color = palette.inkSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.canvas,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ENDPOINT URL", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                            Text(state.serverUrl, color = palette.ink, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            HorizontalDivider(color = palette.border)
                            Text("6-DIGIT PIN", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(state.pairingPin, color = palette.accent, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = 4.sp)
                                Row {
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
                    Button(
                        onClick = onCopyUrl,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.accentOn),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Copy Browser URL", fontWeight = FontWeight.SemiBold)
                    }
                }

                PairingSheetType.USB_BRIDGE -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("USB ADB Bridge", color = palette.ink, fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Connect your phone via USB cable with USB Debugging enabled, run this command in your terminal, then open http://127.0.0.1:${state.settings.port}",
                        color = palette.inkSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.canvas,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.adbForwardCommand,
                            color = palette.ink,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Button(
                        onClick = onCopyUsbCommand,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.accentOn),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Copy ADB Command", fontWeight = FontWeight.SemiBold)
                    }
                }

                PairingSheetType.NONE -> Unit
            }
        }
    }
}

@Composable
private fun PairMethodCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    accentSoft: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.height(110.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = accentSoft,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column {
                Text(title, color = palette.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = palette.inkMuted, fontSize = 11.5.sp)
            }
        }
    }
}
