package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.EngineKind
import com.example.chess.EngineProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.acasDataStore by preferencesDataStore(name = "acas_mobile_prefs")

data class AcasSettings(
    val fairPlayAccepted: Boolean = false,
    val ghostMode: Boolean = false,
    val autoSpeakCoach: Boolean = true,
    val showSquareHeatmap: Boolean = false,
    val showMaiaArrow: Boolean = true,
    val selectedPersonaId: String = "gm_tactician",
    val selectedAppThemeId: String = "warm_obsidian",
    val selectedBoardThemeId: String = "chesscom_green",
    val selectedArrowPaletteId: String = "acas_classic",
    val selectedArrowStyleId: String = "acas_gradient",
    val selectedPieceStyleId: String = "classic_staunton",
    val selectedMotionSpeedId: String = "smooth",
    val arrowOpacity: Float = 0.90f,
    val arrowThicknessScale: Float = 1.0f,
    val maxPvArrows: Int = 2,
    val curvedKnightArrows: Boolean = true,
    val showArrowRankBadges: Boolean = true,
    val showArrowEvalLabels: Boolean = true,
    val showPremoveArrow: Boolean = true,
    val showOpponentMoveGuess: Boolean = true,
    val renderMoveAsSquare: Boolean = false,
    val onlyCalculateOwnTurn: Boolean = false,
    val moveDisplayDelayMs: Int = 0,
    val ttsAnnouncePremove: Boolean = false,
    val reverseSideMode: Boolean = false,
    val showBoardCoordinates: Boolean = true,
    val showLegalMoveDots: Boolean = true,
    val showLastMoveHighlight: Boolean = true,
    val showMoveQualityBadges: Boolean = true,
    val showThreatArrow: Boolean = false,
    val selectedSoundPackId: String = "wood_classic",
    val hapticFeedbackEnabled: Boolean = true,
    val coachDetailLevelId: String = "balanced",
    val coachVoiceSpeedMultiplier: Float = 1.0f,
    val selectedFontId: String = "mona_sans",
    val selectedLocaleCode: String = "en",
    val selectedSiteId: String = "chesscom",
    val selectedVoiceEngine: String = "auto_fallback",
    val activeLfm3ModelPath: String = "",
    val activeSherpaVoicePath: String = "",
    val engineProfiles: List<EngineProfile> = defaultEngineProfiles()
) {
    companion object {
        fun defaultEngineProfiles(): List<EngineProfile> = listOf(
            EngineProfile(
                id = "stockfish_arm64",
                name = "Stockfish-19 Class (Local UCI)",
                kind = EngineKind.NATIVE_STOCKFISH_UCI,
                enabled = true,
                multiPv = 3,
                depth = 4,
                skillLevel = 20,
                limitStrength = false,
                uciElo = 2400,
                threads = 4,
                hashMb = 128,
                moveTimeMs = 550
            ),
            EngineProfile(
                id = "maia_human",
                name = "Maia Human Predictor (1100–1900)",
                kind = EngineKind.MAIA_HUMAN,
                enabled = true,
                multiPv = 1,
                depth = 2,
                skillLevel = 15,
                limitStrength = true,
                uciElo = 1500,
                threads = 2,
                hashMb = 32,
                moveTimeMs = 200
            ),
            EngineProfile(
                id = "fairy_stockfish",
                name = "Fairy-Stockfish Variants",
                kind = EngineKind.FAIRY_VARIANT,
                enabled = true,
                multiPv = 3,
                depth = 3,
                skillLevel = 20,
                limitStrength = false,
                uciElo = 2200,
                threads = 2,
                hashMb = 64,
                moveTimeMs = 450
            ),
            EngineProfile(
                id = "acas_ws_server",
                name = "External A.C.A.S Server (ws://)",
                kind = EngineKind.EXTERNAL_WS,
                enabled = false,
                multiPv = 3,
                depth = 16,
                skillLevel = 20,
                limitStrength = false,
                uciElo = 2800,
                threads = 4,
                hashMb = 256,
                moveTimeMs = 600,
                wsUrl = "ws://127.0.0.1:8080"
            ),
            EngineProfile(
                id = "wasm_lozza",
                name = "WASM Fallback (ZeroFish/Lozza)",
                kind = EngineKind.WASM_FALLBACK,
                enabled = false,
                multiPv = 2,
                depth = 3,
                skillLevel = 18,
                limitStrength = false,
                uciElo = 1900,
                threads = 1,
                hashMb = 32,
                moveTimeMs = 350
            )
        )
    }
}

