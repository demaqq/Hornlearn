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

    @Query("UPDATE user_progress SET streakDays = :streak, lastActiveTimestamp = :time WHERE id = 1")
    suspend fun updateStreak(streak: Int, time: Long)

    @Query("UPDATE user_progress SET hearts = :hearts WHERE id = 1")
    suspend fun updateHearts(hearts: Int)

    @Query("UPDATE user_progress SET hearts = maxHearts, gems = gems - :gemCost WHERE id = 1 AND gems >= :gemCost AND hearts < maxHearts")
    suspend fun refillHearts(gemCost: Int)

    @Query("UPDATE user_progress SET totalXp = totalXp + :xpEarned, gems = gems + :gemsEarned WHERE id = 1")
    suspend fun addRewards(xpEarned: Int, gemsEarned: Int)

    @Query("UPDATE user_progress SET selectedLanguageId = :languageId WHERE id = 1")
    suspend fun setSelectedLanguage(languageId: String)

    @Query("UPDATE user_progress SET fidelMasterHighScore = MAX(fidelMasterHighScore, :score) WHERE id = 1")
    suspend fun updateFidelHighScore(score: Int)

    @Query("UPDATE user_progress SET wordBlitzHighScore = MAX(wordBlitzHighScore, :score) WHERE id = 1")
    suspend fun updateBlitzHighScore(score: Int)

    @Query("UPDATE user_progress SET memoryPairsHighScore = MAX(memoryPairsHighScore, :score) WHERE id = 1")
    suspend fun updateMemoryHighScore(score: Int)

    @Query("""
        UPDATE user_progress 
        SET streakDays = :newStreak, 
            lastActiveDate = :todayDate, 
            lastActiveTimestamp = :time,
            activeDaysThisWeekMask = :activeDaysMask,
            dailyLessonsCompletedToday = dailyLessonsCompletedToday + 1
        WHERE id = 1
    """)
    suspend fun recordPracticeSession(newStreak: Int, todayDate: String, time: Long, activeDaysMask: Int)

    @Query("UPDATE user_progress SET streakFreezeCount = streakFreezeCount - 1 WHERE id = 1 AND streakFreezeCount > 0")
    suspend fun useStreakFreeze()

    @Query("UPDATE user_progress SET streakFreezeCount = streakFreezeCount + 1, gems = gems - :gemCost WHERE id = 1 AND gems >= :gemCost")
    suspend fun purchaseStreakFreeze(gemCost: Int)

    @Query("UPDATE user_progress SET dailyGoalMinutes = :minutes WHERE id = 1")
    suspend fun updateDailyGoalMinutes(minutes: Int)

    @Query("UPDATE user_progress SET minutesPracticedToday = minutesPracticedToday + :minutes WHERE id = 1")
    suspend fun addMinutesPracticed(minutes: Int)

    @Query("UPDATE user_progress SET wordsLearnedCount = wordsLearnedCount + :count WHERE id = 1")
    suspend fun addWordsLearned(count: Int)
}

@Dao
interface BadgeDao {
    @Query("SELECT * FROM user_badges ORDER BY isUnlocked DESC, id ASC")
    fun getAllBadges(): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM user_badges WHERE isUnlocked = 1 ORDER BY unlockedAt DESC")
    fun getUnlockedBadges(): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(badges: List<BadgeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(badge: BadgeEntity)

    @Query("UPDATE user_badges SET currentProgress = :progress, isUnlocked = :unlocked, unlockedAt = :time WHERE id = :badgeId")
    suspend fun updateBadgeProgress(badgeId: String, progress: Int, unlocked: Boolean, time: Long)

    @Query("SELECT * FROM user_badges WHERE id = :id")
    suspend fun get(id: String): BadgeEntity?

    @Query("UPDATE user_badges SET currentProgress = MAX(currentProgress, MIN(:value, requiredCount)) WHERE id = :id")
    suspend fun raiseProgress(id: String, value: Int)

    @Query("UPDATE user_badges SET isUnlocked = 1, unlockedAt = :time WHERE id = :badgeId AND isUnlocked = 0")
    suspend fun unlockBadge(badgeId: String, time: Long)
}

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary_items WHERE languageId = :languageId ORDER BY isMastered ASC, dateAdded DESC")
    fun getVocabularyForLanguage(languageId: String): Flow<List<VocabularyItemEntity>>

