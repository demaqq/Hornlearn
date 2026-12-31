package com.example.course

import com.example.i18n.stringsFor
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlin.random.Random

class SoundsTest {
    private fun asset(name: String) = File("src/main/assets/$name").readText()
    private val natives = listOf("english", "amharic", "tigrinya", "oromifa", "somali")
    private val prompts = Prompts("meaning", "word", "listen", "sound", "letter", "spell", "build")

    init {
        Fidel.loadDoubling(asset("pronunciation/amharic.tsv"))
        SoundBank.shared = SoundBank(asset("sounds/pairs.tsv"))
        NounBank.shared = NounBank(asset("grammar/somali_nouns.tsv"))
        Fidel.showDoubling = true
        Spelling.tigrinyaPha = false
    }

    @Test fun `doubled consonants are shown for amharic only and can be hidden`() {
        listOf("ልብ" to "ləbb", "ትልቅ" to "təlləq", "ስምንት" to "səmmənt", "ውሻ" to "wəssha", "ጠጣ" to "t'ät't'a".replace("t't'", "tt'"), "ዋና" to "wana / wanna",
            "አለኝ" to "alläny", "እፈልጋለሁ" to "əfälləgallähu", "ቤት" to "bet").forEach { (w, r) -> assertEquals(w, r, Fidel.reading(w, "amharic")) }
        assertEquals("ləb", Fidel.reading("ልብ", "geez"))
        assertEquals("təlləq.", Fidel.reading("ትልቅ።", "amharic"))
        assertFalse("an unclear word in a sentence is left plain", "/" in Fidel.reading("ዋና ነው", "amharic"))
        Fidel.showDoubling = false
        assertEquals("təlq", Fidel.reading("ትልቅ", "amharic"))
        Fidel.showDoubling = true
    }

    @Test fun `the doubling mark never reaches the screen`() = asset("pronunciation/amharic.tsv").lines().filter { it.isNotBlank() }.forEach { l ->
        val shown = Fidel.reading(l.substringBefore('|').filter { it != Fidel.DOUBLED }, "amharic")
        assertFalse(shown, Fidel.DOUBLED in shown || Fidel.isEthiopic(shown))
    }

    @Test fun `pairs are well formed and their clips can be stored`() {
        val name = Regex("[a-z0-9]+\\.\\d+")
        SoundBank.shared.pairs.forEach { p ->
            assertTrue(p.id, p.sides.all { name.matches(it.id) && "english" in it.meaning })
            assertNotEquals(p.id, p.a.label, p.b.label)
        }
        assertEquals(SoundBank.shared.pairs.size, SoundBank.shared.pairs.map { it.id }.distinct().size)
        assertTrue("clip names must not clash with words", WordBank.concepts.keys.intersect(SoundBank.shared.pairs.flatMap { it.sides }.map { it.id }.toSet()).isEmpty())
    }

    @Test fun `every new lesson is answerable`() {
        val seen = mutableMapOf<String, Int>()
        (natives + "geez").forEach { t -> (natives - t).forEach { n ->
            Course.units(t, n).flatMap { it.lessons }.filter { it.kind == LessonKind.SOUNDS || it.drill != null }.forEach { lesson ->
                seen.merge("$t ${lesson.drill ?: "sounds"} $n", 1, Int::plus)
                repeat(4) { seed ->
                    val all = ExerciseFactory(t, n, prompts, { seed % 2 == 0 }, Random(seed), { seed == 0 }).forLesson(lesson)
                    assertTrue(lesson.id, all.count { it.graded } >= 6)
                    all.filterIsInstance<Exercise.Choose>().forEach { e ->
                        assertEquals("$e", 1, e.options.count { it == e.answer })
                        assertEquals("$e", e.options.size, e.options.distinct().size)
                        assertTrue("$e", e.options.size >= 2)
                    }
                    all.filterIsInstance<Exercise.Match>().forEach { m -> assertEquals("$m", m.pairs.size, m.pairs.map { it.third }.distinct().size); assertEquals("$m", m.pairs.size, m.pairs.map { it.second }.distinct().size) }
                    all.filterIsInstance<Exercise.Contrast>().forEach { c -> assertNotEquals("$c", c.sides[0].second, c.sides[1].second) }
                }
            }
        } }
        println("NEW LESSONS $seen")
        listOf("amharic", "tigrinya", "oromifa", "somali").forEach { assertTrue(it, (seen["$it sounds english"] ?: 0) >= 2) }
        natives.minus("somali").forEach { assertTrue(it, (seen["somali THE $it"] ?: 0) >= 3 && (seen["somali FOCUS $it"] ?: 0) >= 1) }
        natives.forEach { assertTrue(it, (seen["geez OBJECT $it"] ?: 0) >= 1 || it == "somali") }
    }

