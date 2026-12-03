package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.EngineKind
import com.example.chess.EngineProfile
import com.example.coach.ModelCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeumorphicButton
import com.example.ui.components.NeumorphicIconButton
import com.example.ui.components.NeumorphicSliderRow
import com.example.ui.components.NeumorphicToggle
import com.example.ui.components.NeumorphicWell
import com.example.ui.theme.BlunderCrimson
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NeumorphWellFill
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcasMainViewModel
import kotlin.math.roundToInt

@Composable
fun EnginesModelsScreen(
    viewModel: AcasMainViewModel
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val modelStates by viewModel.modelStates.collectAsStateWithLifecycle()
    val voiceBackend by viewModel.voiceBackendLabel.collectAsStateWithLifecycle()

    var expandedProfileId by remember { mutableStateOf<String?>("stockfish_arm64") }
    var importCategory by remember { mutableStateOf(ModelCategory.LLM_LITERT) }

    val modelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val guessName = uri.lastPathSegment?.substringAfterLast('/') ?: "local_model.bin"
            viewModel.importLocalModel(uri, guessName, importCategory)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: Concurrent Multi-Engine UCI Profiles
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Icon(Icons.Filled.Memory, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Multi-Engine UCI Coordinator", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        "Run Stockfish, Fairy-Stockfish, Maia, WASM & External ws:// concurrently",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            settings.engineProfiles.forEach { profile ->
                val isExpanded = expandedProfileId == profile.id
                EngineProfileCard(
                    profile = profile,
                    expanded = isExpanded,
                    onToggleExpand = { expandedProfileId = if (isExpanded) null else profile.id },
                    onUpdate = { viewModel.updateEngineProfile(it) }
                )
            }

            // Section 2: On-Device AI Coach (LiquidAI LFM3-1.7B) & Sherpa-ONNX Voice Models
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Icon(Icons.Filled.SmartToy, contentDescription = null, tint = TacticalCyan, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("On-Device LFM3-1.7B & Sherpa-ONNX", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        "Instant offline fallback stays active until model packs are installed",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Active Voice Pipeline Frosted Glass Banner
            GlassCard(
                cornerRadius = 20.dp,
                accentGlow = TacticalCyan,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = TacticalCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active Voice Pipeline", style = MaterialTheme.typography.labelMedium, color = TacticalCyan)
                        Text(voiceBackend, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            }

            // Tactile Neumorphic SAF Offline Import Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeumorphicButton(
                    onClick = {
                        importCategory = ModelCategory.LLM_LITERT
                        modelPicker.launch(arrayOf("*/*"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_llm_saf_button")
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import LLM", style = MaterialTheme.typography.labelMedium, color = EmeraldBright)
                }

                NeumorphicButton(
                    onClick = {
                        importCategory = ModelCategory.TTS_SHERPA
                        modelPicker.launch(arrayOf("*/*"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_onnx_saf_button")
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = TacticalCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import Voice", style = MaterialTheme.typography.labelMedium, color = TacticalCyan)
                }
            }

            // Frosted Glass Model Catalog Cards
            viewModel.modelManager.catalog.forEach { spec ->
                val dl = modelStates[spec.id]
                GlassCard(
                    cornerRadius = 22.dp,
                    accentGlow = if (dl?.isInstalled == true) EmeraldPrimary else null,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(spec.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                "${spec.category.label} • ~${spec.approxSizeMb} MB • ${spec.license}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacticalAmber
                            )
                        }
                        if (dl?.isInstalled == true) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Installed",
                                tint = EmeraldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (dl?.isDownloading == true) {
                        LinearProgressIndicator(
                            progress = { dl.progressFraction },
                            color = EmeraldPrimary,
                            trackColor = NeumorphWellFill,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = "Downloading ${(dl.downloadedBytes / (1024 * 1024))} MB / ${(dl.totalBytes / (1024 * 1024)).coerceAtLeast(1)} MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright
                        )
                    }

                    if (!dl?.errorMessage.isNullOrBlank()) {
                        Text(
                            text = dl!!.errorMessage!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = BlunderCrimson
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        when {
                            dl?.isDownloading == true -> {
                                NeumorphicButton(
                                    onClick = { viewModel.cancelModelDownload(spec.id) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cancel", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                }
                            }
                            dl?.isInstalled == true -> {
                                NeumorphicButton(
                                    onClick = { viewModel.deleteModel(spec.id) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = null, tint = BlunderCrimson, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Remove", style = MaterialTheme.typography.labelMedium, color = BlunderCrimson)
                                }
                            }
                            else -> {
                                NeumorphicButton(
                                    onClick = { viewModel.downloadModel(spec.id) },
                                    isPrimary = true,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("download_model_${spec.id}")
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, tint = EmeraldOnPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Download (~${spec.approxSizeMb} MB)", color = EmeraldOnPrimary, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EngineProfileCard(
    profile: EngineProfile,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onUpdate: (EngineProfile) -> Unit
) {
    var customKey by remember { mutableStateOf("") }
    var customVal by remember { mutableStateOf("") }

    GlassCard(
        cornerRadius = 22.dp,
        accentGlow = if (profile.enabled) EmeraldPrimary else null,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    "${profile.kind.displayName} • MultiPV ${profile.multiPv} • Depth ${profile.depth}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            NeumorphicToggle(
                checked = profile.enabled,
                onCheckedChange = { onUpdate(profile.copy(enabled = it)) },
                modifier = Modifier.testTag("engine_switch_${profile.id}")
            )
            NeumorphicIconButton(
                icon = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = "Expand UCI Options",
                tint = TextSecondary,
                size = 40.dp,
                onClick = onToggleExpand
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (profile.kind == EngineKind.EXTERNAL_WS) {
                    GlassTextField(
                        value = profile.wsUrl,
                        onValueChange = { onUpdate(profile.copy(wsUrl = it)) },
                        placeholder = "ws://127.0.0.1:8080 (A.C.A.S WebSocket)",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                NeumorphicSliderRow(
                    label = "MultiPV Lines",
                    valueText = "${profile.multiPv}",
                    value = profile.multiPv.toFloat(),
                    range = 1f..5f,
                    steps = 3,
                    onValueChange = { onUpdate(profile.copy(multiPv = it.roundToInt())) }
                )
                NeumorphicSliderRow(
                    label = "Search Depth",
                    valueText = "${profile.depth}",
                    value = profile.depth.toFloat(),
                    range = 1f..20f,
                    steps = 18,
                    onValueChange = { onUpdate(profile.copy(depth = it.roundToInt())) }
                )
                NeumorphicSliderRow(
                    label = "Skill Level",
                    valueText = "${profile.skillLevel}",
                    value = profile.skillLevel.toFloat(),
                    range = 0f..20f,
                    steps = 19,
                    onValueChange = { onUpdate(profile.copy(skillLevel = it.roundToInt())) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("UCI_LimitStrength", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    NeumorphicToggle(
                        checked = profile.limitStrength,
                        onCheckedChange = { onUpdate(profile.copy(limitStrength = it)) }
                    )
                }
                if (profile.limitStrength) {
                    NeumorphicSliderRow(
                        label = "UCI_Elo",
                        valueText = "${profile.uciElo} ELO",
                        value = profile.uciElo.toFloat(),
                        range = 1000f..2800f,
                        steps = 17,
                        onValueChange = { onUpdate(profile.copy(uciElo = it.roundToInt())) }
                    )
                }
                NeumorphicSliderRow(
                    label = "Threads",
                    valueText = "${profile.threads}",
                    value = profile.threads.toFloat(),
                    range = 1f..8f,
                    steps = 6,
                    onValueChange = { onUpdate(profile.copy(threads = it.roundToInt())) }
                )
                NeumorphicSliderRow(
                    label = "Hash (MB)",
                    valueText = "${profile.hashMb} MB",
                    value = profile.hashMb.toFloat(),
                    range = 16f..512f,
                    steps = 15,
                    onValueChange = { onUpdate(profile.copy(hashMb = it.roundToInt())) }
                )
                NeumorphicSliderRow(
                    label = "Move Time (ms)",
                    valueText = "${profile.moveTimeMs} ms",
                    value = profile.moveTimeMs.toFloat(),
                    range = 150f..2500f,
                    steps = 22,
                    onValueChange = { onUpdate(profile.copy(moveTimeMs = it.roundToInt())) }
                )

                // Custom Raw UCI Options
                Text("Custom Raw UCI Options", style = MaterialTheme.typography.labelMedium, color = TacticalCyan)
                profile.customUciOptions.forEach { (k, v) ->
                    NeumorphicWell(
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "setoption name $k value $v",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    val updated = profile.customUciOptions.toMutableMap().apply { remove(k) }
                                    onUpdate(profile.copy(customUciOptions = updated))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove UCI Option", tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassTextField(
                        value = customKey,
                        onValueChange = { customKey = it },
                        placeholder = "Option name",
                        modifier = Modifier.weight(1f)
                    )
                    GlassTextField(
                        value = customVal,
                        onValueChange = { customVal = it },
                        placeholder = "Value",
                        modifier = Modifier.weight(0.7f)
                    )
                    NeumorphicIconButton(
                        icon = Icons.Filled.Add,
                        contentDescription = "Add Custom UCI Option",
                        active = true,
                        activeAccent = EmeraldPrimary,
                        size = 48.dp,
                        onClick = {
                            if (customKey.isNotBlank() && customVal.isNotBlank()) {
                                val updated = profile.customUciOptions + (customKey.trim() to customVal.trim())
                                onUpdate(profile.copy(customUciOptions = updated))
                                customKey = ""
                                customVal = ""
                            }
                        }
                    )
                }
            }
        }
    }
}
