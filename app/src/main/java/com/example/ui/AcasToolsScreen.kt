package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.SoundPackPreset
import com.example.coach.CoachDetailLevel
import com.example.ui.ChessPieceRenderer.drawChessComPiece
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeumorphicButton
import com.example.ui.components.NeumorphicIconButton
import com.example.ui.components.NeumorphicPill
import com.example.ui.components.NeumorphicSliderRow
import com.example.ui.components.NeumorphicToggle
import com.example.ui.components.NeumorphicWell
import com.example.ui.theme.AcasAppThemePalette
import com.example.ui.theme.AcasAppThemes
import com.example.ui.theme.AcasArrowPalettes
import com.example.ui.theme.AcasBoardThemes
import com.example.ui.theme.AcasFontChoice
import com.example.ui.theme.AcasI18n
import com.example.ui.theme.ArrowShapeStyle
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.LocalAcasTheme
import com.example.ui.theme.MotionSpeedPreset
import com.example.ui.theme.PieceVisualStyle
import com.example.viewmodel.AcasMainViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class AcasToolTab(val id: String, val label: String) {
    THEMES_SETTINGS("settings", "Themes & UI"),
    COACH_PROFILES("coaches", "Coaches"),
    ELO_EYE("eloeye", "EloEye"),
    DOPPEL_MAIA("doppelmaia", "DoppelMaia"),
    BOOK_SMITH("booksmith", "BookSmith"),
    ARCHIVE("archive", "Archive")
}

