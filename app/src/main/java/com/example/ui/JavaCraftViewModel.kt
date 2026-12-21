package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CrashReportEntity
import com.example.data.CursorEntryEntity
import com.example.data.JavaCraftDatabase
import com.example.data.JavaCraftRepository
import com.example.data.ModEntryEntity
import com.example.data.SkinEntryEntity
import com.example.data.VersionProfileEntity
import com.example.domain.CrashParser
import com.example.model.CrashAnalysisResult
import com.example.model.CrashFixAction
import com.example.model.JavaCraftPresets
import com.example.model.LauncherPanel
import com.example.model.PerformanceMode
import com.example.model.QuickSettingsState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val activePanel: LauncherPanel = LauncherPanel.HOME,
    val isQuickSettingsOpen: Boolean = false,
    val username: String = "BMR_Player",
    val memoryStats: JavaCraftRepository.DeviceMemoryStats =
        JavaCraftRepository.DeviceMemoryStats(4096, 2816, 1800),
    val profiles: List<VersionProfileEntity> = emptyList(),
    val activeProfile: VersionProfileEntity? = null,
    val crashReports: List<CrashReportEntity> = emptyList(),
    val mods: List<ModEntryEntity> = emptyList(),
    val cursors: List<CursorEntryEntity> = emptyList(),
    val skins: List<SkinEntryEntity> = emptyList(),
    val quickSettings: QuickSettingsState = QuickSettingsState(),
    val crashLogInput: String = "",
    val crashExitCode: Int = 1,
    val lastAnalysis: CrashAnalysisResult? = null,
    val lastReportId: Int? = null,
    val backupStatusText: String? = null,
    val showPreFlightWarning: Boolean = false,
    val preFlightMessage: String = "",
)

sealed class UiEvent {
    data class Toast(val message: String) : UiEvent()
    data class CopyToClipboard(val label: String, val text: String) : UiEvent()
}

class JavaCraftViewModel(application: Application) : AndroidViewModel(application) {
    private val db = JavaCraftDatabase.getInstance(application)
    private val repo = JavaCraftRepository(application, db.dao())

    private val _panel = MutableStateFlow(LauncherPanel.HOME)
    private val _quickSettingsOpen = MutableStateFlow(false)
    private val _username = MutableStateFlow(repo.getUsername())
    private val _quickSettings = MutableStateFlow(repo.loadQuickSettings())
    private val _crashLogInput = MutableStateFlow(CrashParser.diagnosticSamples.first().logText)
    private val _crashExitCode = MutableStateFlow(1)
    private val _lastAnalysis = MutableStateFlow<CrashAnalysisResult?>(null)
    private val _lastReportId = MutableStateFlow<Int?>(null)
    private val _backupStatus = MutableStateFlow<String?>(null)
    private val _preFlightWarning = MutableStateFlow(Pair(false, ""))

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val spotifyTracks = listOf(
        "C418 — Sweden" to "Minecraft Volume Alpha",
        "C418 — Wet Hands" to "Minecraft Volume Alpha",
        "Lena Raine — Pigstep" to "Nether Update OST",
        "C418 — Haggstrom" to "Minecraft Volume Alpha",
    )
    private var trackIdx = 0

    private val coreDataFlow = combine(
        repo.profiles,
        repo.crashReports,
        repo.mods,
        repo.cursors,
        repo.skins,
    ) { profiles, crashes, mods, cursors, skins ->
        CoreDataBundle(profiles, crashes, mods, cursors, skins)
    }

    private val uiFlagsFlow = combine(
        _panel,
        _quickSettingsOpen,
        _username,
        _quickSettings,
        _backupStatus,
    ) { panel, qsOpen, user, qs, backup ->
        UiFlagsBundle(panel, qsOpen, user, qs, backup)
    }

