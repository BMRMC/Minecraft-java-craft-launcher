package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import com.example.model.JavaCraftPresets
import com.example.model.PerformanceMode
import com.example.model.QuickSettingsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class JavaCraftRepository(
    private val context: Context,
    private val dao: JavaCraftDao,
) {
    private val prefs = context.getSharedPreferences("javacraft_prefs", Context.MODE_PRIVATE)

    val profiles: Flow<List<VersionProfileEntity>> = dao.observeProfiles()
    val crashReports: Flow<List<CrashReportEntity>> = dao.observeCrashReports()
    val mods: Flow<List<ModEntryEntity>> = dao.observeMods()
    val cursors: Flow<List<CursorEntryEntity>> = dao.observeCursors()
    val skins: Flow<List<SkinEntryEntity>> = dao.observeSkins()

    data class DeviceMemoryStats(
        val totalMemMb: Int,
        val safeMaxRamMb: Int,
        val availMemMb: Int,
    )

    fun computeDeviceSafeMaxRamMb(): DeviceMemoryStats {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        val totalMb = (info.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(2048)
        val availMb = (info.availMem / (1024L * 1024L)).toInt().coerceAtLeast(512)
        val safeMax = (totalMb * 0.70f).toInt().coerceIn(1024, 6144)
        return DeviceMemoryStats(
            totalMemMb = totalMb,
            safeMaxRamMb = (safeMax / 128) * 128,
            availMemMb = availMb,
        )
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val safeMax = computeDeviceSafeMaxRamMb().safeMaxRamMb
        if (dao.countProfiles() == 0) {
            val entities = JavaCraftPresets.allPresets.mapIndexed { index, preset ->
                VersionProfileEntity(
                    versionId = preset.versionId,
                    displayName = preset.displayName,
                    loaderLabel = preset.loaderLabel,
                    renderer = preset.recommendedRenderer,
                    javaVersion = preset.recommendedJava,
                    allocatedRamMb = preset.recommendedRamMb.coerceAtMost(safeMax),
                    resolutionScale = PerformanceMode.BALANCED.resolutionScale,
                    performanceMode = PerformanceMode.BALANCED.name,
                    jvmFlags = JavaCraftPresets.SIMPLIFIED_G1GC_FLAGS,
                    isActive = index == 0,
                )
            }
            dao.insertProfiles(entities)
        }
        if (dao.countMods() == 0) {
            dao.insertMods(
                listOf(
                    ModEntryEntity(name = "Sodium", fileName = "sodium-fabric-0.6.5.jar", category = "Mod", versionTag = "1.21.5", isEnabled = true),
                    ModEntryEntity(name = "Lithium", fileName = "lithium-fabric-0.14.2.jar", category = "Mod", versionTag = "1.21.5", isEnabled = true),
                    ModEntryEntity(name = "Iris Shaders", fileName = "iris-fabric-1.8.0.jar", category = "Mod", versionTag = "1.21.5", isEnabled = true),
                    ModEntryEntity(name = "FerriteCore", fileName = "ferritecore-7.1.0.jar", category = "Mod", versionTag = "1.21.5", isEnabled = true),
                    ModEntryEntity(name = "ImmediatelyFast", fileName = "immediatelyfast-1.3.2.jar", category = "Mod", versionTag = "1.21.5", isEnabled = false),
                    ModEntryEntity(name = "Complementary Unbound", fileName = "ComplementaryUnbound_r5.3.zip", category = "Shader", versionTag = "1.21.5", isEnabled = true),
                    ModEntryEntity(name = "BSL Lite Mali", fileName = "BSL_Lite_v8.2.zip", category = "Shader", versionTag = "1.20.4", isEnabled = false),
                    ModEntryEntity(name = "Faithful 32x", fileName = "Faithful_32x_1.21.zip", category = "Resource Pack", versionTag = "1.21.5", isEnabled = true),
                    ModEntryEntity(name = "Fresh Animations", fileName = "FreshAnimations_v1.9.zip", category = "Resource Pack", versionTag = "1.21.5", isEnabled = false),
                )
            )
        }
        if (dao.countCursors() == 0) {
            dao.insertCursors(
                listOf(
                    CursorEntryEntity(displayName = "Emerald Arrow", filePath = "", sizeDp = 28f, opacity = 1.0f, animationStyle = "Static", isActive = true),
                    CursorEntryEntity(displayName = "Obsidian Crosshair", filePath = "", sizeDp = 26f, opacity = 0.92f, animationStyle = "Emerald Pulse", isActive = false),
                    CursorEntryEntity(displayName = "Neon Diamond", filePath = "", sizeDp = 30f, opacity = 0.95f, animationStyle = "Smooth Drift", isActive = false),
                )
            )
        }
        if (dao.countSkins() == 0) {
            dao.insertSkins(
                listOf(
                    SkinEntryEntity(name = "Emerald Stealth", localUri = "", accentHex = 0xFF34D399, animatedCape = true, isActive = true),
                    SkinEntryEntity(name = "Obsidian Knight", localUri = "", accentHex = 0xFF10B981, animatedCape = true, isActive = false),
                    SkinEntryEntity(name = "Arctic Scout", localUri = "", accentHex = 0xFF38BDF8, animatedCape = false, isActive = false),
                    SkinEntryEntity(name = "Amber Forger", localUri = "", accentHex = 0xFFF59E0B, animatedCape = true, isActive = false),
                )
            )
        }
    }

    fun loadQuickSettings(): QuickSettingsState = QuickSettingsState(
        isSpotifyPlaying = prefs.getBoolean("qs_spotify_playing", false),
        spotifyTrackTitle = prefs.getString("qs_spotify_track", "C418 — Sweden") ?: "C418 — Sweden",
        spotifyArtist = prefs.getString("qs_spotify_artist", "Minecraft Volume Alpha") ?: "Minecraft Volume Alpha",
        showHudOverlay = prefs.getBoolean("qs_show_hud", true),
        hudOffsetX = prefs.getFloat("qs_hud_x", 0f),
        hudOffsetY = prefs.getFloat("qs_hud_y", 0f),
        hapticsEnabled = prefs.getBoolean("qs_haptics", true),
        autoShowMouseOnKeyboard = prefs.getBoolean("qs_auto_mouse_kbd", true),
        gyroEnabled = prefs.getBoolean("qs_gyro_enabled", false),
        gyroSensitivity = prefs.getFloat("qs_gyro_sens", 0.45f),
        activeControlLayout = prefs.getString("qs_control_layout", JavaCraftPresets.controlLayouts.first())
            ?: JavaCraftPresets.controlLayouts.first(),
        localSkinServerOnline = prefs.getBoolean("qs_skin_server", true),
        animatedCapePreview = prefs.getBoolean("qs_animated_cape", true),
        mouseSensitivity = prefs.getFloat("qs_mouse_sens", 0.65f),
    )

    fun saveQuickSettings(state: QuickSettingsState) {
        prefs.edit()
            .putBoolean("qs_spotify_playing", state.isSpotifyPlaying)
            .putString("qs_spotify_track", state.spotifyTrackTitle)
            .putString("qs_spotify_artist", state.spotifyArtist)
            .putBoolean("qs_show_hud", state.showHudOverlay)
            .putFloat("qs_hud_x", state.hudOffsetX)
            .putFloat("qs_hud_y", state.hudOffsetY)
            .putBoolean("qs_haptics", state.hapticsEnabled)
            .putBoolean("qs_auto_mouse_kbd", state.autoShowMouseOnKeyboard)
            .putBoolean("qs_gyro_enabled", state.gyroEnabled)
            .putFloat("qs_gyro_sens", state.gyroSensitivity)
            .putString("qs_control_layout", state.activeControlLayout)
            .putBoolean("qs_skin_server", state.localSkinServerOnline)
            .putBoolean("qs_animated_cape", state.animatedCapePreview)
            .putFloat("qs_mouse_sens", state.mouseSensitivity)
            .apply()
    }

    fun getUsername(): String = prefs.getString("jc_username", "BMR_Player") ?: "BMR_Player"

    fun saveUsername(name: String) {
        prefs.edit().putString("jc_username", name.trim().ifBlank { "BMR_Player" }).apply()
    }

    suspend fun importCustomCursorPng(uri: Uri, existingCount: Int): CursorEntryEntity? =
        withContext(Dispatchers.IO) {
            runCatching {
                val cursorDir = File(context.filesDir, "jc_cursors").apply { mkdirs() }
                val nextIndex = existingCount + 1
                val fileName = "Custom_${nextIndex}.png"
                val destFile = File(cursorDir, fileName)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@runCatching null
                prefs.edit().putString("jc_custom_cursor_file", fileName).apply()
                val entity = CursorEntryEntity(
                    displayName = "Custom $nextIndex",
                    filePath = destFile.absolutePath,
                    sizeDp = 30f,
                    opacity = 1.0f,
                    animationStyle = "Static",
                    isActive = true,
                )
                val insertedId = dao.insertCursor(entity).toInt()
                dao.setActiveCursor(insertedId)
                entity.copy(id = insertedId)
            }.getOrNull()
        }

    suspend fun importCustomSkinPng(uri: Uri, existingCount: Int): SkinEntryEntity? =
        withContext(Dispatchers.IO) {
            runCatching {
                val skinDir = File(context.filesDir, "jc_skins").apply { mkdirs() }
                val nextIndex = existingCount + 1
                val destFile = File(skinDir, "Skin_${nextIndex}.png")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@runCatching null
                val entity = SkinEntryEntity(
                    name = "Imported Skin $nextIndex",
                    localUri = destFile.absolutePath,
                    accentHex = 0xFF34D399,
                    animatedCape = true,
                    isActive = true,
                )
                val insertedId = dao.insertSkin(entity).toInt()
                dao.setActiveSkin(insertedId)
                entity.copy(id = insertedId)
            }.getOrNull()
        }

    suspend fun readTextFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                reader.readText().take(48_000)
            }
        }.getOrNull()
    }

    suspend fun createBackupSnapshotLabel(): String = withContext(Dispatchers.IO) {
        val backupDir = File(context.filesDir, "jc_backups").apply { mkdirs() }
        val fileName = "world_cfg_${System.currentTimeMillis() / 1000}.txt"
        File(backupDir, fileName).writeText("JavaCraft local config snapshot\n")
        fileName
    }

    suspend fun setActiveProfile(versionId: String) = dao.setActiveProfile(versionId)
    suspend fun updateProfile(profile: VersionProfileEntity) = dao.updateProfile(profile)
    suspend fun recordCrashReport(report: CrashReportEntity): Int = dao.insertCrashReport(report).toInt()
    suspend fun markCrashFixApplied(id: Int) = dao.markCrashFixApplied(id)
    suspend fun clearCrashHistory() = dao.clearCrashHistory()
    suspend fun setModEnabled(id: Int, enabled: Boolean) = dao.setModEnabled(id, enabled)
    suspend fun setActiveCursor(id: Int) = dao.setActiveCursor(id)
    suspend fun updateCursorTuning(id: Int, sizeDp: Float, opacity: Float, animation: String) =
        dao.updateCursorTuning(id, sizeDp, opacity, animation)
    suspend fun setActiveSkin(id: Int) = dao.setActiveSkin(id)
    suspend fun setSkinAnimatedCape(id: Int, animated: Boolean) = dao.setSkinAnimatedCape(id, animated)
}