    @Test fun `one spelling with two readings is only tested by ear with real recordings`() {
        fun hears(clip: Boolean) = Course.units("amharic", "english").flatMap { it.lessons }.filter { it.kind == LessonKind.SOUNDS }
            .flatMap { ExerciseFactory("amharic", "english", prompts, { true }, Random(1), { clip }).forLesson(it) }
            .filterIsInstance<Exercise.Choose>().filter { it.kind == ChooseKind.HEAR }
        assertTrue(hears(false).none { it.audio!!.exact })
        assertTrue(hears(true).any { it.audio!!.exact })
    }

    @Test fun `somali stress points at the word before baa or ayaa`() {
        assertEquals("Biyo", Drill.stressed("Biyo ayaan rabaa."))
        assertEquals("rooti", Drill.stressed("Iyadu rooti ayay cuntaa."))
        assertNull(Drill.stressed("Laba carruur ah baan leeyahay."))
        assertNull(Drill.stressed("Buuggu waa cusub yahay."))
    }

    @Test fun `tigrinya spelling follows the setting and stays out of other languages`() {
        val sun = WordBank.words.first { it.text["english"] == "sun" }
        assertEquals("ጸሓይ", sun.inLanguage("tigrinya"))
        Spelling.tigrinyaPha = true
        assertEquals("ፀሓይ", sun.inLanguage("tigrinya")); assertEquals("ፀሐይ", sun.inLanguage("amharic"))
        assertEquals("ጸ", Spelling.show("geez", "ጸ"))
        Spelling.tigrinyaPha = false
    }

    @Test fun `related words come first between related languages`() {
        assertTrue(Fidel.alike("ልብ", "ልቢ")); assertTrue(Fidel.alike("ሰማይ", "ሰማይ")); assertFalse(Fidel.alike("ውሃ", "ማይ")); assertFalse(Fidel.alike("ቤት", "ገዛ"))
        val body = Course.units("tigrinya", "amharic").first { it.id == "tigrinya_body" }.lessons.first()
        assertTrue(body.conceptIds.all { id -> WordBank.concepts.getValue(id).let { Fidel.alike(it.text.getValue("amharic"), it.text.getValue("tigrinya")) } })
        val numbers = Course.units("tigrinya", "amharic").first { it.id == "tigrinya_numbers" }.lessons.first()
        assertEquals("numbers.0", numbers.conceptIds.first())
    }

    @Test fun `each interface language is written in its own script`() = listOf("amharic", "tigrinya", "oromifa", "somali").forEach { l ->
        val s = stringsFor(l)
        s.javaClass.declaredMethods.filter { it.name.startsWith("get") && it.returnType == String::class.java && it.parameterCount == 0 }.forEach { m ->
            val text = m.invoke(s) as String
            if (text.count { it.isLetter() } > 4) assertEquals("$l ${m.name}: $text", l == "amharic" || l == "tigrinya", Fidel.isEthiopic(text))
        }
    }

    @Test fun `Genesis opens for english speakers only`() {
        val genesis = Reading.parse(asset("reading/stories.tsv")).first { it.id == "genesis" }
        assertTrue(genesis.has("geez") && genesis.has("english")); assertFalse(genesis.has("amharic"))
        assertTrue(Reading.available("geez", "english")); assertFalse(Reading.available("geez", "amharic"))
    }
}
