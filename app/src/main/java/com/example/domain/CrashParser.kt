package com.example.domain

import com.example.model.CrashAnalysisResult
import com.example.model.CrashCategory
import com.example.model.CrashFixAction
import com.example.model.CrashSeverity

object CrashParser {

    const val TERMUX_LINE_180_CHECK_CMD =
        "nl -ba app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/MainActivity.java | sed -n '165,195p'"

    const val TERMUX_CHECK_PROGRESS_LAYOUT_CMD =
        "grep -n 'progress_layout' app_pojavlauncher/src/main/res/layout-land/activity_pojav_launcher.xml"

    data class DiagnosticSample(
        val id: String,
        val label: String,
        val exitCode: Int,
        val logText: String,
    )

    val diagnosticSamples = listOf(
        DiagnosticSample(
            id = "mali_gl4es",
            label = "Mali Buffer Crash (1.21.5)",
            exitCode = 1,
            logText = """
                [14:12:03] [Render thread/INFO]: Starting Minecraft 1.21.5 on ARM Mali-G57 MC2
                [14:12:04] [Render thread/INFO]: Renderer: opengles2 (gl4es)
                [14:12:06] [Render thread/ERROR]: GL Error: INVALID_OPERATION in glMapBufferRange
                java.lang.IllegalStateException: Can't map buffer! (handle=14, usage=0x88E4)
                    at net.minecraft.class_9801.method_60824(BufferBuilder.java:142)
                    at net.minecraft.class_310.method_1523(MinecraftClient.java:1291)
                Game exited with code 1
            """.trimIndent(),
        ),
        DiagnosticSample(
            id = "oom_heap",
            label = "Out Of Memory (OOM)",
            exitCode = 137,
            logText = """
                [15:01:22] [Server thread/INFO]: Loading chunks around spawn...
                [15:01:28] [Render thread/FATAL]: Uncaught exception in thread "Render thread"
                java.lang.OutOfMemoryError: Java heap space
                    at java.base/java.util.Arrays.copyOf(Arrays.java:3512)
                Allocated: 4096 MB / Device total: 5600 MB
                Process terminated (exit code 137 - SIGKILL / Low Memory Killer)
            """.trimIndent(),
        ),
        DiagnosticSample(
            id = "missing_mod",
            label = "Missing Fabric Mod Dep",
            exitCode = 1,
            logText = """
                [16:40:10] [main/INFO]: Loading Minecraft 1.21.5 with Fabric Loader 0.16.9
                [16:40:11] [main/ERROR]: Incompatible mods found!
                net.fabricmc.loader.impl.FormattedException: Some of your mods are incompatible with the game or each other!
                 - Mod 'Iris' (iris) 1.8.0 requires version 0.6.0 or later of mod 'sodium', which is missing!
                Game exited with code 1
            """.trimIndent(),
        ),
        DiagnosticSample(
            id = "java_mismatch",
            label = "Java Version Mismatch",
            exitCode = 1,
            logText = """
                [18:05:44] [main/INFO]: Using runtime jre17
                Exception in thread "main" java.lang.UnsupportedClassVersionError:
                    net/minecraft/client/main/Main has been compiled by a more recent version of the Java Runtime (class file version 65.0),
                    this version of the Java Runtime only recognizes class file versions up to 61.0
                Game exited with code 1
            """.trimIndent(),
        ),
        DiagnosticSample(
            id = "progress_npe",
            label = "Startup progress_layout NPE",
            exitCode = -1,
            logText = """
                FATAL EXCEPTION: main
                java.lang.NullPointerException: Attempt to invoke virtual method
                    'void com.kdt.mcgui.ProgressLayout.setProgress(int)' on a null object reference
                    at net.kdt.pojavlaunch.MainActivity.onCreate(MainActivity.java:180)
                Check layout-land/activity_pojav_launcher.xml for @+id/progress_layout
            """.trimIndent(),
        ),
    )

