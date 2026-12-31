package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val selectedLanguageId: String = "amharic",
    val streakDays: Int = 0,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val gems: Int = 50,
    val totalXp: Int = 0,
    val fidelMasterHighScore: Int = 0,
    val wordBlitzHighScore: Int = 0,
    val memoryPairsHighScore: Int = 0,
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val lastActiveDate: String = "",
    val streakFreezeCount: Int = 1,
    val activeDaysThisWeekMask: Int = 0,
    val dailyGoalLessonsTarget: Int = 2,
    val dailyLessonsCompletedToday: Int = 0,
    val dailyGoalMinutes: Int = 10,
    val minutesPracticedToday: Int = 0,
    val wordsLearnedCount: Int = 0
)

@Entity(tableName = "user_badges")
data class BadgeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleNative: String,
    val description: String,
    val iconEmoji: String,
    val category: String, // STREAK, VOCABULARY, MASTERY, SPEED, GRAMMAR, CULTURE
    val requiredCount: Int,
    val currentProgress: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0L,
    val tier: String = "Bronze", // Bronze, Silver, Gold, Diamond
    val xpReward: Int = 50
)

@Entity(tableName = "vocabulary_items")
data class VocabularyItemEntity(
    @PrimaryKey val id: String,
    val languageId: String,
    val nativeText: String,
    val phonetic: String,
    val englishMeaning: String,
    val partOfSpeech: String,
    val category: String,
    val exampleNative: String = "",
    val exampleEnglish: String = "",
    val isMastered: Boolean = false,
    val isFavorite: Boolean = false,
    val timesReviewed: Int = 0,
    val dateAdded: Long = System.currentTimeMillis()
)

@Entity(tableName = "dictionary_entries")
data class DictionaryEntryEntity(
    @PrimaryKey val id: String,
    val englishWord: String,
    val partOfSpeech: String,
    val category: String,
    val geezRoot: String? = null,
    val comparativeNotes: String? = null,
    val referenceSource: String? = null,
    val amharicText: String,
    val amharicPhonetic: String,
    val geezText: String,
    val geezPhonetic: String,
    val oromifaText: String,
    val oromifaPhonetic: String,
    val tigrinyaText: String,
    val tigrinyaPhonetic: String,
    val somaliText: String,
    val somaliPhonetic: String,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val languageId: String,
    val isCompleted: Boolean = false,
    val scorePercent: Int = 100,
    val starsEarned: Int = 3,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_lessons")
data class CachedLessonEntity(
    @PrimaryKey val id: String,
    val languageId: String,
    val levelNumber: Int,
    val categoryName: String,
    val title: String,
    val description: String,
    val grammarExplanation: String = "",
    val xpReward: Int = 20,
    val gemReward: Int = 5,
    val questionsJson: String = "",
    val cachedAt: Long = System.currentTimeMillis()
)

/** Review schedule for one word in one language. See course/Fsrs.kt. */
@Entity(tableName = "word_memory", primaryKeys = ["languageId", "conceptId"])
data class WordMemoryEntity(
    val languageId: String,
    val conceptId: String,
    val stability: Double,
    val difficulty: Double,
    val lastReview: Long,
    val due: Long,
    val reps: Int,
    val lapses: Int
)