    private val crashFlow = combine(
        _crashLogInput,
        _crashExitCode,
        _lastAnalysis,
        _lastReportId,
        _preFlightWarning,
    ) { log, code, analysis, reportId, preFlight ->
        CrashUiBundle(log, code, analysis, reportId, preFlight)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        coreDataFlow,
        uiFlagsFlow,
        crashFlow,
    ) { data, flags, crash ->
        val memStats = repo.computeDeviceSafeMaxRamMb()
        LauncherUiState(
            activePanel = flags.panel,
            isQuickSettingsOpen = flags.qsOpen,
            username = flags.user,
            memoryStats = memStats,
            profiles = data.profiles,
            activeProfile = data.profiles.find { it.isActive } ?: data.profiles.firstOrNull(),
            crashReports = data.crashes,
            mods = data.mods,
            cursors = data.cursors,
            skins = data.skins,
            quickSettings = flags.qs,
            crashLogInput = crash.log,
            crashExitCode = crash.code,
            lastAnalysis = crash.analysis,
            lastReportId = crash.reportId,
            backupStatusText = flags.backup,
            showPreFlightWarning = crash.preFlight.first,
            preFlightMessage = crash.preFlight.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState(memoryStats = repo.computeDeviceSafeMaxRamMb()),
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            // Run an initial analysis on the default diagnostic sample so the analyzer card is ready
            val initial = CrashParser.analyze(_crashLogInput.value, 1)
            _lastAnalysis.value = initial
        }
    }

    fun openPanel(panel: LauncherPanel) {
        _quickSettingsOpen.value = false
        _panel.value = panel
    }

    fun navigateHome() {
        _panel.value = LauncherPanel.HOME
    }

    fun toggleQuickSettings(open: Boolean) {
        if (!open && _quickSettingsOpen.value) {
            // Auto-save when closing Quick Settings side drawer
            repo.saveQuickSettings(_quickSettings.value)
        }
        _quickSettingsOpen.value = open
    }

    fun selectProfile(versionId: String) {
        viewModelScope.launch {
            repo.setActiveProfile(versionId)
            val preset = JavaCraftPresets.presetForVersion(versionId)
            _events.emit(UiEvent.Toast("Selected ${preset.displayName} (${preset.recommendedRenderer})"))
        }
    }

    fun updateUsername(name: String) {
        val cleaned = name.trim().ifBlank { "BMR_Player" }
        _username.value = cleaned
        repo.saveUsername(cleaned)
    }

    fun updateActiveProfile(transform: (VersionProfileEntity) -> VersionProfileEntity) {
        val current = uiState.value.activeProfile ?: return
        val safeMax = uiState.value.memoryStats.safeMaxRamMb
        val updated = transform(current).let {
            it.copy(allocatedRamMb = it.allocatedRamMb.coerceIn(512, safeMax))
        }
        viewModelScope.launch {
            repo.updateProfile(updated)
        }
    }

    fun applyPerformanceMode(mode: PerformanceMode) {
        updateActiveProfile {
            it.copy(
                performanceMode = mode.name,
                resolutionScale = mode.resolutionScale,
                jvmFlags = mode.jvmFlags,
            )
        }
        viewModelScope.launch { _events.emit(UiEvent.Toast("Applied ${mode.label} profile")) }
    }

    fun applyRecommendedPreset(versionId: String) {
        val preset = JavaCraftPresets.presetForVersion(versionId)
        val safeMax = uiState.value.memoryStats.safeMaxRamMb
        updateActiveProfile {
            it.copy(
                renderer = preset.recommendedRenderer,
                javaVersion = preset.recommendedJava,
                allocatedRamMb = preset.recommendedRamMb.coerceAtMost(safeMax),
                jvmFlags = JavaCraftPresets.SIMPLIFIED_G1GC_FLAGS,
            )
        }
        viewModelScope.launch { _events.emit(UiEvent.Toast("Applied recommended Mali-safe preset")) }
    }

    fun onPlayPressed() {
        val profile = uiState.value.activeProfile ?: return
        if (JavaCraftPresets.isModernMaliSensitive(profile.versionId) && profile.renderer == "opengles2") {
            _preFlightWarning.value = Pair(
                true,
                "${profile.displayName} often crashes on ARM Mali-G57 with opengles2 (gl4es). Auto-switch to opengles3_ltw before launch?",
            )
        } else {
            viewModelScope.launch {
                _events.emit(
                    UiEvent.Toast(
                        "Pre-flight OK • ${profile.versionId} | ${profile.renderer} | ${profile.allocatedRamMb} MB"
                    )
                )
            }
        }
    }

    fun dismissPreFlightWarning() {
        _preFlightWarning.value = Pair(false, "")
    }