class AcasPreferencesStore(private val context: Context) {
    private object Keys {
        val FAIR_PLAY = booleanPreferencesKey("fair_play_accepted")
        val GHOST_MODE = booleanPreferencesKey("ghost_mode")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak_coach")
        val SHOW_HEATMAP = booleanPreferencesKey("show_square_heatmap")
        val SHOW_MAIA = booleanPreferencesKey("show_maia_arrow")
        val PERSONA_ID = stringPreferencesKey("persona_id")
        val APP_THEME = stringPreferencesKey("app_theme_id")
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val ARROW_PALETTE = stringPreferencesKey("arrow_palette")
        val ARROW_STYLE = stringPreferencesKey("arrow_style_id")
        val PIECE_STYLE = stringPreferencesKey("piece_style_id")
        val MOTION_SPEED = stringPreferencesKey("motion_speed_id")
        val ARROW_OPACITY = floatPreferencesKey("arrow_opacity")
        val ARROW_THICKNESS = floatPreferencesKey("arrow_thickness_scale")
        val MAX_PV_ARROWS = intPreferencesKey("max_pv_arrows")
        val CURVED_KNIGHT = booleanPreferencesKey("curved_knight_arrows")
        val ARROW_BADGES = booleanPreferencesKey("show_arrow_rank_badges")
        val ARROW_EVAL_LABELS = booleanPreferencesKey("show_arrow_eval_labels")
        val SHOW_PREMOVE = booleanPreferencesKey("show_premove_arrow")
        val SHOW_OPP_GUESS = booleanPreferencesKey("show_opponent_move_guess")
        val RENDER_AS_SQUARE = booleanPreferencesKey("render_move_as_square")
        val ONLY_OWN_TURN = booleanPreferencesKey("only_calculate_own_turn")
        val MOVE_DISPLAY_DELAY = intPreferencesKey("move_display_delay_ms")
        val TTS_PREMOVE = booleanPreferencesKey("tts_announce_premove")
        val REVERSE_SIDE = booleanPreferencesKey("reverse_side_mode")
        val BOARD_COORDS = booleanPreferencesKey("show_board_coordinates")
        val LEGAL_DOTS = booleanPreferencesKey("show_legal_move_dots")
        val LAST_MOVE_HL = booleanPreferencesKey("show_last_move_highlight")
        val QUALITY_BADGES = booleanPreferencesKey("show_move_quality_badges")
        val THREAT_ARROW = booleanPreferencesKey("show_threat_arrow")
        val SOUND_PACK = stringPreferencesKey("sound_pack_id")
        val HAPTICS = booleanPreferencesKey("haptic_feedback_enabled")
        val COACH_DETAIL = stringPreferencesKey("coach_detail_level")
        val COACH_SPEED = floatPreferencesKey("coach_voice_speed")
        val FONT_ID = stringPreferencesKey("font_id")
        val LOCALE = stringPreferencesKey("locale_code")
        val SITE_ID = stringPreferencesKey("site_id")
        val VOICE_ENGINE = stringPreferencesKey("voice_engine")
        val LFM3_PATH = stringPreferencesKey("lfm3_model_path")
        val SHERPA_PATH = stringPreferencesKey("sherpa_voice_path")
        val ENGINE_PROFILES_JSON = stringPreferencesKey("engine_profiles_json")
    }

