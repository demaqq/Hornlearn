package com.example.course

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class EngineTest {
    private val languages = listOf("amharic", "tigrinya", "geez", "oromifa", "somali", "english")
    private val natives = languages - "geez"
    private val pairs = languages.flatMap { t -> natives.filter { it != t }.map { t to it } }
    private val prompts = Prompts("meaning", "word", "listen", "sound", "letter", "spell", "build")
    private fun factory(t: String, n: String, voice: Boolean = true, seed: Int = 1) = ExerciseFactory(t, n, prompts, { voice }, Random(seed))

    @Test fun `every pair has a full course with unique lesson ids`() = pairs.forEach { (t, n) ->
        val lessons = Course.units(t, n).flatMap { it.lessons }
        assertTrue("$t from $n: ${lessons.size}", lessons.size >= if (t == "geez") 50 else 110)
        assertEquals(lessons.size, lessons.map { it.id }.distinct().size)
        assertTrue(lessons.filter { it.kind == LessonKind.WORDS }.all { it.conceptIds.size >= 3 })
    }

    @Test fun `every generated exercise is answerable and unambiguous`() = pairs.forEach { (t, n) ->
        (Course.units(t, n).flatMap { it.lessons } + Course.fidelLessons(t)).forEach { lesson ->
            repeat(3) { seed ->
                val exercises = factory(t, n, seed = seed).forLesson(lesson)
                assertTrue(lesson.id, exercises.isNotEmpty())
                exercises.forEach { e -> check("$t<-$n ${lesson.id}", e) }
            }
        }
    }

    private fun check(where: String, e: Exercise) {
        when (e) {
            is Exercise.Choose -> {
                assertEquals("$where $e", 1, e.options.count { it == e.answer })
                assertEquals("$where duplicate options $e", e.options.size, e.options.distinct().size)
                assertTrue("$where too few options $e", e.options.size >= if (e.kind == ChooseKind.HEAR || e.kind == ChooseKind.FORM) 2 else 3)
                if (e.kind != ChooseKind.MEANING && e.kind != ChooseKind.WORD && e.kind != ChooseKind.FORM) assertNotEquals("$where shows its answer", e.answer, e.shown?.text)
            }
            is Exercise.Arrange -> {
                assertTrue("$where $e", e.answer.size >= 2)
                assertNotEquals("$where tiles already in order", e.answer, e.tiles.take(e.answer.size))
                assertTrue("$where unsolvable $e", e.tiles.toMutableList().let { pool -> e.answer.all(pool::remove) })
                assertTrue(e.isCorrect(e.answer))
            }
            is Exercise.Match -> {
                assertEquals(where, e.pairs.size, e.pairs.map { it.second }.distinct().size)
                assertEquals(where, e.pairs.size, e.pairs.map { it.third }.distinct().size)
            }
            is Exercise.Intro -> assertTrue(where, e.word.text.isNotBlank() && e.meaning.isNotBlank())
            is Exercise.Speak -> assertTrue(where, e.word.text.isNotBlank() && e.word.clipId == e.conceptId)
            is Exercise.Trace -> assertTrue(where, Fidel.isEthiopic(e.letter.text) && e.sound.isNotBlank())
            is Exercise.Contrast -> assertTrue(where, e.sides.size == 2 && e.sides[0].second != e.sides[1].second && e.sides[0].first.let { it.text + it.sound } != e.sides[1].first.let { it.text + it.sound })
            is Exercise.Tip -> assertTrue(where, e.text.length in 20..330)
            is Exercise.Table -> assertTrue(where, e.rows.size >= 4)
        }
    }

    @Test fun `correct option is not always first`() {
        val lesson = Course.units("amharic", "english").first().lessons.first()
        val positions = (0..40).flatMap { factory("amharic", "english", seed = it).forLesson(lesson) }
            .filterIsInstance<Exercise.Choose>().groupingBy { it.options.indexOf(it.answer) }.eachCount()
        assertEquals(4, positions.size)
        val total = positions.values.sum()
        positions.values.forEach { assertTrue("$positions", it in total / 8..total / 2) }
    }

    @Test fun `no listening tasks without a real voice`() = pairs.forEach { (t, n) ->
        Course.units(t, n).flatMap { it.lessons }.flatMap { factory(t, n, voice = false).forLesson(it) }
            .forEach { assertFalse(it is Exercise.Speak || it is Exercise.Choose && it.kind == ChooseKind.LISTEN) }
    }

    @Test fun `missed work returns and only first tries count`() {
        val e = factory("somali", "english").forLesson(Course.units("somali", "english").first().lessons.first())
        val s = LessonSession(e)
        val graded = e.count { it.graded }
        var missed = false
        var steps = 0
        while (!s.isFinished) {
            val wrong = !missed && s.current is Exercise.Choose
            if (wrong) missed = true
            s.answer(!wrong)
            steps++
        }
        assertEquals(e.size + 1, steps)
        assertEquals((graded - 1) * 100 / graded, s.accuracy)
        assertEquals(1, s.mistakes)
        assertEquals(1, s.wordResults.values.count { !it })
        assertEquals(1f, s.progress)
    }

    @Test fun `a letter that will not match cannot trap the learner`() {
        val s = LessonSession(listOf(Exercise.Trace(Spoken("ሀ", "amharic"), "ha")))
        s.answer(false); assertTrue(s.isRetry)
        s.answer(false); assertTrue(s.isFinished)
        assertEquals(0, s.accuracy)
    }

    @Test fun `every topic name and phrase exists in the five spoken languages`() = WordBank.topics.forEach { t ->
        natives.forEach { assertTrue("${t.id} $it", !t.title[it].isNullOrBlank()) }
        // Verses in the Ge'ez topics have no Oromo or Somali translation yet, and are left out of those courses.
        val needed = if (t.only == null) natives else listOf("english", "amharic", "tigrinya")
        t.sentences.forEach { c -> needed.forEach { assertNotNull("${c.id} $it", c.inLanguage(it)) } }
        assertEquals(t.id, t.words.size, t.words.map { it.text["english"] }.distinct().size)
    }

    @Test fun `grammar tips open the right lessons`() {
        fun tips(t: String, n: String) = Course.units(t, n).flatMap { it.lessons }.flatMap { factory(t, n).forLesson(it) }.filterIsInstance<Exercise.Tip>()
        languages.forEach { t -> assertTrue(t, tips(t, if (t == "english") "amharic" else "english").size >= 2) }
        assertTrue("no English in an Oromo speaker's lesson", tips("somali", "oromifa").isEmpty())
        assertTrue(tips("oromifa", "amharic").all { Fidel.isEthiopic(it.text) })
    }

    @Test fun `tracing accepts the letter and rejects a scribble`() {
        val n = Tracing.SIZE
        val letter = BooleanArray(n * n) { it / n in 10..54 && it % n in 28..35 || it / n in 10..17 && it % n in 12..52 }
        assertTrue(Tracing.score(letter, letter).passed)
        assertFalse(Tracing.score(letter, BooleanArray(n * n) { it / n == it % n }).passed)
        assertFalse("half a letter", Tracing.score(letter, BooleanArray(n * n) { letter[it] && it / n < 18 }).passed)
        assertFalse("filling the box", Tracing.score(letter, BooleanArray(n * n) { true }).passed)
        assertFalse(Tracing.score(letter, BooleanArray(n * n)).passed)
    }

    @Test fun `romanizer reads common words`() {
        listOf("በኋላ" to "bähwala", "ቋንቋ" to "qwanqwa", "ጓደኛ" to "gwadänya", "ሟች" to "mwach").forEach { (w, r) -> assertEquals(w, r, Fidel.romanize(w)) }
        mapOf("ሰላም" to "sälam", "ቡና" to "buna", "ቤት" to "bet", "ልብ" to "ləb", "ማይ" to "may", "እናት" to "ənat", "ወንድም" to "wändəm", "ሀገር" to "hagär")
            .forEach { (word, sound) -> assertEquals(sound, Fidel.romanize(word)) }
        assertEquals(listOf('ለ', 'ሉ', 'ሊ', 'ላ', 'ሌ', 'ል', 'ሎ'), Fidel.families.first { it.base == 'ለ' }.glyphs)
        assertTrue(Fidel.familiesFor("oromifa").isEmpty())
    }

    @Test fun `scheduler widens gaps after success and shrinks after a miss`() {
        var now = 0L
        var m = Fsrs.review(null, Grade.GOOD, now)
        assertEquals(3.173, m.stability, 1e-9)
        val gaps = (1..5).map { now = m.due; val before = m.stability; m = Fsrs.review(m, Grade.GOOD, now); assertTrue(m.stability > before); m.due - now }
        assertEquals(gaps.sorted(), gaps)
        val failed = Fsrs.review(m, Grade.AGAIN, m.due)
        assertTrue(failed.stability < m.stability && failed.difficulty > m.difficulty && failed.lapses == 1)
        assertEquals(10 * 60_000L, failed.due - m.due)
        assertEquals(0.9, Fsrs.retrievability(m, m.lastReview + (m.stability * Fsrs.DAY).toLong()), 1e-3)
    }

    @Test fun `lessons on the same day do not push a new word weeks away`() {
        val first = Fsrs.review(null, Grade.GOOD, 0)
        var m = first
        repeat(10) { m = Fsrs.review(m, Grade.GOOD, (it + 1) * 30 * 60_000L) }
        assertEquals(first.stability, m.stability, 1e-9)
        assertFalse(Fsrs.isStrong(m.stability))
        assertTrue(m.due - m.lastReview <= 4 * Fsrs.DAY)
        assertEquals(11, m.reps)
        assertTrue(Fsrs.review(m, Grade.AGAIN, m.lastReview + 60_000L).stability < m.stability)
    }

    @Test fun `streak rules`() {
        val monday = 4L // 5 January 1970
        assertEquals(0, Streak.dayOfWeek(monday))
        var s = Streak.practise(Streak.State(0, 1, null, 0), monday)
        assertEquals(1, s.streak)
        assertEquals(s, Streak.practise(s, monday))
        s = Streak.practise(s, monday + 1)
        assertEquals(2, s.streak); assertEquals(0b11, s.weekMask)
        assertEquals(2, Streak.current(s, monday + 3))
        val frozen = Streak.practise(s, monday + 3)
        assertEquals(3, frozen.streak); assertEquals(0, frozen.freezes)
        assertEquals(0, Streak.current(frozen, monday + 5))
        assertEquals(1, Streak.practise(frozen, monday + 5).streak)
        assertEquals(1, Streak.practise(frozen, monday + 7).weekMask)
    }
}
