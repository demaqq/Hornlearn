package com.example.data.repository

import androidx.room.withTransaction
import com.example.course.*
import com.example.data.local.AppDatabase
import com.example.data.local.entities.LessonProgressEntity
import com.example.data.local.entities.UserProgressEntity
import com.example.data.local.entities.WordMemoryEntity
import com.example.data.models.UserProgress
import java.time.LocalDate
import kotlin.math.roundToInt

data class SessionResult(
    val languageId: String,
    val lessonId: String?,
    val accuracy: Int,
    val seconds: Int,
    val wordResults: Map<String, Boolean>
)

data class Reward(val xp: Int, val gems: Int, val streak: Int, val streakGrew: Boolean)

fun WordMemoryEntity.toMemory() = Memory(stability, difficulty, lastReview, due, reps, lapses)

/** The one place that changes a learner's XP, streak, goal, badges and review schedule. */
class ProgressRepository(
    private val db: AppDatabase,
    private val now: () -> Long = System::currentTimeMillis,
    private val today: () -> LocalDate = LocalDate::now
) {
    suspend fun ensureCreated() = db.prepopulateDefaults()

    private suspend fun load(): UserProgressEntity {
        ensureCreated()
        return db.userProgressDao().getUserProgress() ?: UserProgressEntity()
    }

    private fun UserProgressEntity.streakState() = Streak.State(
        streakDays, streakFreezeCount,
        runCatching { LocalDate.parse(lastActiveDate).toEpochDay() }.getOrNull(), activeDaysThisWeekMask
    )

    /** Stored values as they should appear today: yesterday's minutes are gone and a broken streak is 0. */
    fun view(e: UserProgressEntity): UserProgress {
        val isToday = e.lastActiveDate == today().toString()
        return UserProgress(
            // Learners who upgraded have a streak but no recorded date yet. Keep it until they next practise.
            streakDays = if (e.lastActiveDate.isEmpty()) e.streakDays else Streak.current(e.streakState(), today().toEpochDay()),
            hearts = e.hearts, maxHearts = e.maxHearts, gems = e.gems, totalXp = e.totalXp,
            fidelMasterHighScore = e.fidelMasterHighScore, wordBlitzHighScore = e.wordBlitzHighScore,
            memoryPairsHighScore = e.memoryPairsHighScore, lastActiveDate = e.lastActiveDate,
            streakFreezeCount = e.streakFreezeCount, activeDaysThisWeekMask = e.activeDaysThisWeekMask,
            dailyGoalLessonsTarget = e.dailyGoalLessonsTarget,
            dailyLessonsCompletedToday = if (isToday) e.dailyLessonsCompletedToday else 0,
            dailyGoalMinutes = e.dailyGoalMinutes,
            minutesPracticedToday = if (isToday) e.minutesPracticedToday else 0,
            wordsLearnedCount = e.wordsLearnedCount
        )
    }

    suspend fun recordSession(r: SessionResult): Reward = db.withTransaction {
        val firstTime = r.lessonId != null && !db.lessonProgressDao().isLessonCompleted(r.lessonId)
        if (r.lessonId != null) {
            // A weaker repeat never takes away stars.
            val best = maxOf(r.accuracy, db.lessonProgressDao().bestScore(r.lessonId) ?: 0)
            db.lessonProgressDao().markLessonCompleted(
                LessonProgressEntity(r.lessonId, r.languageId, true, best, stars(best), now())
            )
        }
        val known = db.wordMemoryDao().getAll(r.languageId).associateBy { it.conceptId }
        db.wordMemoryDao().upsert(r.wordResults.map { (id, right) ->
            val m = Fsrs.review(known[id]?.toMemory(), if (right) Grade.GOOD else Grade.AGAIN, now())
            WordMemoryEntity(r.languageId, id, m.stability, m.difficulty, m.lastReview, m.due, m.reps, m.lapses)
        })
        val base = if (r.lessonId == null) (r.wordResults.size * 2).coerceAtMost(20) else 10
        practise(base + r.accuracy / 20, if (firstTime) 5 else 1, r.seconds, isLesson = r.lessonId != null)
    }

    /** Stories, games and other practice that earns XP but has no word results. */
    suspend fun recordActivity(xp: Int, gems: Int, seconds: Int): Reward =
        db.withTransaction { practise(xp, gems, seconds, isLesson = false) }

    private suspend fun practise(xp: Int, gems: Int, seconds: Int, isLesson: Boolean): Reward {
        val e = load()
        val day = today()
        val isToday = e.lastActiveDate == day.toString()
        val before = view(e).streakDays
        val next = if (e.lastActiveDate.isEmpty() && e.streakDays > 0) {
            Streak.practise(e.streakState().copy(lastActiveDay = day.toEpochDay() - 1), day.toEpochDay())
        } else Streak.practise(e.streakState(), day.toEpochDay())
        // Short activities add up instead of counting as a whole minute each.
        val total = seconds.coerceIn(0, 3600) + spare
        val minutes = if (isLesson) (total / 60.0).roundToInt().coerceAtLeast(1) else total / 60
        spare = if (isLesson) 0 else total % 60
        db.userProgressDao().insertOrUpdate(
            e.copy(
                totalXp = e.totalXp + xp, gems = e.gems + gems,
                streakDays = next.streak, streakFreezeCount = next.freezes, activeDaysThisWeekMask = next.weekMask,
                lastActiveDate = day.toString(), lastActiveTimestamp = now(),
                minutesPracticedToday = (if (isToday) e.minutesPracticedToday else 0) + minutes,
                dailyLessonsCompletedToday = (if (isToday) e.dailyLessonsCompletedToday else 0) + if (isLesson) 1 else 0,
                wordsLearnedCount = db.wordMemoryDao().count()
            )
        )
        updateBadges(next.streak)
        return Reward(xp, gems, next.streak, !isToday || next.streak > before)
    }

    private suspend fun updateBadges(streak: Int) {
        val done = db.lessonProgressDao().completedIds()
        val progress = mapOf(
            "badge_streak_7" to streak,
            "badge_words_100" to db.wordMemoryDao().count(),
            "badge_lang_master" to done.count { it.endsWith("_c") },
            "badge_fidel_pioneer" to done.count { "_fidel_" in it },
            "badge_polyglot" to db.wordMemoryDao().languagesPractised(),
            "badge_grammar_guru" to done.count { it.startsWith(CULTURE_PREFIX) }
        )
        progress.forEach { (id, value) -> db.badgeDao().raiseProgress(id, value) }
    }

    suspend fun claimBadge(id: String): Boolean = db.withTransaction {
        val badge = db.badgeDao().get(id) ?: return@withTransaction false
        if (badge.isUnlocked || badge.currentProgress < badge.requiredCount) return@withTransaction false
        db.badgeDao().unlockBadge(id, now())
        db.userProgressDao().addRewards(badge.xpReward, 15)
        true
    }

    suspend fun buyFreeze(): Boolean = db.withTransaction {
        val e = load()
        if (e.gems < FREEZE_COST || e.streakFreezeCount >= MAX_FREEZES) return@withTransaction false
        db.userProgressDao().insertOrUpdate(e.copy(gems = e.gems - FREEZE_COST, streakFreezeCount = e.streakFreezeCount + 1))
        true
    }

    companion object {
        /** Seconds practised that do not make a whole minute yet. */
        @Volatile private var spare = 0
        const val FREEZE_COST = 50
        const val MAX_FREEZES = 3
        const val CULTURE_PREFIX = "culture_"
        fun stars(accuracy: Int) = when { accuracy >= 90 -> 3; accuracy >= 70 -> 2; else -> 1 }
    }
}