    val settingsFlow: Flow<AcasSettings> = context.acasDataStore.data.map { p ->
        AcasSettings(
            fairPlayAccepted = p[Keys.FAIR_PLAY] ?: false,
            ghostMode = p[Keys.GHOST_MODE] ?: false,
            autoSpeakCoach = p[Keys.AUTO_SPEAK] ?: true,
            showSquareHeatmap = p[Keys.SHOW_HEATMAP] ?: false,
            showMaiaArrow = p[Keys.SHOW_MAIA] ?: true,
            selectedPersonaId = p[Keys.PERSONA_ID] ?: "gm_tactician",
            selectedAppThemeId = p[Keys.APP_THEME] ?: "warm_obsidian",
            selectedBoardThemeId = p[Keys.BOARD_THEME] ?: "chesscom_green",
            selectedArrowPaletteId = p[Keys.ARROW_PALETTE] ?: "acas_classic",
            selectedArrowStyleId = p[Keys.ARROW_STYLE] ?: "acas_gradient",
            selectedPieceStyleId = p[Keys.PIECE_STYLE] ?: "classic_staunton",
            selectedMotionSpeedId = p[Keys.MOTION_SPEED] ?: "smooth",
            arrowOpacity = (p[Keys.ARROW_OPACITY] ?: 0.90f).coerceIn(0.35f, 1.0f),
            arrowThicknessScale = (p[Keys.ARROW_THICKNESS] ?: 1.0f).coerceIn(0.65f, 1.45f),
            maxPvArrows = (p[Keys.MAX_PV_ARROWS] ?: 2).coerceIn(1, 3),
            curvedKnightArrows = p[Keys.CURVED_KNIGHT] ?: true,
            showArrowRankBadges = p[Keys.ARROW_BADGES] ?: true,
            showArrowEvalLabels = p[Keys.ARROW_EVAL_LABELS] ?: true,
            showPremoveArrow = p[Keys.SHOW_PREMOVE] ?: true,
            showOpponentMoveGuess = p[Keys.SHOW_OPP_GUESS] ?: true,
            renderMoveAsSquare = p[Keys.RENDER_AS_SQUARE] ?: false,
            onlyCalculateOwnTurn = p[Keys.ONLY_OWN_TURN] ?: false,
            moveDisplayDelayMs = (p[Keys.MOVE_DISPLAY_DELAY] ?: 0).coerceIn(0, 1500),
            ttsAnnouncePremove = p[Keys.TTS_PREMOVE] ?: false,
            reverseSideMode = p[Keys.REVERSE_SIDE] ?: false,
            showBoardCoordinates = p[Keys.BOARD_COORDS] ?: true,
            showLegalMoveDots = p[Keys.LEGAL_DOTS] ?: true,
            showLastMoveHighlight = p[Keys.LAST_MOVE_HL] ?: true,
            showMoveQualityBadges = p[Keys.QUALITY_BADGES] ?: true,
            showThreatArrow = p[Keys.THREAT_ARROW] ?: false,
            selectedSoundPackId = p[Keys.SOUND_PACK] ?: "wood_classic",
            hapticFeedbackEnabled = p[Keys.HAPTICS] ?: true,
            coachDetailLevelId = p[Keys.COACH_DETAIL] ?: "balanced",
            coachVoiceSpeedMultiplier = (p[Keys.COACH_SPEED] ?: 1.0f).coerceIn(0.75f, 1.45f),
            selectedFontId = p[Keys.FONT_ID] ?: "mona_sans",
            selectedLocaleCode = p[Keys.LOCALE] ?: "en",
            selectedSiteId = p[Keys.SITE_ID] ?: "chesscom",
            selectedVoiceEngine = p[Keys.VOICE_ENGINE] ?: "auto_fallback",
            activeLfm3ModelPath = p[Keys.LFM3_PATH] ?: "",
            activeSherpaVoicePath = p[Keys.SHERPA_PATH] ?: "",
            engineProfiles = parseEngineProfiles(p[Keys.ENGINE_PROFILES_JSON])
        )
    }

