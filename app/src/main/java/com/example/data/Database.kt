package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- ENTITIES ---

@Entity(tableName = "user_config")
data class UserConfig(
    @PrimaryKey val id: Int = 1,
    val username: String = "Learner",
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val lastActiveDate: String = "",
    val selectedTheme: String = "classic", // classic, cyber, earth, slate
    val isDyslexicMode: Boolean = false,
    val highContrast: Boolean = false,
    val textScale: Float = 1.0f,
    val selectedHumanLang: String = "Spanish",
    val selectedProgLang: String = "Python",
    val geminiApiKey: String = "",
    val isGeminiEnabled: Boolean = false,
    val darkModeOption: String = "system" // system, dark, light
)

@Entity(tableName = "lesson_state", primaryKeys = ["courseId", "unitId", "lessonId"])
data class LessonState(
    val courseId: String,
    val unitId: String,
    val lessonId: String,
    val completed: Boolean,
    val score: Int
)

@Entity(tableName = "srs_cards")
data class SrsCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val language: String, // e.g. "Spanish" or "Python"
    val prompt: String,
    val answer: String,
    val info: String = "",
    val interval: Int = 1, // in days
    val repetitions: Int = 0,
    val easinessFactor: Float = 2.5f,
    val nextReviewMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_projects")
data class SavedProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectName: String,
    val language: String,
    val code: String,
    val lastSavedMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val targetValue: Int,
    val currentValue: Int,
    val completed: Boolean,
    val xpReward: Int,
    val questType: String // e.g. "lessons", "xp", "code"
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val unlockedTime: String = ""
)

@Entity(tableName = "leaderboard_users")
data class LeaderboardUser(
    @PrimaryKey val username: String,
    val xp: Int,
    val level: Int,
    val streak: Int,
    val isUser: Boolean = false
)

// --- DAOS ---

@Dao
interface UserDao {
    @Query("SELECT * FROM user_config WHERE id = 1 LIMIT 1")
    fun getUserConfigFlow(): Flow<UserConfig?>

    @Query("SELECT * FROM user_config WHERE id = 1 LIMIT 1")
    suspend fun getUserConfig(): UserConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserConfig(config: UserConfig)
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lesson_state WHERE courseId = :courseId")
    fun getLessonsByCourseFlow(courseId: String): Flow<List<LessonState>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLessonState(state: LessonState)
}

@Dao
interface SrsDao {
    @Query("SELECT * FROM srs_cards WHERE language = :language ORDER BY nextReviewMs ASC")
    fun getCardsForLanguageFlow(language: String): Flow<List<SrsCard>>

    @Query("SELECT * FROM srs_cards WHERE language = :language AND nextReviewMs <= :currentTimeMs")
    suspend fun getDueCards(language: String, currentTimeMs: Long): List<SrsCard>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: SrsCard)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<SrsCard>)

    @Query("DELETE FROM srs_cards")
    suspend fun clearAllCards()
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM saved_projects ORDER BY lastSavedMs DESC")
    fun getProjectsFlow(): Flow<List<SavedProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProject(project: SavedProject)

    @Query("DELETE FROM saved_projects WHERE id = :id")
    suspend fun deleteProject(id: Int)
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests")
    fun getQuestsFlow(): Flow<List<Quest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveQuests(quests: List<Quest>)

    @Update
    suspend fun updateQuest(quest: Quest)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun getAchievementsFlow(): Flow<List<Achievement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAchievements(achievements: List<Achievement>)

    @Query("UPDATE achievements SET unlocked = 1, unlockedTime = :time WHERE id = :id")
    suspend fun unlockAchievement(id: String, time: String)
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard_users ORDER BY xp DESC")
    fun getLeaderboardFlow(): Flow<List<LeaderboardUser>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLeaderboard(users: List<LeaderboardUser>)
}

// --- APP DATABASE ---

@Database(
    entities = [
        UserConfig::class,
        LessonState::class,
        SrsCard::class,
        SavedProject::class,
        Quest::class,
        Achievement::class,
        LeaderboardUser::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun lessonDao(): LessonDao
    abstract fun srsDao(): SrsDao
    abstract fun projectDao(): ProjectDao
    abstract fun questDao(): QuestDao
    abstract fun achievementDao(): AchievementDao
    abstract fun leaderboardDao(): LeaderboardDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "languages_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
