package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CrashReportEntity
import com.example.domain.CrashParser
import com.example.model.CrashAnalysisResult
import com.example.model.CrashFixAction
import com.example.model.CrashSeverity
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonBg
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanBg
import com.example.ui.theme.LabelLight
import com.example.ui.theme.LabelMuted
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CrashAnalyzerPanel(
    state: LauncherUiState,
    onBack: () -> Unit,
    onLogInputChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onLoadSample: (CrashParser.DiagnosticSample) -> Unit,
    onImportLogUri: (android.net.Uri) -> Unit,
    onApplyFix: (CrashFixAction, CrashAnalysisResult) -> Unit,
    onCopyCommand: (String, String) -> Unit,
    onClearHistory: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportLogUri(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        PanelHeaderBar(
            title = "Smart Crash Analyzer",
            subtitle = "latestlog.txt diagnostics • One-tap Mali-G57 & mod fixes",
            icon = Icons.Filled.BugReport,
            onBack = onBack,
            trailing = {
                ValuePill(
                    text = state.activeProfile?.let { "${it.versionId} • ${it.renderer}" } ?: "No profile",
                )
            },
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Left Column: Termux Line 180 Brace Check + Log Input
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Line180BraceCheckCard(
                    onCopyLine180 = {
                        onCopyCommand("Termux Line 180 Check", CrashParser.TERMUX_LINE_180_CHECK_CMD)
                    },
                    onCopyProgressCheck = {
                        onCopyCommand("progress_layout Check", CrashParser.TERMUX_CHECK_PROGRESS_LAYOUT_CMD)
                    },
                )

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionHeader(
                            title = "Log Input (latestlog.txt)",
                            badge = "Exit ${state.crashExitCode}",
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CrashParser.diagnosticSamples.forEach { sample ->
                                FilterChip(
                                    selected = state.crashLogInput.contains(sample.logText.take(28)),
                                    onClick = { onLoadSample(sample) },
                                    label = {
                                        Text(
                                            text = sample.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSoftBg,
                                        selectedLabelColor = EmeraldBright,
                                    ),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = state.crashLogInput,
                            onValueChange = onLogInputChange,
                            placeholder = {
                                Text(
                                    "Paste latestlog.txt output here or tap Import Log...",
                                    style = MonoCodeStyle,
                                    color = LabelMuted,
                                )
                            },
                            textStyle = MonoCodeStyle.copy(color = LabelLight),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .testTag("crash_log_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldBright,
                                unfocusedBorderColor = ObsidianOutline,
                                focusedContainerColor = ObsidianBg,
                                unfocusedContainerColor = ObsidianBg,
                                cursorColor = EmeraldBright,
                            ),
                            shape = RoundedCornerShape(10.dp),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    openDocumentLauncher.launch(arrayOf("text/plain", "application/octet-stream", "*/*"))
                                },
                                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("import_log_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FileOpen,
                                    contentDescription = "Import log file",
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Import Log", color = LabelLight, maxLines = 1)
                            }

                            Button(
                                onClick = onAnalyzeClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = ObsidianBg,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("analyze_crash_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analyze Crash", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Right Column: Diagnosis Result + Saved History
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AnimatedVisibility(
                    visible = state.lastAnalysis != null,
                    enter = fadeIn() + expandVertically(),
                ) {
                    state.lastAnalysis?.let { result ->
                        DiagnosisResultCard(
                            result = result,
                            onApplyFix = { onApplyFix(result.recommendedFix, result) },
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "RECENT CRASH REPORTS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldBright,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (state.crashReports.isNotEmpty()) {
                                TextButton(onClick = onClearHistory) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteSweep,
                                        contentDescription = "Clear crash history",
                                        tint = LabelMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear", color = LabelMuted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        if (state.crashReports.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Tap Analyze Crash or load a diagnostic sample to record history.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LabelMuted,
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                items(state.crashReports, key = { it.id }) { report ->
                                    CrashHistoryRow(report = report)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Line180BraceCheckCard(
    onCopyLine180: () -> Unit,
    onCopyProgressCheck: () -> Unit,
) {
    GlassCard(
        borderColor = WarningAmber.copy(alpha = 0.55f),
        backgroundColor = WarningAmberBg.copy(alpha = 0.25f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "MainActivity.java • Line 180 Brace Check",
                        style = MaterialTheme.typography.titleSmall,
                        color = LabelLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ValuePill(text = "TERMUX SAFE", tint = WarningAmber, bgColor = WarningAmberBg)
            }
            Text(
                text = "Run in Termux on your PojavLauncher repo (no python3, no /tmp/) to check for the stray '}' inside try block:",
                style = MaterialTheme.typography.bodySmall,
                color = LabelMuted,
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianBg,
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = CrashParser.TERMUX_LINE_180_CHECK_CMD,
                        style = MonoCodeStyle.copy(color = EmeraldBright),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onCopyLine180,
                        modifier = Modifier.testTag("copy_line_180_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy line 180 Termux command",
                            tint = EmeraldBright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    onClick = onCopyProgressCheck,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = null,
                        tint = InfoCyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Copy progress_layout grep",
                        style = MaterialTheme.typography.labelSmall,
                        color = InfoCyan,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosisResultCard(
    result: CrashAnalysisResult,
    onApplyFix: () -> Unit,
) {
    val (accent, bgTint, icon) = when (result.severity) {
        CrashSeverity.CRITICAL -> Triple(ErrorCrimson, ErrorCrimsonBg, Icons.Filled.ErrorOutline)
        CrashSeverity.WARNING -> Triple(WarningAmber, WarningAmberBg, Icons.Filled.WarningAmber)
        CrashSeverity.INFO -> Triple(InfoCyan, InfoCyanBg, Icons.Filled.Info)
    }

    GlassCard(
        borderColor = accent.copy(alpha = 0.65f),
        backgroundColor = ObsidianSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(bgTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = result.severity.name,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = result.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = LabelLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ValuePill(text = result.category.badgeLabel, tint = accent, bgColor = bgTint)
            }

            Text(
                text = result.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = LabelMuted,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianBg)
                    .border(1.dp, ObsidianOutline, RoundedCornerShape(8.dp))
                    .padding(8.dp),
            ) {
                Text(
                    text = result.matchedExcerpt,
                    style = MonoCodeStyle.copy(color = accent.copy(alpha = 0.95f)),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (result.recommendedFix != CrashFixAction.NONE) {
                Button(
                    onClick = onApplyFix,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = ObsidianBg,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("apply_one_tap_fix_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "One-Tap Fix: ${result.recommendedFix.buttonLabel}",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CrashHistoryRow(report: CrashReportEntity) {
    val timeText = SimpleDateFormat("HH:mm", Locale.US).format(Date(report.timestamp))
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = LabelLight,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$timeText • ${report.versionId} • Exit ${report.exitCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LabelMuted,
                    maxLines = 1,
                )
            }
            if (report.fixApplied) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Fix applied",
                        tint = EmeraldBright,
                        modifier = Modifier.size(14.dp),
                    )
                    Text("FIXED", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                }
            } else {
                ValuePill(text = report.category, tint = WarningAmber, bgColor = WarningAmberBg)
            }
        }
    }
}