    @Query("SELECT * FROM vocabulary_items WHERE isFavorite = 1 ORDER BY dateAdded DESC")
    fun getFavoriteVocabulary(): Flow<List<VocabularyItemEntity>>

    @Query("SELECT COUNT(*) FROM vocabulary_items WHERE languageId = :languageId AND isMastered = 1")
    fun getMasteredCount(languageId: String): Flow<Int>

    @Query("SELECT * FROM vocabulary_items WHERE englishMeaning LIKE '%' || :query || '%' OR nativeText LIKE '%' || :query || '%'")
    fun searchVocabulary(query: String): Flow<List<VocabularyItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<VocabularyItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VocabularyItemEntity)

    @Query("UPDATE vocabulary_items SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Query("UPDATE vocabulary_items SET isMastered = :mastered, timesReviewed = timesReviewed + 1 WHERE id = :id")
    suspend fun updateMastery(id: String, mastered: Boolean)

    @Delete
    suspend fun delete(item: VocabularyItemEntity)
}

@Dao
interface DictionaryDao {
    @Query("SELECT * FROM dictionary_entries ORDER BY englishWord ASC")
    fun getAllEntries(): Flow<List<DictionaryEntryEntity>>

    @Query("SELECT * FROM dictionary_entries WHERE isBookmarked = 1 ORDER BY englishWord ASC")
    fun getBookmarkedEntries(): Flow<List<DictionaryEntryEntity>>

    @Query("SELECT * FROM dictionary_entries WHERE geezRoot IS NOT NULL ORDER BY englishWord ASC")
    fun getComparativeRoots(): Flow<List<DictionaryEntryEntity>>

    @Query("""
        SELECT * FROM dictionary_entries 
        WHERE englishWord LIKE '%' || :query || '%'
           OR amharicText LIKE '%' || :query || '%'
           OR geezText LIKE '%' || :query || '%'
           OR oromifaText LIKE '%' || :query || '%'
           OR tigrinyaText LIKE '%' || :query || '%'
           OR somaliText LIKE '%' || :query || '%'
           OR geezRoot LIKE '%' || :query || '%'
        ORDER BY englishWord ASC
    """)
    fun searchEntries(query: String): Flow<List<DictionaryEntryEntity>>

    @Query("UPDATE dictionary_entries SET isBookmarked = NOT isBookmarked WHERE id = :id")
    suspend fun toggleBookmark(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<DictionaryEntryEntity>)

    @Query("SELECT COUNT(*) FROM dictionary_entries")
    suspend fun getCount(): Int

    @Query("SELECT * FROM dictionary_entries ORDER BY englishWord ASC")
    suspend fun getAllEntriesSync(): List<DictionaryEntryEntity>
}

@Dao
interface LessonProgressDao {
    @Query("SELECT scorePercent FROM lesson_progress WHERE lessonId = :lessonId AND isCompleted = 1")
    suspend fun bestScore(lessonId: String): Int?

    @Query("SELECT * FROM lesson_progress WHERE languageId = :languageId")
    fun getProgressForLanguage(languageId: String): Flow<List<LessonProgressEntity>>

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
interface CachedLessonDao {
    @Query("SELECT * FROM cached_lessons WHERE languageId = :languageId ORDER BY levelNumber ASC")
    fun getLessonsForLanguageFlow(languageId: String): Flow<List<CachedLessonEntity>>

    @Query("SELECT * FROM cached_lessons WHERE languageId = :languageId ORDER BY levelNumber ASC")
    suspend fun getLessonsForLanguage(languageId: String): List<CachedLessonEntity>

    @Query("SELECT * FROM cached_lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): CachedLessonEntity?

    @Query("SELECT COUNT(*) FROM cached_lessons")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lessons: List<CachedLessonEntity>)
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
