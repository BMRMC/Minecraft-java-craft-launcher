package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CursorEntryEntity
import com.example.model.JavaCraftPresets
import com.example.model.PerformanceMode
import com.example.model.QuickSettingsState
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.LabelLight
import com.example.ui.theme.LabelMuted
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDrawerBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SpotifyGreen

/**
 * In-Game Quick Settings Side Drawer.
 * Preserves:
 * - SPOTIFY MUSIC controls at the VERY TOP
 * - #34D399 section headers: DISPLAY & PERFORMANCE, MOUSE & CURSOR, CONTROLS & GYRO
 * - Pill value badges and auto-save on close
 */
@Composable
fun QuickSettingsSideDrawer(
    visible: Boolean,
    state: LauncherUiState,
    onClose: () -> Unit,
    onUpdateQuickSettings: ((QuickSettingsState) -> QuickSettingsState) -> Unit,
    onSpotifySkip: (Boolean) -> Unit,
    onSelectPerformanceMode: (PerformanceMode) -> Unit,
    onResolutionScaleChange: (Int) -> Unit,
    onSelectCursor: (CursorEntryEntity) -> Unit,
) {
    if (visible) {
        BackHandler(onBack = onClose)
    }

    val qs = state.quickSettings
    val activeProfile = state.activeProfile
    val currentScale = activeProfile?.resolutionScale ?: 80

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose,
                    ),
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            Surface(
                modifier = Modifier
                    .width(340.dp)
                    .fillMaxHeight()
                    .border(width = 1.dp, color = EmeraldBright.copy(alpha = 0.45f)),
                color = ObsidianDrawerBg.copy(alpha = 0.96f),
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    // Drawer header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Quick Settings",
                                style = MaterialTheme.typography.titleMedium,
                                color = LabelLight,
                            )
                            Text(
                                text = "Auto-saved on close",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldBright,
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_quick_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Quick Settings",
                                tint = LabelLight,
                            )
                        }
                    }

                    HorizontalDivider(color = ObsidianOutline, modifier = Modifier.padding(vertical = 6.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // 1. SPOTIFY MUSIC — PINNED AT THE VERY TOP
                        SectionHeader(
                            title = "SPOTIFY MUSIC",
                            badge = if (qs.isSpotifyPlaying) "PLAYING" else "PAUSED",
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SpotifyGreen.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = "Spotify track",
                                        tint = SpotifyGreen,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qs.spotifyTrackTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LabelLight,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = qs.spotifyArtist,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LabelMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(
                                    onClick = { onSpotifySkip(false) },
                                    modifier = Modifier.testTag("spotify_prev_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipPrevious,
                                        contentDescription = "Previous track",
                                        tint = LabelLight,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Surface(
                                    onClick = {
                                        onUpdateQuickSettings { it.copy(isSpotifyPlaying = !it.isSpotifyPlaying) }
                                    },
                                    shape = CircleShape,
                                    color = SpotifyGreen,
                                    modifier = Modifier.testTag("spotify_play_pause_button"),
                                ) {
                                    Icon(
                                        imageVector = if (qs.isSpotifyPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (qs.isSpotifyPlaying) "Pause" else "Play",
                                        tint = ObsidianBg,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(20.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { onSpotifySkip(true) },
                                    modifier = Modifier.testTag("spotify_next_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipNext,
                                        contentDescription = "Next track",
                                        tint = LabelLight,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        // 2. DISPLAY & PERFORMANCE
                        SectionHeader(
                            title = "DISPLAY & PERFORMANCE",
                            badge = "${currentScale}% scale",
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PerformanceMode.entries.forEach { mode ->
                                val selected = activeProfile?.performanceMode == mode.name
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectPerformanceMode(mode) },
                                    label = {
                                        Text(
                                            text = when (mode) {
                                                PerformanceMode.BATTERY_SAVER -> "Battery"
                                                PerformanceMode.BALANCED -> "Balanced"
                                                PerformanceMode.MAX_FPS -> "Max FPS"
                                            },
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

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Resolution Scale", style = MaterialTheme.typography.bodySmall, color = LabelLight)
                                ValuePill(text = "$currentScale%")
                            }
                            Slider(
                                value = currentScale.toFloat(),
                                onValueChange = { onResolutionScaleChange(it.toInt()) },
                                valueRange = 50f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = EmeraldBright,
                                    activeTrackColor = EmeraldPrimary,
                                    inactiveTrackColor = ObsidianOutline,
                                ),
                            )
                        }

                        QuickToggleRow(
                            title = "FPS / RAM / Ping HUD Pill",
                            subtitle = "Draggable overlay on screen",
                            checked = qs.showHudOverlay,
                            onCheckedChange = { checked ->
                                onUpdateQuickSettings { it.copy(showHudOverlay = checked) }
                            },
                        )

                        // 3. MOUSE & CURSOR
                        SectionHeader(
                            title = "MOUSE & CURSOR",
                            badge = "${(qs.mouseSensitivity * 100).toInt()}%",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            state.cursors.forEach { cursor ->
                                FilterChip(
                                    selected = cursor.isActive,
                                    onClick = { onSelectCursor(cursor) },
                                    label = {
                                        Text(cursor.displayName, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSoftBg,
                                        selectedLabelColor = EmeraldBright,
                                    ),
                                )
                            }
                        }
                        Slider(
                            value = qs.mouseSensitivity,
                            onValueChange = { v -> onUpdateQuickSettings { it.copy(mouseSensitivity = v) } },
                            valueRange = 0.2f..1.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldBright,
                                activeTrackColor = EmeraldPrimary,
                                inactiveTrackColor = ObsidianOutline,
                            ),
                        )
                        QuickToggleRow(
                            title = "Show cursor with keyboard",
                            subtitle = "ensureMouseVisibleIfKeyboardOpen()",
                            checked = qs.autoShowMouseOnKeyboard,
                            onCheckedChange = { checked ->
                                onUpdateQuickSettings { it.copy(autoShowMouseOnKeyboard = checked) }
                            },
                        )

                        // 4. CONTROLS & GYRO
                        SectionHeader(
                            title = "CONTROLS & GYRO",
                            badge = if (qs.gyroEnabled) "${(qs.gyroSensitivity * 100).toInt()}%" else "GYRO OFF",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            JavaCraftPresets.controlLayouts.forEach { layout ->
                                FilterChip(
                                    selected = qs.activeControlLayout == layout,
                                    onClick = {
                                        onUpdateQuickSettings { it.copy(activeControlLayout = layout) }
                                    },
                                    label = {
                                        Text(layout, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSoftBg,
                                        selectedLabelColor = EmeraldBright,
                                    ),
                                )
                            }
                        }
                        QuickToggleRow(
                            title = "Button Haptic Feedback",
                            subtitle = "Tactile ticks on touch controls",
                            checked = qs.hapticsEnabled,
                            onCheckedChange = { checked ->
                                onUpdateQuickSettings { it.copy(hapticsEnabled = checked) }
                            },
                        )
                        QuickToggleRow(
                            title = "Gyro Aiming",
                            subtitle = "Tune sensitivity below",
                            checked = qs.gyroEnabled,
                            onCheckedChange = { checked ->
                                onUpdateQuickSettings { it.copy(gyroEnabled = checked) }
                            },
                        )
                        if (qs.gyroEnabled) {
                            Slider(
                                value = qs.gyroSensitivity,
                                onValueChange = { v -> onUpdateQuickSettings { it.copy(gyroSensitivity = v) } },
                                valueRange = 0.1f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = EmeraldBright,
                                    activeTrackColor = EmeraldPrimary,
                                    inactiveTrackColor = ObsidianOutline,
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = LabelLight, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = LabelMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = EmeraldPrimary,
                uncheckedThumbColor = LabelMuted,
                uncheckedTrackColor = ObsidianBg,
                uncheckedBorderColor = ObsidianOutline,
            ),
        )
    }
}
