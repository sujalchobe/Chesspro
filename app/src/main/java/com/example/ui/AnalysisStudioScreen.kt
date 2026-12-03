package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.ChessBoardEngine
import com.example.chess.ChessBotRoster
import com.example.chess.ChessVariant
import com.example.chess.MoveQuality
import com.example.chess.MoveRecord
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.StudioPlayMode
import com.example.coach.CoachToolAction
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeumorphicButton
import com.example.ui.components.NeumorphicIconButton
import com.example.ui.components.NeumorphicPill
import com.example.ui.components.NeumorphicWell
import com.example.ui.theme.AcasLocaleBundle
import com.example.ui.theme.LocalAcasTheme
import com.example.viewmodel.AcasMainViewModel
import kotlin.math.tanh

@Composable
fun AnalysisStudioScreen(
    viewModel: AcasMainViewModel,
    locale: AcasLocaleBundle
) {
    val studio by viewModel.studioState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isFullscreen by viewModel.isFullscreen.collectAsStateWithLifecycle()
    val latestCoachAlert by viewModel.latestCoachAlert.collectAsStateWithLifecycle()
    val coachMessages by viewModel.coachMessages.collectAsStateWithLifecycle()
    val latestPayload by viewModel.latestPayload.collectAsStateWithLifecycle()
    val isMuted by viewModel.isVoiceMuted.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isVoiceSpeaking.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val theme = LocalAcasTheme.current

    var showFenDialog by remember { mutableStateOf(false) }
    var fenInput by remember { mutableStateOf("") }
    var showJsonPayload by remember { mutableStateOf(false) }
    var coachQuestion by remember { mutableStateOf("") }

    val persona = viewModel.currentPersona()
    val currentFen = remember(studio.position) { studio.position.toFen() }
    val isEvalFresh = studio.evaluation != null && studio.evaluation?.fen == currentFen

    BackHandler(enabled = isFullscreen) {
        viewModel.setFullscreen(false)
    }

    // Distraction-Free Full-Screen Chess Board Mode
    if (isFullscreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassCard(
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val topPv = if (isEvalFresh) studio.evaluation?.pvLines?.firstOrNull() else null
                            Text(
                                text = "${studio.opening.name} • ${topPv?.formattedScore ?: "..."} • Best ${topPv?.movesSan?.firstOrNull() ?: "—"}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = theme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val pmSan = if (isEvalFresh && settings.showPremoveArrow) studio.evaluation?.premoveSan else null
                            Text(
                                text = "${studio.position.sideToMove.displayName()} to move" +
                                    (if (!pmSan.isNullOrBlank()) " • ⚡ PM $pmSan" else "") +
                                    (if (studio.isBotThinking) " • Thinking..." else ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!pmSan.isNullOrBlank()) Color(0xFFE58FFF) else theme.textSecondary,
                                maxLines = 1
                            )
                        }
                        NeumorphicIconButton(
                            icon = Icons.Filled.PlayArrow,
                            contentDescription = "Play Best Move",
                            tint = theme.accentBright,
                            size = 42.dp,
                            onClick = { viewModel.playRecommendedTopMove() }
                        )
                        NeumorphicIconButton(
                            icon = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo Move",
                            tint = theme.textPrimary,
                            size = 42.dp,
                            onClick = { viewModel.undoStudioMove() }
                        )
                        NeumorphicIconButton(
                            icon = Icons.Filled.FlipCameraAndroid,
                            contentDescription = "Flip Board",
                            tint = theme.textSecondary,
                            size = 42.dp,
                            onClick = { viewModel.flipStudioBoard() }
                        )
                        NeumorphicIconButton(
                            icon = if (settings.ghostMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = locale.ghostMode,
                            active = settings.ghostMode,
                            activeAccent = theme.tertiary,
                            tint = theme.textSecondary,
                            size = 42.dp,
                            onClick = { viewModel.toggleGhostMode() }
                        )
                        NeumorphicIconButton(
                            icon = Icons.Filled.FullscreenExit,
                            contentDescription = "Exit Full Screen",
                            tint = theme.textPrimary,
                            size = 42.dp,
                            onClick = { viewModel.setFullscreen(false) },
                            modifier = Modifier.testTag("studio_exit_fullscreen")
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalEvalBar(
                        scoreCpWhite = studio.evaluation?.scoreCpWhite ?: 25,
                        mateIn = studio.evaluation?.mateIn
                    )
                    ChessgroundBoardCanvas(
                        position = studio.position,
                        evaluation = studio.evaluation,
                        selectedSquare = studio.selectedSquare,
                        legalTargets = studio.legalTargetsForSelected,
                        lastMove = studio.lastMove,
                        highlightedThreatSquare = studio.highlightedThreatSquare,
                        flipped = studio.boardFlipped,
                        ghostMode = settings.ghostMode,
                        showHeatmap = settings.showSquareHeatmap,
                        showMaiaArrow = settings.showMaiaArrow,
                        boardThemeId = settings.selectedBoardThemeId,
                        arrowPaletteId = settings.selectedArrowPaletteId,
                        arrowStyleId = settings.selectedArrowStyleId,
                        pieceStyleId = settings.selectedPieceStyleId,
                        motionSpeedId = settings.selectedMotionSpeedId,
                        arrowOpacity = settings.arrowOpacity,
                        arrowThicknessScale = settings.arrowThicknessScale,
                        maxPvArrows = settings.maxPvArrows,
                        curvedKnightArrows = settings.curvedKnightArrows,
                        showArrowRankBadges = settings.showArrowRankBadges,
                        showArrowEvalLabels = settings.showArrowEvalLabels,
                        showPremoveArrow = settings.showPremoveArrow,
                        showOpponentMoveGuess = settings.showOpponentMoveGuess,
                        renderMoveAsSquare = settings.renderMoveAsSquare,
                        queuedPremove = studio.queuedPremove,
                        showBoardCoordinates = settings.showBoardCoordinates,
                        showLegalMoveDots = settings.showLegalMoveDots,
                        showLastMoveHighlight = settings.showLastMoveHighlight,
                        showMoveQualityBadges = settings.showMoveQualityBadges,
                        lastMoveQuality = studio.moveHistory.lastOrNull()?.quality,
                        opponentThreatMove = studio.opponentThreatMove,
                        showThreatArrow = settings.showThreatArrow,
                        hapticFeedbackEnabled = settings.hapticFeedbackEnabled,
                        onSquareTap = { viewModel.onStudioSquareTapped(it) },
                        onDragMove = { from, to -> viewModel.tryMoveStudio(from, to) }
                    )
                }

                GlassCard(
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = persona.avatarRes),
                            contentDescription = persona.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(0.9.dp, theme.glassSpecularTop, CircleShape)
                        )
                        Text(
                            text = latestCoachAlert,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        NeumorphicIconButton(
                            icon = Icons.Filled.RecordVoiceOver,
                            contentDescription = "Speak Alert",
                            tint = theme.accentBright,
                            size = 40.dp,
                            onClick = { viewModel.triggerCoachAlert(forceSpeak = true) }
                        )
                    }
                }
            }
        }
        return
    }

    // Standard Analysis Studio Layout
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Variant Selector Strip + Fullscreen Trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChessVariant.entries.forEach { variant ->
                        NeumorphicPill(
                            label = variant.displayName,
                            selected = studio.variant == variant,
                            onClick = { viewModel.selectVariant(variant) },
                            accent = theme.accentBright,
                            modifier = Modifier.testTag("variant_chip_${variant.id}")
                        )
                    }
                }
                NeumorphicIconButton(
                    icon = Icons.Filled.Fullscreen,
                    contentDescription = "Full Screen Chess Board",
                    tint = theme.textPrimary,
                    size = 44.dp,
                    onClick = { viewModel.setFullscreen(true) },
                    modifier = Modifier.testTag("studio_fullscreen_toggle")
                )
            }

            // Chess.com-Style Play vs Bots & Coach Match Arena Card
            GlassCard(
                cornerRadius = 22.dp,
                accentGlow = when (studio.playMode) {
                    StudioPlayMode.PLAY_BOT -> theme.secondary
                    StudioPlayMode.PLAY_COACH -> theme.accentPrimary
                    StudioPlayMode.ANALYZE -> null
                },
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudioPlayMode.entries.forEach { mode ->
                        val icon = when (mode) {
                            StudioPlayMode.ANALYZE -> Icons.Filled.Insights
                            StudioPlayMode.PLAY_BOT -> Icons.Filled.SmartToy
                            StudioPlayMode.PLAY_COACH -> Icons.Filled.School
                        }
                        NeumorphicPill(
                            label = mode.displayName,
                            selected = studio.playMode == mode,
                            leadingIcon = icon,
                            accent = if (mode == StudioPlayMode.PLAY_BOT) theme.secondary else theme.accentBright,
                            onClick = { viewModel.setStudioPlayMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_mode_${mode.id}")
                        )
                    }
                }

                if (studio.playMode != StudioPlayMode.ANALYZE) {
                    val activeBot = remember(studio.selectedBotId) { ChessBotRoster.byId(studio.selectedBotId) }

                    // Bot Roster Carousel (Play Bot) or Coach Opponent Selector (Coach Match)
                    if (studio.playMode == StudioPlayMode.PLAY_BOT) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ChessBotRoster.bots.forEach { bot ->
                                val isSel = bot.id == studio.selectedBotId
                                val cardShape = RoundedCornerShape(16.dp)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .clip(cardShape)
                                        .background(if (isSel) theme.secondary.copy(alpha = 0.20f) else theme.neuWellFill)
                                        .border(
                                            width = if (isSel) 1.5.dp else 0.8.dp,
                                            color = if (isSel) theme.secondary else theme.outline,
                                            shape = cardShape
                                        )
                                        .clickable { viewModel.selectStudioBot(bot.id) }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("studio_bot_${bot.id}")
                                ) {
                                    Image(
                                        painter = painterResource(id = bot.avatarRes),
                                        contentDescription = bot.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, if (isSel) theme.secondary else theme.glassSpecularTop, CircleShape)
                                    )
                                    Column {
                                        Text(
                                            text = "${bot.name} (${bot.rating})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSel) theme.textPrimary else theme.textSecondary
                                        )
                                        Text(
                                            text = bot.tier,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSel) theme.secondary else theme.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Coach Match: active coach profile + quick Coach Hint action
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = persona.avatarRes),
                                contentDescription = persona.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.2.dp, theme.accentBright, CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Coach Match vs ${persona.titleBadge} ${persona.name} (${persona.rating})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = theme.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Live feedback, hints & blunder takebacks enabled",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary
                                )
                            }
                            NeumorphicPill(
                                label = "Hint",
                                selected = true,
                                leadingIcon = Icons.Filled.Lightbulb,
                                accent = theme.tertiary,
                                onClick = { viewModel.requestCoachHint() },
                                modifier = Modifier.testTag("studio_coach_hint_button")
                            )
                        }
                    }

                    // Player Side Toggle + Match Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeumorphicPill(
                            label = "Play White",
                            selected = studio.playerColorWhite,
                            accent = theme.accentBright,
                            onClick = { viewModel.setStudioPlayerColor(true) },
                            modifier = Modifier.testTag("studio_play_white")
                        )
                        NeumorphicPill(
                            label = "Play Black",
                            selected = !studio.playerColorWhite,
                            accent = theme.secondary,
                            onClick = { viewModel.setStudioPlayerColor(false) },
                            modifier = Modifier.testTag("studio_play_black")
                        )
                        Spacer(Modifier.weight(1f))
                        if (studio.playMode == StudioPlayMode.PLAY_BOT) {
                            NeumorphicPill(
                                label = "Hint",
                                selected = false,
                                leadingIcon = Icons.Filled.Lightbulb,
                                accent = theme.tertiary,
                                onClick = { viewModel.requestCoachHint() }
                            )
                        }
                    }

                    // Live Bot / Coach Banter & Thinking Status
                    if (studio.botStatusLine.isNotBlank() || studio.isBotThinking) {
                        NeumorphicWell(
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = if (studio.playMode == StudioPlayMode.PLAY_COACH) persona.avatarRes else activeBot.avatarRes
                                    ),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = if (studio.isBotThinking) {
                                        val oppName = if (studio.playMode == StudioPlayMode.PLAY_COACH) persona.name else activeBot.name
                                        "$oppName is thinking... (tap or drag to queue ⚡ premove)"
                                    } else {
                                        studio.botStatusLine
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = theme.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Active Queued Premove Chip
                    if (studio.queuedPremove != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x2EE040FB))
                                .border(1.dp, Color(0xAAE040FB), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "⚡ Premove Armed: ${studio.queuedPremove!!.uci.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF3B3FF)
                            )
                            NeumorphicIconButton(
                                icon = Icons.Filled.Close,
                                contentDescription = "Cancel Premove",
                                tint = Color(0xFFF3B3FF),
                                size = 30.dp,
                                onClick = { viewModel.clearQueuedPremove() }
                            )
                        }
                    }

                    // Coach Blunder Retry Banner (Chess.com "Oops! Try Again")
                    if (!studio.coachRetryPrompt.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(theme.danger.copy(alpha = 0.16f))
                                .border(1.dp, theme.danger.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = studio.coachRetryPrompt!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            NeumorphicPill(
                                label = "Retry",
                                selected = true,
                                leadingIcon = Icons.Filled.Replay,
                                accent = theme.danger,
                                onClick = { viewModel.retryLastBlunder() },
                                modifier = Modifier.testTag("studio_coach_retry_move")
                            )
                        }
                    }

                    // Checkmate / Stalemate Match Result Banner
                    if (!studio.gameResultText.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(theme.accentPrimary.copy(alpha = 0.18f))
                                .border(1.dp, theme.accentBright.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = studio.gameResultText!!,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = theme.accentBright
                            )
                            NeumorphicPill(
                                label = "Rematch",
                                selected = true,
                                leadingIcon = Icons.Filled.Refresh,
                                accent = theme.accentBright,
                                onClick = { viewModel.resetStudioBoard() },
                                modifier = Modifier.testTag("studio_bot_rematch")
                            )
                        }
                    }
                }
            }

            // Evaluation Bar & Material Status
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                HorizontalEvalBar(
                    scoreCpWhite = studio.evaluation?.scoreCpWhite ?: 25,
                    mateIn = studio.evaluation?.mateIn
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val delta = studio.capturedDelta
                    val advStr = when {
                        delta.materialAdvantageWhite > 0 -> "White +${delta.materialAdvantageWhite}"
                        delta.materialAdvantageWhite < 0 -> "Black +${-delta.materialAdvantageWhite}"
                        else -> "Material Even"
                    }
                    Text(
                        text = "${studio.position.sideToMove.displayName()} to move • $advStr",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.textSecondary
                    )
                    if (studio.variant == ChessVariant.THREE_CHECK) {
                        Text(
                            text = "Checks W:${studio.position.whiteChecksGiven}/3 B:${studio.position.blackChecksGiven}/3",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.tertiary
                        )
                    } else if (isEvalFresh && studio.evaluation != null) {
                        Text(
                            text = "Depth ${studio.evaluation!!.depth} • ${studio.evaluation!!.nodesEvaluated} nodes",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.accentBright
                        )
                    }
                }
                if (studio.isEvaluating) {
                    LinearProgressIndicator(
                        color = theme.accentPrimary,
                        trackColor = theme.neuWellFill,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // Crazyhouse Pocket Drop Strip
            if (studio.variant == ChessVariant.CRAZYHOUSE) {
                val pocket = if (studio.position.sideToMove == PieceColor.WHITE) {
                    studio.position.whitePocket
                } else {
                    studio.position.blackPocket
                }
                GlassCard(
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Crazyhouse Pocket:", style = MaterialTheme.typography.labelMedium, color = theme.secondary)
                        if (pocket.isEmpty()) {
                            Text("Capture pieces to drop", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                        } else {
                            pocket.distinct().forEach { pt ->
                                val isSel = studio.pendingDropPiece == pt
                                NeumorphicPill(
                                    label = Piece(studio.position.sideToMove, pt).unicodeGlyph(),
                                    selected = isSel,
                                    accent = theme.secondary,
                                    onClick = { viewModel.selectCrazyhouseDrop(if (isSel) null else pt) }
                                )
                            }
                        }
                    }
                }
            }

            // Recessed Neumorphic Board Canvas (Tap + Smooth Drag & Drop + Pro Arrows)
            ChessgroundBoardCanvas(
                position = studio.position,
                evaluation = studio.evaluation,
                selectedSquare = studio.selectedSquare,
                legalTargets = studio.legalTargetsForSelected,
                lastMove = studio.lastMove,
                highlightedThreatSquare = studio.highlightedThreatSquare,
                flipped = studio.boardFlipped,
                ghostMode = settings.ghostMode,
                showHeatmap = settings.showSquareHeatmap,
                showMaiaArrow = settings.showMaiaArrow,
                boardThemeId = settings.selectedBoardThemeId,
                arrowPaletteId = settings.selectedArrowPaletteId,
                arrowStyleId = settings.selectedArrowStyleId,
                pieceStyleId = settings.selectedPieceStyleId,
                motionSpeedId = settings.selectedMotionSpeedId,
                arrowOpacity = settings.arrowOpacity,
                arrowThicknessScale = settings.arrowThicknessScale,
                maxPvArrows = settings.maxPvArrows,
                curvedKnightArrows = settings.curvedKnightArrows,
                showArrowRankBadges = settings.showArrowRankBadges,
                showArrowEvalLabels = settings.showArrowEvalLabels,
                showPremoveArrow = settings.showPremoveArrow,
                showOpponentMoveGuess = settings.showOpponentMoveGuess,
                renderMoveAsSquare = settings.renderMoveAsSquare,
                queuedPremove = studio.queuedPremove,
                showBoardCoordinates = settings.showBoardCoordinates,
                showLegalMoveDots = settings.showLegalMoveDots,
                showLastMoveHighlight = settings.showLastMoveHighlight,
                showMoveQualityBadges = settings.showMoveQualityBadges,
                lastMoveQuality = studio.moveHistory.lastOrNull()?.quality,
                opponentThreatMove = studio.opponentThreatMove,
                showThreatArrow = settings.showThreatArrow,
                hapticFeedbackEnabled = settings.hapticFeedbackEnabled,
                onSquareTap = { viewModel.onStudioSquareTapped(it) },
                onDragMove = { from, to -> viewModel.tryMoveStudio(from, to) }
            )

            // A.C.A.S Premove Intelligence Chain Card
            val freshEval = if (isEvalFresh) studio.evaluation else null
            val bestSan = freshEval?.pvLines?.firstOrNull()?.movesSan?.firstOrNull()
            val oppSan = freshEval?.opponentReplySan
            val premoveSan = freshEval?.premoveSan
            if (settings.showPremoveArrow && !premoveSan.isNullOrBlank()) {
                val safe = freshEval.premoveIsSafe
                GlassCard(
                    cornerRadius = 18.dp,
                    accentGlow = Color(0xFFD500F9),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_premove_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Premove Intelligence",
                            tint = Color(0xFFE040FB),
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = buildString {
                                        if (!bestSan.isNullOrBlank()) append("$bestSan → ")
                                        if (!oppSan.isNullOrBlank()) append("Opp $oppSan → ")
                                        append("⚡ $premoveSan")
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (safe) theme.accentPrimary.copy(alpha = 0.22f) else theme.tertiary.copy(alpha = 0.22f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (safe) "SAFE" else "SPEC",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (safe) theme.accentBright else theme.tertiary
                                    )
                                }
                            }
                            if (freshEval.premoveReason.isNotBlank()) {
                                Text(
                                    text = freshEval.premoveReason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (studio.playMode != StudioPlayMode.ANALYZE) {
                            NeumorphicPill(
                                label = "Queue ⚡",
                                selected = studio.queuedPremove != null,
                                accent = Color(0xFFE040FB),
                                onClick = { viewModel.queueRecommendedPremoveInStudio() },
                                modifier = Modifier.testTag("studio_queue_premove_button")
                            )
                        }
                    }
                }
            }

            // Tactile Neumorphic Quick Action Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeumorphicPill(
                    label = "Play Best",
                    selected = true,
                    leadingIcon = Icons.Filled.PlayArrow,
                    accent = theme.accentBright,
                    onClick = { viewModel.playRecommendedTopMove() },
                    modifier = Modifier.testTag("studio_play_best")
                )
                NeumorphicPill(
                    label = "Full Screen",
                    selected = false,
                    leadingIcon = Icons.Filled.Fullscreen,
                    accent = theme.textPrimary,
                    onClick = { viewModel.setFullscreen(true) },
                    modifier = Modifier.testTag("studio_fullscreen_pill")
                )
                NeumorphicPill(
                    label = "Undo",
                    selected = false,
                    leadingIcon = Icons.AutoMirrored.Filled.Undo,
                    accent = theme.textPrimary,
                    onClick = { viewModel.undoStudioMove() },
                    modifier = Modifier.testTag("studio_undo")
                )
                NeumorphicPill(
                    label = "Flip",
                    selected = studio.boardFlipped,
                    leadingIcon = Icons.Filled.FlipCameraAndroid,
                    accent = theme.secondary,
                    onClick = { viewModel.flipStudioBoard() },
                    modifier = Modifier.testTag("studio_flip")
                )
                NeumorphicPill(
                    label = "Premove",
                    selected = settings.showPremoveArrow,
                    leadingIcon = Icons.Filled.Bolt,
                    accent = Color(0xFFE040FB),
                    onClick = { viewModel.setShowPremoveArrow(!settings.showPremoveArrow) },
                    modifier = Modifier.testTag("studio_premove_toggle")
                )
                NeumorphicPill(
                    label = "Squares",
                    selected = settings.renderMoveAsSquare,
                    leadingIcon = Icons.Filled.GridOn,
                    accent = theme.accentBright,
                    onClick = { viewModel.setRenderMoveAsSquare(!settings.renderMoveAsSquare) },
                    modifier = Modifier.testTag("studio_squares_toggle")
                )
                NeumorphicPill(
                    label = "Threat",
                    selected = settings.showThreatArrow,
                    leadingIcon = Icons.Filled.WarningAmber,
                    accent = theme.danger,
                    onClick = { viewModel.toggleShowThreatArrow() },
                    modifier = Modifier.testTag("studio_threat_toggle")
                )
                NeumorphicPill(
                    label = "Heatmap",
                    selected = settings.showSquareHeatmap,
                    leadingIcon = Icons.Filled.GridOn,
                    accent = theme.accentBright,
                    onClick = { viewModel.toggleShowHeatmap() },
                    modifier = Modifier.testTag("studio_heatmap_toggle")
                )
                NeumorphicPill(
                    label = "Opp Guess",
                    selected = settings.showOpponentMoveGuess,
                    leadingIcon = Icons.Filled.Psychology,
                    accent = theme.tertiary,
                    onClick = { viewModel.setShowOpponentMoveGuess(!settings.showOpponentMoveGuess) },
                    modifier = Modifier.testTag("studio_maia_toggle")
                )
                NeumorphicPill(
                    label = locale.ghostMode,
                    selected = settings.ghostMode,
                    leadingIcon = if (settings.ghostMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    accent = theme.tertiary,
                    onClick = { viewModel.toggleGhostMode() },
                    modifier = Modifier.testTag("studio_ghost_toggle")
                )
                NeumorphicPill(
                    label = "Save",
                    selected = false,
                    leadingIcon = Icons.Filled.BookmarkAdd,
                    accent = theme.secondary,
                    onClick = { viewModel.saveStudioGameToArchive() },
                    modifier = Modifier.testTag("studio_save_game")
                )
                NeumorphicPill(
                    label = "FEN/PGN",
                    selected = false,
                    leadingIcon = Icons.Filled.UploadFile,
                    accent = theme.textPrimary,
                    onClick = {
                        fenInput = studio.position.toFen()
                        showFenDialog = true
                    },
                    modifier = Modifier.testTag("studio_fen_pgn")
                )
                NeumorphicPill(
                    label = "Reset",
                    selected = false,
                    leadingIcon = Icons.Filled.Refresh,
                    accent = theme.danger,
                    onClick = { viewModel.resetStudioBoard() },
                    modifier = Modifier.testTag("studio_reset")
                )
            }

            // ECO Opening Explorer Card (Lichess / Chess.com Masters Style)
            if (studio.variant == ChessVariant.STANDARD) {
                GlassCard(
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "Opening Explorer",
                            tint = theme.accentBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${studio.opening.eco} • ${studio.opening.name}",
                            style = MaterialTheme.typography.titleSmall,
                            color = theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (studio.opening.continuations.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            studio.opening.continuations.forEach { cont ->
                                NeumorphicWell(
                                    cornerRadius = 12.dp,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.playUciInStudio(cont.uci) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = cont.san,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = theme.accentBright,
                                            modifier = Modifier.width(38.dp)
                                        )
                                        Text(
                                            text = cont.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = theme.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        // W / D / L horizontal bar
                                        Row(
                                            modifier = Modifier
                                                .width(96.dp)
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(cont.whiteWinPct.toFloat())
                                                    .fillMaxHeight()
                                                    .background(Color(0xFFE8E5DE))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(cont.drawPct.toFloat())
                                                    .fillMaxHeight()
                                                    .background(Color(0xFF7B7A76))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(cont.blackWinPct.toFloat())
                                                    .fillMaxHeight()
                                                    .background(Color(0xFF28282E))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // MultiPV Engine Lines & Maia Reply Card
            GlassCard(
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Multi-Engine PV Evaluation",
                        style = MaterialTheme.typography.titleSmall,
                        color = theme.textPrimary
                    )
                    val maiaSan = if (isEvalFresh) studio.evaluation?.maiaPredictionSan else null
                    if (!maiaSan.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(theme.tertiary.copy(alpha = 0.14f))
                                .border(0.8.dp, theme.tertiary.copy(alpha = 0.35f), RoundedCornerShape(99.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Maia: $maiaSan (${((studio.evaluation?.maiaConfidence ?: 0.5f) * 100).toInt()}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.tertiary
                            )
                        }
                    }
                }

                val lines = if (isEvalFresh) studio.evaluation?.pvLines.orEmpty() else emptyList()
                if (lines.isEmpty()) {
                    Text(
                        text = "Calculating verified lines...",
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary
                    )
                } else {
                    lines.forEach { pv ->
                        val firstUci = pv.movesUci.firstOrNull()
                        NeumorphicWell(
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !firstUci.isNullOrBlank()) {
                                    if (!firstUci.isNullOrBlank()) viewModel.playUciInStudio(firstUci)
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (pv.rank == 1) theme.accentPrimary else theme.surfaceHigh)
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = pv.formattedScore,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (pv.rank == 1) theme.onAccent else theme.textPrimary
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = pv.movesSan.joinToString("  "),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = theme.textPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = pv.sourceEngine.take(14),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary
                                )
                            }
                        }
                    }
                }

                // Move Quality Ticker
                if (studio.moveHistory.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        studio.moveHistory.takeLast(12).forEach { rec ->
                            val qColor = qualityColor(rec.quality)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.neuWellFill)
                                    .border(0.8.dp, qColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${rec.ply}. ${rec.san} ${rec.quality.badge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = qColor
                                )
                            }
                        }
                    }
                }
            }

            // Chess.com-Style Game Review & Momentum Evaluation Graph
            if (studio.moveHistory.isNotEmpty()) {
                GameReviewAdvantageCard(moves = studio.moveHistory)
            }

            // Hybrid LFM3 Chess Coach + 6 Coach Profiles + Tool-Calling Drawer
            GlassCard(
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = persona.avatarRes),
                        contentDescription = persona.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.dp, theme.accentBright.copy(alpha = 0.55f), CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(theme.accentPrimary)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = persona.titleBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.onAccent
                                )
                            }
                            Text(
                                text = "${persona.name} (${persona.rating})",
                                style = MaterialTheme.typography.titleSmall,
                                color = theme.textPrimary
                            )
                            if (isSpeaking) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Speaking",
                                    tint = theme.accentBright,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = "${persona.title} • ${persona.playStyle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary
                        )
                    }
                    NeumorphicIconButton(
                        icon = Icons.Filled.RecordVoiceOver,
                        contentDescription = "Speak Tactical Alert",
                        tint = theme.accentBright,
                        size = 44.dp,
                        onClick = { viewModel.triggerCoachAlert(forceSpeak = true) },
                        modifier = Modifier.testTag("studio_speak_coach")
                    )
                    NeumorphicIconButton(
                        icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Mute Coach Voice",
                        active = isMuted,
                        activeAccent = theme.danger,
                        tint = theme.textSecondary,
                        size = 44.dp,
                        onClick = { viewModel.toggleVoiceMute() }
                    )
                }

                // Quick Coach Profile Switcher Strip (All 6 Coach Profiles)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.coachEngine.personas.forEach { npc ->
                        NeumorphicPill(
                            label = "${npc.titleBadge} ${npc.name}",
                            selected = npc.id == persona.id,
                            accent = theme.accentBright,
                            onClick = { viewModel.selectPersona(npc.id) },
                            modifier = Modifier.testTag("persona_chip_${npc.id}")
                        )
                    }
                }

                NeumorphicWell(
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = latestCoachAlert,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textPrimary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoachToolAction.entries.forEach { tool ->
                        NeumorphicPill(
                            label = tool.label,
                            selected = false,
                            accent = theme.accentBright,
                            onClick = { viewModel.executeCoachTool(tool) },
                            modifier = Modifier.testTag("coach_tool_${tool.id}")
                        )
                    }
                    NeumorphicPill(
                        label = "Engine JSON",
                        selected = showJsonPayload,
                        leadingIcon = Icons.Filled.Code,
                        accent = theme.secondary,
                        onClick = { showJsonPayload = !showJsonPayload }
                    )
                }

                if (showJsonPayload && latestPayload != null) {
                    NeumorphicWell(
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = latestPayload!!.toCompactJson(),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = theme.accentBright
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassTextField(
                        value = coachQuestion,
                        onValueChange = { coachQuestion = it },
                        placeholder = "Ask ${persona.name}: why this move? threat?",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("coach_question_input")
                    )
                    NeumorphicIconButton(
                        icon = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Ask Coach",
                        active = true,
                        activeAccent = theme.accentPrimary,
                        size = 48.dp,
                        onClick = {
                            viewModel.askCoachQuestion(coachQuestion)
                            coachQuestion = ""
                        },
                        modifier = Modifier.testTag("coach_send_button")
                    )
                }

                if (coachMessages.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        coachMessages.takeLast(3).forEach { msg ->
                            NeumorphicWell(
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = if (msg.isUserQuery) "You" else "${persona.name} • ${msg.runtimeSource}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (msg.isUserQuery) theme.secondary else theme.accentBright
                                    )
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = theme.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showFenDialog) {
        val currentPgn = ChessBoardEngine.buildPgn(studio.moveHistory, studio.variant)
        AlertDialog(
            onDismissRequest = { showFenDialog = false },
            containerColor = theme.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("FEN / PGN Position Manager", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassTextField(
                        value = fenInput,
                        onValueChange = { fenInput = it },
                        placeholder = "Paste FEN position string",
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Current PGN:\n$currentPgn",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
            },
            confirmButton = {
                NeumorphicButton(
                    onClick = {
                        viewModel.loadFenIntoStudio(fenInput)
                        showFenDialog = false
                    },
                    isPrimary = true,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("Load FEN", color = theme.onAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        clipboard.setText(AnnotatedString(currentPgn))
                        showFenDialog = false
                    }) {
                        Text("Copy PGN", color = theme.secondary)
                    }
                    TextButton(onClick = { showFenDialog = false }) {
                        Text("Close", color = theme.textSecondary)
                    }
                }
            }
        )
    }
}

@Composable
private fun GameReviewAdvantageCard(moves: List<MoveRecord>) {
    val theme = LocalAcasTheme.current
    val whiteMoves = moves.filter { it.ply % 2 == 1 }
    val blackMoves = moves.filter { it.ply % 2 == 0 }

    fun calcAcc(list: List<MoveRecord>): Int {
        if (list.isEmpty()) return 100
        val pts = list.sumOf {
            when (it.quality) {
                MoveQuality.BRILLIANT -> 100
                MoveQuality.BEST, MoveQuality.BOOK -> 98
                MoveQuality.GOOD -> 88
                MoveQuality.INACCURACY -> 70
                MoveQuality.MISTAKE -> 48
                MoveQuality.BLUNDER -> 20
            }
        }
        return (pts / list.size).coerceIn(25, 100)
    }

    val whiteAcc = calcAcc(whiteMoves)
    val blackAcc = calcAcc(blackMoves)
    val brilliantCount = moves.count { it.quality == MoveQuality.BRILLIANT }
    val bestCount = moves.count { it.quality == MoveQuality.BEST || it.quality == MoveQuality.BOOK }
    val mistakeCount = moves.count { it.quality == MoveQuality.MISTAKE || it.quality == MoveQuality.INACCURACY }
    val blunderCount = moves.count { it.quality == MoveQuality.BLUNDER }

    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Insights, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(18.dp))
                Text("Game Review & Advantage Graph", style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
            }
            Text("W $whiteAcc% • B $blackAcc%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = theme.accentBright)
        }

        // Evaluation Momentum Area Chart (Chess.com / Lichess Style)
        NeumorphicWell(
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                drawLine(
                    color = theme.outline,
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 1.2f
                )
                val stepX = if (moves.size <= 1) size.width else size.width / (moves.size - 1).coerceAtLeast(1)
                val linePath = Path()
                val fillPath = Path()
                moves.forEachIndexed { idx, rec ->
                    val norm = tanh(rec.evalAfterCp / 420.0).toFloat()
                    val x = idx * stepX
                    val y = (midY - norm * (size.height * 0.44f)).coerceIn(4f, size.height - 4f)
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, midY)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                val lastX = (moves.size - 1).coerceAtLeast(0) * stepX
                fillPath.lineTo(lastX, midY)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(theme.accentBright.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    color = theme.accentBright,
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                )
                moves.forEachIndexed { idx, rec ->
                    val norm = tanh(rec.evalAfterCp / 420.0).toFloat()
                    val x = idx * stepX
                    val y = (midY - norm * (size.height * 0.44f)).coerceIn(4f, size.height - 4f)
                    if (rec.quality == MoveQuality.BRILLIANT || rec.quality == MoveQuality.BLUNDER || rec.quality == MoveQuality.MISTAKE) {
                        drawCircle(color = qualityColor(rec.quality), radius = 4.5f, center = Offset(x, y))
                    }
                }
            }
        }

        // Quality Tally Badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ReviewMetricChip("Brilliant", brilliantCount, qualityColor(MoveQuality.BRILLIANT))
            ReviewMetricChip("Best/Book", bestCount, qualityColor(MoveQuality.BEST))
            ReviewMetricChip("Mistakes", mistakeCount, qualityColor(MoveQuality.MISTAKE))
            ReviewMetricChip("Blunders", blunderCount, qualityColor(MoveQuality.BLUNDER))
        }
    }
}

@Composable
private fun ReviewMetricChip(label: String, count: Int, accent: Color) {
    val theme = LocalAcasTheme.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = theme.textSecondary
        )
    }
}
