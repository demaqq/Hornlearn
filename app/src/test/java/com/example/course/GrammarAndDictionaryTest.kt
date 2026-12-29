package com.example.course

import com.example.dictionary.WordBook
import org.junit.Assert.*
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

class GrammarAndDictionaryTest {
    companion object {
        private val all = listOf("english", "amharic", "tigrinya", "oromifa", "somali", "geez")
        private val natives = all - "geez"
        private fun asset(path: String) = File("src/main/assets/$path").readText()
        private lateinit var book: WordBook

        @BeforeClass @JvmStatic fun load() {
            GrammarBank.shared = GrammarBank(asset("grammar/forms.tsv"))
            book = WordBook(asset("dictionary/words.tsv"), asset("dictionary/sentences.tsv"))
        }
    }
    private val prompts = Prompts("m", "w", "l", "s", "L", "sp", "b", "f")
    private fun pairs() = all.flatMap { t -> natives.filter { it != t }.map { t to it } }

    @Test fun `every pair gets grammar units and every question has one right answer`() = pairs().forEach { (t, n) ->
        val factory = ExerciseFactory(t, n, prompts, { false })
        val units = Course.units(t, n)
        val lessons = units.flatMap { it.lessons }
        assertEquals("$t from $n", lessons.size, lessons.map { it.id }.toSet().size)
        assertEquals((1..units.size).toList(), units.map { it.number })
        val grammar = lessons.filter { it.kind == LessonKind.GRAMMAR }
        assertTrue("$t from $n has ${grammar.size} grammar lessons", grammar.size >= if (t == "geez") 6 else 20)
        grammar.forEach { lesson ->
            val exercises = factory.forLesson(lesson)
            assertTrue(lesson.id, exercises.count { it.graded } >= 6)
            exercises.filterIsInstance<Exercise.Choose>().forEach { e ->
                assertEquals("${lesson.id} $e", 1, e.options.count { it == e.answer })
                assertEquals("${lesson.id} $e", e.options.size, e.options.toSet().size)
                assertTrue("${lesson.id} $e", e.options.size >= 3)
            }
            exercises.filterIsInstance<Exercise.Match>().forEach { m ->
                assertEquals(m.pairs.size, m.pairs.map { it.second }.toSet().size)
                assertEquals(m.pairs.size, m.pairs.map { it.third }.toSet().size)
            }
        }
    }

    @Test fun `a meaning never fits two different forms`() = pairs().forEach { (t, n) ->
        GrammarBank.shared.tables.keys.forEach { table ->
            GrammarBank.shared.rows(table, t, n).groupBy { it.meaning }.forEach { (meaning, rows) ->
                assertEquals("$table $t from $n: $meaning = ${rows.map { it.full }}", 1, rows.size)
            }
        }
    }

    @Test fun `each grammar unit is explained in each language it teaches`() = pairs().forEach { (t, n) ->
        GrammarBank.shared.unitsFor(t, n).forEach { assertNotNull("$t/${it.id}", GrammarNotes.forUnit(t, it.id, n)) }
    }

    @Test fun `verb forms come back for review`() {
        val c = reviewable("g.go.past.4", "amharic", "english")!!
        assertEquals("እሷ ሄደች", c.inLanguage("amharic")); assertEquals("she went", c.inLanguage("english"))
        val e = ExerciseFactory("amharic", "english", prompts, { false }).forReview(listOf(c to Memory(stability = 5.0, difficulty = 5.0, lastReview = 0, due = 0, reps = 1, lapses = 0)))
        assertEquals("ሄደች", (e.single() as Exercise.Choose).answer)
        assertNull(reviewable("g.go.past.4", "amharic", "geez-missing"))
    }

    @Test fun `known forms from published grammars`() {
        fun form(table: String, lang: String, person: Int) = GrammarBank.shared.tables.getValue(table).cells.getValue(lang)[person].form
        assertEquals("deemti", form("go.pres", "oromifa", 4)); assertEquals("nyaanna", form("eat.pres", "oromifa", 5))
        assertEquals("ፈሊጦም", form("know.past", "tigrinya", 7)); assertEquals("ኣይኮንኩን", form("be.not", "tigrinya", 0))
        assertEquals("ይሄዳሉ", form("go.pres", "amharic", 7)); assertEquals("tageen", form("go.past", "somali", 7))
    }

