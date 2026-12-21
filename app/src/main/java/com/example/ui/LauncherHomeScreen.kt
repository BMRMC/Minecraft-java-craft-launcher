package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.JavaCraftPresets
import com.example.model.LauncherPanel
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.LabelLight
import com.example.ui.theme.LabelMuted
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg

/**
 * Landscape-only JavaCraft Main Launcher Screen.
 * Preserves:
 * - No Spotify bar on main screen (moved to Quick Settings side drawer)
 * - Top-bar skin head preview (iv_skin_head) next to username
 * - Normalized 22dp x 22dp square version icon in mcVersionSpinner
 * - Symmetrical 2x4 right-side button grid (Modpacks, Game Files, Edit Profile, Settings, Mouse, Crash Analyzer, Skins, Quick HUD)
 */
@Composable
fun LauncherHomeScreen(
    state: LauncherUiState,
    onSelectVersion: (String) -> Unit,
    onOpenPanel: (LauncherPanel) -> Unit,
    onPlayClick: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    onHudOffsetSaved: (Float, Float) -> Unit,
    onDismissPreFlight: () -> Unit,
    onConfirmAutoSwitch: () -> Unit,
    onSimulateCrash: () -> Unit,
) {
    val activeProfile = state.activeProfile
    val activeSkin = state.skins.find { it.isActive } ?: state.skins.firstOrNull()
    var versionMenuExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        // Atmospheric obsidian-emerald voxel backdrop
        Image(
            painter = painterResource(id = R.drawable.img_launcher_backdrop_1797892044504),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.55f,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.88f),
                            ObsidianBg.copy(alpha = 0.55f),
                            ObsidianBg.copy(alpha = 0.90f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Bar: Skin Head Preview + Username + Safe RAM Badge + Device Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    onClick = { onOpenPanel(LauncherPanel.SKINS_CAPES) },
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.testTag("top_bar_profile_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SkinHeadAvatar(skin = activeSkin, size = 32.dp)
                        Column {
                            Text(
                                text = state.username,
                                style = MaterialTheme.typography.titleSmall,
                                color = LabelLight,
                                maxLines = 1,
                            )
                            Text(
                                text = if (state.quickSettings.localSkinServerOnline) "LocalSkinServer: ON" else "LocalSkinServer: OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldBright,
                                maxLines = 1,
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Open Skins & Capes",
                            tint = LabelMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ValuePill(
                        text = "SM-A075F • Mali-G57",
                        tint = InfoCyan,
                        bgColor = ObsidianSurface.copy(alpha = 0.86f),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Memory,
                                contentDescription = "Safe RAM limit",
                                tint = EmeraldBright,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "RAM ${activeProfile?.allocatedRamMb ?: 2048}/${state.memoryStats.safeMaxRamMb} MB",
                                style = MaterialTheme.typography.labelSmall,
                                color = LabelLight,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Main Split Landscape Content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Left Hero + Version Selector + Play Button
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_javacraft_fg_1797892045345),
                                contentDescription = "JavaCraft emblem",
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, EmeraldBright.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                            )
                            Text(
                                text = "JavaCraft",
                                style = MaterialTheme.typography.displaySmall,
                                color = LabelLight,
                            )
                            ValuePill(text = "API 37")
                        }
                        Text(
                            text = "Obsidian Edition • Mali-safe renderer guard & smart crash triage",
                            style = MaterialTheme.typography.bodySmall,
                            color = LabelMuted,
                            maxLines = 2,
                        )

                        // Quick mali renderer health badge
                        val isRiskyMali = activeProfile != null &&
                            JavaCraftPresets.isModernMaliSensitive(activeProfile.versionId) &&
                            activeProfile.renderer == "opengles2"
                        if (isRiskyMali) {
                            Surface(
                                onClick = { onOpenPanel(LauncherPanel.CRASH_ANALYZER) },
                                shape = RoundedCornerShape(10.dp),
                                color = WarningAmberBg,
                                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.65f)),
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WarningAmber,
                                        contentDescription = "Renderer warning",
                                        tint = WarningAmber,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "opengles2 may crash ${activeProfile?.versionId} on Mali — tap to fix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarningAmber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    // Bottom-Left Version Spinner (normalized 22dp x 22dp square icon!) + Play CTA
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box {
                            Surface(
                                onClick = { versionMenuExpanded = true },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianSurface.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, ObsidianOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("mc_version_spinner"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    // Normalized 22dp x 22dp square version icon (no stretching!)
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_javacraft_fg_1797892045345),
                                        contentDescription = "Version icon",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(5.dp)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activeProfile?.displayName ?: "Minecraft 1.21.5",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = LabelLight,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = "${activeProfile?.loaderLabel ?: "Fabric"} • ${activeProfile?.renderer ?: "opengles3_ltw"} • ${activeProfile?.javaVersion ?: "Java 21"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldBright,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "Select version",
                                        tint = LabelMuted,
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = versionMenuExpanded,
                                onDismissRequest = { versionMenuExpanded = false },
                                modifier = Modifier.background(ObsidianSurfaceElevated),
                            ) {
                                state.profiles.forEach { profile ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.ic_javacraft_fg_1797892045345),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(RoundedCornerShape(4.dp)),
                                                )
                                                Column {
                                                    Text(
                                                        text = profile.displayName,
                                                        color = if (profile.isActive) EmeraldBright else LabelLight,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                    Text(
                                                        text = "${profile.loaderLabel} • ${profile.renderer} • ${profile.allocatedRamMb} MB",
                                                        color = LabelMuted,
                                                        style = MaterialTheme.typography.labelSmall,
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            versionMenuExpanded = false
                                            onSelectVersion(profile.versionId)
                                        },
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onPlayClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = ObsidianBg,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("play_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PLAY",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenPanel(LauncherPanel.CRASH_ANALYZER) },
                                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("quick_crash_diag_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BugReport,
                                    contentDescription = "Open Crash Analyzer",
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Right-Side Symmetrical 2x4 Action Grid
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    SectionHeader(
                        title = "Launcher Modules",
                        badge = "${state.mods.count { it.isEnabled }} mods on",
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LauncherActionTile(
                                label = "Modpacks",
                                subtitle = "Enable / disable .jar",
                                icon = Icons.Filled.Extension,
                                testTag = "btn_modpacks",
                                onClick = { onOpenPanel(LauncherPanel.MODPACKS) },
                                modifier = Modifier.weight(1f),
                            )
                            LauncherActionTile(
                                label = "Game Files",
                                subtitle = "Backups & shaders",
                                icon = Icons.Filled.FolderOpen,
                                testTag = "btn_game_files",
                                onClick = { onOpenPanel(LauncherPanel.GAME_FILES) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LauncherActionTile(
                                label = "Edit Profile",
                                subtitle = activeProfile?.renderer ?: "opengles3_ltw",
                                icon = Icons.Filled.Edit,
                                testTag = "btn_edit_profile",
                                onClick = { onOpenPanel(LauncherPanel.EDIT_PROFILE) },
                                modifier = Modifier.weight(1f),
                            )
                            LauncherActionTile(
                                label = "Settings",
                                subtitle = activeProfile?.performanceMode ?: "BALANCED",
                                icon = Icons.Filled.Settings,
                                iconTint = EmeraldBright,
                                testTag = "btn_launcher_settings",
                                onClick = { onOpenPanel(LauncherPanel.SETTINGS) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LauncherActionTile(
                                label = "Mouse",
                                subtitle = "Custom PNG cursors",
                                icon = Icons.Filled.Mouse,
                                testTag = "btn_cursor_style",
                                onClick = { onOpenPanel(LauncherPanel.MOUSE_CURSORS) },
                                modifier = Modifier.weight(1f),
                            )
                            LauncherActionTile(
                                label = "Crash Analyzer",
                                subtitle = "Auto-fix & Line 180",
                                icon = Icons.Filled.BugReport,
                                iconTint = EmeraldBright,
                                accentBorder = true,
                                testTag = "btn_crash_analyzer",
                                onClick = { onOpenPanel(LauncherPanel.CRASH_ANALYZER) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LauncherActionTile(
                                label = "Skins",
                                subtitle = "Library & capes",
                                icon = Icons.Filled.Checkroom,
                                testTag = "btn_skins_capes",
                                onClick = { onOpenPanel(LauncherPanel.SKINS_CAPES) },
                                modifier = Modifier.weight(1f),
                            )
                            LauncherActionTile(
                                label = "Quick HUD",
                                subtitle = "Spotify & overlays",
                                icon = Icons.Filled.Speed,
                                testTag = "btn_quick_hud",
                                onClick = onOpenQuickSettings,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Optional draggable FPS / RAM / PING HUD overlay pill
        if (state.quickSettings.showHudOverlay) {
            DraggableHudPill(
                allocatedRamMb = activeProfile?.allocatedRamMb ?: 2048,
                usedMemMb = ((activeProfile?.allocatedRamMb ?: 2048) * 0.54f).toInt(),
                initialOffsetX = state.quickSettings.hudOffsetX,
                initialOffsetY = state.quickSettings.hudOffsetY,
                onOffsetSaved = onHudOffsetSaved,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),
            )
        }

        // Upgraded translucent DrawerPullButton pill
        DrawerPullButton(
            onClick = onOpenQuickSettings,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp),
        )
    }

    if (state.showPreFlightWarning) {
        AlertDialog(
            onDismissRequest = onDismissPreFlight,
            containerColor = ObsidianSurface,
            titleContentColor = LabelLight,
            textContentColor = LabelMuted,
            icon = {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = WarningAmber,
                )
            },
            title = { Text("Mali-G57 Renderer Guard") },
            text = { Text(state.preFlightMessage) },
            confirmButton = {
                Button(
                    onClick = onConfirmAutoSwitch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = ObsidianBg,
                    ),
                ) {
                    Text("Switch to opengles3_ltw")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = onSimulateCrash) {
                        Text("Inspect Crash Log", color = ErrorCrimson)
                    }
                    TextButton(onClick = onDismissPreFlight) {
                        Text("Cancel", color = LabelMuted)
                    }
                }
            },
        )
    }
}
