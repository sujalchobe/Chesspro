package com.example.chess

import com.example.R

enum class StudioPlayMode(val id: String, val displayName: String) {
    ANALYZE("analyze", "Analyze"),
    PLAY_BOT("play_bot", "Play Bot"),
    PLAY_COACH("play_coach", "Coach Match");

    companion object {
        fun fromId(id: String): StudioPlayMode = entries.firstOrNull { it.id == id } ?: ANALYZE
    }
}

data class ChessBotProfile(
    val id: String,
    val name: String,
    val rating: Int,
    val badge: String,
    val tier: String,
    val description: String,
    val avatarRes: Int,
    val aggression: Float,
    val tacticalSharpness: Float,
    val riskAppetite: Float,
    val blunderRealism: Float,
    val searchDepth: Int,
    val greeting: String,
    val onCaptureLines: List<String>,
    val onCheckLines: List<String>,
    val onQuietLines: List<String>
) {
    fun toMaiaConfig(): MaiaPersonalityConfig = MaiaPersonalityConfig(
        targetElo = rating,
        aggression = aggression,
        tacticalSharpness = tacticalSharpness,
        riskAppetite = riskAppetite,
        blunderRealism = blunderRealism,
        openingStyle = tier
    )
}

object ChessBotRoster {
    val bots: List<ChessBotProfile> = listOf(
        ChessBotProfile(
            id = "bot_martin",
            name = "Martin",
            rating = 250,
            badge = "250",
            tier = "Beginner",
            description = "Friendly beginner bot who loves simple moves and leaves tactical gifts.",
            avatarRes = R.drawable.img_coach_gambiteer_1796230230524,
            aggression = 0.25f,
            tacticalSharpness = 0.15f,
            riskAppetite = 0.65f,
            blunderRealism = 0.92f,
            searchDepth = 1,
            greeting = "Hey! I'm Martin (250). Let's play a relaxed game—don't go too hard on me!",
            onCaptureLines = listOf("Ooh, I saw a free piece!", "Hope that trade works out for me!"),
            onCheckLines = listOf("Check! Wait, is that good?", "Look out, check!"),
            onQuietLines = listOf("Hmm, I'll move this guy here.", "Your turn! You're playing well.", "I like how this square looks.")
        ),
        ChessBotProfile(
            id = "bot_emir",
            name = "Emir",
            rating = 800,
            badge = "800",
            tier = "Novice",
            description = "Developing club learner who fights for the center but misses deeper tactics.",
            avatarRes = R.drawable.img_coach_professor_1796230351507,
            aggression = 0.45f,
            tacticalSharpness = 0.38f,
            riskAppetite = 0.50f,
            blunderRealism = 0.65f,
            searchDepth = 1,
            greeting = "Hi, I'm Emir (800). I've been practicing my openings—let's see what you've got!",
            onCaptureLines = listOf("Nice trade, let's simplify.", "I'll take that material!"),
            onCheckLines = listOf("Check! Keeping the initiative.", "Let's test your king safety."),
            onQuietLines = listOf("Developing another piece.", "Solid move—let me think...", "Trying to hold the center.")
        ),
        ChessBotProfile(
            id = "bot_nelson",
            name = "Nelson",
            rating = 1300,
            badge = "1300",
            tier = "Aggressive",
            description = "Infamous early-Queen attacker who punishes passive play and loves wild attacks.",
            avatarRes = R.drawable.img_coach_gambiteer_1796237126570,
            aggression = 0.95f,
            tacticalSharpness = 0.72f,
            riskAppetite = 0.88f,
            blunderRealism = 0.42f,
            searchDepth = 2,
            greeting = "I'm Nelson (1300). Ready to defend against my Queen? Attack is the best defense!",
            onCaptureLines = listOf("Boom! Your defenses are cracking!", "My attack never slows down!"),
            onCheckLines = listOf("Check! Nowhere to hide your King!", "Feel the pressure—Check!"),
            onQuietLines = listOf("Setting up a nasty battery...", "Watch your f7/f2 square!", "Let's keep the board on fire!")
        ),
        ChessBotProfile(
            id = "bot_wendy",
            name = "Wendy",
            rating = 1500,
            badge = "1500",
            tier = "Intermediate",
            description = "Balanced tournament tactician with clean piece coordination and sharp forks.",
            avatarRes = R.drawable.img_coach_gm_1796230235199,
            aggression = 0.58f,
            tacticalSharpness = 0.74f,
            riskAppetite = 0.45f,
            blunderRealism = 0.25f,
            searchDepth = 2,
            greeting = "Wendy (1500) here. Let's play a crisp tactical match with zero shortcuts.",
            onCaptureLines = listOf("Clean exchange—that improves my structure.", "Calculated capture."),
            onCheckLines = listOf("Check with tempo!", "That check disrupts your coordination."),
            onQuietLines = listOf("Improving my worst-placed piece.", "Good idea, here's my counter-plan.", "Maintaining central tension.")
        ),
        ChessBotProfile(
            id = "bot_antonio",
            name = "Antonio",
            rating = 1900,
            badge = "1900",
            tier = "Advanced",
            description = "Master-level positional crusher who squeezes advantages into winning endgames.",
            avatarRes = R.drawable.img_coach_professor_1796237120037,
            aggression = 0.62f,
            tacticalSharpness = 0.88f,
            riskAppetite = 0.35f,
            blunderRealism = 0.10f,
            searchDepth = 3,
            greeting = "Antonio (1900). Every tempo and pawn weakness counts—show me your precision.",
            onCaptureLines = listOf("Winning a concrete positional concession.", "Precision capture."),
            onCheckLines = listOf("Forcing check—calculate carefully.", "In-between check!"),
            onQuietLines = listOf("Prophylaxis first, then expansion.", "Tightening the bind on the dark squares.", "Solid reply. Your move.")
        ),
        ChessBotProfile(
            id = "bot_komodo_gm",
            name = "Komodo GM",
            rating = 2400,
            badge = "GM 2400",
            tier = "Master",
            description = "Full-strength iterative-deepening Grandmaster engine with relentless tactical vision.",
            avatarRes = R.drawable.img_coach_gm_1796237118383,
            aggression = 0.75f,
            tacticalSharpness = 0.98f,
            riskAppetite = 0.25f,
            blunderRealism = 0.0f,
            searchDepth = 4,
            greeting = "Komodo GM (2400) online. Maximum calculation depth engaged—bring your A-game.",
            onCaptureLines = listOf("Tactical liquidation favors my evaluation.", "Forced capture."),
            onCheckLines = listOf("Check. King shelter compromised.", "Forcing line initiated."),
            onQuietLines = listOf("Optimal positional squeeze.", "Deep prophylaxis.", "Precise reply—let's see your defense.")
        )
    )

    fun byId(id: String): ChessBotProfile = bots.firstOrNull { it.id == id } ?: bots[2]

    fun banterForMove(
        bot: ChessBotProfile,
        san: String,
        isCapture: Boolean,
        isCheck: Boolean,
        ply: Int
    ): String {
        val pool = when {
            isCheck -> bot.onCheckLines
            isCapture -> bot.onCaptureLines
            else -> bot.onQuietLines
        }
        val line = pool[ply % pool.size]
        return "${bot.name} (${bot.rating}) played $san: \"$line\""
    }
}
