package com.example.chess

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.exp
import kotlin.random.Random

data class MaiaPersonalityConfig(
    val targetElo: Int = 1500,
    val aggression: Float = 0.5f,
    val tacticalSharpness: Float = 0.6f,
    val riskAppetite: Float = 0.45f,
    val blunderRealism: Float = 0.35f,
    val openingStyle: String = "Balanced"
)

class MultiEngineCoordinator(
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
) {
    private var nodes = 0L
    private var deadlineMs = 0L
    private var searchAborted = false

    // Oriented rank 0 (White 1st rank) -> rank 7 (White 8th rank)
    private val pawnPst = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        5, 10, 10, -22, -22, 10, 10, 5,
        5, -5, -10, 2, 2, -10, -5, 5,
        0, 0, 4, 26, 26, 4, 0, 0,
        5, 5, 14, 30, 30, 14, 5, 5,
        14, 14, 24, 34, 34, 24, 14, 14,
        55, 55, 55, 62, 62, 55, 55, 55,
        0, 0, 0, 0, 0, 0, 0, 0
    )

    private val knightPst = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -30, 5, 14, 18, 18, 14, 5, -30,
        -30, 2, 18, 24, 24, 18, 2, -30,
        -30, 6, 18, 24, 24, 18, 6, -30,
        -30, 2, 14, 18, 18, 14, 2, -30,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50
    )

    private val bishopPst = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 6, 0, 0, 0, 0, 6, -10,
        -10, 10, 12, 10, 10, 12, 10, -10,
        -10, 2, 14, 16, 16, 14, 2, -10,
        -10, 6, 8, 16, 16, 8, 6, -10,
        -10, 0, 8, 12, 12, 8, 0, -10,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -20, -10, -10, -10, -10, -10, -10, -20
    )

    private val rookPst = intArrayOf(
        0, 0, 6, 12, 12, 6, 0, 0,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        8, 14, 14, 14, 14, 14, 14, 8,
        0, 0, 0, 5, 5, 0, 0, 0
    )

    private val queenPst = intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 5, 0, 0, 0, 0, -10,
        -10, 5, 6, 6, 6, 6, 0, -10,
        0, 0, 6, 6, 6, 6, 0, -5,
        -5, 0, 6, 6, 6, 6, 0, -5,
        -10, 0, 6, 6, 6, 6, 0, -10,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20
    )

    private val kingMidPst = intArrayOf(
        22, 34, 12, 0, 0, 10, 34, 22,
        20, 22, 0, 0, 0, 0, 22, 20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30
    )

    private val kingEndPst = intArrayOf(
        -40, -30, -20, -15, -15, -20, -30, -40,
        -25, -15, -5, 0, 0, -5, -15, -25,
        -15, -5, 12, 18, 18, 12, -5, -15,
        -15, 0, 18, 26, 26, 18, 0, -15,
        -15, 0, 18, 26, 26, 18, 0, -15,
        -15, -5, 12, 18, 18, 12, -5, -15,
        -25, -15, -5, 0, 0, -5, -15, -25,
        -40, -30, -20, -15, -15, -20, -30, -40
    )

    suspend fun evaluatePosition(
        pos: ChessPosition,
        profiles: List<EngineProfile>,
        maiaConfig: MaiaPersonalityConfig = MaiaPersonalityConfig(),
        bookHitUci: String? = null,
        perspective: PieceColor = pos.sideToMove
    ): EngineEvaluation = withContext(Dispatchers.Default) {
        val enabled = profiles.filter { it.enabled }.ifEmpty {
            listOf(
                EngineProfile(
                    id = "sf_default",
                    name = "Stockfish-UCI (Local)",
                    kind = EngineKind.NATIVE_STOCKFISH_UCI
                )
            )
        }
        val primaryProfile = enabled.firstOrNull {
            it.kind == EngineKind.NATIVE_STOCKFISH_UCI ||
                it.kind == EngineKind.FAIRY_VARIANT ||
                it.kind == EngineKind.WASM_FALLBACK
        } ?: enabled.first()

        val wsProfile = enabled.firstOrNull { it.kind == EngineKind.EXTERNAL_WS }
        val maiaProfile = enabled.firstOrNull { it.kind == EngineKind.MAIA_HUMAN }

        val activeNames = enabled.map { it.name }
        val legal = ChessBoardEngine.generateLegalMoves(pos)

        if (legal.isEmpty()) {
            val inCheck = ChessBoardEngine.isKingInCheck(pos, pos.sideToMove)
            val whiteScore = if (inCheck) {
                if (pos.sideToMove == PieceColor.WHITE) -29000 else 29000
            } else 0
            return@withContext EngineEvaluation(
                fen = pos.toFen(),
                variant = pos.variant,
                depth = 1,
                nodesEvaluated = 1,
                scoreCpWhite = whiteScore,
                mateIn = if (inCheck) 0 else null,
                squareControl = ChessBoardEngine.computeSquareControlHeatmap(pos, perspective),
                activeEngineNames = activeNames
            )
        }

        val legalUciSet = legal.map { it.uci }.toHashSet()
        val wsPvLines = if (wsProfile != null && wsProfile.wsUrl.startsWith("ws")) {
            queryExternalWebSocketUci(pos, wsProfile).filter { pv ->
                val first = pv.movesUci.firstOrNull()
                first != null && first in legalUciSet
            }
        } else emptyList()

        val requestedDepth = primaryProfile.depth.coerceIn(1, 4)
        val multiPv = primaryProfile.multiPv.coerceIn(1, 5)
        val moveTimeMs = primaryProfile.moveTimeMs.coerceIn(180, 2500)

        nodes = 0L
        searchAborted = false
        deadlineMs = System.currentTimeMillis() + moveTimeMs

        val (scoredMoves, completedDepth) = iterativeDeepeningRootSearch(pos, legal, requestedDepth, primaryProfile)
        val sortedMoves = scoredMoves.sortedByDescending { it.second }
        val bookMove = bookHitUci?.let { uci -> legal.firstOrNull { it.uci == uci } }

        val localPvLines = sortedMoves.take(multiPv).mapIndexed { idx, (move, moverScoreCp) ->
            val whiteCp = if (pos.sideToMove == PieceColor.WHITE) moverScoreCp else -moverScoreCp
            val pvMoves = extractTacticalPvLine(pos, move, 4)
            val pvSans = mutableListOf<String>()
            val pvSpoken = mutableListOf<String>()
            var cur = pos
            for (pm in pvMoves) {
                val san = ChessBoardEngine.moveToSan(cur, pm)
                pvSans.add(san)
                pvSpoken.add(ChessBoardEngine.sanToSpoken(san))
                cur = ChessBoardEngine.applyMoveUnchecked(cur, pm)
            }
            val mateIn = if (abs(moverScoreCp) > 25000) {
                val sign = if (whiteCp > 0) 1 else -1
                val pliesToMate = (29000 - abs(moverScoreCp)).coerceAtLeast(1)
                sign * ((pliesToMate + 1) / 2).coerceAtLeast(1)
            } else null

            PvLine(
                rank = idx + 1,
                scoreCp = whiteCp,
                mateIn = mateIn,
                movesUci = pvMoves.map { it.uci },
                movesSan = pvSans,
                bestMoveSpoken = pvSpoken.firstOrNull() ?: move.uci,
                pvSpoken = pvSpoken,
                sourceEngine = primaryProfile.name
            )
        }.toMutableList()

        if (bookMove != null) {
            val bookPv = extractTacticalPvLine(pos, bookMove, 4)
            val bookSans = mutableListOf<String>()
            val bookSpoken = mutableListOf<String>()
            var cur = pos
            for (pm in bookPv) {
                val san = ChessBoardEngine.moveToSan(cur, pm)
                bookSans.add(san)
                bookSpoken.add(ChessBoardEngine.sanToSpoken(san))
                cur = ChessBoardEngine.applyMoveUnchecked(cur, pm)
            }
            val bookLine = PvLine(
                rank = 1,
                scoreCp = localPvLines.firstOrNull()?.scoreCp ?: 25,
                movesUci = bookPv.map { it.uci },
                movesSan = bookSans,
                bestMoveSpoken = bookSpoken.firstOrNull() ?: bookMove.uci,
                pvSpoken = bookSpoken,
                sourceEngine = "BookSmith Repertoire"
            )
            localPvLines.removeAll { it.movesUci.firstOrNull() == bookMove.uci }
            localPvLines.add(0, bookLine)
            for (i in localPvLines.indices) {
                localPvLines[i] = localPvLines[i].copy(rank = i + 1)
            }
        }

        val finalPvLines = if (wsPvLines.isNotEmpty()) wsPvLines else localPvLines.take(multiPv)
        val topLine = finalPvLines.firstOrNull()
        val bestMoveObj = topLine?.movesUci?.firstOrNull()?.let { uci -> legal.firstOrNull { it.uci == uci } }

        val maiaPrediction = if (maiaProfile != null || bestMoveObj != null) {
            val targetPos = if (bestMoveObj != null) ChessBoardEngine.applyMoveUnchecked(pos, bestMoveObj) else pos
            predictMaiaHumanMove(targetPos, maiaConfig)
        } else null

        // A.C.A.S Opponent Reply & Premove Intelligence
        val isOwnTurn = pos.sideToMove == perspective
        var oppReplyUci: String? = null
        var oppReplySan: String? = null
        var premoveUci: String? = null
        var premoveSan: String? = null
        var premoveSpoken: String? = null
        var premoveSafe = false
        var premoveConf = 0f
        var premoveReason = ""

        if (isOwnTurn) {
            // Own turn: ply 0 = our best move, ply 1 = expected opponent reply, ply 2 = our recommended premove!
            oppReplyUci = topLine?.movesUci?.getOrNull(1) ?: maiaPrediction?.first?.uci
            oppReplySan = topLine?.movesSan?.getOrNull(1) ?: maiaPrediction?.second
            if (bestMoveObj != null && oppReplyUci != null) {
                val afterOwn = ChessBoardEngine.applyMoveUnchecked(pos, bestMoveObj)
                val oppLegal = ChessBoardEngine.generateLegalMoves(afterOwn)
                val oppMove = oppLegal.firstOrNull { it.uci == oppReplyUci }
                if (oppMove != null) {
                    val afterOpp = ChessBoardEngine.applyMoveUnchecked(afterOwn, oppMove)
                    val pmLegal = ChessBoardEngine.generateLegalMoves(afterOpp)
                    val pmMove = topLine?.movesUci?.getOrNull(2)?.let { u -> pmLegal.firstOrNull { it.uci == u } }
                        ?: pmLegal.maxByOrNull { m ->
                            val nxt = ChessBoardEngine.applyMoveUnchecked(afterOpp, m)
                            -quiescenceNoAbort(nxt, -25000, 25000, 2)
                        }
                    if (pmMove != null) {
                        premoveUci = pmMove.uci
                        premoveSan = ChessBoardEngine.moveToSan(afterOpp, pmMove)
                        premoveSpoken = ChessBoardEngine.sanToSpoken(premoveSan)
                        val isRecapture = afterOpp.pieceAt(pmMove.to) != null && pmMove.to == oppMove.to
                        val afterPm = ChessBoardEngine.applyMoveUnchecked(afterOpp, pmMove)
                        val givesCheck = ChessBoardEngine.isKingInCheck(afterPm, afterPm.sideToMove)
                        val evalAfterPm = -quiescenceNoAbort(afterPm, -25000, 25000, 2)
                        val evalBeforePm = quiescenceNoAbort(afterOpp, -25000, 25000, 2)
                        premoveSafe = (isRecapture || pmMove.isCastle || givesCheck) && (evalAfterPm >= evalBeforePm - 80)
                        premoveConf = when {
                            isRecapture && premoveSafe -> 0.92f
                            givesCheck && premoveSafe -> 0.88f
                            pmMove.isCastle -> 0.84f
                            else -> 0.68f
                        }
                        premoveReason = when {
                            isRecapture -> "Safe recapture vs ${oppReplySan ?: "reply"}"
                            givesCheck -> "Forcing check vs ${oppReplySan ?: "reply"}"
                            pmMove.isCastle -> "Castle safety premove"
                            else -> "Follow-up vs ${oppReplySan ?: "reply"}"
                        }
                    }
                }
            }
        } else {
            // Opponent's turn: ply 0 = opponent's expected move, ply 1 = YOUR IMMEDIATE PREMOVE right now!
            oppReplyUci = topLine?.movesUci?.firstOrNull()
            oppReplySan = topLine?.movesSan?.firstOrNull()
            if (bestMoveObj != null) {
                val afterOpp = ChessBoardEngine.applyMoveUnchecked(pos, bestMoveObj)
                val pmLegal = ChessBoardEngine.generateLegalMoves(afterOpp)
                val pmMove = topLine?.movesUci?.getOrNull(1)?.let { u -> pmLegal.firstOrNull { it.uci == u } }
                    ?: maiaPrediction?.first?.takeIf { m -> pmLegal.any { it.uci == m.uci } }
                    ?: pmLegal.maxByOrNull { m ->
                        val nxt = ChessBoardEngine.applyMoveUnchecked(afterOpp, m)
                        -quiescenceNoAbort(nxt, -25000, 25000, 2)
                    }
                if (pmMove != null) {
                    premoveUci = pmMove.uci
                    premoveSan = ChessBoardEngine.moveToSan(afterOpp, pmMove)
                    premoveSpoken = ChessBoardEngine.sanToSpoken(premoveSan)
                    val isRecapture = afterOpp.pieceAt(pmMove.to) != null && pmMove.to == bestMoveObj.to
                    val afterPm = ChessBoardEngine.applyMoveUnchecked(afterOpp, pmMove)
                    val givesCheck = ChessBoardEngine.isKingInCheck(afterPm, afterPm.sideToMove)
                    val evalAfterPm = -quiescenceNoAbort(afterPm, -25000, 25000, 2)
                    val evalBeforePm = quiescenceNoAbort(afterOpp, -25000, 25000, 2)
                    premoveSafe = (isRecapture || pmMove.isCastle || givesCheck) && (evalAfterPm >= evalBeforePm - 80)
                    premoveConf = when {
                        isRecapture && premoveSafe -> 0.94f
                        givesCheck && premoveSafe -> 0.89f
                        pmMove.isCastle -> 0.85f
                        else -> 0.74f
                    }
                    premoveReason = when {
                        isRecapture -> "Instant recapture vs ${oppReplySan ?: "enemy"}"
                        givesCheck -> "Instant check vs ${oppReplySan ?: "enemy"}"
                        pmMove.isCastle -> "Safe castle premove"
                        else -> "Queue premove vs ${oppReplySan ?: "enemy"}"
                    }
                }
            }
        }

        val (motifs, threat) = ChessBoardEngine.extractTacticalMotifs(pos, bestMoveObj)
        val heatmap = ChessBoardEngine.computeSquareControlHeatmap(pos, perspective)

        EngineEvaluation(
            fen = pos.toFen(),
            variant = pos.variant,
            depth = completedDepth,
            nodesEvaluated = nodes,
            scoreCpWhite = topLine?.scoreCp ?: 0,
            mateIn = topLine?.mateIn,
            pvLines = finalPvLines,
            maiaPredictionUci = maiaPrediction?.first?.uci,
            maiaPredictionSan = maiaPrediction?.second,
            maiaPredictionSpoken = maiaPrediction?.second?.let { ChessBoardEngine.sanToSpoken(it) },
            maiaConfidence = maiaPrediction?.third ?: 0f,
            opponentReplyUci = oppReplyUci,
            opponentReplySan = oppReplySan,
            premoveUci = premoveUci,
            premoveSan = premoveSan,
            premoveSpoken = premoveSpoken,
            premoveConfidence = premoveConf,
            premoveIsSafe = premoveSafe,
            premoveReason = premoveReason,
            squareControl = heatmap,
            tacticalMotifs = motifs,
            opponentThreatSpoken = threat,
            activeEngineNames = activeNames,
            bookHitMoveUci = bookMove?.uci
        )
    }

    fun predictMaiaHumanMove(
        pos: ChessPosition,
        config: MaiaPersonalityConfig
    ): Triple<ChessMove, String, Float>? {
        val legal = ChessBoardEngine.generateLegalMoves(pos)
        if (legal.isEmpty()) return null

        val scored = legal.map { move ->
            val next = ChessBoardEngine.applyMoveUnchecked(pos, move)
            // Use 1-ply quiescence so Maia doesn't hallucinate hanging queen replies
            var score = -quiescenceNoAbort(next, -25000, 25000, 3)
            val isCapture = pos.pieceAt(move.to) != null || move.isEnPassant
            val isCheck = ChessBoardEngine.isKingInCheck(next, next.sideToMove)
            val isCenter = move.to.file in 2..5 && move.to.rank in 2..5
            if (isCapture) score += (35 * config.aggression).toInt()
            if (isCheck) score += (45 * config.tacticalSharpness).toInt()
            if (isCenter) score += 18
            if (move.isCastle) score += (35 * (1f - config.riskAppetite)).toInt()
            move to score
        }.sortedByDescending { it.second }

        val eloFactor = ((2000 - config.targetElo).coerceIn(100, 1000)) / 1000.0
        val temp = (35.0 + eloFactor * 140.0 + config.blunderRealism * 60.0)
        val bestScore = scored.first().second
        val weights = scored.take(6).map { (_, s) ->
            exp((s - bestScore) / temp).coerceAtLeast(0.01)
        }
        val total = weights.sum()
        val probs = weights.map { (it / total).toFloat() }
        val chosenIdx = if (config.targetElo >= 1700) 0 else {
            val roll = (abs(pos.toFen().hashCode()) % 100) / 100f
            var acc = 0f
            var idx = 0
            for (i in probs.indices) {
                acc += probs[i]
                if (roll <= acc) {
                    idx = i
                    break
                }
            }
            idx
        }
        val chosen = scored[chosenIdx].first
        val san = ChessBoardEngine.moveToSan(pos, chosen)
        return Triple(chosen, san, probs[chosenIdx].coerceIn(0.18f, 0.94f))
    }

    /**
     * Iterative Deepening Root Search with strict abort handling:
     * - Depth 1 ALWAYS completes without aborting so every legal root move is accurately scored
     *   through full tactical quiescence (never hanging pieces or skipping root moves).
     * - Deeper iterations (depth 2..maxDepth) re-order moves from the previous completed depth
     *   and cleanly discard incomplete results if the time budget expires.
     */
    private fun iterativeDeepeningRootSearch(
        pos: ChessPosition,
        legal: List<ChessMove>,
        requestedDepth: Int,
        profile: EngineProfile
    ): Pair<List<Pair<ChessMove, Int>>, Int> {
        val maxDepth = when {
            profile.limitStrength && profile.uciElo < 1300 -> 1
            profile.limitStrength && profile.uciElo < 1700 -> requestedDepth.coerceAtMost(2)
            profile.skillLevel < 6 -> 1
            profile.skillLevel < 12 -> requestedDepth.coerceAtMost(2)
            else -> requestedDepth.coerceIn(2, 4)
        }
        val noiseAmp = when {
            profile.limitStrength -> ((2200 - profile.uciElo).coerceAtLeast(0) / 18)
            profile.skillLevel < 20 -> (20 - profile.skillLevel) * 10
            else -> 0
        }

        // 1. Mandatory complete Depth-1 + Quiescence pass (fast & immune to deadline cutoff)
        var ordered = orderMoves(pos, legal)
        var bestCompleted = ArrayList<Pair<ChessMove, Int>>(ordered.size)
        for (move in ordered) {
            val next = ChessBoardEngine.applyMoveUnchecked(pos, move)
            val score = -quiescenceNoAbort(next, -30000, 30000, 4)
            bestCompleted.add(move to score)
        }
        bestCompleted.sortByDescending { it.second }
        var completedDepth = 1

        // 2. Progressive iterative deepening from depth 2..maxDepth
        for (d in 2..maxDepth) {
            if (System.currentTimeMillis() >= deadlineMs) break
            searchAborted = false
            val candidateMoves = bestCompleted.map { it.first }
            val currentIter = ArrayList<Pair<ChessMove, Int>>(candidateMoves.size)
            for (move in candidateMoves) {
                val next = ChessBoardEngine.applyMoveUnchecked(pos, move)
                val score = -negamax(next, d - 1, -30000, 30000, ply = 1)
                if (searchAborted) break
                currentIter.add(move to score)
            }
            // Only adopt this depth if ALL root moves finished cleanly without timeout corruption!
            if (!searchAborted && currentIter.size == candidateMoves.size) {
                currentIter.sortByDescending { it.second }
                bestCompleted = currentIter
                completedDepth = d
                // Stop early if forced mate already found
                if (abs(bestCompleted.first().second) > 25000) break
            } else {
                break
            }
        }

        val finalScored = if (noiseAmp > 0) {
            bestCompleted.map { (m, s) -> m to (s + Random.nextInt(-noiseAmp, noiseAmp + 1)) }
        } else {
            bestCompleted
        }
        return finalScored to completedDepth
    }

    private fun negamax(pos: ChessPosition, depth: Int, alphaInit: Int, beta: Int, ply: Int): Int {
        nodes++
        if ((nodes and 255L) == 0L && System.currentTimeMillis() > deadlineMs) {
            searchAborted = true
            return 0
        }
        if (searchAborted) return 0

        if (pos.variant == ChessVariant.KING_OF_THE_HILL) {
            val wk = ChessBoardEngine.findKing(pos, PieceColor.WHITE)
            val bk = ChessBoardEngine.findKing(pos, PieceColor.BLACK)
            val center = { sq: Square? -> sq != null && sq.file in 3..4 && sq.rank in 3..4 }
            if (center(wk)) return if (pos.sideToMove == PieceColor.WHITE) 28000 - ply else -28000 + ply
            if (center(bk)) return if (pos.sideToMove == PieceColor.BLACK) 28000 - ply else -28000 + ply
        }
        if (pos.variant == ChessVariant.THREE_CHECK) {
            if (pos.whiteChecksGiven >= 3) return if (pos.sideToMove == PieceColor.WHITE) 28000 - ply else -28000 + ply
            if (pos.blackChecksGiven >= 3) return if (pos.sideToMove == PieceColor.BLACK) 28000 - ply else -28000 + ply
        }
        if (pos.variant == ChessVariant.RACING_KINGS) {
            val wk = ChessBoardEngine.findKing(pos, PieceColor.WHITE)
            val bk = ChessBoardEngine.findKing(pos, PieceColor.BLACK)
            if (wk?.rank == 7) return if (pos.sideToMove == PieceColor.WHITE) 28000 - ply else -28000 + ply
            if (bk?.rank == 7) return if (pos.sideToMove == PieceColor.BLACK) 28000 - ply else -28000 + ply
        }

        if (depth <= 0) {
            return quiescence(pos, alphaInit, beta, 4)
        }
        val moves = ChessBoardEngine.generateLegalMoves(pos)
        if (moves.isEmpty()) {
            if (pos.variant == ChessVariant.ANTICHESS) return 28000 - ply
            return if (ChessBoardEngine.isKingInCheck(pos, pos.sideToMove)) -29000 + ply else 0
        }
        var alpha = alphaInit
        var best = -30000
        for (move in orderMoves(pos, moves)) {
            val next = ChessBoardEngine.applyMoveUnchecked(pos, move)
            val score = -negamax(next, depth - 1, -beta, -alpha, ply + 1)
            if (searchAborted) return 0
            if (score > best) best = score
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }
        return best
    }

    private fun quiescence(pos: ChessPosition, alphaInit: Int, beta: Int, qDepth: Int): Int {
        nodes++
        if ((nodes and 255L) == 0L && System.currentTimeMillis() > deadlineMs) {
            searchAborted = true
            return 0
        }
        if (searchAborted) return 0
        val standPat = staticEvaluate(pos)
        if (qDepth <= 0) return standPat
        var alpha = alphaInit
        if (standPat >= beta) return beta
        if (standPat > alpha) alpha = standPat

        val tacticalMoves = ChessBoardEngine.generateLegalMoves(pos)
            .filter { pos.pieceAt(it.to) != null || it.isEnPassant || it.promotion != null }
            .sortedByDescending { m ->
                val victimVal = if (m.isEnPassant) PieceType.PAWN.valueCp else (pos.pieceAt(m.to)?.type?.valueCp ?: 0)
                val attackerVal = pos.pieceAt(m.from)?.type?.valueCp ?: 100
                10 * victimVal - attackerVal + (m.promotion?.valueCp ?: 0)
            }
        for (move in tacticalMoves.take(8)) {
            val next = ChessBoardEngine.applyMoveUnchecked(pos, move)
            val score = -quiescence(next, -beta, -alpha, qDepth - 1)
            if (searchAborted) return 0
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun quiescenceNoAbort(pos: ChessPosition, alphaInit: Int, beta: Int, qDepth: Int): Int {
        nodes++
        val legal = ChessBoardEngine.generateLegalMoves(pos)
        if (legal.isEmpty()) {
            if (pos.variant == ChessVariant.ANTICHESS) return 28000
            return if (ChessBoardEngine.isKingInCheck(pos, pos.sideToMove)) -29000 else 0
        }
        val standPat = staticEvaluate(pos)
        if (qDepth <= 0) return standPat
        var alpha = alphaInit
        if (standPat >= beta) return beta
        if (standPat > alpha) alpha = standPat

        val tacticalMoves = legal
            .filter { pos.pieceAt(it.to) != null || it.isEnPassant || it.promotion != null }
            .sortedByDescending { m ->
                val victimVal = if (m.isEnPassant) PieceType.PAWN.valueCp else (pos.pieceAt(m.to)?.type?.valueCp ?: 0)
                val attackerVal = pos.pieceAt(m.from)?.type?.valueCp ?: 100
                10 * victimVal - attackerVal + (m.promotion?.valueCp ?: 0)
            }
        for (move in tacticalMoves.take(8)) {
            val next = ChessBoardEngine.applyMoveUnchecked(pos, move)
            val score = -quiescenceNoAbort(next, -beta, -alpha, qDepth - 1)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun orderMoves(pos: ChessPosition, moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { m ->
            var score = 0
            val victim = pos.pieceAt(m.to)
            val attacker = pos.pieceAt(m.from)
            if (victim != null) {
                score += 10 * victim.type.valueCp - (attacker?.type?.valueCp ?: 0)
            } else if (m.isEnPassant) {
                score += 900
            }
            if (m.promotion != null) score += m.promotion.valueCp * 2
            if (m.isCastle) score += 75
            if (m.to.file in 3..4 && m.to.rank in 3..4) score += 25
            // Prefer developing knights/bishops off back rank early
            if (attacker != null && (attacker.type == PieceType.KNIGHT || attacker.type == PieceType.BISHOP)) {
                val homeRank = if (attacker.color == PieceColor.WHITE) 0 else 7
                if (m.from.rank == homeRank && m.to.rank != homeRank) score += 20
            }
            score
        }
    }

    private fun extractTacticalPvLine(pos: ChessPosition, firstMove: ChessMove, maxPlies: Int): List<ChessMove> {
        val line = mutableListOf(firstMove)
        var cur = ChessBoardEngine.applyMoveUnchecked(pos, firstMove)
        repeat(maxPlies - 1) {
            val legal = ChessBoardEngine.generateLegalMoves(cur)
            if (legal.isEmpty()) return line
            val bestReply = orderMoves(cur, legal).take(10).maxByOrNull { m ->
                -quiescenceNoAbort(ChessBoardEngine.applyMoveUnchecked(cur, m), -28000, 28000, 2)
            } ?: return line
            line.add(bestReply)
            cur = ChessBoardEngine.applyMoveUnchecked(cur, bestReply)
        }
        return line
    }

    fun staticEvaluate(pos: ChessPosition): Int {
        var whiteScore = 0
        var whiteBishops = 0
        var blackBishops = 0
        var nonPawnMaterial = 0
        val whitePawnFiles = IntArray(8)
        val blackPawnFiles = IntArray(8)

        for (idx in 0 until 64) {
            val p = pos.board[idx] ?: continue
            if (p.type != PieceType.PAWN && p.type != PieceType.KING) {
                nonPawnMaterial += p.type.valueCp
            }
            if (p.type == PieceType.PAWN) {
                val file = idx % 8
                if (p.color == PieceColor.WHITE) whitePawnFiles[file]++ else blackPawnFiles[file]++
            }
        }
        val isEndgame = nonPawnMaterial <= 2600

        for (idx in 0 until 64) {
            val p = pos.board[idx] ?: continue
            val sq = Square.fromIndex(idx)
            val pstIdx = if (p.color == PieceColor.WHITE) sq.rank * 8 + sq.file else (7 - sq.rank) * 8 + sq.file
            val pst = when (p.type) {
                PieceType.PAWN -> pawnPst[pstIdx]
                PieceType.KNIGHT -> knightPst[pstIdx]
                PieceType.BISHOP -> {
                    if (p.color == PieceColor.WHITE) whiteBishops++ else blackBishops++
                    bishopPst[pstIdx]
                }
                PieceType.ROOK -> {
                    var rBonus = rookPst[pstIdx]
                    val ownPawns = if (p.color == PieceColor.WHITE) whitePawnFiles[sq.file] else blackPawnFiles[sq.file]
                    val oppPawns = if (p.color == PieceColor.WHITE) blackPawnFiles[sq.file] else whitePawnFiles[sq.file]
                    if (ownPawns == 0) rBonus += if (oppPawns == 0) 22 else 11
                    rBonus
                }
                PieceType.QUEEN -> queenPst[pstIdx]
                PieceType.KING -> if (isEndgame) kingEndPst[pstIdx] else kingMidPst[pstIdx]
            }
            var pieceVal = p.type.valueCp + pst

            // Penalize doubled pawns slightly
            if (p.type == PieceType.PAWN) {
                val ownCount = if (p.color == PieceColor.WHITE) whitePawnFiles[sq.file] else blackPawnFiles[sq.file]
                if (ownCount > 1) pieceVal -= 14
            }

            if (pos.variant == ChessVariant.KING_OF_THE_HILL && p.type == PieceType.KING) {
                val distCenter = abs(sq.file - 3.5) + abs(sq.rank - 3.5)
                pieceVal += ((6.0 - distCenter) * 35).toInt()
            }
            if (pos.variant == ChessVariant.RACING_KINGS && p.type == PieceType.KING) {
                pieceVal += sq.rank * 120
            }
            if (p.color == PieceColor.WHITE) whiteScore += pieceVal else whiteScore -= pieceVal
        }

        // Bishop pair bonus
        if (whiteBishops >= 2) whiteScore += 32
        if (blackBishops >= 2) whiteScore -= 32

        if (pos.variant == ChessVariant.CRAZYHOUSE) {
            whiteScore += pos.whitePocket.sumOf { (it.valueCp * 0.8).toInt() }
            whiteScore -= pos.blackPocket.sumOf { (it.valueCp * 0.8).toInt() }
        }
        if (pos.variant == ChessVariant.THREE_CHECK) {
            whiteScore += (pos.whiteChecksGiven - pos.blackChecksGiven) * 180
        }
        if (pos.variant == ChessVariant.ANTICHESS) {
            whiteScore = -whiteScore
        }
        return if (pos.sideToMove == PieceColor.WHITE) whiteScore else -whiteScore
    }

    private suspend fun queryExternalWebSocketUci(
        pos: ChessPosition,
        profile: EngineProfile
    ): List<PvLine> {
        val resultDeferred = CompletableDeferred<List<PvLine>>()
        val parsed = LinkedHashMap<Int, PvLine>()
        val request = try {
            Request.Builder().url(profile.wsUrl).build()
        } catch (_: Exception) {
            return emptyList()
        }
        val socket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                webSocket.send("uci")
                webSocket.send("setoption name MultiPV value ${profile.multiPv}")
                webSocket.send("setoption name Threads value ${profile.threads}")
                webSocket.send("setoption name Hash value ${profile.hashMb}")
                webSocket.send("setoption name Skill Level value ${profile.skillLevel}")
                if (profile.limitStrength) {
                    webSocket.send("setoption name UCI_LimitStrength value true")
                    webSocket.send("setoption name UCI_Elo value ${profile.uciElo}")
                }
                profile.customUciOptions.forEach { (k, v) ->
                    webSocket.send("setoption name $k value $v")
                }
                webSocket.send("position fen ${pos.toFen()}")
                webSocket.send("go movetime ${profile.moveTimeMs.coerceIn(150, 1500)}")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                for (line in text.lines()) {
                    if (line.startsWith("info ") && line.contains(" pv ")) {
                        val pvIdx = Regex("multipv (\\d+)").find(line)?.groupValues?.get(1)?.toIntOrNull() ?: 1
                        val cp = Regex("score cp (-?\\d+)").find(line)?.groupValues?.get(1)?.toIntOrNull()
                        val mate = Regex("score mate (-?\\d+)").find(line)?.groupValues?.get(1)?.toIntOrNull()
                        val movesUci = line.substringAfter(" pv ").trim().split(" ").take(4)
                        val firstMove = movesUci.firstOrNull()?.let { ChessMove.fromUci(it) }
                        val firstSan = firstMove?.let { ChessBoardEngine.moveToSan(pos, it) } ?: movesUci.firstOrNull().orEmpty()
                        val scoreWhite = if (pos.sideToMove == PieceColor.WHITE) (cp ?: 0) else -(cp ?: 0)
                        parsed[pvIdx] = PvLine(
                            rank = pvIdx,
                            scoreCp = scoreWhite,
                            mateIn = mate,
                            movesUci = movesUci,
                            movesSan = listOf(firstSan),
                            bestMoveSpoken = ChessBoardEngine.sanToSpoken(firstSan),
                            pvSpoken = listOf(ChessBoardEngine.sanToSpoken(firstSan)),
                            sourceEngine = "${profile.name} (WS)"
                        )
                    } else if (line.startsWith("bestmove")) {
                        if (!resultDeferred.isCompleted) {
                            resultDeferred.complete(parsed.values.sortedBy { it.rank })
                        }
                        webSocket.close(1000, "done")
                    }
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (!resultDeferred.isCompleted) resultDeferred.complete(emptyList())
            }
        })

        val res = withTimeoutOrNull(profile.moveTimeMs.toLong() + 900L) {
            resultDeferred.await()
        } ?: emptyList()
        socket.cancel()
        return res
    }
}
