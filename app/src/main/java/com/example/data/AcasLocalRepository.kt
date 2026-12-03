package com.example.data

import com.example.chess.ChessBoardEngine
import com.example.chess.MaiaPersonalityConfig
import kotlinx.coroutines.flow.Flow

class AcasLocalRepository(private val dao: AcasDao) {
    val archivedGames: Flow<List<ArchivedGameEntity>> = dao.observeArchivedGames()
    val eloEyeSessions: Flow<List<EloEyeSessionEntity>> = dao.observeEloEyeSessions()
    val doppelMaiaProfiles: Flow<List<DoppelMaiaProfileEntity>> = dao.observeDoppelMaiaProfiles()
    val bookSmithEntries: Flow<List<BookSmithEntryEntity>> = dao.observeBookSmithEntries()

    suspend fun ensureDefaultsSeeded() {
        if (dao.countDoppelProfiles() == 0) {
            dao.insertDoppelMaiaProfile(
                DoppelMaiaProfileEntity(
                    name = "Maia-1500 Club Tactician",
                    targetElo = 1500,
                    aggression = 0.62f,
                    tacticalSharpness = 0.68f,
                    riskAppetite = 0.50f,
                    blunderRealism = 0.35f,
                    openingStyle = "Open Tactical",
                    isActive = true
                )
            )
            dao.insertDoppelMaiaProfile(
                DoppelMaiaProfileEntity(
                    name = "Maia-1900 Positional Grinder",
                    targetElo = 1900,
                    aggression = 0.42f,
                    tacticalSharpness = 0.85f,
                    riskAppetite = 0.30f,
                    blunderRealism = 0.15f,
                    openingStyle = "Solid Classical",
                    isActive = false
                )
            )
            dao.insertDoppelMaiaProfile(
                DoppelMaiaProfileEntity(
                    name = "Maia-1100 Rapid Gambiteer",
                    targetElo = 1100,
                    aggression = 0.84f,
                    tacticalSharpness = 0.45f,
                    riskAppetite = 0.80f,
                    blunderRealism = 0.65f,
                    openingStyle = "Aggressive Gambit",
                    isActive = false
                )
            )
        }
        if (dao.countBookEntries() == 0) {
            val startKey = fenKeyOf(ChessBoardEngine.STANDARD_START_FEN)
            dao.insertBookSmithEntry(
                BookSmithEntryEntity(
                    bookName = "A.C.A.S Core Repertoire",
                    fenKey = startKey,
                    uciMove = "e2e4",
                    sanMove = "e4",
                    weight = 100,
                    commentary = "King's Pawn — immediate central claim and fast diagonal development."
                )
            )
            dao.insertBookSmithEntry(
                BookSmithEntryEntity(
                    bookName = "A.C.A.S Core Repertoire",
                    fenKey = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b",
                    uciMove = "c7c5",
                    sanMove = "c5",
                    weight = 95,
                    commentary = "Sicilian Defense — asymmetrical fight for d4 control."
                )
            )
            dao.insertBookSmithEntry(
                BookSmithEntryEntity(
                    bookName = "A.C.A.S Core Repertoire",
                    fenKey = "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w",
                    uciMove = "g1f3",
                    sanMove = "Nf3",
                    weight = 92,
                    commentary = "Open Sicilian preparation preparing d4."
                )
            )
        }
    }

    suspend fun saveGame(game: ArchivedGameEntity) = dao.insertArchivedGame(game)
    suspend fun deleteGame(id: Long) = dao.deleteArchivedGame(id)

    suspend fun recordEloEyeSession(session: EloEyeSessionEntity) = dao.insertEloEyeSession(session)

    suspend fun saveDoppelMaia(profile: DoppelMaiaProfileEntity) {
        val id = dao.insertDoppelMaiaProfile(profile)
        if (profile.isActive) {
            dao.clearActiveDoppelMaia()
            dao.activateDoppelMaia(if (profile.id != 0L) profile.id else id)
        }
    }

    suspend fun activateDoppelMaia(id: Long) {
        dao.clearActiveDoppelMaia()
        dao.activateDoppelMaia(id)
    }

    suspend fun deleteDoppelMaia(id: Long) = dao.deleteDoppelMaia(id)

    suspend fun saveBookEntry(entry: BookSmithEntryEntity) = dao.insertBookSmithEntry(entry)
    suspend fun deleteBookEntry(id: Long) = dao.deleteBookSmithEntry(id)

    suspend fun lookupBookMoveUci(fullFen: String): String? {
        return dao.findBestBookMove(fenKeyOf(fullFen))?.uciMove
    }

    companion object {
        fun fenKeyOf(fullFen: String): String {
            val parts = fullFen.trim().split(Regex("\\s+"))
            return if (parts.size >= 2) "${parts[0]} ${parts[1]}" else fullFen.trim()
        }

        fun DoppelMaiaProfileEntity.toMaiaConfig(): MaiaPersonalityConfig = MaiaPersonalityConfig(
            targetElo = targetElo,
            aggression = aggression,
            tacticalSharpness = tacticalSharpness,
            riskAppetite = riskAppetite,
            blunderRealism = blunderRealism,
            openingStyle = openingStyle
        )
    }
}
