package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun getUserProgressFlow(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    suspend fun getUserProgress(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(progress: UserProgressEntity)

    @Query("UPDATE user_progress SET totalXp = totalXp + :xpEarned, gems = gems + :gemsEarned WHERE id = 1")
    suspend fun addRewards(xpEarned: Int, gemsEarned: Int)

    @Query("UPDATE user_progress SET selectedLanguageId = :languageId WHERE id = 1")
    suspend fun setSelectedLanguage(languageId: String)

    @Query("UPDATE user_progress SET fidelMasterHighScore = MAX(fidelMasterHighScore, :score) WHERE id = 1")
    suspend fun updateFidelHighScore(score: Int)

    @Query("UPDATE user_progress SET wordBlitzHighScore = MAX(wordBlitzHighScore, :score) WHERE id = 1")
    suspend fun updateBlitzHighScore(score: Int)

    @Query("UPDATE user_progress SET dailyGoalMinutes = :minutes WHERE id = 1")
    suspend fun updateDailyGoalMinutes(minutes: Int)
}

@Dao
interface BadgeDao {
    @Query("SELECT * FROM user_badges ORDER BY isUnlocked DESC, id ASC")
    fun getAllBadges(): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(badges: List<BadgeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(badge: BadgeEntity)

    @Query("SELECT * FROM user_badges WHERE id = :id")
    suspend fun get(id: String): BadgeEntity?

    @Query("UPDATE user_badges SET currentProgress = MAX(currentProgress, MIN(:value, requiredCount)) WHERE id = :id")
    suspend fun raiseProgress(id: String, value: Int)

    @Query("UPDATE user_badges SET isUnlocked = 1, unlockedAt = :time WHERE id = :badgeId AND isUnlocked = 0")
    suspend fun unlockBadge(badgeId: String, time: Long)
}

@Dao
interface LessonProgressDao {
    @Query("SELECT scorePercent FROM lesson_progress WHERE lessonId = :lessonId AND isCompleted = 1")
    suspend fun bestScore(lessonId: String): Int?

    @Query("SELECT * FROM lesson_progress")
    fun getAllProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markLessonCompleted(progress: LessonProgressEntity)

    @Query("SELECT lessonId FROM lesson_progress WHERE isCompleted = 1")
    suspend fun completedIds(): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM lesson_progress WHERE lessonId = :lessonId AND isCompleted = 1)")
    suspend fun isLessonCompleted(lessonId: String): Boolean
}

@Dao
interface WordMemoryDao {
    @Query("SELECT * FROM word_memory WHERE languageId = :languageId")
    fun observe(languageId: String): Flow<List<WordMemoryEntity>>

    @Query("SELECT * FROM word_memory WHERE languageId = :languageId")
    suspend fun getAll(languageId: String): List<WordMemoryEntity>

    /** Verb and pronoun forms are stored here too, as g.table.person. They are not words of their own. */
    @Query("SELECT COUNT(*) FROM word_memory WHERE conceptId NOT LIKE 'g.%'")
    suspend fun count(): Int

    @Query("SELECT COUNT(DISTINCT languageId) FROM lesson_progress WHERE isCompleted = 1")
    suspend fun languagesPractised(): Int

    @Upsert
    suspend fun upsert(items: List<WordMemoryEntity>)
}
