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
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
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

    @Test fun `a weaker repeat keeps the stars and verb forms are not words`() = runBlocking {
        repo.recordSession(SessionResult("amharic", "amharic_food_w0", 100, 60, mapOf("food.0" to true, "g.go.past.0" to true)))
        repo.recordSession(SessionResult("amharic", "amharic_food_w0", 40, 60, emptyMap()))
        assertEquals(100, db.lessonProgressDao().bestScore("amharic_food_w0"))
        assertEquals(1, progress().wordsLearnedCount)
        assertEquals(1, db.badgeDao().get("badge_polyglot")!!.currentProgress)
    }

    @Test fun `short activities add up to minutes`() = runBlocking {
        repo.recordSession(SessionResult("amharic", "amharic_food_w0", 100, 60, emptyMap()))
        repeat(5) { repo.recordActivity(5, 1, 15) }
        assertEquals(2, progress().minutesPracticedToday)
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
        context.openOrCreateDatabase(name, 0, null).use { it.execSQL("DROP TABLE word_memory")
            it.execSQL("INSERT INTO lesson_progress (lessonId, languageId, isCompleted, scorePercent, starsEarned, completedAt) VALUES ('geez_1_1', 'geez', 1, 100, 3, 0)"); it.version = 3 }
        val upgraded = Room.databaseBuilder(context, AppDatabase::class.java, name).allowMainThreadQueries()
            .addMigrations(AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5).build()
        assertEquals(77, upgraded.userProgressDao().getUserProgress()!!.totalXp)
        assertEquals(0, upgraded.wordMemoryDao().count())
        assertEquals("lessons nobody took are gone", 0, upgraded.wordMemoryDao().languagesPractised())
        upgraded.close()
    }

    @Test fun `older questions are all playable and do not show their answer`() {
        val languages = LanguageRepository(context)
        HornLanguage.entries.forEach { l ->
            val factory = ExerciseFactory(l.id, if (l.id == "english") "amharic" else "english", Prompts("", "", "", "", "", "", ""), { false })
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

    /** Regenerating the sheet needs the source data, so this only checks that none of the wording has drifted. */
    @Test fun `review sheet matches the course`() {
        val sheet = java.io.File("../docs/content-review.csv").readText().removePrefix("\uFEFF")
        com.example.course.WordBank.concepts.values.forEach { c ->
            val row = sheet.lineSequence().firstOrNull { it.startsWith("${c.id},") } ?: throw AssertionError("${c.id} missing from the review sheet")
            c.text.values.forEach { assertTrue("${c.id}: $it", it in row) }
        }
    }

    @Test fun `recordings survive export and import, and unsafe names are ignored`() {
        val clips = com.example.util.VoiceClips(context)
        clips.file("somali", "food.0").apply { parentFile!!.mkdirs() }.writeBytes(byteArrayOf(1, 2, 3))
        val zip = java.io.ByteArrayOutputStream().also { assertEquals(1, clips.export("somali", it)) }.toByteArray()
        clips.file("somali", "food.0").delete()
        assertFalse(clips.has("somali", "food.0"))
        assertEquals(1, clips.import(zip.inputStream()))
        assertArrayEquals(byteArrayOf(1, 2, 3), clips.file("somali", "food.0").readBytes())
        val bad = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(bad).use { z ->
            listOf("voices/somali/../../evil.m4a", "../evil.m4a", "voices/klingon/food.0.m4a", "voices/somali/food.0.sh").forEach {
                z.putNextEntry(java.util.zip.ZipEntry(it)); z.write(1); z.closeEntry()
            }
        }
        assertEquals(0, clips.import(bad.toByteArray().inputStream()))
    }

    @Test fun `a real letter drawn over itself passes`() {
        val dots = buildList { for (y in 0..60) for (x in 0..60) add(androidx.compose.ui.geometry.Offset(x / 60f, y / 60f)) }
        listOf("ለ", "ሐ", "ጸ").forEach { letter ->
            val onLetter = dots.filter { com.example.ui.screens.scoreTrace(context, letter, listOf(listOf(it))).stray < .05f }.map { listOf(it) }
            assertTrue(letter, com.example.ui.screens.scoreTrace(context, letter, onLetter).passed)
            assertFalse(letter, com.example.ui.screens.scoreTrace(context, letter, listOf(listOf(dots.first(), dots.last()))).passed)
        }
    }

    @Test fun `reminder waits for the next seven in the evening`() {
        val day = java.time.LocalDate.of(2026, 12, 28)
        assertEquals(120, com.example.util.ReminderWorker.delayUntilNext(day.atTime(17, 0)).toMinutes())
        assertEquals(24 * 60, com.example.util.ReminderWorker.delayUntilNext(day.atTime(19, 0)).toMinutes())
    }

    @Test fun `tutor instructions name both languages`() {
        val text = com.example.ai.TutorViewModel.instructions(HornLanguage.SOMALI, HornLanguage.AMHARIC)
        assertTrue("Somali" in text && "Amharic" in text)
    }
}
