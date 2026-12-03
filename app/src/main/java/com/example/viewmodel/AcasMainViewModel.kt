package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.CapturedDelta
import com.example.chess.ChessBoardEngine
import com.example.chess.ChessBotProfile
import com.example.chess.ChessBotRoster
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.ChessSoundEngine
import com.example.chess.ChessSoundEvent
import com.example.chess.ChessVariant
import com.example.chess.CoachPayload
import com.example.chess.EngineKind
import com.example.chess.EngineEvaluation
import com.example.chess.EngineProfile
import com.example.chess.StudioPlayMode
import com.example.chess.MaiaPersonalityConfig
import com.example.chess.MoveQuality
import com.example.chess.MoveRecord
import com.example.chess.MultiEngineCoordinator
import com.example.chess.OpeningExplorer
import com.example.chess.OpeningRecognition
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.coach.CoachDetailLevel
import com.example.coach.CoachMessage
import com.example.coach.CoachToolAction
import com.example.coach.Lfm3ChessCoach
import com.example.coach.ModelAssetManager
import com.example.coach.ModelCategory
import com.example.coach.ModelDownloadState
import com.example.coach.NpcPersona
import com.example.coach.StreamingVoiceEngine
import com.example.data.AcasDatabase
import com.example.data.AcasLocalRepository
import com.example.data.AcasLocalRepository.Companion.toMaiaConfig
import com.example.data.AcasPreferencesStore
import com.example.data.AcasSettings
import com.example.data.ArchivedGameEntity
import com.example.data.BookSmithEntryEntity
import com.example.data.DoppelMaiaProfileEntity
import com.example.data.EloEyeSessionEntity
import com.example.live.LiveChessSite
import com.example.service.LiveHudTelemetryBus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class StudioUiState(
    val variant: ChessVariant = ChessVariant.STANDARD,
    val position: ChessPosition = ChessBoardEngine.initialPosition(ChessVariant.STANDARD),
    val evaluation: EngineEvaluation? = null,
    val selectedSquare: Square? = null,
    val legalTargetsForSelected: List<Square> = emptyList(),
    val lastMove: ChessMove? = null,
    val highlightedThreatSquare: Square? = null,
    val opponentThreatMove: ChessMove? = null,
    val opening: OpeningRecognition = OpeningExplorer.recognize(emptyList(), ChessBoardEngine.initialPosition()),
    val boardFlipped: Boolean = false,
    val pendingDropPiece: PieceType? = null,
    val moveHistory: List<MoveRecord> = emptyList(),
    val positionHistory: List<ChessPosition> = emptyList(),
    val capturedDelta: CapturedDelta = CapturedDelta(),
    val isEvaluating: Boolean = false,
    // Chess.com-style Play vs Bots & Coach Match state
    val playMode: StudioPlayMode = StudioPlayMode.ANALYZE,
    val selectedBotId: String = "bot_nelson",
    val playerColorWhite: Boolean = true,
    val isBotThinking: Boolean = false,
    val botStatusLine: String = "",
    val queuedPremove: ChessMove? = null,
    val coachRetryPrompt: String? = null,
    val gameResultText: String? = null
)

data class LiveArenaUiState(
    val activeSite: LiveChessSite = LiveChessSite.CHESS_COM,
    val currentUrl: String = LiveChessSite.CHESS_COM.playUrl,
    val boardDetected: Boolean = false,
    val detectedHost: String = "chess.com",
    val detectedFen: String = ChessBoardEngine.STANDARD_START_FEN,
    val orientationWhite: Boolean = true,
    val evaluation: EngineEvaluation? = null,
    val isEvaluating: Boolean = false,
    val isHudExpanded: Boolean = true
)

data class EloEyeRunState(
    val isRunning: Boolean = false,
    val progressMoves: Int = 0,
    val totalMoves: Int = 8,
    val liveEstimatedElo: Int = 1520,
    val statusLine: String = "Ready to spar against calibrated Maia tiers."
)

class AcasMainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = AcasPreferencesStore(application)
    private val repository = AcasLocalRepository(AcasDatabase.getInstance(application).acasDao())
    private val engineCoordinator = MultiEngineCoordinator()
    private val soundEngine = ChessSoundEngine()
    val coachEngine = Lfm3ChessCoach()
    val modelManager = ModelAssetManager(application, viewModelScope)
    private val voiceEngine = StreamingVoiceEngine(application)

    val settings: StateFlow<AcasSettings> = prefsStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AcasSettings()
    )

    val archivedGames: StateFlow<List<ArchivedGameEntity>> = repository.archivedGames.stateIn(
        viewModelScope, SharingStarted.Lazily, emptyList()
    )
    val eloEyeSessions: StateFlow<List<EloEyeSessionEntity>> = repository.eloEyeSessions.stateIn(
        viewModelScope, SharingStarted.Lazily, emptyList()
    )
    val doppelMaiaProfiles: StateFlow<List<DoppelMaiaProfileEntity>> = repository.doppelMaiaProfiles.stateIn(
        viewModelScope, SharingStarted.Lazily, emptyList()
    )
    val bookSmithEntries: StateFlow<List<BookSmithEntryEntity>> = repository.bookSmithEntries.stateIn(
        viewModelScope, SharingStarted.Lazily, emptyList()
    )

    val modelStates: StateFlow<Map<String, ModelDownloadState>> = modelManager.states
    val isVoiceSpeaking: StateFlow<Boolean> = voiceEngine.isSpeaking
    val isVoiceMuted: StateFlow<Boolean> = voiceEngine.isMuted
    val voiceBackendLabel: StateFlow<String> = voiceEngine.activeVoiceBackend
    val overlayHudSnapshot = LiveHudTelemetryBus.snapshot

    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    private val _liveState = MutableStateFlow(LiveArenaUiState())
    val liveState: StateFlow<LiveArenaUiState> = _liveState.asStateFlow()

    private val _eloEyeState = MutableStateFlow(EloEyeRunState())
    val eloEyeState: StateFlow<EloEyeRunState> = _eloEyeState.asStateFlow()

    private val _latestCoachAlert = MutableStateFlow(
        "GM Vektor online. Start a bot match in Live Arena or make a move in the Analysis Studio."
    )
    val latestCoachAlert: StateFlow<String> = _latestCoachAlert.asStateFlow()

    private val _coachMessages = MutableStateFlow<List<CoachMessage>>(emptyList())
    val coachMessages: StateFlow<List<CoachMessage>> = _coachMessages.asStateFlow()

    private val _latestPayload = MutableStateFlow<CoachPayload?>(null)
    val latestPayload: StateFlow<CoachPayload?> = _latestPayload.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isFullscreen = MutableStateFlow(false)
    val isFullscreen: StateFlow<Boolean> = _isFullscreen.asStateFlow()

    private var studioEvalJob: Job? = null
    private var studioBotJob: Job? = null
    private var liveEvalJob: Job? = null
    private var coachStreamJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
            voiceEngine.updateSherpaPackStatus(modelManager.findBestInstalledSherpaVoicePath())
            delay(350L)
            evaluateStudioPosition(speakAlert = false)
        }
    }

    fun setFullscreen(enabled: Boolean) {
        _isFullscreen.value = enabled
    }

    fun toggleFullscreen() {
        _isFullscreen.update { !it }
    }

    override fun onCleared() {
        voiceEngine.shutdown()
        super.onCleared()
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun acceptFairPlay() {
        viewModelScope.launch { prefsStore.acceptFairPlay() }
    }

    fun currentPersona(): NpcPersona = coachEngine.personaById(settings.value.selectedPersonaId)

    private fun activeMaiaConfig(): MaiaPersonalityConfig {
        val active = doppelMaiaProfiles.value.firstOrNull { it.isActive }
        return active?.toMaiaConfig() ?: MaiaPersonalityConfig()
    }

    // =========================================================================
    // LIVE ARENA (WEBVIEW + COMMLINK + FLOATING HUD)
    // =========================================================================

    fun selectLiveSite(site: LiveChessSite, botPractice: Boolean = false) {
        val targetUrl = if (botPractice) site.botPracticeUrl else site.playUrl
        _liveState.update {
            it.copy(
                activeSite = site,
                currentUrl = targetUrl,
                boardDetected = false,
                detectedHost = site.displayName
            )
        }
        viewModelScope.launch { prefsStore.setSite(site.id) }
    }

    fun setLiveHudExpanded(expanded: Boolean) {
        _liveState.update { it.copy(isHudExpanded = expanded) }
    }

    fun onWebViewBoardStatus(detected: Boolean, host: String, orientationChar: String) {
        _liveState.update {
            val resolvedOrient = when (orientationChar) {
                "b" -> false
                "w" -> true
                else -> it.orientationWhite
            }
            it.copy(
                boardDetected = detected,
                detectedHost = host.ifBlank { it.activeSite.displayName },
                orientationWhite = resolvedOrient
            )
        }
    }

    fun onWebViewBoardState(fen: String, orientationChar: String, host: String) {
        val orientWhite = orientationChar != "b"
        val prevFen = _liveState.value.detectedFen
        if (fen == prevFen && _liveState.value.orientationWhite == orientWhite && _liveState.value.boardDetected) {
            return
        }
        evaluateLiveFen(fen, orientWhite, host, speakAlert = settings.value.autoSpeakCoach)
    }

    fun evaluateLiveFen(
        fen: String,
        orientationWhite: Boolean,
        host: String,
        speakAlert: Boolean
    ) {
        val prevEvalCp = _liveState.value.evaluation?.scoreCpWhite ?: 0
        _liveState.update {
            it.copy(
                boardDetected = true,
                detectedFen = fen,
                orientationWhite = orientationWhite,
                detectedHost = host.ifBlank { it.activeSite.displayName },
                isEvaluating = true
            )
        }

        liveEvalJob?.cancel()
        liveEvalJob = viewModelScope.launch {
            val s = settings.value
            val pos = ChessBoardEngine.fromFen(fen, ChessVariant.STANDARD)
            val basePerspective = if (orientationWhite) PieceColor.WHITE else PieceColor.BLACK
            val perspective = if (s.reverseSideMode) basePerspective.opposite() else basePerspective

            // Respect A.C.A.S Only Calculate Own Turn (skips opponent-turn eval unless premoves are enabled)
            if (s.onlyCalculateOwnTurn && pos.sideToMove != perspective && !s.showPremoveArrow) {
                _liveState.update { it.copy(isEvaluating = false) }
                return@launch
            }

            if (s.moveDisplayDelayMs > 0) {
                delay(s.moveDisplayDelayMs.toLong())
            }

            val bookHit = repository.lookupBookMoveUci(fen)
            val eval = engineCoordinator.evaluatePosition(
                pos = pos,
                profiles = s.engineProfiles,
                maiaConfig = activeMaiaConfig(),
                bookHitUci = bookHit,
                perspective = perspective
            )
            _liveState.update { it.copy(evaluation = eval, isEvaluating = false) }

            val payload = buildCoachPayload(
                pos = pos,
                eval = eval,
                prevEvalCp = prevEvalCp,
                lastMoveSan = "Live board move",
                moveQuality = if (bookHit != null) MoveQuality.BOOK else MoveQuality.GOOD
            )
            _latestPayload.value = payload
            if (s.ttsAnnouncePremove && !eval.premoveSpoken.isNullOrBlank() && speakAlert) {
                val topSpoken = eval.pvLines.firstOrNull()?.bestMoveSpoken ?: "best move"
                val persona = currentPersona()
                voiceEngine.speakStreamChunk(
                    sentence = "$topSpoken. Premove ${eval.premoveSpoken}.",
                    flushPrevious = true,
                    pitch = persona.voicePitch,
                    rate = persona.voiceRate * s.coachVoiceSpeedMultiplier
                )
            } else {
                streamCoachFromPayload(payload, forceSpeak = speakAlert, siteLabel = host.ifBlank { _liveState.value.activeSite.displayName })
            }
        }
    }

    fun syncLiveBoardToStudio() {
        val fen = _liveState.value.detectedFen
        loadFenIntoStudio(fen)
        _statusBanner.value = "Loaded live position into Analysis Studio"
    }

    // =========================================================================
    // ANALYSIS STUDIO (CHESSGROUNDX + 9 VARIANTS)
    // =========================================================================

    fun currentStudioBot(): ChessBotProfile = ChessBotRoster.byId(_studioState.value.selectedBotId)

    fun setStudioPlayMode(mode: StudioPlayMode) {
        studioBotJob?.cancel()
        val prev = _studioState.value
        val bot = ChessBotRoster.byId(prev.selectedBotId)
        val startPos = ChessBoardEngine.initialPosition(prev.variant)
        val greeting = when (mode) {
            StudioPlayMode.ANALYZE -> ""
            StudioPlayMode.PLAY_BOT -> bot.greeting
            StudioPlayMode.PLAY_COACH -> "${currentPersona().name}: Let's spar vs ${bot.name} (${bot.rating})! I'll coach every move and flag blunders."
        }
        _studioState.value = StudioUiState(
            variant = prev.variant,
            position = startPos,
            boardFlipped = !prev.playerColorWhite,
            capturedDelta = ChessBoardEngine.computeCapturedDelta(startPos),
            playMode = mode,
            selectedBotId = prev.selectedBotId,
            playerColorWhite = prev.playerColorWhite,
            botStatusLine = greeting
        )
        evaluateStudioPosition(speakAlert = false)
        triggerBotTurnIfNeeded()
    }

    fun selectStudioBot(botId: String) {
        val bot = ChessBotRoster.byId(botId)
        val prev = _studioState.value
        val nextMode = if (prev.playMode == StudioPlayMode.ANALYZE) StudioPlayMode.PLAY_BOT else prev.playMode
        studioBotJob?.cancel()
        val startPos = ChessBoardEngine.initialPosition(prev.variant)
        _studioState.value = StudioUiState(
            variant = prev.variant,
            position = startPos,
            boardFlipped = !prev.playerColorWhite,
            capturedDelta = ChessBoardEngine.computeCapturedDelta(startPos),
            playMode = nextMode,
            selectedBotId = bot.id,
            playerColorWhite = prev.playerColorWhite,
            botStatusLine = bot.greeting
        )
        _statusBanner.value = "Match vs ${bot.name} (${bot.rating}) started"
        evaluateStudioPosition(speakAlert = false)
        triggerBotTurnIfNeeded()
    }

    fun setStudioPlayerColor(playWhite: Boolean) {
        val prev = _studioState.value
        studioBotJob?.cancel()
        val startPos = ChessBoardEngine.initialPosition(prev.variant)
        val bot = ChessBotRoster.byId(prev.selectedBotId)
        _studioState.value = StudioUiState(
            variant = prev.variant,
            position = startPos,
            boardFlipped = !playWhite,
            capturedDelta = ChessBoardEngine.computeCapturedDelta(startPos),
            playMode = prev.playMode,
            selectedBotId = prev.selectedBotId,
            playerColorWhite = playWhite,
            botStatusLine = if (prev.playMode == StudioPlayMode.ANALYZE) "" else bot.greeting
        )
        evaluateStudioPosition(speakAlert = false)
        triggerBotTurnIfNeeded()
    }

    fun queueRecommendedPremoveInStudio() {
        val st = _studioState.value
        val pmUci = st.evaluation?.premoveUci ?: return
        val pmMove = ChessMove.fromUci(pmUci) ?: return
        _studioState.update { it.copy(queuedPremove = pmMove) }
        _statusBanner.value = "Queued premove ${st.evaluation.premoveSan ?: pmUci}"
    }

    fun clearQueuedPremove() {
        _studioState.update { it.copy(queuedPremove = null) }
    }

    fun requestCoachHint() {
        val st = _studioState.value
        val eval = st.evaluation ?: return
        val top = eval.pvLines.firstOrNull() ?: return
        val moveUci = top.movesUci.firstOrNull() ?: return
        val move = ChessMove.fromUci(moveUci) ?: return
        val persona = currentPersona()
        val hintMsg = "${persona.name} Hint: Try ${top.movesSan.firstOrNull() ?: moveUci} (${top.formattedScore})."
        _studioState.update {
            it.copy(
                selectedSquare = move.from,
                legalTargetsForSelected = listOf(move.to),
                botStatusLine = hintMsg
            )
        }
        _latestCoachAlert.value = hintMsg
        voiceEngine.speakStreamChunk(
            sentence = "Hint: play ${top.bestMoveSpoken}.",
            flushPrevious = true,
            pitch = persona.voicePitch,
            rate = persona.voiceRate * settings.value.coachVoiceSpeedMultiplier
        )
    }

    fun retryLastBlunder() {
        studioBotJob?.cancel()
        val st = _studioState.value
        val isBotMatch = st.playMode != StudioPlayMode.ANALYZE
        val playerColor = if (st.playerColorWhite) PieceColor.WHITE else PieceColor.BLACK
        // Pop back to player's turn before the blunder
        var posHist = st.positionHistory
        var moveHist = st.moveHistory
        var curPos = st.position
        var steps = 0
        while (posHist.isNotEmpty() && steps < 2) {
            curPos = posHist.last()
            posHist = posHist.dropLast(1)
            moveHist = moveHist.dropLast(1)
            steps++
            if (!isBotMatch || curPos.sideToMove == playerColor) break
        }
        val restoredLast = moveHist.lastOrNull()?.uci?.let { ChessMove.fromUci(it) }
        _studioState.update {
            it.copy(
                position = curPos,
                positionHistory = posHist,
                moveHistory = moveHist,
                lastMove = restoredLast,
                selectedSquare = null,
                legalTargetsForSelected = emptyList(),
                isBotThinking = false,
                queuedPremove = null,
                coachRetryPrompt = null,
                gameResultText = null,
                botStatusLine = "${currentPersona().name}: Good call taking that back—find the stronger move!",
                opening = OpeningExplorer.recognize(moveHist.map { m -> m.uci }, curPos),
                capturedDelta = ChessBoardEngine.computeCapturedDelta(curPos)
            )
        }
        soundEngine.play(ChessSoundEvent.MOVE, settings.value.selectedSoundPackId)
        evaluateStudioPosition(speakAlert = false)
    }

    fun selectVariant(variant: ChessVariant) {
        studioBotJob?.cancel()
        val prev = _studioState.value
        val startPos = ChessBoardEngine.initialPosition(variant)
        val bot = ChessBotRoster.byId(prev.selectedBotId)
        _studioState.value = StudioUiState(
            variant = variant,
            position = startPos,
            boardFlipped = if (prev.playMode == StudioPlayMode.ANALYZE) false else !prev.playerColorWhite,
            capturedDelta = ChessBoardEngine.computeCapturedDelta(startPos),
            playMode = prev.playMode,
            selectedBotId = prev.selectedBotId,
            playerColorWhite = prev.playerColorWhite,
            botStatusLine = if (prev.playMode == StudioPlayMode.ANALYZE) "" else bot.greeting
        )
        evaluateStudioPosition(speakAlert = false)
        triggerBotTurnIfNeeded()
    }

    fun resetStudioBoard() {
        selectVariant(_studioState.value.variant)
    }

    fun flipStudioBoard() {
        _studioState.update { it.copy(boardFlipped = !it.boardFlipped) }
    }

    fun selectCrazyhouseDrop(pieceType: PieceType?) {
        _studioState.update {
            it.copy(
                pendingDropPiece = pieceType,
                selectedSquare = null,
                legalTargetsForSelected = emptyList()
            )
        }
    }

    fun loadFenIntoStudio(fen: String) {
        studioBotJob?.cancel()
        val trimmed = fen.trim()
        if (trimmed.isBlank()) return
        val variant = _studioState.value.variant
        val parsed = ChessBoardEngine.fromFen(trimmed, variant)
        _studioState.update {
            it.copy(
                position = parsed,
                selectedSquare = null,
                legalTargetsForSelected = emptyList(),
                lastMove = null,
                highlightedThreatSquare = null,
                queuedPremove = null,
                coachRetryPrompt = null,
                gameResultText = null,
                isBotThinking = false,
                capturedDelta = ChessBoardEngine.computeCapturedDelta(parsed)
            )
        }
        evaluateStudioPosition(speakAlert = false)
    }

    private fun isPlayersTurnInStudio(st: StudioUiState): Boolean {
        if (st.playMode == StudioPlayMode.ANALYZE) return true
        val playerColor = if (st.playerColorWhite) PieceColor.WHITE else PieceColor.BLACK
        return st.position.sideToMove == playerColor
    }

    fun onStudioSquareTapped(square: Square) {
        val st = _studioState.value
        if (st.gameResultText != null) return
        val pos = st.position

        // Interactive Premove Queueing while Bot is thinking!
        if (!isPlayersTurnInStudio(st)) {
            val playerColor = if (st.playerColorWhite) PieceColor.WHITE else PieceColor.BLACK
            val sel = st.selectedSquare
            if (sel != null && sel != square) {
                _studioState.update {
                    it.copy(
                        queuedPremove = ChessMove(sel, square),
                        selectedSquare = null,
                        legalTargetsForSelected = emptyList()
                    )
                }
                return
            }
            val p = pos.pieceAt(square)
            if (p != null && p.color == playerColor) {
                _studioState.update { it.copy(selectedSquare = square, legalTargetsForSelected = emptyList()) }
            } else {
                _studioState.update { it.copy(selectedSquare = null, queuedPremove = null) }
            }
            return
        }

        val legal = ChessBoardEngine.generateLegalMoves(pos)

        // Handle Crazyhouse drop mode
        if (st.variant == ChessVariant.CRAZYHOUSE && st.pendingDropPiece != null) {
            val dropMove = legal.firstOrNull { it.dropPiece == st.pendingDropPiece && it.to == square }
            if (dropMove != null) {
                executeStudioMove(dropMove)
                return
            } else {
                _studioState.update { it.copy(pendingDropPiece = null) }
            }
        }

        // If a square is already selected, try completing move
        val selected = st.selectedSquare
        if (selected != null) {
            val matching = legal.filter { it.from == selected && it.to == square }
            if (matching.isNotEmpty()) {
                val chosen = matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()
                executeStudioMove(chosen)
                return
            }
        }

        // Otherwise select piece if belongs to side to move
        val piece = pos.pieceAt(square)
        if (piece != null && piece.color == pos.sideToMove) {
            val targets = legal.filter { it.from == square && it.dropPiece == null }.map { it.to }.distinct()
            _studioState.update {
                it.copy(selectedSquare = square, legalTargetsForSelected = targets, highlightedThreatSquare = null)
            }
        } else {
            _studioState.update { it.copy(selectedSquare = null, legalTargetsForSelected = emptyList()) }
        }
    }

    fun tryMoveStudio(from: Square, to: Square): Boolean {
        val st = _studioState.value
        if (st.gameResultText != null) return false
        if (!isPlayersTurnInStudio(st)) {
            val playerColor = if (st.playerColorWhite) PieceColor.WHITE else PieceColor.BLACK
            if (st.position.pieceAt(from)?.color == playerColor) {
                _studioState.update { it.copy(queuedPremove = ChessMove(from, to), selectedSquare = null) }
                return true
            }
            return false
        }
        val legal = ChessBoardEngine.generateLegalMoves(st.position)
        val matching = legal.filter { it.from == from && it.to == to && it.dropPiece == null }
        if (matching.isEmpty()) return false
        val chosen = matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()
        executeStudioMove(chosen)
        return true
    }

    fun playUciInStudio(uci: String) {
        val st = _studioState.value
        if (st.gameResultText != null || !isPlayersTurnInStudio(st)) return
        val legal = ChessBoardEngine.generateLegalMoves(st.position)
        val matched = legal.firstOrNull { it.uci == uci } ?: return
        executeStudioMove(matched)
    }

    fun playRecommendedTopMove() {
        val st = _studioState.value
        if (st.gameResultText != null || !isPlayersTurnInStudio(st)) return
        val eval = st.evaluation ?: return
        if (eval.fen != st.position.toFen()) return
        val topUci = eval.pvLines.firstOrNull()?.movesUci?.firstOrNull() ?: return
        val legal = ChessBoardEngine.generateLegalMoves(st.position)
        val matched = legal.firstOrNull { it.uci == topUci } ?: return
        executeStudioMove(matched)
    }

    fun undoStudioMove() {
        studioBotJob?.cancel()
        val st = _studioState.value
        if (st.positionHistory.isEmpty()) return
        val isBotMode = st.playMode != StudioPlayMode.ANALYZE
        val playerColor = if (st.playerColorWhite) PieceColor.WHITE else PieceColor.BLACK
        var posHist = st.positionHistory
        var moveHist = st.moveHistory
        var previous = posHist.last()
        posHist = posHist.dropLast(1)
        moveHist = moveHist.dropLast(1)
        if (isBotMode && previous.sideToMove != playerColor && posHist.isNotEmpty()) {
            previous = posHist.last()
            posHist = posHist.dropLast(1)
            moveHist = moveHist.dropLast(1)
        }
        val restoredLastMove = moveHist.lastOrNull()?.uci?.let { ChessMove.fromUci(it) }
        val openingRec = OpeningExplorer.recognize(moveHist.map { it.uci }, previous)
        _studioState.update {
            it.copy(
                position = previous,
                positionHistory = posHist,
                moveHistory = moveHist,
                selectedSquare = null,
                legalTargetsForSelected = emptyList(),
                lastMove = restoredLastMove,
                highlightedThreatSquare = null,
                queuedPremove = null,
                coachRetryPrompt = null,
                gameResultText = null,
                isBotThinking = false,
                opponentThreatMove = computeOpponentThreatMove(previous),
                opening = openingRec,
                capturedDelta = ChessBoardEngine.computeCapturedDelta(previous)
            )
        }
        soundEngine.play(ChessSoundEvent.MOVE, settings.value.selectedSoundPackId)
        evaluateStudioPosition(speakAlert = false)
    }

    private fun computeOpponentThreatMove(pos: ChessPosition): ChessMove? {
        val oppPos = pos.copy(sideToMove = pos.sideToMove.opposite(), enPassantSquare = null)
        val oppMoves = ChessBoardEngine.generateLegalMoves(oppPos)
        var bestThreat: ChessMove? = null
        var bestScore = 0
        for (m in oppMoves) {
            val victim = oppPos.pieceAt(m.to)
            var score = victim?.type?.valueCp ?: 0
            val after = ChessBoardEngine.applyMoveUnchecked(oppPos, m)
            if (ChessBoardEngine.isKingInCheck(after, pos.sideToMove)) score += 200
            if (score > bestScore) {
                bestScore = score
                bestThreat = m
            }
        }
        return if (bestScore >= 180) bestThreat else null
    }

    private fun executeStudioMove(move: ChessMove, fromBot: Boolean = false) {
        val st = _studioState.value
        val prevPos = st.position
        val prevEval = st.evaluation
        val mover = prevPos.sideToMove
        val san = ChessBoardEngine.moveToSan(prevPos, move)
        val isCapture = prevPos.pieceAt(move.to) != null || move.isEnPassant
        val isTop = prevEval?.fen == prevPos.toFen() && prevEval.pvLines.firstOrNull()?.movesUci?.firstOrNull() == move.uci
        val isBook = prevEval?.fen == prevPos.toFen() && prevEval.bookHitMoveUci == move.uci
        val prevScoreForMover = prevEval?.scoreCpWhite?.let { if (mover == PieceColor.WHITE) it else -it } ?: 0

        val nextPos = ChessBoardEngine.applyMoveUnchecked(prevPos, move)
        val gaveCheck = ChessBoardEngine.isKingInCheck(nextPos, nextPos.sideToMove)
        val nextLegal = ChessBoardEngine.generateLegalMoves(nextPos)
        val gameResult = when {
            nextLegal.isEmpty() && gaveCheck -> "Checkmate! ${mover.displayName()} wins"
            nextLegal.isEmpty() -> "Draw by Stalemate"
            else -> null
        }

        val delta = ChessBoardEngine.computeCapturedDelta(nextPos)
        val soundEvent = when {
            gaveCheck -> ChessSoundEvent.CHECK
            move.isCastle -> ChessSoundEvent.CASTLE
            isCapture -> ChessSoundEvent.CAPTURE
            else -> ChessSoundEvent.MOVE
        }
        soundEngine.play(soundEvent, settings.value.selectedSoundPackId)

        val provisionalRecord = MoveRecord(
            ply = st.moveHistory.size + 1,
            uci = move.uci,
            san = san,
            fenAfter = nextPos.toFen(),
            evalAfterCp = prevEval?.scoreCpWhite ?: 0,
            quality = if (isBook) MoveQuality.BOOK else if (isTop) MoveQuality.BEST else MoveQuality.GOOD
        )
        val updatedMoves = st.moveHistory + provisionalRecord
        val openingRec = OpeningExplorer.recognize(updatedMoves.map { it.uci }, nextPos)
        val bot = ChessBotRoster.byId(st.selectedBotId)
        val botLine = when {
            gameResult != null -> gameResult
            fromBot -> ChessBotRoster.banterForMove(bot, san, isCapture, gaveCheck, updatedMoves.size)
            else -> st.botStatusLine
        }

        _studioState.update {
            it.copy(
                position = nextPos,
                positionHistory = it.positionHistory + prevPos,
                moveHistory = updatedMoves,
                selectedSquare = null,
                legalTargetsForSelected = emptyList(),
                lastMove = move,
                pendingDropPiece = null,
                highlightedThreatSquare = null,
                opponentThreatMove = computeOpponentThreatMove(nextPos),
                opening = openingRec,
                capturedDelta = delta,
                isBotThinking = false,
                botStatusLine = botLine,
                coachRetryPrompt = if (fromBot) it.coachRetryPrompt else null,
                gameResultText = gameResult
            )
        }

        // If Bot just moved and user had queued a Premove, execute it immediately if legal!
        if (fromBot && gameResult == null) {
            val queued = _studioState.value.queuedPremove
            if (queued != null) {
                val matchedPm = nextLegal.firstOrNull {
                    it.from == queued.from && it.to == queued.to && (it.promotion == null || it.promotion == PieceType.QUEEN)
                }
                _studioState.update { it.copy(queuedPremove = null) }
                if (matchedPm != null) {
                    executeStudioMove(matchedPm, fromBot = false)
                    return
                }
            }
        }

        evaluateStudioPosition(
            speakAlert = settings.value.autoSpeakCoach && (!fromBot || st.playMode == StudioPlayMode.PLAY_COACH),
            lastMoveSan = san,
            moverColor = mover,
            prevScoreForMover = prevScoreForMover,
            wasTopEngineMove = isTop,
            wasBookMove = isBook,
            fromBot = fromBot
        )

        if (gameResult == null && !fromBot) {
            triggerBotTurnIfNeeded()
        }
    }

    private fun triggerBotTurnIfNeeded() {
        val st = _studioState.value
        if (st.playMode == StudioPlayMode.ANALYZE || st.gameResultText != null) return
        val playerColor = if (st.playerColorWhite) PieceColor.WHITE else PieceColor.BLACK
        if (st.position.sideToMove == playerColor) return

        studioBotJob?.cancel()
        studioBotJob = viewModelScope.launch {
            val bot = ChessBotRoster.byId(st.selectedBotId)
            _studioState.update {
                it.copy(
                    isBotThinking = true,
                    botStatusLine = "${bot.name} (${bot.rating}) is thinking..."
                )
            }
            // Natural Chess.com-style thinking cadence so user can also queue a premove!
            delay(if (bot.rating <= 800) 460L else 620L)

            val cur = _studioState.value
            if (cur.playMode == StudioPlayMode.ANALYZE || cur.gameResultText != null) return@launch
            if (cur.position.sideToMove == playerColor) return@launch

            val legal = ChessBoardEngine.generateLegalMoves(cur.position)
            if (legal.isEmpty()) {
                _studioState.update { it.copy(isBotThinking = false) }
                return@launch
            }

            val chosenMove: ChessMove = if (bot.rating >= 1800) {
                val botProfile = EngineProfile(
                    id = bot.id,
                    name = bot.name,
                    kind = EngineKind.NATIVE_STOCKFISH_UCI,
                    enabled = true,
                    multiPv = 2,
                    depth = bot.searchDepth,
                    skillLevel = if (bot.rating >= 2300) 20 else 17,
                    moveTimeMs = if (bot.rating >= 2300) 520 else 360
                )
                val eval = engineCoordinator.evaluatePosition(
                    pos = cur.position,
                    profiles = listOf(botProfile),
                    maiaConfig = bot.toMaiaConfig(),
                    perspective = cur.position.sideToMove
                )
                val uci = eval.pvLines.firstOrNull()?.movesUci?.firstOrNull()
                legal.firstOrNull { it.uci == uci } ?: legal.first()
            } else {
                engineCoordinator.predictMaiaHumanMove(cur.position, bot.toMaiaConfig())?.first ?: legal.first()
            }

            executeStudioMove(chosenMove, fromBot = true)
        }
    }

    private fun evaluateStudioPosition(
        speakAlert: Boolean,
        lastMoveSan: String = "",
        moverColor: PieceColor? = null,
        prevScoreForMover: Int = 0,
        wasTopEngineMove: Boolean = false,
        wasBookMove: Boolean = false,
        fromBot: Boolean = false
    ) {
        studioEvalJob?.cancel()
        _studioState.update { it.copy(isEvaluating = true) }

        studioEvalJob = viewModelScope.launch {
            val stSnapshot = _studioState.value
            val pos = stSnapshot.position
            val bookHit = repository.lookupBookMoveUci(pos.toFen())
            val perspective = when {
                stSnapshot.playMode != StudioPlayMode.ANALYZE -> if (stSnapshot.playerColorWhite) PieceColor.WHITE else PieceColor.BLACK
                stSnapshot.boardFlipped -> PieceColor.BLACK
                else -> PieceColor.WHITE
            }
            val eval = engineCoordinator.evaluatePosition(
                pos = pos,
                profiles = settings.value.engineProfiles,
                maiaConfig = activeMaiaConfig(),
                bookHitUci = bookHit,
                perspective = perspective
            )

            val quality = if (moverColor != null) {
                val afterScoreForMover = if (moverColor == PieceColor.WHITE) eval.scoreCpWhite else -eval.scoreCpWhite
                val deltaForMover = afterScoreForMover - prevScoreForMover
                ChessBoardEngine.classifyMoveQuality(deltaForMover, wasTopEngineMove, wasBookMove)
            } else {
                MoveQuality.GOOD
            }

            // Chess.com-style Coach Match blunder/mistake takeback prompt!
            val retryMsg = if (
                stSnapshot.playMode == StudioPlayMode.PLAY_COACH &&
                !fromBot &&
                moverColor != null &&
                (quality == MoveQuality.BLUNDER || quality == MoveQuality.MISTAKE)
            ) {
                val persona = currentPersona()
                "${persona.name}: $lastMoveSan was a ${quality.label} (${quality.badge}). Want to retry that move?"
            } else null

            _studioState.update { current ->
                val updatedHistory = if (current.moveHistory.isNotEmpty() && moverColor != null) {
                    val last = current.moveHistory.last().copy(
                        evalAfterCp = eval.scoreCpWhite,
                        quality = quality
                    )
                    current.moveHistory.dropLast(1) + last
                } else current.moveHistory

                current.copy(
                    evaluation = eval.copy(lastMoveQuality = quality),
                    moveHistory = updatedHistory,
                    isEvaluating = false,
                    coachRetryPrompt = retryMsg ?: current.coachRetryPrompt
                )
            }

            val payload = buildCoachPayload(
                pos = pos,
                eval = eval,
                prevEvalCp = prevScoreForMover,
                lastMoveSan = lastMoveSan.ifBlank { "Starting position" },
                moveQuality = quality
            )
            _latestPayload.value = payload
            streamCoachFromPayload(payload, forceSpeak = speakAlert, siteLabel = "Studio (${pos.variant.displayName})")
        }
    }

    fun saveStudioGameToArchive() {
        val st = _studioState.value
        val pgn = ChessBoardEngine.buildPgn(st.moveHistory, st.variant)
        val goodMoves = st.moveHistory.count {
            it.quality == MoveQuality.BRILLIANT || it.quality == MoveQuality.BEST ||
                it.quality == MoveQuality.BOOK || it.quality == MoveQuality.GOOD
        }
        val accuracy = if (st.moveHistory.isEmpty()) 100 else ((goodMoves * 100) / st.moveHistory.size).coerceIn(40, 100)
        viewModelScope.launch {
            repository.saveGame(
                ArchivedGameEntity(
                    title = "${st.variant.displayName} Study (${st.moveHistory.size} plies)",
                    source = "Analysis Studio",
                    variantId = st.variant.id,
                    result = "*",
                    accuracyPct = accuracy,
                    pgn = pgn,
                    finalFen = st.position.toFen()
                )
            )
            _statusBanner.value = "Match archived locally in Room DB"
        }
    }

    fun deleteArchivedGame(id: Long) {
        viewModelScope.launch { repository.deleteGame(id) }
    }

    // =========================================================================
    // HYBRID LFM3 CHESS COACH + TOOL-CALLING + STREAMING VOICE
    // =========================================================================

    private fun buildCoachPayload(
        pos: ChessPosition,
        eval: EngineEvaluation,
        prevEvalCp: Int,
        lastMoveSan: String,
        moveQuality: MoveQuality
    ): CoachPayload {
        val top = eval.pvLines.firstOrNull()
        return CoachPayload(
            sideToMove = pos.sideToMove.displayName(),
            userLastMove = lastMoveSan,
            moveQuality = moveQuality.label,
            evalBeforeCp = prevEvalCp,
            evalAfterCp = eval.scoreCpWhite,
            bestMoveSan = top?.movesSan?.firstOrNull() ?: "—",
            bestMoveSpoken = top?.bestMoveSpoken ?: "best developing move",
            pvLineSpoken = top?.pvSpoken ?: emptyList(),
            tacticalMotifs = eval.tacticalMotifs,
            opponentThreat = eval.opponentThreatSpoken,
            maiaHumanPrediction = eval.maiaPredictionSpoken ?: ""
        )
    }

    private fun streamCoachFromPayload(
        payload: CoachPayload,
        forceSpeak: Boolean,
        siteLabel: String
    ) {
        coachStreamJob?.cancel()
        val persona = currentPersona()
        val detail = CoachDetailLevel.fromId(settings.value.coachDetailLevelId)
        val speedMul = settings.value.coachVoiceSpeedMultiplier
        val installedLlm = modelManager.findBestInstalledLlmPath()
        coachStreamJob = viewModelScope.launch {
            var isFirst = true
            coachEngine.streamTacticalAlert(payload, persona, installedLlm, detail).collect { chunk ->
                _latestCoachAlert.value = chunk.fullTextSoFar
                if (forceSpeak && !voiceEngine.isMuted.value) {
                    voiceEngine.speakStreamChunk(
                        sentence = chunk.sentence,
                        flushPrevious = isFirst,
                        pitch = persona.voicePitch,
                        rate = (persona.voiceRate * speedMul).coerceIn(0.65f, 1.65f)
                    )
                }
                isFirst = false
                if (chunk.isFinal) {
                    LiveHudTelemetryBus.update { hud ->
                        hud.copy(
                            evalText = _liveState.value.evaluation?.pvLines?.firstOrNull()?.formattedScore
                                ?: _studioState.value.evaluation?.pvLines?.firstOrNull()?.formattedScore
                                ?: "+0.00",
                            bestMoveSan = payload.bestMoveSan,
                            bestMoveSpoken = payload.bestMoveSpoken,
                            maiaReplySan = _liveState.value.evaluation?.maiaPredictionSan
                                ?: _studioState.value.evaluation?.maiaPredictionSan
                                ?: "",
                            coachAlert = chunk.fullTextSoFar,
                            personaName = persona.name,
                            siteName = siteLabel,
                            ghostMode = settings.value.ghostMode
                        )
                    }
                }
            }
        }
    }

    fun triggerCoachAlert(forceSpeak: Boolean = true) {
        val payload = _latestPayload.value ?: return
        streamCoachFromPayload(payload, forceSpeak = forceSpeak, siteLabel = _liveState.value.activeSite.displayName)
    }

    fun askCoachQuestion(question: String) {
        val clean = question.trim()
        if (clean.isBlank()) return
        val persona = currentPersona()
        val installedLlm = modelManager.findBestInstalledLlmPath()
        val payload = _latestPayload.value
        val (reply, suggestedTools) = coachEngine.answerUserQuestion(clean, payload, persona, installedLlm)
        val runtimeSource = if (!installedLlm.isNullOrBlank()) "LFM3-1.7B Local" else "Offline Synth"

        _coachMessages.update { msgs ->
            (msgs + CoachMessage(
                personaId = persona.id,
                text = clean,
                runtimeSource = "User",
                isUserQuery = true
            ) + CoachMessage(
                personaId = persona.id,
                text = reply,
                runtimeSource = runtimeSource,
                payloadJson = payload?.toCompactJson(),
                isUserQuery = false,
                suggestedTools = suggestedTools
            )).takeLast(12)
        }
        _latestCoachAlert.value = reply
        if (!voiceEngine.isMuted.value) {
            voiceEngine.speakStreamChunk(reply, flushPrevious = true, pitch = persona.voicePitch, rate = persona.voiceRate)
        }
        suggestedTools.firstOrNull()?.let { executeCoachTool(it, silent = true) }
    }

    fun executeCoachTool(action: CoachToolAction, silent: Boolean = false) {
        when (action) {
            CoachToolAction.HIGHLIGHT_BEST_ARROW -> {
                if (settings.value.ghostMode) toggleGhostMode()
                val bestUci = _studioState.value.evaluation?.pvLines?.firstOrNull()?.movesUci?.firstOrNull()
                val sq = bestUci?.takeIf { it.length >= 4 && it[1] != '@' }?.substring(2, 4)?.let { Square.fromAlgebraic(it) }
                _studioState.update { it.copy(highlightedThreatSquare = sq) }
                if (!silent) _statusBanner.value = "Highlighted best target square ${sq?.algebraic ?: ""}"
            }
            CoachToolAction.SHOW_THREAT -> {
                val pos = _studioState.value.position
                val oppPos = pos.copy(sideToMove = pos.sideToMove.opposite(), enPassantSquare = null)
                val oppMoves = ChessBoardEngine.generateLegalMoves(oppPos)
                val threatTarget = oppMoves.maxByOrNull { oppPos.pieceAt(it.to)?.type?.valueCp ?: 0 }?.to
                _studioState.update { it.copy(highlightedThreatSquare = threatTarget) }
                if (!silent) {
                    val text = _latestPayload.value?.opponentThreat?.ifBlank { "Threat zone highlighted on ${threatTarget?.algebraic ?: "center"}" }
                        ?: "Threat zone highlighted."
                    _latestCoachAlert.value = text
                }
            }
            CoachToolAction.EXPLAIN_PV -> {
                val pv = _latestPayload.value?.pvLineSpoken?.joinToString(", then ").orEmpty()
                val explanation = if (pv.isNotBlank()) "Main Stockfish PV: $pv." else "No continuation calculated yet."
                _latestCoachAlert.value = explanation
                if (!silent && !voiceEngine.isMuted.value) {
                    val p = currentPersona()
                    voiceEngine.speakStreamChunk(explanation, true, p.voicePitch, p.voiceRate)
                }
            }
            CoachToolAction.SHOW_MAIA_REPLY -> {
                viewModelScope.launch { prefsStore.setShowMaiaArrow(true) }
                val maia = _studioState.value.evaluation?.maiaPredictionSpoken
                    ?: _liveState.value.evaluation?.maiaPredictionSpoken
                    ?: "natural developing move"
                _latestCoachAlert.value = "Maia human-like prediction: $maia."
            }
            CoachToolAction.TOGGLE_GHOST -> toggleGhostMode()
        }
    }

    fun toggleVoiceMute() {
        voiceEngine.setMuted(!voiceEngine.isMuted.value)
    }

    fun previewCoachVoice(persona: NpcPersona) {
        val speedMul = settings.value.coachVoiceSpeedMultiplier
        _latestCoachAlert.value = "${persona.name}: ${persona.sampleQuote}"
        if (!voiceEngine.isMuted.value) {
            voiceEngine.speakStreamChunk(
                sentence = persona.sampleQuote,
                flushPrevious = true,
                pitch = persona.voicePitch,
                rate = (persona.voiceRate * speedMul).coerceIn(0.65f, 1.65f)
            )
        }
    }

    fun selectPersona(personaId: String) {
        viewModelScope.launch {
            prefsStore.setPersona(personaId)
            val p = coachEngine.personaById(personaId)
            _latestCoachAlert.value = "${p.name} (${p.titleBadge} ${p.rating}): ${p.sampleQuote}"
            _statusBanner.value = "Active Coach: ${p.name} (${p.titleBadge})"
        }
    }

    // =========================================================================
    // ENGINES, MODELS & PREFERENCES
    // =========================================================================

    fun updateEngineProfile(updated: EngineProfile) {
        val list = settings.value.engineProfiles.map { if (it.id == updated.id) updated else it }
        viewModelScope.launch {
            prefsStore.saveEngineProfiles(list)
            evaluateStudioPosition(speakAlert = false)
        }
    }

    fun downloadModel(modelId: String) {
        modelManager.startDownload(modelId) { path ->
            viewModelScope.launch {
                if (path.endsWith(".litertlm") || path.endsWith(".gguf")) {
                    prefsStore.setLfm3ModelPath(path)
                } else {
                    prefsStore.setSherpaVoicePath(path)
                    voiceEngine.updateSherpaPackStatus(path)
                }
                _statusBanner.value = "Model installed locally"
            }
        }
    }

    fun cancelModelDownload(modelId: String) {
        modelManager.cancelDownload(modelId)
    }

    fun deleteModel(modelId: String) {
        modelManager.deleteModel(modelId)
        voiceEngine.updateSherpaPackStatus(modelManager.findBestInstalledSherpaVoicePath())
        _statusBanner.value = "Local model weights removed"
    }

    fun importLocalModel(uri: Uri, displayName: String, category: ModelCategory) {
        viewModelScope.launch {
            val result = modelManager.importLocalModelFromUri(uri, displayName, category)
            result.onSuccess { path ->
                if (category == ModelCategory.TTS_SHERPA) {
                    prefsStore.setSherpaVoicePath(path)
                    voiceEngine.updateSherpaPackStatus(path)
                    _statusBanner.value = "Imported Sherpa-ONNX voice: $displayName"
                } else {
                    prefsStore.setLfm3ModelPath(path)
                    _statusBanner.value = "Imported LFM3 model weights: $displayName"
                }
            }.onFailure { err ->
                _statusBanner.value = "Import failed: ${err.message}"
            }
        }
    }

    fun toggleGhostMode() {
        val next = !settings.value.ghostMode
        viewModelScope.launch {
            prefsStore.setGhostMode(next)
            LiveHudTelemetryBus.update { it.copy(ghostMode = next) }
        }
    }

    fun toggleShowHeatmap() {
        viewModelScope.launch { prefsStore.setShowHeatmap(!settings.value.showSquareHeatmap) }
    }

    fun toggleShowMaiaArrow() {
        viewModelScope.launch { prefsStore.setShowMaiaArrow(!settings.value.showMaiaArrow) }
    }

    fun toggleAutoSpeakCoach() {
        viewModelScope.launch { prefsStore.setAutoSpeak(!settings.value.autoSpeakCoach) }
    }

    fun selectAppTheme(id: String) {
        viewModelScope.launch { prefsStore.setAppTheme(id) }
    }

    fun selectBoardTheme(id: String) {
        viewModelScope.launch { prefsStore.setBoardTheme(id) }
    }

    fun selectArrowPalette(id: String) {
        viewModelScope.launch { prefsStore.setArrowPalette(id) }
    }

    fun selectArrowStyle(id: String) {
        viewModelScope.launch { prefsStore.setArrowStyle(id) }
    }

    fun selectPieceStyle(id: String) {
        viewModelScope.launch { prefsStore.setPieceStyle(id) }
    }

    fun selectMotionSpeed(id: String) {
        viewModelScope.launch { prefsStore.setMotionSpeed(id) }
    }

    fun setArrowOpacity(value: Float) {
        viewModelScope.launch { prefsStore.setArrowOpacity(value) }
    }

    fun setArrowThickness(value: Float) {
        viewModelScope.launch { prefsStore.setArrowThickness(value) }
    }

    fun setMaxPvArrows(count: Int) {
        viewModelScope.launch { prefsStore.setMaxPvArrows(count) }
    }

    fun toggleCurvedKnightArrows() {
        viewModelScope.launch { prefsStore.setCurvedKnightArrows(!settings.value.curvedKnightArrows) }
    }

    fun toggleShowArrowRankBadges() {
        viewModelScope.launch { prefsStore.setShowArrowRankBadges(!settings.value.showArrowRankBadges) }
    }

    fun toggleShowBoardCoordinates() {
        viewModelScope.launch { prefsStore.setShowBoardCoordinates(!settings.value.showBoardCoordinates) }
    }

    fun toggleShowLegalMoveDots() {
        viewModelScope.launch { prefsStore.setShowLegalMoveDots(!settings.value.showLegalMoveDots) }
    }

    fun toggleShowLastMoveHighlight() {
        viewModelScope.launch { prefsStore.setShowLastMoveHighlight(!settings.value.showLastMoveHighlight) }
    }

    fun toggleHapticFeedback() {
        viewModelScope.launch { prefsStore.setHapticFeedback(!settings.value.hapticFeedbackEnabled) }
    }

    fun toggleShowMoveQualityBadges() {
        viewModelScope.launch { prefsStore.setShowMoveQualityBadges(!settings.value.showMoveQualityBadges) }
    }

    fun toggleShowThreatArrow() {
        viewModelScope.launch { prefsStore.setShowThreatArrow(!settings.value.showThreatArrow) }
    }

    fun selectSoundPack(id: String) {
        viewModelScope.launch {
            prefsStore.setSoundPack(id)
            soundEngine.play(ChessSoundEvent.MOVE, id)
        }
    }

    fun selectCoachDetailLevel(id: String) {
        viewModelScope.launch { prefsStore.setCoachDetailLevel(id) }
    }

    fun setCoachVoiceSpeed(speed: Float) {
        viewModelScope.launch { prefsStore.setCoachVoiceSpeed(speed) }
    }

    fun setShowArrowEvalLabels(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setShowArrowEvalLabels(enabled) }
    }

    fun setShowPremoveArrow(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setShowPremoveArrow(enabled) }
    }

    fun setShowOpponentMoveGuess(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setShowOpponentMoveGuess(enabled) }
    }

    fun setRenderMoveAsSquare(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setRenderMoveAsSquare(enabled) }
    }

    fun setOnlyCalculateOwnTurn(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setOnlyCalculateOwnTurn(enabled) }
    }

    fun setMoveDisplayDelayMs(delayMs: Int) {
        viewModelScope.launch { prefsStore.setMoveDisplayDelayMs(delayMs) }
    }

    fun setTtsAnnouncePremove(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setTtsAnnouncePremove(enabled) }
    }

    fun setReverseSideMode(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setReverseSideMode(enabled) }
    }

    fun selectFont(id: String) {
        viewModelScope.launch { prefsStore.setFont(id) }
    }

    fun selectLocale(code: String) {
        viewModelScope.launch { prefsStore.setLocale(code) }
    }

    suspend fun exportConfigJson(): String {
        val json = prefsStore.exportConfigJson()
        _statusBanner.value = "Config JSON exported & copied to clipboard"
        return json
    }

    fun importConfigJson(jsonText: String) {
        viewModelScope.launch {
            val ok = prefsStore.importConfigJson(jsonText)
            _statusBanner.value = if (ok) "A.C.A.S config restored" else "Invalid JSON backup format"
        }
    }

    // =========================================================================
    // A.C.A.S TOOLS: ELOEYE, DOPPELMAIA, BOOKSMITH
    // =========================================================================

    fun runEloEyeBenchmark(tierElo: Int) {
        if (_eloEyeState.value.isRunning) return
        viewModelScope.launch {
            val totalPlies = 8
            _eloEyeState.value = EloEyeRunState(
                isRunning = true,
                progressMoves = 0,
                totalMoves = totalPlies,
                liveEstimatedElo = tierElo,
                statusLine = "Calibrating position against Maia-$tierElo..."
            )

            var pos = ChessBoardEngine.initialPosition(ChessVariant.STANDARD)
            val maiaCfg = MaiaPersonalityConfig(targetElo = tierElo)
            var totalLossCp = 0
            var blunders = 0
            var brilliants = 0

            for (ply in 1..totalPlies) {
                val eval = engineCoordinator.evaluatePosition(
                    pos = pos,
                    profiles = settings.value.engineProfiles,
                    maiaConfig = maiaCfg
                )
                val bestUci = eval.pvLines.firstOrNull()?.movesUci?.firstOrNull()
                val legal = ChessBoardEngine.generateLegalMoves(pos)
                if (legal.isEmpty()) break

                val playedMove = if (ply % 2 == 1) {
                    legal.firstOrNull { it.uci == bestUci } ?: legal.first()
                } else {
                    engineCoordinator.predictMaiaHumanMove(pos, maiaCfg)?.first ?: legal.first()
                }
                val san = ChessBoardEngine.moveToSan(pos, playedMove)
                val nextPos = ChessBoardEngine.applyMoveUnchecked(pos, playedMove)
                val evalDelta = abs(engineCoordinator.staticEvaluate(nextPos) - engineCoordinator.staticEvaluate(pos))
                if (evalDelta > 220) blunders++ else if (evalDelta < 35) brilliants++
                totalLossCp += (evalDelta / 6).coerceAtMost(95)

                val runningAcc = (100 - (totalLossCp / ply).coerceAtMost(55)).coerceIn(45, 99)
                val liveElo = (tierElo + (runningAcc - 72) * 9 - blunders * 40).coerceIn(900, 2650)

                _eloEyeState.value = EloEyeRunState(
                    isRunning = true,
                    progressMoves = ply,
                    totalMoves = totalPlies,
                    liveEstimatedElo = liveElo,
                    statusLine = "Ply $ply/$totalPlies: $san • Running Est. $liveElo ELO"
                )
                pos = nextPos
                delay(120L)
            }

            val finalAccuracy = (100 - (totalLossCp / totalPlies).coerceAtMost(55)).coerceIn(48, 99)
            val finalElo = (tierElo + (finalAccuracy - 72) * 10 - blunders * 35).coerceIn(950, 2700)

            repository.recordEloEyeSession(
                EloEyeSessionEntity(
                    estimatedElo = finalElo,
                    benchmarkTierElo = tierElo,
                    accuracyPct = finalAccuracy,
                    movesTested = totalPlies,
                    brilliantCount = brilliants,
                    blunderCount = blunders
                )
            )

            _eloEyeState.value = EloEyeRunState(
                isRunning = false,
                progressMoves = totalPlies,
                totalMoves = totalPlies,
                liveEstimatedElo = finalElo,
                statusLine = "Benchmark complete: Est. $finalElo ELO ($finalAccuracy% accuracy vs Maia-$tierElo)."
            )
            _statusBanner.value = "EloEye logged: $finalElo ELO"
        }
    }

    fun saveDoppelMaiaProfile(
        name: String,
        targetElo: Int,
        aggression: Float,
        sharpness: Float,
        risk: Float,
        blunderRealism: Float,
        openingStyle: String
    ) {
        val cleanName = name.trim().ifBlank { "Maia-$targetElo Custom" }
        viewModelScope.launch {
            repository.saveDoppelMaia(
                DoppelMaiaProfileEntity(
                    name = cleanName,
                    targetElo = targetElo,
                    aggression = aggression,
                    tacticalSharpness = sharpness,
                    riskAppetite = risk,
                    blunderRealism = blunderRealism,
                    openingStyle = openingStyle,
                    isActive = true
                )
            )
            _statusBanner.value = "Activated DoppelMaia profile: $cleanName"
        }
    }

    fun activateDoppelMaia(id: Long) {
        viewModelScope.launch {
            repository.activateDoppelMaia(id)
            _statusBanner.value = "Switched active Maia prediction personality"
        }
    }

    fun deleteDoppelMaia(id: Long) {
        viewModelScope.launch { repository.deleteDoppelMaia(id) }
    }

    fun addBookSmithEntry(bookName: String, uciMove: String, weight: Int, commentary: String) {
        val pos = _studioState.value.position
        val parsed = ChessMove.fromUci(uciMove.trim())
        val legal = ChessBoardEngine.generateLegalMoves(pos)
        val matched = parsed?.let { p -> legal.firstOrNull { it.uci == p.uci } }
        val san = matched?.let { ChessBoardEngine.moveToSan(pos, it) } ?: uciMove.trim()
        val fenKey = AcasLocalRepository.fenKeyOf(pos.toFen())

        viewModelScope.launch {
            repository.saveBookEntry(
                BookSmithEntryEntity(
                    bookName = bookName.trim().ifBlank { "Custom Book" },
                    fenKey = fenKey,
                    uciMove = matched?.uci ?: uciMove.trim(),
                    sanMove = san,
                    weight = weight.coerceIn(1, 100),
                    commentary = commentary.trim()
                )
            )
            _statusBanner.value = "BookSmith bound $san to active position"
            evaluateStudioPosition(speakAlert = false)
        }
    }

    fun deleteBookSmithEntry(id: Long) {
        viewModelScope.launch { repository.deleteBookEntry(id) }
    }
}