    fun confirmAutoSwitchAndPlay() {
        updateActiveProfile { it.copy(renderer = "opengles3_ltw") }
        _preFlightWarning.value = Pair(false, "")
        viewModelScope.launch {
            _events.emit(UiEvent.Toast("Switched to opengles3_ltw — Mali buffer crash avoided!"))
        }
    }

    fun simulateCrashFromPreFlight() {
        _preFlightWarning.value = Pair(false, "")
        val sample = CrashParser.diagnosticSamples.first()
        loadDiagnosticSample(sample)
        openPanel(LauncherPanel.CRASH_ANALYZER)
    }

    // ---- Smart Crash Analyzer ----
    fun updateCrashLogInput(text: String) {
        _crashLogInput.value = text
    }

    fun loadDiagnosticSample(sample: CrashParser.DiagnosticSample) {
        _crashLogInput.value = sample.logText
        _crashExitCode.value = sample.exitCode
        analyzeCurrentLog(saveToHistory = true)
    }

    fun importLogFile(uri: Uri) {
        viewModelScope.launch {
            val content = repo.readTextFromUri(uri)
            if (content.isNullOrBlank()) {
                _events.emit(UiEvent.Toast("Could not read selected log file"))
                return@launch
            }
            _crashLogInput.value = content
            _crashExitCode.value = 1
            analyzeCurrentLog(saveToHistory = true)
            _events.emit(UiEvent.Toast("Imported log (${content.lines().size} lines)"))
        }
    }

    fun analyzeCurrentLog(saveToHistory: Boolean = true) {
        val result = CrashParser.analyze(_crashLogInput.value, _crashExitCode.value)
        _lastAnalysis.value = result
        if (saveToHistory && _crashLogInput.value.isNotBlank()) {
            viewModelScope.launch {
                val activeVersion = uiState.value.activeProfile?.versionId ?: "1.21.5"
                val id = repo.recordCrashReport(
                    CrashReportEntity(
                        timestamp = result.timestamp,
                        versionId = activeVersion,
                        exitCode = result.exitCode,
                        category = result.category.badgeLabel,
                        severity = result.severity.name,
                        title = result.title,
                        matchedExcerpt = result.matchedExcerpt,
                        fixLabel = result.recommendedFix.buttonLabel,
                        fixApplied = false,
                    )
                )
                _lastReportId.value = id
            }
        }
    }

    fun applyCrashFix(action: CrashFixAction, result: CrashAnalysisResult) {
        viewModelScope.launch {
            when (action) {
                CrashFixAction.SWITCH_TO_LTW -> {
                    updateActiveProfile { it.copy(renderer = "opengles3_ltw") }
                    _events.emit(UiEvent.Toast("Fixed: Renderer switched to opengles3_ltw"))
                }
                CrashFixAction.SWITCH_TO_ZINK -> {
                    updateActiveProfile { it.copy(renderer = "vulkan_zink") }
                    _events.emit(UiEvent.Toast("Fixed: Renderer switched to vulkan_zink"))
                }
                CrashFixAction.CLAMP_RAM_SAFE -> {
                    val safeMax = uiState.value.memoryStats.safeMaxRamMb
                    val safeRam = (safeMax * 0.85f).toInt().coerceIn(1024, safeMax)
                    updateActiveProfile {
                        it.copy(
                            allocatedRamMb = safeRam,
                            jvmFlags = JavaCraftPresets.SIMPLIFIED_G1GC_FLAGS,
                            performanceMode = PerformanceMode.BALANCED.name,
                        )
                    }
                    _events.emit(UiEvent.Toast("Fixed: RAM clamped to ${safeRam} MB + safe G1GC flags"))
                }
                CrashFixAction.OPEN_MODPACKS -> {
                    openPanel(LauncherPanel.MODPACKS)
                    _events.emit(UiEvent.Toast("Disable conflicting mod .jar safely here"))
                }
                CrashFixAction.SWITCH_JAVA_VERSION -> {
                    val targetJava = result.targetJavaVersion ?: "Java 21 (jre21)"
                    updateActiveProfile { it.copy(javaVersion = targetJava) }
                    _events.emit(UiEvent.Toast("Fixed: Active runtime set to $targetJava"))
                }
                CrashFixAction.INSPECT_LINE_180 -> {
                    _events.emit(
                        UiEvent.CopyToClipboard(
                            "Termux Line 180 Check",
                            CrashParser.TERMUX_LINE_180_CHECK_CMD,
                        )
                    )
                }
                CrashFixAction.NONE -> Unit
            }
            _lastReportId.value?.let { id ->
                repo.markCrashFixApplied(id)
            }
        }
    }

