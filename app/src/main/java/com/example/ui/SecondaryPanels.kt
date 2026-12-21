package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ModEntryEntity
import com.example.data.VersionProfileEntity
import com.example.model.JavaCraftPresets
import com.example.model.PerformanceMode
import com.example.model.QuickSettingsState
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.LabelLight
import com.example.ui.theme.LabelMuted
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg

@Composable
fun EditProfilePanel(
    state: LauncherUiState,
    onBack: () -> Unit,
    onUpdateProfile: ((VersionProfileEntity) -> VersionProfileEntity) -> Unit,
    onApplyPreset: (String) -> Unit,
    onApplyPerformanceMode: (PerformanceMode) -> Unit,
) {
    BackHandler(onBack = onBack)
    val profile = state.activeProfile ?: return
    val safeMax = state.memoryStats.safeMaxRamMb

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        PanelHeaderBar(
            title = "Edit Profile & Presets",
            subtitle = "Per-version Mali-safe renderer, Java runtime & safe RAM cap (<= 70% totalMem)",
            icon = Icons.Filled.Edit,
            onBack = onBack,
            trailing = {
                OutlinedButton(
                    onClick = { onApplyPreset(profile.versionId) },
                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("apply_recommended_preset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        tint = EmeraldBright,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto Preset", color = EmeraldBright, maxLines = 1)
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionHeader(title = "Renderer Engine", badge = profile.renderer)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            JavaCraftPresets.supportedRenderers.forEach { renderer ->
                                FilterChip(
                                    selected = profile.renderer == renderer,
                                    onClick = { onUpdateProfile { it.copy(renderer = renderer) } },
                                    label = {
                                        Text(
                                            text = renderer.replace("opengles", "gles"),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSoftBg,
                                        selectedLabelColor = EmeraldBright,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (JavaCraftPresets.isModernMaliSensitive(profile.versionId) && profile.renderer == "opengles2") {
                            ValuePill(
                                text = "Warning: opengles2 causes Can't map buffer crashes on 1.21.5+ Mali",
                                tint = WarningAmber,
                                bgColor = WarningAmberBg,
                            )
                        }
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionHeader(title = "Java Runtime", badge = profile.javaVersion)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            JavaCraftPresets.supportedJavaVersions.forEach { javaVer ->
                                FilterChip(
                                    selected = profile.javaVersion == javaVer,
                                    onClick = { onUpdateProfile { it.copy(javaVersion = javaVer) } },
                                    label = {
                                        Text(javaVer, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSoftBg,
                                        selectedLabelColor = EmeraldBright,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionHeader(
                            title = "Safe RAM Allocation",
                            badge = "${profile.allocatedRamMb} / $safeMax MB",
                        )
                        Slider(
                            value = profile.allocatedRamMb.toFloat(),
                            onValueChange = { mb ->
                                val rounded = ((mb.toInt() / 128) * 128).coerceIn(512, safeMax)
                                onUpdateProfile { it.copy(allocatedRamMb = rounded) }
                            },
                            valueRange = 512f..safeMax.toFloat().coerceAtLeast(1024f),
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldBright,
                                activeTrackColor = EmeraldPrimary,
                                inactiveTrackColor = ObsidianOutline,
                            ),
                        )
                        Text(
                            text = "Device total: ${state.memoryStats.totalMemMb} MB • Capped at 70% (${safeMax} MB) via computeDeviceSafeMaxRamMb().",
                            style = MaterialTheme.typography.bodySmall,
                            color = LabelMuted,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionHeader(title = "One-Tap Performance Profile", badge = "${profile.resolutionScale}%")
                        PerformanceMode.entries.forEach { mode ->
                            val selected = profile.performanceMode == mode.name
                            Surface(
                                onClick = { onApplyPerformanceMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) EmeraldSoftBg else ObsidianSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) EmeraldBright else ObsidianOutline,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) EmeraldBright else LabelLight,
                                        )
                                        Text(
                                            text = mode.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LabelMuted,
                                        )
                                    }
                                    ValuePill(text = "${mode.resolutionScale}%")
                                }
                            }
                        }
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SectionHeader(title = "Simplified JVM Flags", badge = "G1GC")
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = profile.jvmFlags,
                                style = MonoCodeStyle.copy(color = EmeraldBright),
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModpacksPanel(
    state: LauncherUiState,
    onBack: () -> Unit,
    onToggleMod: (ModEntryEntity) -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableStateOf("All") }
    val tabs = listOf("All", "Mod", "Shader", "Resource Pack")
    val filtered = remember(state.mods, selectedTab) {
        if (selectedTab == "All") state.mods else state.mods.filter { it.category == selectedTab }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        PanelHeaderBar(
            title = "Modpacks",
            subtitle = "Toggle mods (.jar ↔ .jar.disabled) without deleting files",
            icon = Icons.Filled.Extension,
            onBack = onBack,
            trailing = {
                ValuePill(text = "${state.mods.count { it.isEnabled }}/${state.mods.size} enabled")
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSoftBg,
                            selectedLabelColor = EmeraldBright,
                        ),
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filtered, key = { it.id }) { mod ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(1.dp, if (mod.isEnabled) EmeraldPrimary.copy(alpha = 0.45f) else ObsidianOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(mod.name, style = MaterialTheme.typography.titleSmall, color = LabelLight)
                                    ValuePill(text = mod.category)
                                }
                                Text(
                                    text = if (mod.isEnabled) mod.fileName else "${mod.fileName}.disabled",
                                    style = MonoCodeStyle.copy(color = if (mod.isEnabled) EmeraldBright else LabelMuted),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Switch(
                                checked = mod.isEnabled,
                                onCheckedChange = { onToggleMod(mod) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = EmeraldPrimary,
                                ),
                                modifier = Modifier.testTag("toggle_mod_${mod.id}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameFilesPanel(
    state: LauncherUiState,
    onBack: () -> Unit,
    onCreateBackup: () -> Unit,
    onOpenModpacks: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val folders = listOf(
        ".minecraft/versions" to "6 profiles configured",
        ".minecraft/mods" to "${state.mods.count { it.category == "Mod" }} .jar packages",
        ".minecraft/shaderpacks" to "${state.mods.count { it.category == "Shader" }} shaders ready",
        ".minecraft/resourcepacks" to "${state.mods.count { it.category == "Resource Pack" }} packs indexed",
        "filesDir/jc_cursors" to "${state.cursors.size} cursor presets stored",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        PanelHeaderBar(
            title = "Game Files & Backups",
            subtitle = "Local directory overview & quick world/config snapshot",
            icon = Icons.Filled.FolderOpen,
            onBack = onBack,
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassCard(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SectionHeader(title = "Instance Directories")
                    folders.forEach { (path, desc) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(path, style = MonoCodeStyle.copy(color = EmeraldBright))
                                Text(desc, style = MaterialTheme.typography.labelSmall, color = LabelMuted)
                            }
                        }
                    }
                }
            }

            GlassCard(
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(title = "Backup & Export")
                    Text(
                        text = "Create a lightweight local snapshot of your active profile configs and mod states before testing new updates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LabelMuted,
                    )
                    Button(
                        onClick = onCreateBackup,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = ObsidianBg,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("create_backup_button"),
                    ) {
                        Icon(imageVector = Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Snapshot", fontWeight = FontWeight.Bold)
                    }
                    state.backupStatusText?.let { status ->
                        ValuePill(text = status)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onOpenModpacks,
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Manage Modpacks & Shaders", color = LabelLight)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsPanel(
    state: LauncherUiState,
    onBack: () -> Unit,
    onUsernameSave: (String) -> Unit,
    onUpdateQuickSettings: ((QuickSettingsState) -> QuickSettingsState) -> Unit,
) {
    BackHandler(onBack = onBack)
    var usernameDraft by remember(state.username) { mutableStateOf(state.username) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        PanelHeaderBar(
            title = "Launcher Settings",
            subtitle = "Account label, fullscreen, haptics & local skin server",
            icon = Icons.Filled.Settings,
            onBack = onBack,
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(title = "Offline Profile Label")
                    OutlinedTextField(
                        value = usernameDraft,
                        onValueChange = { usernameDraft = it },
                        label = { Text("Username (display label)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("username_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldBright,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedTextColor = LabelLight,
                            unfocusedTextColor = LabelLight,
                        ),
                    )
                    Button(
                        onClick = { onUsernameSave(usernameDraft) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = ObsidianBg,
                        ),
                        modifier = Modifier.height(48.dp).testTag("save_username_button"),
                    ) {
                        Text("Save Username", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Note: JavaCraft preserves official ownership & Microsoft auth checks and does not bypass login.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LabelMuted,
                    )
                }
            }

            GlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SectionHeader(title = "Launcher Behavior", badge = "Fullscreen ON")
                    SettingsSwitchRow(
                        label = "LocalSkinServer Preview",
                        desc = "Serve /session/minecraft/profile/ locally off UI thread",
                        checked = state.quickSettings.localSkinServerOnline,
                        onToggle = { v -> onUpdateQuickSettings { it.copy(localSkinServerOnline = v) } },
                    )
                    SettingsSwitchRow(
                        label = "Haptic Button Feedback",
                        desc = "Tactile ticks on launcher & quick controls",
                        checked = state.quickSettings.hapticsEnabled,
                        onToggle = { v -> onUpdateQuickSettings { it.copy(hapticsEnabled = v) } },
                    )
                    SettingsSwitchRow(
                        label = "FPS / RAM / Ping HUD Pill",
                        desc = "Show draggable overlay on screen",
                        checked = state.quickSettings.showHudOverlay,
                        onToggle = { v -> onUpdateQuickSettings { it.copy(showHudOverlay = v) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    desc: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = LabelLight)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = LabelMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = EmeraldPrimary,
            ),
        )
    }
}
