package com.example.model

enum class LauncherPanel {
    HOME,
    CRASH_ANALYZER,
    EDIT_PROFILE,
    MODPACKS,
    GAME_FILES,
    MOUSE_CURSORS,
    SKINS_CAPES,
    SETTINGS,
}

enum class PerformanceMode(
    val label: String,
    val resolutionScale: Int,
    val jvmFlags: String,
    val description: String,
) {
    BATTERY_SAVER(
        label = "Battery Saver",
        resolutionScale = 65,
        jvmFlags = "-XX:+UseG1GC -XX:MaxGCPauseMillis=80 -XX:G1HeapRegionSize=16M",
        description = "Lower render scale & relaxed GC for cool thermals.",
    ),
    BALANCED(
        label = "Balanced",
        resolutionScale = 80,
        jvmFlags = "-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=50",
        description = "Simplified G1GC flags tuned for SM-A075F stability.",
    ),
    MAX_FPS(
        label = "Max FPS",
        resolutionScale = 100,
        jvmFlags = "-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=35 -XX:+UnlockExperimentalVMOptions",
        description = "Native 100% scale with aggressive frame pacing.",
    ),
}

enum class CrashCategory(val badgeLabel: String) {
    RENDERER_MALI("MALI RENDERER"),
    OUT_OF_MEMORY("OUT OF MEMORY"),
    MISSING_MOD_DEP("MOD DEPENDENCY"),
    JAVA_MISMATCH("JAVA VERSION"),
    LAYOUT_NPE("STARTUP NPE"),
    SYNTAX_BRACE("JAVA BRACE"),
    UNKNOWN("UNCLASSIFIED"),
}

enum class CrashSeverity {
    CRITICAL,
    WARNING,
    INFO,
}

enum class CrashFixAction(val buttonLabel: String) {
    SWITCH_TO_LTW("Switch to opengles3_ltw"),
    SWITCH_TO_ZINK("Fallback to vulkan_zink"),
    CLAMP_RAM_SAFE("Clamp RAM & Safe G1GC"),
    OPEN_MODPACKS("Open Modpacks Manager"),
    SWITCH_JAVA_VERSION("Apply Recommended Java"),
    INSPECT_LINE_180("Copy Line 180 Check"),
    NONE("No Auto-Fix Available"),
}

data class CrashAnalysisResult(
    val category: CrashCategory,
    val severity: CrashSeverity,
    val title: String,
    val explanation: String,
    val matchedExcerpt: String,
    val recommendedFix: CrashFixAction,
    val targetJavaVersion: String? = null,
    val exitCode: Int = 1,
    val suggestedRenderer: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
)

data class VersionPreset(
    val versionId: String,
    val displayName: String,
    val loaderLabel: String,
    val recommendedRenderer: String,
    val recommendedJava: String,
    val recommendedRamMb: Int,
    val requiresLtwOnMali: Boolean,
)

object JavaCraftPresets {
    const val SIMPLIFIED_G1GC_FLAGS =
        "-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=50"

    val supportedRenderers = listOf(
        "opengles3_ltw",
        "vulkan_zink",
        "opengles2",
        "opengles3_virgl",
    )

    val supportedJavaVersions = listOf(
        "Java 8 (jre8)",
        "Java 17 (jre17)",
        "Java 21 (jre21)",
    )

    val controlLayouts = listOf(
        "JavaCraft Default (Landscape)",
        "PvP Thumb Claw",
        "Minimal Touch + Mouse",
        "Gamepad Hybrid",
    )

    val cursorAnimations = listOf("Static", "Emerald Pulse", "Smooth Drift")

    val allPresets = listOf(
        VersionPreset("1.21.5", "Minecraft 1.21.5", "Fabric", "opengles3_ltw", "Java 21 (jre21)", 2560, true),
        VersionPreset("1.21.4", "Minecraft 1.21.4", "Fabric", "opengles3_ltw", "Java 21 (jre21)", 2304, true),
        VersionPreset("1.20.4", "Minecraft 1.20.4", "Fabric", "opengles3_ltw", "Java 17 (jre17)", 2048, false),
        VersionPreset("1.16.5", "Minecraft 1.16.5", "Forge", "opengles2", "Java 8 (jre8)", 1792, false),
        VersionPreset("1.12.2", "Minecraft 1.12.2", "Forge", "opengles2", "Java 8 (jre8)", 1536, false),
        VersionPreset("1.8.9", "Minecraft 1.8.9", "Vanilla", "opengles2", "Java 8 (jre8)", 1280, false),
    )

    fun presetForVersion(versionId: String): VersionPreset =
        allPresets.find { it.versionId == versionId } ?: allPresets.first()

    fun isModernMaliSensitive(versionId: String): Boolean {
        val parts = versionId.split(".").mapNotNull { it.toIntOrNull() }
        if (parts.size < 2) return false
        val major = parts[0]
        val minor = parts[1]
        val patch = parts.getOrNull(2) ?: 0
        return major > 1 || minor >= 22 || (minor == 21 && patch >= 5)
    }
}

data class QuickSettingsState(
    val isSpotifyPlaying: Boolean = false,
    val spotifyTrackTitle: String = "C418 — Sweden",
    val spotifyArtist: String = "Minecraft Volume Alpha",
    val showHudOverlay: Boolean = true,
    val hudOffsetX: Float = 0f,
    val hudOffsetY: Float = 0f,
    val simulatedFps: Int = 58,
    val simulatedPingMs: Int = 42,
    val hapticsEnabled: Boolean = true,
    val autoShowMouseOnKeyboard: Boolean = true,
    val gyroEnabled: Boolean = false,
    val gyroSensitivity: Float = 0.45f,
    val activeControlLayout: String = JavaCraftPresets.controlLayouts.first(),
    val localSkinServerOnline: Boolean = true,
    val animatedCapePreview: Boolean = true,
    val mouseSensitivity: Float = 0.65f,
)
