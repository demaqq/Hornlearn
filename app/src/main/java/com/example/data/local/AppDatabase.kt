package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.*
import com.example.data.local.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// vocabulary_items, dictionary_entries and cached_lessons are no longer read or filled. They stay listed until a
// migration drops them, so phones that already have them open the database unchanged.
@Database(
    entities = [
        UserProgressEntity::class,
        VocabularyItemEntity::class,
        DictionaryEntryEntity::class,
        LessonProgressEntity::class,
        BadgeEntity::class,
        CachedLessonEntity::class,
        WordMemoryEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userProgressDao(): UserProgressDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun badgeDao(): BadgeDao
    abstract fun wordMemoryDao(): WordMemoryDao

    companion object {
        /** Early versions marked one lesson in three languages as finished before anyone had practised. */
        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM lesson_progress WHERE lessonId IN ('amharic_1_1', 'geez_1_1', 'oromifa_1_1')")
                db.execSQL("UPDATE user_badges SET currentProgress = (SELECT COUNT(DISTINCT languageId) FROM lesson_progress WHERE isCompleted = 1) WHERE id = 'badge_polyglot' AND isUnlocked = 0")
            }
        }

        /** Adds the review schedule and keeps everything the learner already has. */
        internal val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `word_memory` (`languageId` TEXT NOT NULL, `conceptId` TEXT NOT NULL, " +
                        "`stability` REAL NOT NULL, `difficulty` REAL NOT NULL, `lastReview` INTEGER NOT NULL, " +
                        "`due` INTEGER NOT NULL, `reps` INTEGER NOT NULL, `lapses` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`languageId`, `conceptId`))"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE?.let { return it }
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "horn_learn_database.db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1, 2)
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Prepopulate default dataset
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)
                                database.prepopulateDefaults()
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /** All or nothing, so a phone switched off half-way does not leave a learner without badges. */
    suspend fun prepopulateDefaults() = withTransaction { insertDefaults() }

    private suspend fun insertDefaults() {
        if (userProgressDao().getUserProgress() != null) return
        // 1. Initial User Progress with Daily Learning Goal
        userProgressDao().insertOrUpdate(
            UserProgressEntity(id = 1)
        )

        // 2. Prepopulate Badges Module
        val defaultBadges = listOf(
            BadgeEntity(
                id = "badge_streak_7",
                title = "7-Day Streak",
                titleNative = "የ7 ቀን ጽናት",
                description = "Maintain a 7-day daily learning streak without missing a day",
                iconEmoji = "🔥",
                category = "STREAK",
                requiredCount = 7,
                currentProgress = 0,
                isUnlocked = false,
                tier = "Silver",
                xpReward = 100
            ),
            BadgeEntity(
                id = "badge_words_100",
                title = "First 100 Words Learned",
                titleNative = "የመጀመሪያዎቹ 100 ቃላት",
                description = "Meet 100 words across your courses",
                iconEmoji = "📚",
                category = "VOCABULARY",
                requiredCount = 100,
                currentProgress = 0,
                isUnlocked = false,
                tier = "Gold",
                xpReward = 150
            ),
            BadgeEntity(
                id = "badge_lang_master",
                title = "Language Master",
                titleNative = "የቋንቋ መምህር",
                description = "Pass 6 unit checkpoints",
                iconEmoji = "👑",
                category = "MASTERY",
                requiredCount = 6,
                currentProgress = 0,
                isUnlocked = false,
                tier = "Diamond",
                xpReward = 250
            ),
            BadgeEntity(
                id = "badge_fidel_pioneer",
                title = "Fidel Pioneer",
                titleNative = "የፊደል አርበኛ",
                description = "Finish your first Fidel letters lesson",
                iconEmoji = "✨",
                category = "CULTURE",
                requiredCount = 1,
                currentProgress = 0,
                isUnlocked = false,
                tier = "Bronze",
                xpReward = 50
            ),
            BadgeEntity(
                id = "badge_polyglot",
                title = "Horn Polyglot",
                titleNative = "ባለብዙ ቋንቋ አዋቂ",
                description = "Practice lessons across 3 or more Horn of Africa languages",
                iconEmoji = "🌍",
                category = "MASTERY",
                requiredCount = 3,
                currentProgress = 0,
                isUnlocked = false,
                tier = "Silver",
                xpReward = 100
            ),
            BadgeEntity(
                id = "badge_grammar_guru",
                title = "Grammar Guru",
                titleNative = "የሰዋስው ሊቅ",
                description = "Finish 5 grammar and culture lessons",
                iconEmoji = "🧠",
                category = "GRAMMAR",
                requiredCount = 5,
                currentProgress = 0,
                isUnlocked = false,
                tier = "Gold",
                xpReward = 120
            ),
        )
        badgeDao().insertAll(defaultBadges)
    }
}
