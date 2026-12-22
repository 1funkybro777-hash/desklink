package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DeckLinkBrandMark
import com.example.ui.components.StudioLiveDot
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AddDevicesScreen
import com.example.ui.screens.ControlsScreen
import com.example.ui.screens.DeckScreen
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.launch

@Composable
fun DeckLinkApp(
    viewModel: DeckLinkViewModel,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val palette = DeckLinkTokens.palette
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var pendingAutoAudio by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showUsbDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = drawerState.isOpen || selectedTab != DeckTab.HOME) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            viewModel.selectTab(DeckTab.HOME)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshReadinessAndTelemetry()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.startServer()
    }

    val startHostWithPermissionCheck: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.startServer()
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            viewModel.startServer()
        }
    }

    val mediaProjectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            val hasRecordAudio = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            viewModel.onMediaProjectionGranted(
                resultCode = result.resultCode,
                data = data,
                autoStartAudio = pendingAutoAudio || hasRecordAudio
            )
        }
        pendingAutoAudio = false
    }

    val launchMediaProjectionConsent: (Boolean) -> Unit = { startAudioToo ->
        pendingAutoAudio = startAudioToo
        val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjectionLauncher.launch(mgr.createScreenCaptureIntent())
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (state.readiness.screenMirrorActive) {
                viewModel.startAudioForwarding()
            } else {
                launchMediaProjectionConsent(true)
            }
        }
    }

    val requestAudioForwarding: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            if (state.readiness.screenMirrorActive) {
                viewModel.startAudioForwarding()
            } else {
                launchMediaProjectionConsent(true)
            }
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importVaultFile(uri)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importVaultFile(uri)
        }
    }

    val openDrawer: () -> Unit = {
        coroutineScope.launch { drawerState.open() }
    }

    val navigateFromDrawer: (DeckTab) -> Unit = { tab ->
        coroutineScope.launch {
            drawerState.close()
            viewModel.selectTab(tab)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = palette.surface,
                drawerContentColor = palette.ink,
                modifier = Modifier.width(292.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    // Drawer Brand & Live Host Header
                    Surface(
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            if (state.readiness.serverRunning) {
                                viewModel.selectTab(DeckTab.ADD_DEVICES)
                            } else {
                                startHostWithPermissionCheck()
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (state.readiness.serverRunning) palette.liveSoft else palette.accentSoft,
                        border = BorderStroke(
                            1.dp,
                            if (state.readiness.serverRunning) palette.live.copy(alpha = 0.22f)
                            else palette.accent.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drawer_header_host")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            DeckLinkBrandMark(size = 42.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DeckLink",
                                    color = palette.ink,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StudioLiveDot(active = state.readiness.serverRunning, size = 6.dp)
                                    Text(
                                        text = if (state.readiness.serverRunning) {
                                            "Online · :${state.settings.port}"
                                        } else {
                                            "Tap to start host"
                                        },
                                        color = if (state.readiness.serverRunning) palette.live else palette.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "Menu",
                        color = palette.inkMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )

                    DrawerNavRow(
                        icon = Icons.Outlined.Home,
                        label = "Overview",
                        selected = selectedTab == DeckTab.HOME,
                        accent = palette.blue.fg,
                        accentSoft = palette.blue.soft,
                        onClick = { navigateFromDrawer(DeckTab.HOME) },
                        testTag = "drawer_nav_home"
                    )
                    DrawerNavRow(
                        icon = Icons.Outlined.Folder,
                        label = "File Vault",
                        selected = selectedTab == DeckTab.FILES,
                        accent = palette.orange.fg,
                        accentSoft = palette.orange.soft,
                        onClick = { navigateFromDrawer(DeckTab.FILES) },
                        testTag = "drawer_nav_files"
                    )
                    DrawerNavRow(
                        icon = Icons.Outlined.Devices,
                        label = "Pair Devices",
                        selected = selectedTab == DeckTab.ADD_DEVICES,
                        accent = palette.teal.fg,
                        accentSoft = palette.teal.soft,
                        onClick = { navigateFromDrawer(DeckTab.ADD_DEVICES) },
                        testTag = "drawer_nav_devices"
                    )
                    DrawerNavRow(
                        icon = Icons.Outlined.PanTool,
                        label = "Actions & Gestures",
                        selected = selectedTab == DeckTab.ACTIONS,
                        accent = palette.violet.fg,
                        accentSoft = palette.violet.soft,
                        onClick = { navigateFromDrawer(DeckTab.ACTIONS) },
                        testTag = "drawer_nav_actions"
                    )
                    DrawerNavRow(
                        icon = Icons.Outlined.Settings,
                        label = "Settings",
                        selected = selectedTab == DeckTab.SETTINGS,
                        accent = palette.sky.fg,
                        accentSoft = palette.sky.soft,
                        onClick = { navigateFromDrawer(DeckTab.SETTINGS) },
                        testTag = "drawer_nav_settings"
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(color = palette.border)
                    Spacer(modifier = Modifier.height(10.dp))

                    DrawerFooterRow(
                        icon = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        label = if (isDarkTheme) "Light mode" else "Dark mode",
                        iconTint = palette.amber.fg,
                        onClick = onToggleTheme,
                        testTag = "drawer_footer_theme"
                    )
                    DrawerFooterRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        label = "Activity & Help",
                        iconTint = palette.emerald.fg,
                        onClick = { navigateFromDrawer(DeckTab.ACTIVITY) },
                        testTag = "drawer_footer_help"
                    )
                    DrawerFooterRow(
                        icon = Icons.Outlined.Usb,
                        label = "USB ADB Bridge",
                        iconTint = palette.sky.fg,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            showUsbDialog = true
                        },
                        testTag = "drawer_footer_usb"
                    )
                    DrawerFooterRow(
                        icon = Icons.Outlined.Info,
                        label = "Device Info",
                        iconTint = palette.violet.fg,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            showAboutDialog = true
                        },
                        testTag = "drawer_footer_about"
                    )
                }
            }
        }
    ) {
        val showBottomBar = selectedTab == DeckTab.HOME || selectedTab == DeckTab.FILES

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = palette.canvas,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Surface(
                        color = if (palette.isDark) palette.surfaceElevated else Color(0xFF0F172A),
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Snackbar(
                            snackbarData = data,
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            actionColor = Color(0xFF93C5FD)
                        )
                    }
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    StudioBottomDock(
                        selectedTab = selectedTab,
                        onSelectHome = { viewModel.selectTab(DeckTab.HOME) },
                        onSelectFiles = { viewModel.selectTab(DeckTab.FILES) },
                        onClickAddDevice = { viewModel.selectTab(DeckTab.ADD_DEVICES) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    DeckTab.HOME -> DeckScreen(
                        state = state,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onOpenDrawer = openDrawer,
                        onStartHost = startHostWithPermissionCheck,
                        onStopHost = viewModel::stopServer,
                        onRequestScreenMirror = { launchMediaProjectionConsent(false) },
                        onStopScreenMirror = viewModel::stopScreenMirror,
                        onStartAudioForwarding = requestAudioForwarding,
                        onStopAudioForwarding = viewModel::stopAudioForwarding,
                        onSetMirrorRotation = viewModel::setMirrorRotation,
                        onUpdateMirrorQuality = viewModel::updateMirrorQuality,
                        onUpdateCapability = viewModel::updateCapability,
                        onOpenActions = { viewModel.selectTab(DeckTab.ACTIONS) },
                        onOpenActivity = { viewModel.selectTab(DeckTab.ACTIVITY) },
                        onOpenSettings = { viewModel.selectTab(DeckTab.SETTINGS) },
                        onLaunchApp = viewModel::launchAppLocally,
                        onRotatePin = viewModel::rotatePairingPin,
                        onCopyUrl = { viewModel.copyToClipboard("Console URL", state.serverUrl) },
                        onCopyPin = { viewModel.copyToClipboard("Pairing PIN", state.pairingPin) },
                        onCopyUsbCommand = { viewModel.copyToClipboard("USB Command", state.adbForwardCommand) },
                        onRevokeSession = viewModel::revokeSession,
                        onRevokeAllSessions = viewModel::revokeAllSessions
                    )

                    DeckTab.FILES -> FilesScreen(
                        state = state,
                        onOpenDrawer = openDrawer,
                        onOpenAddDevices = { viewModel.selectTab(DeckTab.ADD_DEVICES) },
                        onPickMediaForVault = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        },
                        onPickDocumentForVault = {
                            documentPickerLauncher.launch(arrayOf("*/*"))
                        },
                        onShareVaultFile = { fileName ->
                            viewModel.buildShareVaultIntent(fileName)?.let { shareIntent ->
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, "Share $fileName"))
                                }
                            }
                        },
                        onDeleteVaultFile = viewModel::deleteVaultFile,
                        onLaunchApp = viewModel::launchAppLocally,
                        onTogglePhoneAudio = {
                            if (state.readiness.audioForwardingActive) viewModel.stopAudioForwarding()
                            else requestAudioForwarding()
                        }
                    )

                    DeckTab.ADD_DEVICES -> AddDevicesScreen(
                        state = state,
                        onBack = { viewModel.selectTab(DeckTab.HOME) },
                        onOpenDrawer = openDrawer,
                        onStartHost = startHostWithPermissionCheck,
                        onRequestScreenMirror = { launchMediaProjectionConsent(false) },
                        onCopyUrl = { viewModel.copyToClipboard("Console URL", state.serverUrl) },
                        onCopyPin = { viewModel.copyToClipboard("Pairing PIN", state.pairingPin) },
                        onRotatePin = viewModel::rotatePairingPin,
                        onCopyUsbCommand = { viewModel.copyToClipboard("USB Command", state.adbForwardCommand) },
                        onRevokeSession = viewModel::revokeSession
                    )

                    DeckTab.ACTIONS -> ControlsScreen(
                        state = state,
                        onBack = { viewModel.selectTab(DeckTab.HOME) },
                        onUpdateCapability = viewModel::updateCapability,
                        onOpenAccessibilitySettings = {
                            runCatching { context.startActivity(viewModel.buildAccessibilitySettingsIntent()) }
                        },
                        onOpenNotificationSettings = {
                            runCatching { context.startActivity(viewModel.buildNotificationAccessSettingsIntent()) }
                        },
                        onToggleTorch = viewModel::toggleTorchLocally,
                        onRunMacro = viewModel::runMacroLocally,
                        onStopFinderRing = viewModel::stopFinderRingLocally,
                        onPushClipboard = viewModel::pushClipboardText,
                        onCopyClipboard = { text -> viewModel.copyToClipboard("Clipboard Entry", text) }
                    )

                    DeckTab.ACTIVITY -> ActivityScreen(
                        state = state,
                        onBack = { viewModel.selectTab(DeckTab.HOME) },
                        onClearLogs = viewModel::clearLogs
                    )

                    DeckTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onBack = { viewModel.selectTab(DeckTab.HOME) },
                        onUpdatePort = viewModel::updatePort,
                        onUpdateQuality = viewModel::updateMirrorQuality,
                        onUpdateFps = viewModel::updateMirrorFps,
                        onUpdateKeepAwake = viewModel::updateKeepAwake,
                        onUpdateCapability = viewModel::updateCapability,
                        onRevokeAllSessions = viewModel::revokeAllSessions
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = palette.surfaceElevated,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    "Device Info",
                    color = palette.ink,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TelemetryKeyVal("Model", state.telemetry.deviceModel)
                    TelemetryKeyVal("Android", state.telemetry.androidVersion)
                    TelemetryKeyVal("LAN IP", state.telemetry.ipAddress)
                    TelemetryKeyVal("Battery", "${state.telemetry.batteryPercent}% (${"%.1f".format(state.telemetry.batteryTempC)}°C)")
                    TelemetryKeyVal("Memory", "${state.telemetry.ramUsedMb} / ${state.telemetry.ramTotalMb} MB")
                    TelemetryKeyVal("Storage", "${"%.1f".format(state.telemetry.storageUsedGb)} / ${"%.1f".format(state.telemetry.storageTotalGb)} GB")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Done", color = palette.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showUsbDialog) {
        AlertDialog(
            onDismissRequest = { showUsbDialog = false },
            containerColor = palette.surfaceElevated,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    "USB ADB Bridge",
                    color = palette.ink,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Connect via USB cable with USB Debugging enabled and run this on your laptop:",
                        color = palette.inkSecondary,
                        fontSize = 13.5.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceSubtle,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = state.adbForwardCommand,
                            color = palette.ink,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        "Open http://127.0.0.1:${state.settings.port} with PIN ${state.pairingPin}",
                        color = palette.inkMuted,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.copyToClipboard("USB Command", state.adbForwardCommand)
                        showUsbDialog = false
                    }
                ) {
                    Text("Copy Command", color = palette.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUsbDialog = false }) {
                    Text("Close", color = palette.inkMuted)
                }
            }
        )
    }
}

