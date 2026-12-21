package com.example.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CursorEntryEntity
import com.example.data.SkinEntryEntity
import com.example.model.JavaCraftPresets
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.LabelLight
import com.example.ui.theme.LabelMuted
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceElevated
import java.io.File

@Composable
fun MultiCursorPanel(
    state: LauncherUiState,
    onBack: () -> Unit,
    onSelectCursor: (CursorEntryEntity) -> Unit,
    onUpdateCursorTuning: (CursorEntryEntity, Float, Float, String) -> Unit,
    onImportCursorPng: (android.net.Uri) -> Unit,
) {
    BackHandler(onBack = onBack)
    val activeCursor = state.cursors.find { it.isActive } ?: state.cursors.firstOrNull()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onImportCursorPng(uri)
    }

    val pulse = rememberInfiniteTransition(label = "cursor_preview_pulse")
    val animScale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "cursor_scale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        PanelHeaderBar(
            title = "Multi-Cursor Manager",
            subtitle = "Custom PNG cursors stored in filesDir/jc_cursors/Custom_N.png",
            icon = Icons.Filled.Mouse,
            onBack = onBack,
            trailing = {
                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = ObsidianBg,
                    ),
                    modifier = Modifier.testTag("import_cursor_button"),
                ) {
                    Icon(imageVector = Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import PNG", fontWeight = FontWeight.Bold)
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Left: Saved Cursor Library
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.cursors, key = { it.id }) { cursor ->
                    Surface(
                        onClick = { onSelectCursor(cursor) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (cursor.isActive) EmeraldSoftBg else ObsidianSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (cursor.isActive) EmeraldBright else ObsidianOutline,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("cursor_item_${cursor.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CursorGlyph(cursor = cursor, sizeDp = 26f, opacity = 1f, animated = false)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cursor.displayName, style = MaterialTheme.typography.titleSmall, color = LabelLight)
                                Text(
                                    text = if (cursor.filePath.isBlank()) "Built-in vector • ${cursor.animationStyle}" else File(cursor.filePath).name,
                                    style = MonoCodeStyle.copy(color = LabelMuted),
                                    maxLines = 1,
                                )
                            }
                            if (cursor.isActive) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Active cursor",
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Right: Live Preview Pad + Size / Opacity / Animation Controls
            GlassCard(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(
                        title = "Cursor Preview & Tuning",
                        badge = activeCursor?.let { "${it.sizeDp.toInt()}dp • ${(it.opacity * 100).toInt()}%" },
                    )

                    // Live obsidian preview pad
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianBg)
                            .border(1.dp, EmeraldBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (activeCursor != null) {
                            val effectiveScale = if (activeCursor.animationStyle == "Emerald Pulse") animScale else 1f
                            Box(modifier = Modifier.scale(effectiveScale)) {
                                CursorGlyph(
                                    cursor = activeCursor,
                                    sizeDp = activeCursor.sizeDp,
                                    opacity = activeCursor.opacity,
                                    animated = activeCursor.animationStyle != "Static",
                                )
                            }
                        }
                    }

                    activeCursor?.let { cursor ->
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Cursor Size", style = MaterialTheme.typography.bodySmall, color = LabelLight)
                                Text("${cursor.sizeDp.toInt()} dp", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                            }
                            Slider(
                                value = cursor.sizeDp,
                                onValueChange = { onUpdateCursorTuning(cursor, it, cursor.opacity, cursor.animationStyle) },
                                valueRange = 18f..48f,
                                colors = SliderDefaults.colors(
                                    thumbColor = EmeraldBright,
                                    activeTrackColor = EmeraldPrimary,
                                ),
                            )
                        }

                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Cursor Opacity", style = MaterialTheme.typography.bodySmall, color = LabelLight)
                                Text("${(cursor.opacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                            }
                            Slider(
                                value = cursor.opacity,
                                onValueChange = { onUpdateCursorTuning(cursor, cursor.sizeDp, it, cursor.animationStyle) },
                                valueRange = 0.3f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = EmeraldBright,
                                    activeTrackColor = EmeraldPrimary,
                                ),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            JavaCraftPresets.cursorAnimations.forEach { anim ->
                                FilterChip(
                                    selected = cursor.animationStyle == anim,
                                    onClick = { onUpdateCursorTuning(cursor, cursor.sizeDp, cursor.opacity, anim) },
                                    label = { Text(anim, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSoftBg,
                                        selectedLabelColor = EmeraldBright,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CursorGlyph(
    cursor: CursorEntryEntity,
    sizeDp: Float,
    opacity: Float,
    animated: Boolean,
) {
    val bmp = remember(cursor.filePath) {
        if (cursor.filePath.isNotBlank() && File(cursor.filePath).exists()) {
            runCatching { BitmapFactory.decodeFile(cursor.filePath)?.asImageBitmap() }.getOrNull()
        } else null
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = cursor.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(sizeDp.dp)
                .alpha(opacity),
        )
    } else {
        Icon(
            imageVector = Icons.Filled.NearMe,
            contentDescription = cursor.displayName,
            tint = if (animated) EmeraldBright else EmeraldPrimary,
            modifier = Modifier
                .size(sizeDp.dp)
                .alpha(opacity),
        )
    }
}

@Composable
fun SkinsAndCapesPanel(
    state: LauncherUiState,
    onBack: () -> Unit,
    onSelectSkin: (SkinEntryEntity) -> Unit,
    onToggleAnimatedCape: (SkinEntryEntity) -> Unit,
    onImportSkinPng: (android.net.Uri) -> Unit,
) {
    BackHandler(onBack = onBack)
    val activeSkin = state.skins.find { it.isActive } ?: state.skins.firstOrNull()

    val skinPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onImportSkinPng(uri)
    }

    val capeGlow = rememberInfiniteTransition(label = "cape_glow")
    val capeAlpha by capeGlow.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "cape_alpha",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        PanelHeaderBar(
            title = "Skin & Cape Library",
            subtitle = "LocalSkinServer (/session/minecraft/profile/) offline preview",
            icon = Icons.Filled.Checkroom,
            onBack = onBack,
            trailing = {
                Button(
                    onClick = {
                        skinPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = ObsidianBg,
                    ),
                    modifier = Modifier.testTag("import_skin_button"),
                ) {
                    Icon(imageVector = Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import Skin", fontWeight = FontWeight.Bold)
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.skins, key = { it.id }) { skin ->
                    Surface(
                        onClick = { onSelectSkin(skin) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (skin.isActive) EmeraldSoftBg else ObsidianSurfaceElevated,
                        border = BorderStroke(1.dp, if (skin.isActive) EmeraldBright else ObsidianOutline),
                        modifier = Modifier.fillMaxWidth().testTag("skin_item_${skin.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SkinHeadAvatar(skin = skin, size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(skin.name, style = MaterialTheme.typography.titleSmall, color = LabelLight)
                                Text(
                                    text = if (skin.animatedCape) "Animated cape ON" else "Static cape",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LabelMuted,
                                )
                            }
                            if (skin.isActive) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Active skin",
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            GlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SectionHeader(
                        title = "Active Preview",
                        badge = if (state.quickSettings.localSkinServerOnline) "LOCAL SERVER OK" else "OFFLINE",
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        SkinHeadAvatar(skin = activeSkin, size = 84.dp)
                        if (activeSkin != null) {
                            val accent = Color(activeSkin.accentHex)
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(84.dp)
                                    .alpha(if (activeSkin.animatedCape) capeAlpha else 0.8f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(accent, ObsidianBg)
                                        )
                                    )
                                    .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("CAPE", style = MaterialTheme.typography.labelSmall, color = LabelLight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    activeSkin?.let { skin ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("Animated Cape Preview", style = MaterialTheme.typography.titleSmall, color = LabelLight)
                                Text("Pulse shimmer on selected cape", style = MaterialTheme.typography.labelSmall, color = LabelMuted)
                            }
                            Switch(
                                checked = skin.animatedCape,
                                onCheckedChange = { onToggleAnimatedCape(skin) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = EmeraldPrimary,
                                ),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "GET /session/minecraft/profile/{uuid}\nauthlib-injector: loopback ready",
                            style = MonoCodeStyle.copy(color = EmeraldBright),
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }
    }
}
