package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VaultFileItem
import com.example.ui.DeckLinkUiState
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun FilesScreen(
    state: DeckLinkUiState,
    onOpenDrawer: () -> Unit,
    onOpenAddDevices: () -> Unit,
    onPickMediaForVault: () -> Unit,
    onPickDocumentForVault: () -> Unit,
    onShareVaultFile: (String) -> Unit,
    onDeleteVaultFile: (String) -> Unit,
    onLaunchApp: (String, String) -> Unit,
    onTogglePhoneAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf<String?>(null) }

    val totalVaultBytes = remember(state.vaultFiles) { state.vaultFiles.sumOf { it.sizeBytes } }

    val filteredFiles = remember(searchQuery, activeFilter, state.vaultFiles) {
        val q = searchQuery.trim().lowercase()
        state.vaultFiles.filter { file ->
            val matchesQuery = q.isEmpty() || file.name.lowercase().contains(q)
            val matchesCat = when (activeFilter) {
                "Images" -> file.mimeType.startsWith("image/")
                "Video" -> file.mimeType.startsWith("video/")
                "Documents" -> !file.mimeType.startsWith("image/") && !file.mimeType.startsWith("video/") && !file.mimeType.startsWith("audio/")
                "Audio" -> file.mimeType.startsWith("audio/")
                else -> true
            }
            matchesQuery && matchesCat
        }
    }

    val matchedApps = remember(searchQuery, state.installedApps) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else state.installedApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }.take(6)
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
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar: Menu + Command Search Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onOpenDrawer,
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("files_avatar_drawer_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Menu,
                                contentDescription = "Open menu",
                                tint = palette.ink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = palette.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text("Search apps or vault files...", color = palette.inkMuted, fontSize = 14.sp)
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = palette.ink, fontSize = 14.sp),
                                    cursorBrush = SolidColor(palette.accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("files_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = palette.inkMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Search Results
            if (searchQuery.isNotBlank()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudioSectionHeader(
                            title = "Search Results",
                            trailing = "${matchedApps.size + filteredFiles.size}"
                        )
                        if (matchedApps.isEmpty() && filteredFiles.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No matching apps or shared vault files.",
                                    color = palette.inkMuted,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            matchedApps.forEach { app ->
                                Surface(
                                    onClick = { onLaunchApp(app.packageName, app.label) },
                                    shape = RoundedCornerShape(12.dp),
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
                                            Text(app.label, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text("INSTALLED APP", color = palette.inkMuted, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                                        }
                                        Text("Launch", color = palette.accent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    }
                                }
                            }
                            filteredFiles.forEach { file ->
                                VaultFileRowCard(
                                    file = file,
                                    onShare = { onShareVaultFile(file.relativePath) },
                                    onDelete = { onDeleteVaultFile(file.relativePath) }
                                )
                            }
                        }
                    }
                }
            }

            // Vault Header + Quick Import Bento Pair
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "File Vault",
                            color = palette.ink,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.4).sp
                        )
                        Text(
                            text = "${state.vaultFiles.size} files · ${formatFileSize(totalVaultBytes)} · Unlimited LAN speed",
                            color = palette.inkMuted,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        )
                    }

                    Surface(
                        onClick = onOpenAddDevices,
                        shape = RoundedCornerShape(10.dp),
                        color = palette.accentSoft,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("files_add_device_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, tint = palette.accent, modifier = Modifier.size(15.dp))
                            Text("Pair PC", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VaultActionCard(
                        icon = Icons.Outlined.PhotoLibrary,
                        title = "Add Media",
                        subtitle = "Photos & videos",
                        accent = palette.sky.fg,
                        accentSoft = palette.sky.soft,
                        onClick = onPickMediaForVault,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("files_gallery_card")
                    )
                    VaultActionCard(
                        icon = Icons.Outlined.UploadFile,
                        title = "Add Files",
                        subtitle = "Docs & archives",
                        accent = palette.orange.fg,
                        accentSoft = palette.orange.soft,
                        onClick = onPickDocumentForVault,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("files_recent_card")
                    )
                }
            }

            // Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(null, "All", palette.blue),
                        Triple("Images", "Images", palette.sky),
                        Triple("Video", "Video", palette.rose),
                        Triple("Documents", "Docs", palette.orange),
                        Triple("Audio", "Audio", palette.violet)
                    ).forEach { (key, label, swatch) ->
                        val selected = activeFilter == key
                        Surface(
                            onClick = { activeFilter = key },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) swatch.fg else palette.surface,
                            border = BorderStroke(1.dp, if (selected) swatch.fg else palette.border)
                        ) {
                            Text(
                                text = label,
                                color = if (selected) androidx.compose.ui.graphics.Color.White else palette.inkSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Vault Files List or Clean Empty State
            if (searchQuery.isBlank()) {
                item {
                    StudioSectionHeader(
                        title = "Shared Vault",
                        trailing = "${filteredFiles.size} items"
                    )
                }

                if (filteredFiles.isEmpty()) {
                    item {
                        Surface(
                            onClick = onPickDocumentForVault,
                            shape = RoundedCornerShape(20.dp),
                            color = palette.surface,
                            shadowElevation = if (palette.isDark) 0.dp else 1.dp,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.orange.soft,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.FolderCopy,
                                            contentDescription = null,
                                            tint = palette.orange.fg,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (activeFilter != null) "No $activeFilter files in Vault" else "Vault is empty",
                                    color = palette.ink,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Import files here or drag-and-drop unlimited files from your laptop browser.",
                                    color = palette.inkMuted,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredFiles.forEach { file ->
                                VaultFileRowCard(
                                    file = file,
                                    onShare = { onShareVaultFile(file.relativePath) },
                                    onDelete = { onDeleteVaultFile(file.relativePath) }
                                )
                            }
                        }
                    }
                }
            }

            // Quick Categories
            item {
                StudioSectionHeader(title = "Quick Shortcuts")
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    shadowElevation = if (palette.isDark) 0.dp else 1.5.dp,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ShortcutRowItem(
                            icon = Icons.Outlined.Image,
                            label = "Import Images",
                            accent = palette.sky.fg,
                            accentSoft = palette.sky.soft,
                            trailingText = state.vaultFiles.count { it.mimeType.startsWith("image/") }.takeIf { it > 0 }?.toString(),
                            onClick = onPickMediaForVault,
                            testTag = "shortcut_images"
                        )
                        HorizontalDivider(color = palette.border)
                        ShortcutRowItem(
                            icon = Icons.Outlined.Slideshow,
                            label = "Import Video",
                            accent = palette.rose.fg,
                            accentSoft = palette.rose.soft,
                            trailingText = state.vaultFiles.count { it.mimeType.startsWith("video/") }.takeIf { it > 0 }?.toString(),
                            onClick = onPickMediaForVault,
                            testTag = "shortcut_video"
                        )
                        HorizontalDivider(color = palette.border)
                        ShortcutRowItem(
                            icon = Icons.Outlined.Description,
                            label = "Import Documents",
                            accent = palette.orange.fg,
                            accentSoft = palette.orange.soft,
                            trailingText = null,
                            onClick = onPickDocumentForVault,
                            testTag = "shortcut_documents"
                        )
                        HorizontalDivider(color = palette.border)
                        ShortcutRowItem(
                            icon = Icons.Outlined.AudioFile,
                            label = "Live Phone Audio Stream",
                            accent = palette.violet.fg,
                            accentSoft = palette.violet.soft,
                            trailingText = if (state.readiness.audioForwardingActive) "Live" else null,
                            onClick = onTogglePhoneAudio,
                            testTag = "shortcut_audio"
                        )
                        HorizontalDivider(color = palette.border)
                        ShortcutRowItem(
                            icon = Icons.Outlined.Download,
                            label = "All Vault Downloads",
                            accent = palette.emerald.fg,
                            accentSoft = palette.emerald.soft,
                            trailingText = state.vaultFiles.size.takeIf { it > 0 }?.toString(),
                            onClick = {
                                if (state.vaultFiles.isEmpty()) onPickDocumentForVault()
                                else activeFilter = null
                            },
                            testTag = "shortcut_downloads"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultActionCard(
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
        modifier = modifier.height(92.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentSoft,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = palette.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, color = palette.inkMuted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ShortcutRowItem(
    icon: ImageVector,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    accentSoft: androidx.compose.ui.graphics.Color,
    trailingText: String?,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = DeckLinkTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = accentSoft,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(13.dp))
        Text(
            text = label,
            color = palette.ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (!trailingText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accentSoft
            ) {
                Text(
                    text = trailingText,
                    color = accent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun VaultFileRowCard(
    file: VaultFileItem,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = DeckLinkTokens.palette
    val ext = remember(file.name) {
        file.name.substringAfterLast('.', "").uppercase().take(4).ifBlank { "FILE" }
    }
    val swatch = when {
        file.mimeType.startsWith("image/") -> palette.sky
        file.mimeType.startsWith("video/") -> palette.rose
        file.mimeType.startsWith("audio/") -> palette.violet
        else -> palette.orange
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        shadowElevation = if (palette.isDark) 0.dp else 1.dp,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = swatch.soft,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = ext,
                        color = swatch.fg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    color = palette.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatFileSize(file.sizeBytes),
                    color = palette.inkMuted,
                    fontSize = 11.5.sp
                )
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Outlined.Share, contentDescription = "Share ${file.name}", tint = palette.blue.fg, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${file.name}", tint = palette.rose.fg.copy(alpha = 0.78f), modifier = Modifier.size(19.dp))
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${"%.1f".format(bytes / 1024.0)} KB"
        bytes < 1024L * 1024L * 1024L -> "${"%.2f".format(bytes / (1024.0 * 1024.0))} MB"
        else -> "${"%.2f".format(bytes / (1024.0 * 1024.0 * 1024.0))} GB"
    }
}
