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

@Entity(tableName = "progress_items")
data class CompletedItemEntity(
    @PrimaryKey val itemKey: String, // e.g., "swar:a", "word:कमळ", "sent:s2_01", "pass:1", "game:scramble:0"
    val category: String, // "swar" | "word" | "sentence" | "passage" | "game"
    val starsEarned: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val prefKey: String,
    val prefValue: String
)

@Dao
interface VachanaiDao {
    @Query("SELECT * FROM progress_items ORDER BY completedAt DESC")
    fun observeAllCompleted(): Flow<List<CompletedItemEntity>>

    @Query("SELECT COALESCE(SUM(starsEarned), 0) FROM progress_items")
    fun observeTotalStars(): Flow<Int>

    @Query("SELECT COUNT(*) FROM progress_items WHERE category = :category")
    fun observeCountByCategory(category: String): Flow<Int>

    @Query("SELECT * FROM progress_items WHERE itemKey = :key LIMIT 1")
    suspend fun getItem(key: String): CompletedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompleted(item: CompletedItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setPref(pref: UserPreferenceEntity)

    @Query("SELECT prefValue FROM user_preferences WHERE prefKey = :key LIMIT 1")
    fun observePref(key: String): Flow<String?>

    @Query("DELETE FROM progress_items")
    suspend fun resetAllProgress()
}

@Database(
    entities = [CompletedItemEntity::class, UserPreferenceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vachanaiDao(): VachanaiDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vachanai_db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