    @Test fun `dictionary finds words typed in any language or script`() {
        fun first(q: String) = book.search(q).take(3).map { it.id }
        assertTrue(book.entries.size > 6000)
        assertEquals("water", book.search("water").first().id)
        assertTrue("${first("ውሃ")}", "water" in first("ውሃ"))
        assertTrue("${first("bishaan")}", "water" in first("bishaan"))
        assertTrue("${first("biyo")}", "water" in first("biyo"))
        assertTrue("${first("buna")}", "coffee" in first("buna"))
        assertTrue("typing slip ${first("teachr")}", "teacher" in first("teachr"))
        assertTrue("same sound, other letter ${first("ንጉስ")}", "king" in first("ንጉስ"))
        assertTrue("latin ${first("nigus")}", "king" in first("nigus"))
        assertTrue(book.search("zzzzzzzz").isEmpty())
        assertEquals(book.entries.size, book.search("  ").size)
    }

    @Test fun `every taught word is in the dictionary under its lesson translation`() = WordBank.words.forEach { c ->
        val h = book[WordBook.key(c.text.getValue("english"))]
        assertNotNull(c.id, h)
        if (h!!.conceptId == c.id) all.drop(1).forEach { l -> c.inLanguage(l)?.let { assertEquals(it, h.word(l)) } }
    }

    @Test fun `dictionary data is clean`() {
        assertEquals(book.entries.size, book.entries.map { it.id }.toSet().size)
        book.entries.forEach { h ->
            assertTrue(h.id, h.senses.isNotEmpty())
            h.senses.forEach { (l, senses) -> senses.forEach {
                assertTrue("${h.id} $l", it.text.isNotBlank() && '~' !in it.text)
                assertFalse("${h.id} ${it.text} is not fully romanised", Fidel.isEthiopic(Fidel.romanize(it.text)))
                assertEquals("${h.id} $l ${it.text}", l in setOf("amharic", "tigrinya", "geez"), Fidel.isEthiopic(it.text))
            } }
            natives.forEach { t -> natives.forEach { n -> book.examples(h, t, n).forEach { (a, b) -> assertTrue(h.id, a.isNotBlank() && b.isNotBlank()) } } }
        }
    }

    @Test fun `search is quick enough to run on every key press`() {
        listOf("w", "water", "ሰላም", "xqzwvy", "barbaaduu").forEach { book.search(it) }
        val start = System.nanoTime()
        repeat(10) { listOf("w", "water", "ሰላም", "xqzwvy").forEach { q -> book.search(q) } }
        val each = (System.nanoTime() - start) / 40 / 1_000_000
        assertTrue("$each ms per search", each < 120)
    }

    @Test fun `stories are complete in all five spoken languages`() {
        val stories = Reading.parse(asset("reading/stories.tsv"))
        assertTrue(stories.size >= 12)
        stories.filter { it.id != "genesis" }.forEach { s -> assertTrue(s.id, s.lines.size >= 5); s.lines.forEach { l -> natives.forEach { assertTrue("${s.id} $it", !l[it].isNullOrBlank()) } } }
    }

    @Test fun `Latin letters find Amharic as people type it`() {
        mapOf("selam" to "ሰላም", "gebeya" to "ገበያ", "mekina" to "መኪና", "hakim" to "ሐኪም", "gebere" to "ገበሬ").forEach { (typed, fidel) ->
            val top = book.search(typed, "amharic").take(12).map { it.all("amharic").map { s -> WordBook.fold(s.text) } }
            assertTrue("$typed: $top", top.any { WordBook.fold(fidel) in it })
        }
    }

    @Test fun `no insults in the dictionary`() = listOf("fuck", "motherfucker", "shit", "pussy").forEach { assertNull(it, book[it]) }
}