    suspend fun acceptFairPlay() { context.acasDataStore.edit { it[Keys.FAIR_PLAY] = true } }
    suspend fun setGhostMode(enabled: Boolean) { context.acasDataStore.edit { it[Keys.GHOST_MODE] = enabled } }
    suspend fun setAutoSpeak(enabled: Boolean) { context.acasDataStore.edit { it[Keys.AUTO_SPEAK] = enabled } }
    suspend fun setShowHeatmap(enabled: Boolean) { context.acasDataStore.edit { it[Keys.SHOW_HEATMAP] = enabled } }
    suspend fun setShowMaiaArrow(enabled: Boolean) { context.acasDataStore.edit { it[Keys.SHOW_MAIA] = enabled } }
    suspend fun setPersona(id: String) { context.acasDataStore.edit { it[Keys.PERSONA_ID] = id } }
    suspend fun setAppTheme(id: String) { context.acasDataStore.edit { it[Keys.APP_THEME] = id } }
    suspend fun setBoardTheme(id: String) { context.acasDataStore.edit { it[Keys.BOARD_THEME] = id } }
    suspend fun setArrowPalette(id: String) { context.acasDataStore.edit { it[Keys.ARROW_PALETTE] = id } }
    suspend fun setArrowStyle(id: String) { context.acasDataStore.edit { it[Keys.ARROW_STYLE] = id } }
    suspend fun setPieceStyle(id: String) { context.acasDataStore.edit { it[Keys.PIECE_STYLE] = id } }
    suspend fun setMotionSpeed(id: String) { context.acasDataStore.edit { it[Keys.MOTION_SPEED] = id } }
    suspend fun setArrowOpacity(v: Float) { context.acasDataStore.edit { it[Keys.ARROW_OPACITY] = v.coerceIn(0.35f, 1f) } }
    suspend fun setArrowThickness(v: Float) { context.acasDataStore.edit { it[Keys.ARROW_THICKNESS] = v.coerceIn(0.65f, 1.45f) } }
    suspend fun setMaxPvArrows(count: Int) { context.acasDataStore.edit { it[Keys.MAX_PV_ARROWS] = count.coerceIn(1, 3) } }
    suspend fun setCurvedKnightArrows(enabled: Boolean) { context.acasDataStore.edit { it[Keys.CURVED_KNIGHT] = enabled } }
    suspend fun setShowArrowRankBadges(enabled: Boolean) { context.acasDataStore.edit { it[Keys.ARROW_BADGES] = enabled } }
    suspend fun setShowArrowEvalLabels(enabled: Boolean) { context.acasDataStore.edit { it[Keys.ARROW_EVAL_LABELS] = enabled } }
    suspend fun setShowPremoveArrow(enabled: Boolean) { context.acasDataStore.edit { it[Keys.SHOW_PREMOVE] = enabled } }
    suspend fun setShowOpponentMoveGuess(enabled: Boolean) { context.acasDataStore.edit { it[Keys.SHOW_OPP_GUESS] = enabled } }
    suspend fun setRenderMoveAsSquare(enabled: Boolean) { context.acasDataStore.edit { it[Keys.RENDER_AS_SQUARE] = enabled } }
    suspend fun setOnlyCalculateOwnTurn(enabled: Boolean) { context.acasDataStore.edit { it[Keys.ONLY_OWN_TURN] = enabled } }
    suspend fun setMoveDisplayDelayMs(delayMs: Int) { context.acasDataStore.edit { it[Keys.MOVE_DISPLAY_DELAY] = delayMs.coerceIn(0, 1500) } }
    suspend fun setTtsAnnouncePremove(enabled: Boolean) { context.acasDataStore.edit { it[Keys.TTS_PREMOVE] = enabled } }
    suspend fun setReverseSideMode(enabled: Boolean) { context.acasDataStore.edit { it[Keys.REVERSE_SIDE] = enabled } }
    suspend fun setShowBoardCoordinates(enabled: Boolean) { context.acasDataStore.edit { it[Keys.BOARD_COORDS] = enabled } }
    suspend fun setShowLegalMoveDots(enabled: Boolean) { context.acasDataStore.edit { it[Keys.LEGAL_DOTS] = enabled } }
    suspend fun setShowLastMoveHighlight(enabled: Boolean) { context.acasDataStore.edit { it[Keys.LAST_MOVE_HL] = enabled } }
    suspend fun setShowMoveQualityBadges(enabled: Boolean) { context.acasDataStore.edit { it[Keys.QUALITY_BADGES] = enabled } }
    suspend fun setShowThreatArrow(enabled: Boolean) { context.acasDataStore.edit { it[Keys.THREAT_ARROW] = enabled } }
    suspend fun setSoundPack(id: String) { context.acasDataStore.edit { it[Keys.SOUND_PACK] = id } }
    suspend fun setHapticFeedback(enabled: Boolean) { context.acasDataStore.edit { it[Keys.HAPTICS] = enabled } }
    suspend fun setCoachDetailLevel(id: String) { context.acasDataStore.edit { it[Keys.COACH_DETAIL] = id } }
    suspend fun setCoachVoiceSpeed(speed: Float) { context.acasDataStore.edit { it[Keys.COACH_SPEED] = speed.coerceIn(0.75f, 1.45f) } }
    suspend fun setFont(id: String) { context.acasDataStore.edit { it[Keys.FONT_ID] = id } }
    suspend fun setLocale(code: String) { context.acasDataStore.edit { it[Keys.LOCALE] = code } }
    suspend fun setSite(siteId: String) { context.acasDataStore.edit { it[Keys.SITE_ID] = siteId } }
    suspend fun setLfm3ModelPath(path: String) { context.acasDataStore.edit { it[Keys.LFM3_PATH] = path } }
    suspend fun setSherpaVoicePath(path: String) { context.acasDataStore.edit { it[Keys.SHERPA_PATH] = path } }
    suspend fun saveEngineProfiles(profiles: List<EngineProfile>) {
        context.acasDataStore.edit { it[Keys.ENGINE_PROFILES_JSON] = serializeEngineProfiles(profiles) }
    }