@Composable
private fun TelemetryKeyVal(label: String, value: String) {
    val palette = DeckLinkTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.inkMuted, fontSize = 12.sp)
        Text(
            value,
            color = palette.ink,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Clean Minimal Floating Bottom Dock with soft elevation, colorful active pill, and vibrant Pair button.
 */
@Composable
private fun StudioBottomDock(
    selectedTab: DeckTab,
    onSelectHome: () -> Unit,
    onSelectFiles: () -> Unit,
    onClickAddDevice: () -> Unit
) {
    val palette = DeckLinkTokens.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.canvas)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.surface,
            shadowElevation = if (palette.isDark) 0.dp else 6.dp,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTabButton(
                    selected = selectedTab == DeckTab.HOME,
                    icon = if (selectedTab == DeckTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                    label = "Overview",
                    activeColor = palette.blue.fg,
                    activeSoft = palette.blue.soft,
                    onClick = onSelectHome,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bottom_nav_home")
                )

                Spacer(modifier = Modifier.width(6.dp))

                DockTabButton(
                    selected = selectedTab == DeckTab.FILES,
                    icon = if (selectedTab == DeckTab.FILES) Icons.Rounded.Folder else Icons.Outlined.Folder,
                    label = "Vault",
                    activeColor = palette.orange.fg,
                    activeSoft = palette.orange.soft,
                    onClick = onSelectFiles,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bottom_nav_files")
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = onClickAddDevice,
                    shape = RoundedCornerShape(16.dp),
                    color = palette.accent,
                    modifier = Modifier
                        .height(46.dp)
                        .testTag("bottom_nav_add_device")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Pair device",
                            tint = palette.accentOn,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Pair",
                            color = palette.accentOn,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTabButton(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    activeColor: Color,
    activeSoft: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) activeSoft else Color.Transparent,
        modifier = modifier.height(46.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeColor else palette.inkMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                color = if (selected) activeColor else palette.inkMuted,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DrawerNavRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    accentSoft: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = DeckLinkTokens.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accentSoft else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) accent.copy(alpha = 0.14f) else accentSoft,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                color = if (selected) accent else palette.ink,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DrawerFooterRow(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = DeckLinkTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            color = palette.inkSecondary,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