    fun copyTermuxCommand(label: String, command: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.CopyToClipboard(label, command))
        }
    }

    fun clearCrashHistory() {
        viewModelScope.launch {
            repo.clearCrashHistory()
            _lastReportId.value = null
            _events.emit(UiEvent.Toast("Crash history cleared"))
        }
    }

    // ---- Quick Settings & Spotify ----
    fun updateQuickSettings(transform: (QuickSettingsState) -> QuickSettingsState) {
        val next = transform(_quickSettings.value)
        _quickSettings.value = next
        repo.saveQuickSettings(next)
    }

    fun skipSpotifyTrack(forward: Boolean) {
        trackIdx = if (forward) {
            (trackIdx + 1) % spotifyTracks.size
        } else {
            (trackIdx - 1 + spotifyTracks.size) % spotifyTracks.size
        }
        val (title, artist) = spotifyTracks[trackIdx]
        updateQuickSettings { it.copy(spotifyTrackTitle = title, spotifyArtist = artist, isSpotifyPlaying = true) }
    }

    // ---- Mods / Backups ----
    fun toggleMod(mod: ModEntryEntity) {
        viewModelScope.launch {
            repo.setModEnabled(mod.id, !mod.isEnabled)
            val ext = if (!mod.isEnabled) "enabled (.jar)" else "disabled (.jar.disabled)"
            _events.emit(UiEvent.Toast("${mod.name} $ext"))
        }
    }

    fun triggerWorldBackup() {
        viewModelScope.launch {
            val fileName = repo.createBackupSnapshotLabel()
            _backupStatus.value = "Saved snapshot: $fileName"
            _events.emit(UiEvent.Toast("Backup saved locally"))
        }
    }

    // ---- Cursors ----
    fun selectCursor(cursor: CursorEntryEntity) {
        viewModelScope.launch {
            repo.setActiveCursor(cursor.id)
            _events.emit(UiEvent.Toast("Cursor: ${cursor.displayName}"))
        }
    }

    fun updateCursorTuning(cursor: CursorEntryEntity, sizeDp: Float, opacity: Float, animation: String) {
        viewModelScope.launch {
            repo.updateCursorTuning(cursor.id, sizeDp, opacity, animation)
        }
    }

    fun importCursorPng(uri: Uri) {
        viewModelScope.launch {
            val saved = repo.importCustomCursorPng(uri, uiState.value.cursors.size)
            if (saved != null) {
                _events.emit(UiEvent.Toast("Imported ${saved.displayName} → jc_cursors/"))
            } else {
                _events.emit(UiEvent.Toast("Failed to import cursor PNG"))
            }
        }
    }

    // ---- Skins & Capes ----
    fun selectSkin(skin: SkinEntryEntity) {
        viewModelScope.launch {
            repo.setActiveSkin(skin.id)
            _events.emit(UiEvent.Toast("Skin: ${skin.name}"))
        }
    }

    fun toggleSkinAnimatedCape(skin: SkinEntryEntity) {
        viewModelScope.launch {
            repo.setSkinAnimatedCape(skin.id, !skin.animatedCape)
        }
    }

    fun importSkinPng(uri: Uri) {
        viewModelScope.launch {
            val saved = repo.importCustomSkinPng(uri, uiState.value.skins.size)
            if (saved != null) {
                _events.emit(UiEvent.Toast("Saved ${saved.name} to local library"))
            } else {
                _events.emit(UiEvent.Toast("Failed to import skin PNG"))
            }
        }
    }

    private data class CoreDataBundle(
        val profiles: List<VersionProfileEntity>,
        val crashes: List<CrashReportEntity>,
        val mods: List<ModEntryEntity>,
        val cursors: List<CursorEntryEntity>,
        val skins: List<SkinEntryEntity>,
    )

    private data class UiFlagsBundle(
        val panel: LauncherPanel,
        val qsOpen: Boolean,
        val user: String,
        val qs: QuickSettingsState,
        val backup: String?,
    )

    private data class CrashUiBundle(
        val log: String,
        val code: Int,
        val analysis: CrashAnalysisResult?,
        val reportId: Int?,
        val preFlight: Pair<Boolean, String>,
    )
}