    fun analyze(rawLog: String, exitCode: Int = 1): CrashAnalysisResult {
        val text = rawLog.trim()
        if (text.isEmpty()) {
            return CrashAnalysisResult(
                category = CrashCategory.UNKNOWN,
                severity = CrashSeverity.INFO,
                title = "No log content loaded",
                explanation = "Import a latestlog.txt file, paste crash output, or load one of the diagnostic test samples below.",
                matchedExcerpt = "(empty log buffer)",
                recommendedFix = CrashFixAction.NONE,
                exitCode = exitCode,
            )
        }

        val lines = text.lines()

        // 1. Mali GPU / gl4es buffer mapping crash on 1.21.5+
        if (text.contains("Can't map buffer", ignoreCase = true) ||
            text.contains("glMapBufferRange", ignoreCase = true) ||
            (text.contains("opengles2", ignoreCase = true) && text.contains("1.21.5", ignoreCase = true))
        ) {
            val excerpt = findBestExcerpt(lines, listOf("Can't map buffer", "glMapBufferRange", "opengles2"))
            return CrashAnalysisResult(
                category = CrashCategory.RENDERER_MALI,
                severity = CrashSeverity.CRITICAL,
                title = "Incompatible Renderer for Mali-G57",
                explanation = "Minecraft 1.21.5+ crashes on ARM Mali GPUs under legacy opengles2 (gl4es) during buffer mapping. Switch the active profile renderer to opengles3_ltw (or vulkan_zink fallback).",
                matchedExcerpt = excerpt,
                recommendedFix = CrashFixAction.SWITCH_TO_LTW,
                suggestedRenderer = "opengles3_ltw",
                exitCode = exitCode,
            )
        }

        // 2. Startup NullPointerException / missing progress_layout
        if (text.contains("progress_layout", ignoreCase = true) ||
            (text.contains("ProgressLayout", ignoreCase = true) && text.contains("NullPointerException", ignoreCase = true))
        ) {
            val excerpt = findBestExcerpt(lines, listOf("ProgressLayout", "progress_layout", "NullPointerException"))
            return CrashAnalysisResult(
                category = CrashCategory.LAYOUT_NPE,
                severity = CrashSeverity.CRITICAL,
                title = "Startup NPE: Missing progress_layout",
                explanation = "MainActivity threw a NullPointerException because ProgressLayout (@+id/progress_layout) is missing from layout-land/activity_pojav_launcher.xml or initialized inside a bad try/catch block near line 180.",
                matchedExcerpt = excerpt,
                recommendedFix = CrashFixAction.INSPECT_LINE_180,
                exitCode = exitCode,
            )
        }

        // 3. Java syntax / stray closing brace in MainActivity.java
        if (text.contains("reached end of file while parsing", ignoreCase = true) ||
            text.contains("MainActivity.java:180", ignoreCase = true) ||
            (text.contains("error:", ignoreCase = true) && text.contains("'}'", ignoreCase = true))
        ) {
            val excerpt = findBestExcerpt(lines, listOf("MainActivity.java", "reached end of file", "'}'", "error:"))
            return CrashAnalysisResult(
                category = CrashCategory.SYNTAX_BRACE,
                severity = CrashSeverity.CRITICAL,
                title = "MainActivity.java Brace Check Required",
                explanation = "Compiler or runtime output flags a stray closing brace or block mismatch around line 180 in MainActivity.java. Inspect lines 165–195 in Termux before pushing to GitHub Actions.",
                matchedExcerpt = excerpt,
                recommendedFix = CrashFixAction.INSPECT_LINE_180,
                exitCode = exitCode,
            )
        }

        // 4. OutOfMemoryError / SIGKILL 137
        if (text.contains("OutOfMemoryError", ignoreCase = true) ||
            text.contains("Java heap space", ignoreCase = true) ||
            exitCode == 137 ||
            text.contains("Low Memory Killer", ignoreCase = true)
        ) {
            val excerpt = findBestExcerpt(lines, listOf("OutOfMemoryError", "Java heap space", "Allocated:", "137"))
            return CrashAnalysisResult(
                category = CrashCategory.OUT_OF_MEMORY,
                severity = CrashSeverity.CRITICAL,
                title = "Memory Limit Exceeded (OOM / LMK)",
                explanation = "JVM heap allocation exceeded safe headroom for your device. Clamp RAM to the safe <= 70% totalMem cap and apply simplified G1GC flags (-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=50).",
                matchedExcerpt = excerpt,
                recommendedFix = CrashFixAction.CLAMP_RAM_SAFE,
                exitCode = exitCode,
            )
        }

        // 5. Missing Mod Dependency (Fabric / Forge)
        if (text.contains("Incompatible mods found", ignoreCase = true) ||
            text.contains("requires version", ignoreCase = true) ||
            text.contains("ModResolutionException", ignoreCase = true) ||
            text.contains("MissingModsException", ignoreCase = true)
        ) {
            val excerpt = findBestExcerpt(lines, listOf("requires version", "Incompatible mods", "missing!", "ModResolutionException"))
            return CrashAnalysisResult(
                category = CrashCategory.MISSING_MOD_DEP,
                severity = CrashSeverity.WARNING,
                title = "Missing or Incompatible Mod Dependency",
                explanation = "Fabric or Forge stopped loading because a required library mod is missing or outdated. Open Modpacks Manager to disable the conflicting .jar safely without deleting it.",
                matchedExcerpt = excerpt,
                recommendedFix = CrashFixAction.OPEN_MODPACKS,
                exitCode = exitCode,
            )
        }

        // 6. Java UnsupportedClassVersionError
        if (text.contains("UnsupportedClassVersionError", ignoreCase = true) ||
            text.contains("class file version 65.0", ignoreCase = true) ||
            text.contains("class file version 61.0", ignoreCase = true)
        ) {
            val needsJava21 = text.contains("65.0")
            val targetJava = if (needsJava21) "Java 21 (jre21)" else "Java 17 (jre17)"
            val excerpt = findBestExcerpt(lines, listOf("UnsupportedClassVersionError", "class file version"))
            return CrashAnalysisResult(
                category = CrashCategory.JAVA_MISMATCH,
                severity = CrashSeverity.WARNING,
                title = "Java Runtime Version Mismatch",
                explanation = "This Minecraft version requires $targetJava, which is newer than the active runtime. Tap below to update the active profile automatically.",
                matchedExcerpt = excerpt,
                recommendedFix = CrashFixAction.SWITCH_JAVA_VERSION,
                targetJavaVersion = targetJava,
                exitCode = exitCode,
            )
        }

        // 7. Generic vulkan/zink issue
        if (text.contains("VK_ERROR", ignoreCase = true) || text.contains("zink", ignoreCase = true)) {
            val excerpt = findBestExcerpt(lines, listOf("VK_ERROR", "zink"))
            return CrashAnalysisResult(
                category = CrashCategory.RENDERER_MALI,
                severity = CrashSeverity.WARNING,
                title = "Vulkan / Zink Driver Fault",
                explanation = "Vulkan driver returned an error on Mali-G57. Switching to opengles3_ltw usually restores stability on Android API 37.",
                matchedExcerpt = excerpt,
                recommendedFix = CrashFixAction.SWITCH_TO_LTW,
                suggestedRenderer = "opengles3_ltw",
                exitCode = exitCode,
            )
        }

        // 8. Unclassified fallback
        val fallbackLine = lines.firstOrNull {
            it.contains("ERROR", true) || it.contains("FATAL", true) || it.contains("Exception", true)
        } ?: lines.take(3).joinToString("\n")
        return CrashAnalysisResult(
            category = CrashCategory.UNKNOWN,
            severity = CrashSeverity.WARNING,
            title = "Unrecognized Crash Signature",
            explanation = "No exact PojavLauncher rule matched this log excerpt (exit code $exitCode). Try reviewing the highlighted lines or switching to vulkan_zink if it crashed while rendering.",
            matchedExcerpt = fallbackLine.take(260),
            recommendedFix = CrashFixAction.SWITCH_TO_ZINK,
            suggestedRenderer = "vulkan_zink",
            exitCode = exitCode,
        )
    }

    private fun findBestExcerpt(lines: List<String>, keywords: List<String>): String {
        val index = lines.indexOfFirst { line -> keywords.any { kw -> line.contains(kw, ignoreCase = true) } }
        if (index == -1) return lines.take(3).joinToString("\n").take(260)
        val start = (index - 1).coerceAtLeast(0)
        val end = (index + 2).coerceAtMost(lines.lastIndex)
        return lines.subList(start, end + 1).joinToString("\n").take(320)
    }
}
