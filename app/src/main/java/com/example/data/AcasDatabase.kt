package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "archived_games")
data class ArchivedGameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val source: String,
    val variantId: String,
    val result: String,
    val accuracyPct: Int,
    val pgn: String,
    val finalFen: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "elo_eye_sessions")
data class EloEyeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val estimatedElo: Int,
    val benchmarkTierElo: Int,
    val accuracyPct: Int,
    val movesTested: Int,
    val brilliantCount: Int,
    val blunderCount: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "doppel_maia_profiles")
data class DoppelMaiaProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetElo: Int,
    val aggression: Float,
    val tacticalSharpness: Float,
    val riskAppetite: Float,
    val blunderRealism: Float,
    val openingStyle: String,
    val isActive: Boolean = false
)

@Entity(tableName = "book_smith_entries")
data class BookSmithEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookName: String,
    val fenKey: String,
    val uciMove: String,
    val sanMove: String,
    val weight: Int = 100,
    val commentary: String = ""
)

@Dao
interface AcasDao {
    @Query("SELECT * FROM archived_games ORDER BY timestampMs DESC")
    fun observeArchivedGames(): Flow<List<ArchivedGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArchivedGame(game: ArchivedGameEntity): Long

    @Query("DELETE FROM archived_games WHERE id = :id")
    suspend fun deleteArchivedGame(id: Long)

    @Query("SELECT * FROM elo_eye_sessions ORDER BY timestampMs DESC")
    fun observeEloEyeSessions(): Flow<List<EloEyeSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEloEyeSession(session: EloEyeSessionEntity): Long

    @Query("SELECT * FROM doppel_maia_profiles ORDER BY isActive DESC, id ASC")
    fun observeDoppelMaiaProfiles(): Flow<List<DoppelMaiaProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoppelMaiaProfile(profile: DoppelMaiaProfileEntity): Long

    @Query("UPDATE doppel_maia_profiles SET isActive = 0")
    suspend fun clearActiveDoppelMaia()

    @Query("UPDATE doppel_maia_profiles SET isActive = 1 WHERE id = :id")
    suspend fun activateDoppelMaia(id: Long)

    @Query("DELETE FROM doppel_maia_profiles WHERE id = :id")
    suspend fun deleteDoppelMaia(id: Long)

    @Query("SELECT * FROM book_smith_entries ORDER BY bookName ASC, weight DESC")
    fun observeBookSmithEntries(): Flow<List<BookSmithEntryEntity>>

    @Query("SELECT * FROM book_smith_entries WHERE fenKey = :fenKey ORDER BY weight DESC LIMIT 1")
    suspend fun findBestBookMove(fenKey: String): BookSmithEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookSmithEntry(entry: BookSmithEntryEntity): Long

    @Query("DELETE FROM book_smith_entries WHERE id = :id")
    suspend fun deleteBookSmithEntry(id: Long)

    @Query("SELECT COUNT(*) FROM book_smith_entries")
    suspend fun countBookEntries(): Int

    @Query("SELECT COUNT(*) FROM doppel_maia_profiles")
    suspend fun countDoppelProfiles(): Int
}

@Database(
    entities = [
        ArchivedGameEntity::class,
        EloEyeSessionEntity::class,
        DoppelMaiaProfileEntity::class,
        BookSmithEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AcasDatabase : RoomDatabase() {
    abstract fun acasDao(): AcasDao

    companion object {
        @Volatile
        private var INSTANCE: AcasDatabase? = null

        fun getInstance(context: Context): AcasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AcasDatabase::class.java,
                    "acas_mobile_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
