package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.LauncherPanel
import com.example.ui.CrashAnalyzerPanel
import com.example.ui.EditProfilePanel
import com.example.ui.GameFilesPanel
import com.example.ui.JavaCraftViewModel
import com.example.ui.LauncherHomeScreen
import com.example.ui.ModpacksPanel
import com.example.ui.MultiCursorPanel
import com.example.ui.QuickSettingsSideDrawer
import com.example.ui.SettingsPanel
import com.example.ui.SkinsAndCapesPanel
import com.example.ui.UiEvent
import com.example.ui.theme.JavaCraftTheme
import com.example.ui.theme.ObsidianBg

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Fullscreen landscape mode matching LauncherActivity.setFullscreen() = true
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            JavaCraftTheme {
                val vm: JavaCraftViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val context = LocalContext.current
                val haptics = LocalHapticFeedback.current

                LaunchedEffect(Unit) {
                    vm.events.collect { event ->
                        if (state.quickSettings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        when (event) {
                            is UiEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                            is UiEvent.CopyToClipboard -> {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(event.label, event.text))
                                snackbarHostState.showSnackbar("Copied ${event.label} to clipboard")
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg)
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    when (state.activePanel) {
                        LauncherPanel.HOME -> LauncherHomeScreen(
                            state = state,
                            onSelectVersion = vm::selectProfile,
                            onOpenPanel = vm::openPanel,
                            onPlayClick = vm::onPlayPressed,
                            onOpenQuickSettings = { vm.toggleQuickSettings(true) },
                            onHudOffsetSaved = { x, y ->
                                vm.updateQuickSettings { it.copy(hudOffsetX = x, hudOffsetY = y) }
                            },
                            onDismissPreFlight = vm::dismissPreFlightWarning,
                            onConfirmAutoSwitch = vm::confirmAutoSwitchAndPlay,
                            onSimulateCrash = vm::simulateCrashFromPreFlight,
                        )

                        LauncherPanel.CRASH_ANALYZER -> CrashAnalyzerPanel(
                            state = state,
                            onBack = vm::navigateHome,
                            onLogInputChange = vm::updateCrashLogInput,
                            onAnalyzeClick = { vm.analyzeCurrentLog(saveToHistory = true) },
                            onLoadSample = vm::loadDiagnosticSample,
                            onImportLogUri = vm::importLogFile,
                            onApplyFix = vm::applyCrashFix,
                            onCopyCommand = vm::copyTermuxCommand,
                            onClearHistory = vm::clearCrashHistory,
                        )

                        LauncherPanel.EDIT_PROFILE -> EditProfilePanel(
                            state = state,
                            onBack = vm::navigateHome,
                            onUpdateProfile = vm::updateActiveProfile,
                            onApplyPreset = vm::applyRecommendedPreset,
                            onApplyPerformanceMode = vm::applyPerformanceMode,
                        )

                        LauncherPanel.MODPACKS -> ModpacksPanel(
                            state = state,
                            onBack = vm::navigateHome,
                            onToggleMod = vm::toggleMod,
                        )

                        LauncherPanel.GAME_FILES -> GameFilesPanel(
                            state = state,
                            onBack = vm::navigateHome,
                            onCreateBackup = vm::triggerWorldBackup,
                            onOpenModpacks = { vm.openPanel(LauncherPanel.MODPACKS) },
                        )

                        LauncherPanel.MOUSE_CURSORS -> MultiCursorPanel(
                            state = state,
                            onBack = vm::navigateHome,
                            onSelectCursor = vm::selectCursor,
                            onUpdateCursorTuning = vm::updateCursorTuning,
                            onImportCursorPng = vm::importCursorPng,
                        )

                        LauncherPanel.SKINS_CAPES -> SkinsAndCapesPanel(
                            state = state,
                            onBack = vm::navigateHome,
                            onSelectSkin = vm::selectSkin,
                            onToggleAnimatedCape = vm::toggleSkinAnimatedCape,
                            onImportSkinPng = vm::importSkinPng,
                        )

                        LauncherPanel.SETTINGS -> SettingsPanel(
                            state = state,
                            onBack = vm::navigateHome,
                            onUsernameSave = vm::updateUsername,
                            onUpdateQuickSettings = vm::updateQuickSettings,
                        )
                    }

                    // Overlay Quick Settings side drawer (SPOTIFY MUSIC pinned at the top)
                    QuickSettingsSideDrawer(
                        visible = state.isQuickSettingsOpen,
                        state = state,
                        onClose = { vm.toggleQuickSettings(false) },
                        onUpdateQuickSettings = vm::updateQuickSettings,
                        onSpotifySkip = vm::skipSpotifyTrack,
                        onSelectPerformanceMode = vm::applyPerformanceMode,
                        onResolutionScaleChange = { scale ->
                            vm.updateActiveProfile { it.copy(resolutionScale = scale) }
                        },
                        onSelectCursor = vm::selectCursor,
                    )

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    )
                }
            }
        }
    }
}