@Composable
fun AcasToolsScreen(
    viewModel: AcasMainViewModel,
    onOpenLoadedPositionInStudio: () -> Unit
) {
    val theme = LocalAcasTheme.current
    var selectedTab by remember { mutableStateOf(AcasToolTab.THEMES_SETTINGS) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Recessed Neumorphic Segmented Sub-Tab Tray
            NeumorphicWell(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcasToolTab.entries.forEach { tab ->
                        NeumorphicPill(
                            label = tab.label,
                            selected = selectedTab == tab,
                            accent = theme.accentBright,
                            onClick = { selectedTab = tab },
                            modifier = Modifier.testTag("tool_subtab_${tab.id}")
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    AcasToolTab.THEMES_SETTINGS -> ThemesAndCustomizationModule(viewModel)
                    AcasToolTab.COACH_PROFILES -> CoachProfilesGalleryModule(viewModel)
                    AcasToolTab.ELO_EYE -> EloEyeModule(viewModel)
                    AcasToolTab.DOPPEL_MAIA -> DoppelMaiaModule(viewModel)
                    AcasToolTab.BOOK_SMITH -> BookSmithModule(viewModel)
                    AcasToolTab.ARCHIVE -> MatchArchiveModule(viewModel, onOpenLoadedPositionInStudio)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// =========================================================================
// 1. FULL APP THEMES, CHESS.COM BOARDS, PRO ARROWS, MOTION & SOUND SETTINGS
// =========================================================================
@Composable
private fun ThemesAndCustomizationModule(viewModel: AcasMainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val theme = LocalAcasTheme.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var restoreJsonInput by remember { mutableStateOf("") }

    // A. Full App Theme Gallery (5 Dark Architectural Themes + Alabaster Daylight Light Theme)
    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Palette, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(20.dp))
            Column {
                Text("App Theme", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text("Changes glass surfaces, neumorphic depth & light/dark mode app-wide", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AcasAppThemes.forEach { appTheme ->
                AppThemeSwatchCard(
                    palette = appTheme,
                    selected = settings.selectedAppThemeId == appTheme.id,
                    onClick = { viewModel.selectAppTheme(appTheme.id) }
                )
            }
        }
    }

    // B. Chess.com-Authentic Board Themes Gallery + Piece Styles + Acoustic Sound Packs
    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.GridOn, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(20.dp))
            Column {
                Text("Board Themes (Chess.com & Studio)", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text("${AcasBoardThemes.size} textured & classic board finishes", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AcasBoardThemes.forEach { bt ->
                BoardThemeSwatchCard(
                    boardTheme = bt,
                    selected = settings.selectedBoardThemeId == bt.id,
                    onClick = { viewModel.selectBoardTheme(bt.id) }
                )
            }
        }

        Text("Chess.com Vector Piece Sets (${PieceVisualStyle.entries.size})", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val activeBoard = remember(settings.selectedBoardThemeId) {
                AcasBoardThemes.firstOrNull { it.id == settings.selectedBoardThemeId } ?: AcasBoardThemes.first()
            }
            PieceVisualStyle.entries.forEach { ps ->
                PieceStyleSwatchCard(
                    pieceStyle = ps,
                    boardTheme = activeBoard,
                    selected = settings.selectedPieceStyleId == ps.id,
                    onClick = { viewModel.selectPieceStyle(ps.id) }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = theme.secondary, modifier = Modifier.size(16.dp))
            Text("Move Sound Effects", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SoundPackPreset.entries.forEach { sp ->
                NeumorphicPill(
                    label = sp.displayName,
                    selected = settings.selectedSoundPackId == sp.id,
                    accent = theme.secondary,
                    onClick = { viewModel.selectSoundPack(sp.id) }
                )
            }
        }
    }

    // C. Pro Arrow & Motion Customization Studio
    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.NearMe, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(20.dp))
            Column {
                Text("Arrows & Board Motion Studio", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text("Unified Chessground/A.C.A.S vectors, spring piece glide & visual aids", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
        }

        Text("Arrow Vector Shape", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ArrowShapeStyle.entries.forEach { st ->
                NeumorphicPill(
                    label = st.displayName,
                    selected = settings.selectedArrowStyleId == st.id,
                    onClick = { viewModel.selectArrowStyle(st.id) }
                )
            }
        }

        Text("Arrow Color Palette", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AcasArrowPalettes.forEach { pal ->
                NeumorphicPill(
                    label = pal.displayName,
                    selected = settings.selectedArrowPaletteId == pal.id,
                    accent = pal.pv1.copy(alpha = 1f),
                    onClick = { viewModel.selectArrowPalette(pal.id) }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Animation, contentDescription = null, tint = theme.tertiary, modifier = Modifier.size(16.dp))
            Text("Piece & Arrow Motion Speed", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MotionSpeedPreset.entries.forEach { ms ->
                NeumorphicPill(
                    label = ms.displayName,
                    selected = settings.selectedMotionSpeedId == ms.id,
                    accent = theme.tertiary,
                    onClick = { viewModel.selectMotionSpeed(ms.id) }
                )
            }
        }

        Text("Max Engine Arrows Shown", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 2, 3).forEach { count ->
                NeumorphicPill(
                    label = "$count PV ${if (count == 1) "Arrow" else "Arrows"}",
                    selected = settings.maxPvArrows == count,
                    onClick = { viewModel.setMaxPvArrows(count) }
                )
            }
        }

        NeumorphicSliderRow(
            label = "Arrow Opacity",
            valueText = "${(settings.arrowOpacity * 100).roundToInt()}%",
            value = settings.arrowOpacity,
            range = 0.35f..1.0f,
            onValueChange = { viewModel.setArrowOpacity(it) }
        )
        NeumorphicSliderRow(
            label = "Arrow Thickness",
            valueText = "${(settings.arrowThicknessScale * 100).roundToInt()}%",
            value = settings.arrowThicknessScale,
            range = 0.65f..1.45f,
            onValueChange = { viewModel.setArrowThickness(it) }
        )

        NeumorphicSliderRow(
            label = "A.C.A.S Move Display Delay",
            valueText = "${settings.moveDisplayDelayMs} ms",
            value = settings.moveDisplayDelayMs.toFloat(),
            range = 0f..1500f,
            onValueChange = { viewModel.setMoveDisplayDelayMs((it / 50f).roundToInt() * 50) }
        )

        SettingToggleRow("A.C.A.S Premove Arrow (⚡ PM)", "Compute & display verified next-turn premove in magenta", settings.showPremoveArrow) {
            viewModel.setShowPremoveArrow(!settings.showPremoveArrow)
        }
        SettingToggleRow("Opponent Move Guess (OPP)", "Dashed arrow showing opponent's expected reply", settings.showOpponentMoveGuess) {
            viewModel.setShowOpponentMoveGuess(!settings.showOpponentMoveGuess)
        }
        SettingToggleRow("Eval Labels on Top Arrow", "Show live centipawn / mate score pill on PV #1", settings.showArrowEvalLabels) {
            viewModel.setShowArrowEvalLabels(!settings.showArrowEvalLabels)
        }
        SettingToggleRow("Render Moves as Colored Squares", "A.C.A.S square highlight mode instead of arrow shafts", settings.renderMoveAsSquare) {
            viewModel.setRenderMoveAsSquare(!settings.renderMoveAsSquare)
        }
        SettingToggleRow("Only Calculate Own Turn", "A.C.A.S focus mode: skip engine search during enemy turn", settings.onlyCalculateOwnTurn) {
            viewModel.setOnlyCalculateOwnTurn(!settings.onlyCalculateOwnTurn)
        }
        SettingToggleRow("Reverse Side Calculation", "Analyze best moves for the opposite color side", settings.reverseSideMode) {
            viewModel.setReverseSideMode(!settings.reverseSideMode)
        }
        SettingToggleRow("TTS Announce Premoves", "Speak verified premoves aloud with tactical alerts", settings.ttsAnnouncePremove) {
            viewModel.setTtsAnnouncePremove(!settings.ttsAnnouncePremove)
        }
        SettingToggleRow("90° Elbow Knight L-Arrows", "A.C.A.S crisp rounded L-bend for knight jumps", settings.curvedKnightArrows) {
            viewModel.toggleCurvedKnightArrows()
        }
        SettingToggleRow("Arrow Rank Badges (1, 2, 3)", "Show priority pills on multi-PV arrows", settings.showArrowRankBadges) {
            viewModel.toggleShowArrowRankBadges()
        }
        SettingToggleRow("Move Quality Badges (!! / ★ / ??)", "Chess.com-style badge on destination square", settings.showMoveQualityBadges) {
            viewModel.toggleShowMoveQualityBadges()
        }
        SettingToggleRow("Opponent Threat Arrow", "Highlight enemy's sharpest threat in crimson", settings.showThreatArrow) {
            viewModel.toggleShowThreatArrow()
        }
        SettingToggleRow("Square Control Heatmap", "Overlay friendly vs contested vs enemy squares", settings.showSquareHeatmap) {
            viewModel.toggleShowHeatmap()
        }
        SettingToggleRow("Board Coordinates (a–h, 1–8)", "Show rank and file edge labels", settings.showBoardCoordinates) {
            viewModel.toggleShowBoardCoordinates()
        }
        SettingToggleRow("Legal Move Target Dots", "Highlight valid destination squares and captures", settings.showLegalMoveDots) {
            viewModel.toggleShowLegalMoveDots()
        }
        SettingToggleRow("Last Move Highlight", "Tint origin and destination squares", settings.showLastMoveHighlight) {
            viewModel.toggleShowLastMoveHighlight()
        }
        SettingToggleRow("Haptic Tactile Feedback", "Subtle vibration when picking and placing pieces", settings.hapticFeedbackEnabled) {
            viewModel.toggleHapticFeedback()
        }
    }

    // D. Typography & Localization
    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("UI Typography (Local Bundled Fonts)", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AcasFontChoice.entries.forEach { f ->
                NeumorphicPill(
                    label = f.displayName,
                    selected = settings.selectedFontId == f.id,
                    onClick = { viewModel.selectFont(f.id) },
                    modifier = Modifier.testTag("font_chip_${f.id}")
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Language, contentDescription = null, tint = theme.secondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Localization (${AcasI18n.supportedLocales.size} Languages)", style = MaterialTheme.typography.labelMedium, color = theme.secondary)
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AcasI18n.supportedLocales.forEach { loc ->
                NeumorphicPill(
                    label = "${loc.nativeName} (${loc.code.uppercase()})",
                    selected = settings.selectedLocaleCode == loc.code,
                    accent = theme.secondary,
                    onClick = { viewModel.selectLocale(loc.code) }
                )
            }
        }
    }

    // E. JSON Config Backup & Restore
    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("JSON Config Backup & Restore", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeumorphicButton(
                onClick = {
                    scope.launch {
                        val json = viewModel.exportConfigJson()
                        clipboard.setText(AnnotatedString(json))
                        restoreJsonInput = json
                    }
                },
                isPrimary = true,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.SaveAlt, contentDescription = null, tint = theme.onAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Export JSON", color = theme.onAccent, fontWeight = FontWeight.SemiBold)
            }
            NeumorphicButton(
                onClick = { viewModel.importConfigJson(restoreJsonInput) },
                enabled = restoreJsonInput.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Restore, contentDescription = null, tint = theme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Restore JSON", color = theme.secondary)
            }
        }
        GlassTextField(
            value = restoreJsonInput,
            onValueChange = { restoreJsonInput = it },
            placeholder = "Paste backup JSON payload here...",
            singleLine = false,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AppThemeSwatchCard(
    palette: AcasAppThemePalette,
    selected: Boolean,
    onClick: () -> Unit
) {
    val activeTheme = LocalAcasTheme.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .width(142.dp)
            .clip(shape)
            .background(palette.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) activeTheme.accentBright else palette.outline,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("app_theme_card_${palette.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(palette.bgMid).border(0.6.dp, palette.outline, CircleShape))
                Box(Modifier.size(14.dp).clip(CircleShape).background(palette.accentPrimary))
                Box(Modifier.size(14.dp).clip(CircleShape).background(palette.secondary))
            }
            if (selected) {
                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = palette.accentBright, modifier = Modifier.size(16.dp))
            }
        }
        Column {
            Text(
                text = palette.displayName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
                maxLines = 1
            )
            Text(
                text = palette.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BoardThemeSwatchCard(
    boardTheme: BoardThemeColors,
    selected: Boolean,
    onClick: () -> Unit
) {
    val activeTheme = LocalAcasTheme.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(108.dp)
            .clip(shape)
            .background(if (selected) activeTheme.accentPrimary.copy(alpha = 0.16f) else activeTheme.neuWellFill)
            .border(
                width = if (selected) 1.8.dp else 0.9.dp,
                color = if (selected) activeTheme.accentBright else activeTheme.outline,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("board_theme_swatch_${boardTheme.id}")
    ) {
        // Real 2x2 Mini Chessboard Preview
        Canvas(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(0.8.dp, activeTheme.outline, RoundedCornerShape(10.dp))
        ) {
            val half = size.width / 2f
            drawRect(boardTheme.lightSquare, Offset(0f, 0f), Size(half, half))
            drawRect(boardTheme.darkSquare, Offset(half, 0f), Size(half, half))
            drawRect(boardTheme.darkSquare, Offset(0f, half), Size(half, half))
            drawRect(boardTheme.lightSquare, Offset(half, half), Size(half, half))
            // Highlight accent preview dot on bottom-right
            drawRect(boardTheme.highlightTo, Offset(half, half), Size(half, half))
        }
        Text(
            text = boardTheme.displayName,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = activeTheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = boardTheme.category,
            style = MaterialTheme.typography.labelSmall,
            color = activeTheme.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun PieceStyleSwatchCard(
    pieceStyle: PieceVisualStyle,
    boardTheme: BoardThemeColors,
    selected: Boolean,
    onClick: () -> Unit
) {
    val activeTheme = LocalAcasTheme.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(104.dp)
            .clip(shape)
            .background(if (selected) activeTheme.accentPrimary.copy(alpha = 0.16f) else activeTheme.neuWellFill)
            .border(
                width = if (selected) 1.8.dp else 0.9.dp,
                color = if (selected) activeTheme.accentBright else activeTheme.outline,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("piece_style_swatch_${pieceStyle.id}")
    ) {
        Canvas(
            modifier = Modifier
                .width(84.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(0.8.dp, activeTheme.outline, RoundedCornerShape(10.dp))
        ) {
            val sq = size.height
            drawRect(boardTheme.lightSquare, Offset(0f, 0f), Size(sq, sq))
            drawRect(boardTheme.darkSquare, Offset(sq, 0f), Size(size.width - sq, sq))
            drawChessComPiece(
                piece = Piece(PieceColor.WHITE, PieceType.KNIGHT),
                center = Offset(sq * 0.5f, sq * 0.5f),
                sqSize = sq,
                style = pieceStyle
            )
            drawChessComPiece(
                piece = Piece(PieceColor.BLACK, PieceType.QUEEN),
                center = Offset(sq * 1.48f, sq * 0.5f),
                sqSize = sq,
                style = pieceStyle
            )
        }
        Text(
            text = pieceStyle.displayName,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = activeTheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val theme = LocalAcasTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = theme.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
        }
        NeumorphicToggle(checked = checked, onCheckedChange = { onToggle() })
    }
}

// =========================================================================
// 2. CHESS.COM-STYLE COACH PROFILES GALLERY & VOICE PERSONALIZATION
// =========================================================================
@Composable
private fun CoachProfilesGalleryModule(viewModel: AcasMainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val theme = LocalAcasTheme.current

    // Coach Behavior & Voice Customization Card
    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(20.dp))
            Column {
                Text("Chess Coach Customization", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text("Tune your virtual coach's voice pace, detail depth & live alerts", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
        }

        SettingToggleRow(
            title = "Auto-Speak Tactical Alerts",
            subtitle = "Voice commentary automatically after moves",
            checked = settings.autoSpeakCoach
        ) { viewModel.toggleAutoSpeakCoach() }

        Text("Coaching Detail Level", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoachDetailLevel.entries.forEach { lvl ->
                NeumorphicPill(
                    label = lvl.displayName,
                    selected = settings.coachDetailLevelId == lvl.id,
                    onClick = { viewModel.selectCoachDetailLevel(lvl.id) }
                )
            }
        }

        NeumorphicSliderRow(
            label = "Coach Voice Speed",
            valueText = "${"%.2f".format(settings.coachVoiceSpeedMultiplier)}x",
            value = settings.coachVoiceSpeedMultiplier,
            range = 0.75f..1.45f,
            onValueChange = { viewModel.setCoachVoiceSpeed(it) }
        )
    }

    Text("Choose Your Coach Profile (${viewModel.coachEngine.personas.size})", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)

    viewModel.coachEngine.personas.forEach { npc ->
        val isActive = settings.selectedPersonaId == npc.id
        GlassCard(
            cornerRadius = 22.dp,
            accentGlow = if (isActive) theme.accentPrimary else null,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("coach_profile_card_${npc.id}")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = npc.avatarRes),
                    contentDescription = npc.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isActive) 2.dp else 1.dp,
                            color = if (isActive) theme.accentBright else theme.glassSpecularTop,
                            shape = CircleShape
                        )
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(theme.accentPrimary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = npc.titleBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = theme.onAccent
                            )
                        }
                        Text(
                            text = npc.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textPrimary
                        )
                        Text(
                            text = "${npc.rating}",
                            style = MaterialTheme.typography.labelMedium,
                            color = theme.accentBright
                        )
                    }
                    Text(
                        text = "${npc.title} • ${npc.playStyle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.textSecondary
                    )
                }
            }

            Text(
                text = npc.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = theme.textSecondary
            )

            // Specialty Badges
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                npc.specialties.forEach { spec ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(theme.neuWellFill)
                            .border(0.8.dp, theme.outline, RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(spec, style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                    }
                }
            }

            // Sample Quote
            NeumorphicWell(
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "\"${npc.sampleQuote}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textPrimary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeumorphicButton(
                    onClick = { viewModel.previewCoachVoice(npc) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = theme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Voice", color = theme.secondary, style = MaterialTheme.typography.labelMedium)
                }
                NeumorphicButton(
                    onClick = { viewModel.selectPersona(npc.id) },
                    isPrimary = !isActive,
                    modifier = Modifier.weight(1.2f)
                ) {
                    if (isActive) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Active Coach", color = theme.accentBright, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Select Coach", color = theme.onAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// 3. ELOEYE, DOPPELMAIA, BOOKSMITH & ARCHIVE MODULES
// =========================================================================
@Composable
private fun EloEyeModule(viewModel: AcasMainViewModel) {
    val runState by viewModel.eloEyeState.collectAsStateWithLifecycle()
    val sessions by viewModel.eloEyeSessions.collectAsStateWithLifecycle()
    val theme = LocalAcasTheme.current
    var selectedTier by remember { mutableIntStateOf(1500) }
    val tiers = listOf(1100, 1300, 1500, 1700, 1900)

    GlassCard(
        cornerRadius = 24.dp,
        accentGlow = theme.accentPrimary,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Speed, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("EloEye Performance Estimator", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text(
                    "Calibrated automated sparring against Maia-1100 to Maia-1900 tiers",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textSecondary
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tiers.forEach { tier ->
                NeumorphicPill(
                    label = "Maia $tier",
                    selected = selectedTier == tier,
                    accent = theme.accentBright,
                    onClick = { selectedTier = tier }
                )
            }
        }

        NeumorphicWell(
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Estimated Rating", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
                    Text(
                        "${runState.liveEstimatedElo} ELO",
                        style = MaterialTheme.typography.headlineSmall,
                        color = theme.accentBright
                    )
                }
                if (runState.isRunning) {
                    LinearProgressIndicator(
                        progress = { runState.progressMoves.toFloat() / runState.totalMoves.coerceAtLeast(1) },
                        color = theme.accentPrimary,
                        trackColor = theme.neuWellFill,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                    )
                }
                Text(runState.statusLine, style = MaterialTheme.typography.bodySmall, color = theme.secondary)
            }
        }

        NeumorphicButton(
            onClick = { viewModel.runEloEyeBenchmark(selectedTier) },
            enabled = !runState.isRunning,
            isPrimary = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("run_eloeye_button")
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = theme.onAccent)
            Spacer(Modifier.width(8.dp))
            Text(
                if (runState.isRunning) "Benchmarking..." else "Run EloEye Benchmark vs Maia-$selectedTier",
                color = theme.onAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }

    Text("Saved EloEye History (Room Local DB)", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
    if (sessions.isEmpty()) {
        EmptyGlassCard("No EloEye benchmarks yet. Run a test above to log your performance trend.")
    } else {
        sessions.forEach { s ->
            GlassCard(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Est. ${s.estimatedElo} ELO (vs Maia ${s.benchmarkTierElo})", style = MaterialTheme.typography.titleSmall, color = theme.accentBright)
                Text("Accuracy ${s.accuracyPct}% • ${s.movesTested} moves • ${s.blunderCount} blunders", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
        }
    }
}

@Composable
private fun DoppelMaiaModule(viewModel: AcasMainViewModel) {
    val profiles by viewModel.doppelMaiaProfiles.collectAsStateWithLifecycle()
    val theme = LocalAcasTheme.current
    var name by remember { mutableStateOf("") }
    var targetElo by remember { mutableFloatStateOf(1600f) }
    var aggression by remember { mutableFloatStateOf(0.65f) }
    var sharpness by remember { mutableFloatStateOf(0.70f) }
    var risk by remember { mutableFloatStateOf(0.50f) }
    var blunderRealism by remember { mutableFloatStateOf(0.30f) }
    var openingStyle by remember { mutableStateOf("Tactical Gambit") }

    GlassCard(
        cornerRadius = 24.dp,
        accentGlow = theme.tertiary,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Psychology, contentDescription = null, tint = theme.tertiary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("DoppelMaia Style Personalizer", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text("Shape human-like opponent prediction weights", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
        }

        GlassTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = "Profile Name (e.g. Club Blitz Rival 1600)",
            modifier = Modifier.fillMaxWidth()
        )

        NeumorphicSliderRow("Target Maia ELO", "${targetElo.roundToInt()}", targetElo, 1100f..1900f, { targetElo = it }, accent = theme.tertiary)
        NeumorphicSliderRow("Aggression", "${(aggression * 100).roundToInt()}%", aggression, 0f..1f, { aggression = it }, accent = theme.tertiary)
        NeumorphicSliderRow("Tactical Sharpness", "${(sharpness * 100).roundToInt()}%", sharpness, 0f..1f, { sharpness = it }, accent = theme.tertiary)
        NeumorphicSliderRow("Risk Appetite", "${(risk * 100).roundToInt()}%", risk, 0f..1f, { risk = it }, accent = theme.tertiary)
        NeumorphicSliderRow("Human Blunder Realism", "${(blunderRealism * 100).roundToInt()}%", blunderRealism, 0f..1f, { blunderRealism = it }, accent = theme.tertiary)

        NeumorphicButton(
            onClick = {
                viewModel.saveDoppelMaiaProfile(
                    name = name,
                    targetElo = targetElo.roundToInt(),
                    aggression = aggression,
                    sharpness = sharpness,
                    risk = risk,
                    blunderRealism = blunderRealism,
                    openingStyle = openingStyle
                )
                name = ""
            },
            isPrimary = true,
            accentColor = theme.tertiary,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_doppelmaia_button")
        ) {
            Icon(Icons.Filled.AutoFixHigh, contentDescription = null, tint = theme.onAccent)
            Spacer(Modifier.width(8.dp))
            Text("Save & Activate DoppelMaia Profile", color = theme.onAccent, fontWeight = FontWeight.Bold)
        }
    }

    Text("Stored DoppelMaia Personalities", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
    profiles.forEach { p ->
        GlassCard(
            cornerRadius = 18.dp,
            accentGlow = if (p.isActive) theme.accentPrimary else null,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(p.name, style = MaterialTheme.typography.titleSmall, color = if (p.isActive) theme.accentBright else theme.textPrimary)
                    Text(
                        "Maia ${p.targetElo} • Aggr ${(p.aggression * 100).toInt()}% • Sharp ${(p.tacticalSharpness * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary
                    )
                }
                if (!p.isActive) {
                    NeumorphicPill(
                        label = "Use",
                        selected = false,
                        accent = theme.accentBright,
                        onClick = { viewModel.activateDoppelMaia(p.id) }
                    )
                } else {
                    Icon(Icons.Filled.Check, contentDescription = "Active", tint = theme.accentBright)
                }
                NeumorphicIconButton(
                    icon = Icons.Filled.Delete,
                    contentDescription = "Delete Profile",
                    tint = theme.textSecondary,
                    size = 40.dp,
                    onClick = { viewModel.deleteDoppelMaia(p.id) }
                )
            }
        }
    }
}

@Composable
private fun BookSmithModule(viewModel: AcasMainViewModel) {
    val entries by viewModel.bookSmithEntries.collectAsStateWithLifecycle()
    val studio by viewModel.studioState.collectAsStateWithLifecycle()
    val theme = LocalAcasTheme.current
    var bookName by remember { mutableStateOf("A.C.A.S Custom Book") }
    var uciMove by remember { mutableStateOf(studio.evaluation?.pvLines?.firstOrNull()?.movesUci?.firstOrNull() ?: "e2e4") }
    var weight by remember { mutableFloatStateOf(95f) }
    var commentary by remember { mutableStateOf("") }

    GlassCard(
        cornerRadius = 24.dp,
        accentGlow = theme.secondary,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Book, contentDescription = null, tint = theme.secondary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("BookSmith Opening Repertoire Builder", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text(
                    "Bind moves to the active Studio board FEN — prioritized before search",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textSecondary
                )
            }
        }

        GlassTextField(
            value = bookName,
            onValueChange = { bookName = it },
            placeholder = "Book Name",
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(
                value = uciMove,
                onValueChange = { uciMove = it },
                placeholder = "UCI (e2e4)",
                modifier = Modifier.weight(1f)
            )
            GlassTextField(
                value = commentary,
                onValueChange = { commentary = it },
                placeholder = "Commentary note",
                modifier = Modifier.weight(1.3f)
            )
        }
        NeumorphicSliderRow("Priority Weight", "${weight.roundToInt()}", weight, 10f..100f, { weight = it }, accent = theme.secondary)

        NeumorphicButton(
            onClick = {
                viewModel.addBookSmithEntry(bookName, uciMove, weight.roundToInt(), commentary)
                commentary = ""
            },
            isPrimary = true,
            accentColor = theme.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_booksmith_button")
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = theme.onAccent)
            Spacer(Modifier.width(6.dp))
            Text("Add Move to Active Position Book", color = theme.onAccent, fontWeight = FontWeight.Bold)
        }
    }

    Text("Active BookSmith Entries (${entries.size})", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
    if (entries.isEmpty()) {
        EmptyGlassCard("No opening book moves stored yet.")
    } else {
        entries.forEach { entry ->
            GlassCard(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${entry.sanMove} (${entry.uciMove}) • Weight ${entry.weight}", style = MaterialTheme.typography.titleSmall, color = theme.secondary)
                        Text("${entry.bookName} — ${entry.commentary.ifBlank { entry.fenKey.take(32) }}", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                    }
                    NeumorphicIconButton(
                        icon = Icons.Filled.Delete,
                        contentDescription = "Remove Book Entry",
                        tint = theme.textSecondary,
                        size = 40.dp,
                        onClick = { viewModel.deleteBookSmithEntry(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchArchiveModule(
    viewModel: AcasMainViewModel,
    onOpenLoadedPositionInStudio: () -> Unit
) {
    val games by viewModel.archivedGames.collectAsStateWithLifecycle()
    val theme = LocalAcasTheme.current
    val clipboard = LocalClipboardManager.current

    Text("Saved Match Archive (${games.size})", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
    if (games.isEmpty()) {
        EmptyGlassCard("No archived matches yet. Tap 'Save' on the Analysis Board to store games locally.")
    } else {
        games.forEach { g ->
            GlassCard(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(g.title, style = MaterialTheme.typography.titleSmall, color = theme.accentBright)
                        Text("${g.source} • Accuracy ${g.accuracyPct}%", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                    }
                    NeumorphicIconButton(
                        icon = Icons.Filled.ContentCopy,
                        contentDescription = "Copy PGN",
                        tint = theme.secondary,
                        size = 40.dp,
                        onClick = { clipboard.setText(AnnotatedString(g.pgn)) }
                    )
                    NeumorphicPill(
                        label = "Load",
                        selected = false,
                        accent = theme.accentBright,
                        onClick = {
                            viewModel.loadFenIntoStudio(g.finalFen)
                            onOpenLoadedPositionInStudio()
                        }
                    )
                    NeumorphicIconButton(
                        icon = Icons.Filled.Delete,
                        contentDescription = "Delete Match",
                        tint = theme.textSecondary,
                        size = 40.dp,
                        onClick = { viewModel.deleteArchivedGame(g.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyGlassCard(message: String) {
    val theme = LocalAcasTheme.current
    GlassCard(
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = theme.textSecondary
        )
    }
}
