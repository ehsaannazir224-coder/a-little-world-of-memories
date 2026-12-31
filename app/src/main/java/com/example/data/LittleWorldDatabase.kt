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
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "letter_progress")
data class LetterProgressEntity(
    @PrimaryKey val letterId: Int,
    val isRead: Boolean = false,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "memory_entries")
data class MemoryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateLabel: String = "",
    val title: String = "",
    val description: String = "",
    val slotOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val modeName: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAtMillis: Long = System.currentTimeMillis(),
    val summaryCsv: String = ""
)

@Entity(tableName = "world_progress")
data class WorldProgressEntity(
    @PrimaryKey val id: Int = 1,
    val surpriseDiscovered: Boolean = false,
    val revealedReasonsCsv: String = ""
)

@Dao
interface LittleWorldDao {
    @Query("SELECT * FROM letter_progress")
    fun observeLetterProgress(): Flow<List<LetterProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLetterProgress(entity: LetterProgressEntity)

    @Query("SELECT * FROM letter_progress WHERE letterId = :id LIMIT 1")
    suspend fun getLetterProgress(id: Int): LetterProgressEntity?

    @Query("SELECT * FROM memory_entries ORDER BY slotOrder ASC, id ASC")
    fun observeMemories(): Flow<List<MemoryEntryEntity>>

    @Query("SELECT COUNT(*) FROM memory_entries")
    suspend fun countMemories(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(entry: MemoryEntryEntity)

    @Update
    suspend fun updateMemory(entry: MemoryEntryEntity)

    @Query("DELETE FROM memory_entries WHERE id = :id")
    suspend fun deleteMemoryById(id: Int)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAtMillis DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts WHERE id = :id")
    suspend fun deleteQuizAttemptById(id: Int)

    @Query("SELECT * FROM world_progress WHERE id = 1 LIMIT 1")
    fun observeWorldProgress(): Flow<WorldProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorldProgress(progress: WorldProgressEntity)
}

@Database(
    entities = [
        LetterProgressEntity::class,
        MemoryEntryEntity::class,
        QuizAttemptEntity::class,
        WorldProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LittleWorldDatabase : RoomDatabase() {
    abstract fun dao(): LittleWorldDao

    companion object {
        @Volatile
        private var INSTANCE: LittleWorldDatabase? = null

        fun getInstance(context: Context): LittleWorldDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LittleWorldDatabase::class.java,
                    "little_world_memories.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