    suspend fun exportConfigJson(): String {
        val s = settingsFlow.first()
        val obj = JSONObject()
        obj.put("ghostMode", s.ghostMode)
        obj.put("autoSpeakCoach", s.autoSpeakCoach)
        obj.put("showSquareHeatmap", s.showSquareHeatmap)
        obj.put("showMaiaArrow", s.showMaiaArrow)
        obj.put("selectedPersonaId", s.selectedPersonaId)
        obj.put("selectedAppThemeId", s.selectedAppThemeId)
        obj.put("selectedBoardThemeId", s.selectedBoardThemeId)
        obj.put("selectedArrowPaletteId", s.selectedArrowPaletteId)
        obj.put("selectedArrowStyleId", s.selectedArrowStyleId)
        obj.put("selectedPieceStyleId", s.selectedPieceStyleId)
        obj.put("selectedMotionSpeedId", s.selectedMotionSpeedId)
        obj.put("arrowOpacity", s.arrowOpacity.toDouble())
        obj.put("arrowThicknessScale", s.arrowThicknessScale.toDouble())
        obj.put("maxPvArrows", s.maxPvArrows)
        obj.put("curvedKnightArrows", s.curvedKnightArrows)
        obj.put("showArrowRankBadges", s.showArrowRankBadges)
        obj.put("showBoardCoordinates", s.showBoardCoordinates)
        obj.put("showLegalMoveDots", s.showLegalMoveDots)
        obj.put("showLastMoveHighlight", s.showLastMoveHighlight)
        obj.put("hapticFeedbackEnabled", s.hapticFeedbackEnabled)
        obj.put("selectedFontId", s.selectedFontId)
        obj.put("selectedLocaleCode", s.selectedLocaleCode)
        obj.put("engineProfiles", JSONArray(serializeEngineProfiles(s.engineProfiles)))
        return obj.toString(2)
    }

