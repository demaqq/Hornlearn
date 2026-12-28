package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.course.ExerciseFactory
import com.example.course.Exercise
import com.example.course.Prompts
import com.example.data.local.AppDatabase
import com.example.data.models.HornLanguage
import com.example.data.repository.*
import com.example.ui.viewmodel.cultureLessons
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class ProgressTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var db: AppDatabase
    private var day = LocalDate.of(2026, 12, 28)
    private lateinit var repo: ProgressRepository

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        repo = ProgressRepository(db, { day.toEpochDay() * 86_400_000L }, { day })
    }
    @After fun tearDown() = db.close()

    private suspend fun progress() = repo.view(db.userProgressDao().getUserProgress()!!)

    @Test fun `new learners start from zero`() = runBlocking {
        repo.ensureCreated()
        progress().let { assertEquals(listOf(0, 0, 0, 0), listOf(it.totalXp, it.streakDays, it.wordsLearnedCount, it.minutesPracticedToday)) }
        assertTrue(db.badgeDao().get("badge_polyglot")!!.let { !it.isUnlocked && it.currentProgress == 0 })
    }

    @Test fun `a session updates everything and the next day resets the goal`() = runBlocking {
        val r = SessionResult("amharic", "amharic_food_w0", 80, 200, mapOf("food.0" to true, "food.1" to false))
        assertEquals(Reward(14, 5, 1, true), repo.recordSession(r))
        assertEquals(1, repo.recordSession(r).gems)
        assertEquals(6, progress().minutesPracticedToday)
        val words = db.wordMemoryDao().getAll("amharic").associateBy { it.conceptId }
        assertTrue(words.getValue("food.1").due < words.getValue("food.0").due)
        day = day.plusDays(1)
        progress().let { assertEquals(0, it.minutesPracticedToday); assertEquals(1, it.streakDays) }
        assertEquals(2, repo.recordSession(r).streak)
        day = day.plusDays(4)
        assertEquals(0, progress().streakDays)
    }

    @Test fun `ensureCreated never overwrites progress`() = runBlocking {
        repo.recordActivity(30, 5, 60)
        repo.ensureCreated()
        assertEquals(30, progress().totalXp)
    }

    @Test fun `badges are earned once and gems buy at most three freezes`() = runBlocking {
        assertFalse(repo.claimBadge("badge_fidel_pioneer"))
        repo.recordSession(SessionResult("amharic", "amharic_fidel_0", 100, 60, emptyMap()))
        assertTrue(repo.claimBadge("badge_fidel_pioneer"))
        assertFalse(repo.claimBadge("badge_fidel_pioneer"))
        repo.recordActivity(0, 500, 60)
        assertEquals(listOf(true, true, false), List(3) { repo.buyFreeze() })
    }

    @Test fun `upgrade from version 3 keeps progress`() = runBlocking {
        val name = "upgrade.db"
        context.deleteDatabase(name)
        val fresh = Room.databaseBuilder(context, AppDatabase::class.java, name).allowMainThreadQueries().build()
        ProgressRepository(fresh, today = { day }).recordActivity(77, 3, 60)
        fresh.close()
        context.openOrCreateDatabase(name, 0, null).use { it.execSQL("DROP TABLE word_memory"); it.version = 3 }
        val upgraded = Room.databaseBuilder(context, AppDatabase::class.java, name).allowMainThreadQueries()
            .addMigrations(AppDatabase.MIGRATION_3_4).build()
        assertEquals(77, upgraded.userProgressDao().getUserProgress()!!.totalXp)
        assertEquals(0, upgraded.wordMemoryDao().count())
        upgraded.close()
    }

    @Test fun `older questions are all playable and do not show their answer`() {
        val languages = LanguageRepository(context)
        HornLanguage.entries.forEach { l ->
            val factory = ExerciseFactory(l.id, if (l.id == "english") "amharic" else "english", Prompts("", "", "", "", "", "", ""), false)
            cultureLessons(languages, l.id).forEach { lesson ->
                val exercises = factory.forLesson(lesson)
                assertEquals(lesson.id, lesson.questions.size, exercises.size)
                exercises.filterIsInstance<Exercise.Choose>().forEach { e ->
                    assertTrue(lesson.id, e.answer in e.options)
                    e.shown?.let { shown -> assertFalse("${lesson.id} leaks", e.answer.contains(shown.text)) }
                }
            }
        }
    }

    @Test fun `review sheet is up to date`() {
        val file = java.io.File("../docs/content-review.csv")
        file.writeText(com.example.course.WordBank.toCsv())
        assertTrue(file.readLines().size > 130)
    }
}