    suspend fun importConfigJson(jsonText: String): Boolean {
        return try {
            val obj = JSONObject(jsonText)
            context.acasDataStore.edit { prefs ->
                if (obj.has("ghostMode")) prefs[Keys.GHOST_MODE] = obj.getBoolean("ghostMode")
                if (obj.has("autoSpeakCoach")) prefs[Keys.AUTO_SPEAK] = obj.getBoolean("autoSpeakCoach")
                if (obj.has("showSquareHeatmap")) prefs[Keys.SHOW_HEATMAP] = obj.getBoolean("showSquareHeatmap")
                if (obj.has("showMaiaArrow")) prefs[Keys.SHOW_MAIA] = obj.getBoolean("showMaiaArrow")
                if (obj.has("selectedPersonaId")) prefs[Keys.PERSONA_ID] = obj.getString("selectedPersonaId")
                if (obj.has("selectedAppThemeId")) prefs[Keys.APP_THEME] = obj.getString("selectedAppThemeId")
                if (obj.has("selectedBoardThemeId")) prefs[Keys.BOARD_THEME] = obj.getString("selectedBoardThemeId")
                if (obj.has("selectedArrowPaletteId")) prefs[Keys.ARROW_PALETTE] = obj.getString("selectedArrowPaletteId")
                if (obj.has("selectedArrowStyleId")) prefs[Keys.ARROW_STYLE] = obj.getString("selectedArrowStyleId")
                if (obj.has("selectedPieceStyleId")) prefs[Keys.PIECE_STYLE] = obj.getString("selectedPieceStyleId")
                if (obj.has("selectedMotionSpeedId")) prefs[Keys.MOTION_SPEED] = obj.getString("selectedMotionSpeedId")
                if (obj.has("arrowOpacity")) prefs[Keys.ARROW_OPACITY] = obj.getDouble("arrowOpacity").toFloat()
                if (obj.has("arrowThicknessScale")) prefs[Keys.ARROW_THICKNESS] = obj.getDouble("arrowThicknessScale").toFloat()
                if (obj.has("maxPvArrows")) prefs[Keys.MAX_PV_ARROWS] = obj.getInt("maxPvArrows")
                if (obj.has("curvedKnightArrows")) prefs[Keys.CURVED_KNIGHT] = obj.getBoolean("curvedKnightArrows")
                if (obj.has("showArrowRankBadges")) prefs[Keys.ARROW_BADGES] = obj.getBoolean("showArrowRankBadges")
                if (obj.has("showBoardCoordinates")) prefs[Keys.BOARD_COORDS] = obj.getBoolean("showBoardCoordinates")
                if (obj.has("showLegalMoveDots")) prefs[Keys.LEGAL_DOTS] = obj.getBoolean("showLegalMoveDots")
                if (obj.has("showLastMoveHighlight")) prefs[Keys.LAST_MOVE_HL] = obj.getBoolean("showLastMoveHighlight")
                if (obj.has("hapticFeedbackEnabled")) prefs[Keys.HAPTICS] = obj.getBoolean("hapticFeedbackEnabled")
                if (obj.has("selectedFontId")) prefs[Keys.FONT_ID] = obj.getString("selectedFontId")
                if (obj.has("selectedLocaleCode")) prefs[Keys.LOCALE] = obj.getString("selectedLocaleCode")
                if (obj.has("engineProfiles")) {
                    prefs[Keys.ENGINE_PROFILES_JSON] = obj.getJSONArray("engineProfiles").toString()
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun serializeEngineProfiles(profiles: List<EngineProfile>): String {
        val arr = JSONArray()
        for (p in profiles) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("kind", p.kind.name)
            o.put("enabled", p.enabled)
            o.put("multiPv", p.multiPv)
            o.put("depth", p.depth)
            o.put("skillLevel", p.skillLevel)
            o.put("limitStrength", p.limitStrength)
            o.put("uciElo", p.uciElo)
            o.put("threads", p.threads)
            o.put("hashMb", p.hashMb)
            o.put("moveTimeMs", p.moveTimeMs)
            o.put("wsUrl", p.wsUrl)
            val custom = JSONObject()
            p.customUciOptions.forEach { (k, v) -> custom.put(k, v) }
            o.put("customUciOptions", custom)
            arr.put(o)
        }
        return arr.toString()
    }

    private fun parseEngineProfiles(json: String?): List<EngineProfile> {
        if (json.isNullOrBlank()) return AcasSettings.defaultEngineProfiles()
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<EngineProfile>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val kind = runCatching { EngineKind.valueOf(o.getString("kind")) }
                    .getOrDefault(EngineKind.NATIVE_STOCKFISH_UCI)
                val customMap = mutableMapOf<String, String>()
                if (o.has("customUciOptions")) {
                    val co = o.getJSONObject("customUciOptions")
                    val keys = co.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        customMap[k] = co.optString(k)
                    }
                }
                list.add(
                    EngineProfile(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        kind = kind,
                        enabled = o.optBoolean("enabled", true),
                        multiPv = o.optInt("multiPv", 3),
                        depth = o.optInt("depth", 4),
                        skillLevel = o.optInt("skillLevel", 20),
                        limitStrength = o.optBoolean("limitStrength", false),
                        uciElo = o.optInt("uciElo", 1800),
                        threads = o.optInt("threads", 2),
                        hashMb = o.optInt("hashMb", 64),
                        moveTimeMs = o.optInt("moveTimeMs", 550),
                        wsUrl = o.optString("wsUrl", "ws://127.0.0.1:8080"),
                        customUciOptions = customMap
                    )
                )
            }
            list.ifEmpty { AcasSettings.defaultEngineProfiles() }
        } catch (_: Exception) {
            AcasSettings.defaultEngineProfiles()
        }
    }
}
