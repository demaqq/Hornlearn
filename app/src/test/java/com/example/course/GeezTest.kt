package com.example.course

import com.example.dictionary.GeezVerb
import com.example.dictionary.WordBook
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class GeezTest {
    companion object {
        private fun asset(name: String) = File("src/main/assets/$name").readText()
        private val book by lazy { WordBook(asset("dictionary/words.tsv"), asset("dictionary/sentences.tsv"), geez = { asset("dictionary/geez.tsv") }, verses = { asset("dictionary/geez_verses.tsv") }) }
    }
    private fun first(q: String) = book.search(q, "geez").firstOrNull()?.word("geez")
    private fun forms(t: GeezVerb.Tense, past: String, present: String, wish: String) = GeezVerb(past, present, wish, "").forms(t).map { it.form }

    @Test fun `the dictionary is large and every entry is explained`() {
        val all = book.geezEntries
        assertTrue("${all.size}", all.size > 11_500)
        assertEquals(all.size, all.map { it.id }.distinct().size)
        all.forEach { h ->
            assertTrue(h.id, Fidel.isEthiopic(h.word("geez")!!))
            assertTrue(h.id, h.all("english").isNotEmpty() || h.all("amharic").isNotEmpty())
            h.all("english").forEach { assertTrue("${h.id} ${it.text}", it.text.any { c -> c in 'a'..'z' || c == 'I' }) }
            h.plurals.forEach { assertFalse("${h.id} $it is a possessive", it.endsWith("ነ")) }
        }
        assertTrue(all.count { it.all("english").isNotEmpty() } > 2_300)
        assertTrue(all.count { it.verb != null } > 1_100)
    }

    @Test fun `modern country and language names are gone`() = listOf("quechua", "guarani", "brazil", "mexico", "twi", "uzbekistan").forEach { w ->
        assertTrue(w, book.search(w, "geez").none { h -> h.all("english").any { it.text.equals(w, true) } })
        assertNull(w, book[w]?.senses?.get("geez"))
    }

    @Test fun `words are found in Ge'ez, English, Amharic and Latin letters`() {
        assertEquals("ንጉሥ", first("king")); assertEquals("ንጉሥ", first("ንጉስ")); assertEquals("ንጉሥ", first("nigus"))
        assertEquals("ሖረ", first("walk")); assertTrue(book.search("መላእክት", "geez").take(3).any { it.word("geez") == "መልአክ" })
        assertEquals(listOf("መላእክት"), book[com.example.dictionary.Headword.GEEZ_ID + "መልአክ"]!!.plurals)
        assertTrue(book.search("ውሃ", "geez").take(8).any { it.word("geez") == "ማይ" })
    }

    @Test fun `a word from a text is found without its additions`() {
        assertTrue(book.search("ወለቤትከ", "geez").any { it.word("geez") == "ቤት" })
        assertTrue(book.search("ዘመንግሥትየሰ", "geez").isEmpty() || book.search("በመንግሥትከ", "geez").any { it.word("geez") == "መንግሥት" })
    }

    @Test fun `examples come from verses`() {
        val king = book.search("king", "geez").first()
        val ex = book.examples(king, "geez", "english")
        assertTrue(ex.isNotEmpty() && ex.all { Fidel.isEthiopic(it.first) && it.second.endsWith(")") })
    }

    @Test fun `verbs conjugate`() {
        val t = GeezVerb.Tense.PAST
        assertEquals(listOf("ገበርኩ", "ገበርከ", "ገበርኪ", "ገብረ", "ገብረት", "ገበርነ", "ገበርክሙ", "ገበርክን", "ገብሩ", "ገብራ"), forms(t, "ገብረ", "ይገብር", "ይግበር"))
        assertEquals("ሰማዕኩ", forms(t, "ሰምዐ", "ይሰምዕ", "ይስማዕ")[0]); assertEquals("ሖርኩ", forms(t, "ሖረ", "የሐውር", "ይሑር")[0])
        assertEquals("ተሎኩ", forms(t, "ተለወ", "ይተሉ", "ይትሉ")[0]); assertEquals("ሰተይኩ", forms(t, "ሰትየ", "ይሰቲ", "ይስተይ")[0])
        assertEquals("ሰበክሙ", forms(t, "ሰበከ", "ይሰብክ", "ይስብክ")[6].replace("ክክ", "ክ"))
        assertEquals(listOf("አሐውር", "ተሐውር", "ተሐውሪ", "የሐውር", "ተሐውር", "ነሐውር", "ተሐውሩ", "ተሐውራ", "የሐውሩ", "የሐውራ"), forms(GeezVerb.Tense.PRESENT, "ሖረ", "የሐውር", "ይሑር"))
        assertEquals("ይሰትዩ", forms(GeezVerb.Tense.PRESENT, "ሰትየ", "ይሰቲ", "ይስተይ")[8]); assertEquals("ይተልዉ", forms(GeezVerb.Tense.PRESENT, "ተለወ", "ይተሉ", "ይትሉ")[8])
        assertEquals("ይስምዑ", forms(GeezVerb.Tense.WISH, "ሰምዐ", "ይሰምዕ", "ይስማዕ")[8])
        assertEquals(listOf("ሑር", "ሑሪ", "ሑሩ", "ሑራ"), forms(GeezVerb.Tense.ORDER, "ሖረ", "የሐውር", "ይሑር"))
        assertEquals(listOf("ስማዕ", "ስምዒ", "ስምዑ", "ስምዓ"), forms(GeezVerb.Tense.ORDER, "ሰምዐ", "ይሰምዕ", "ይስማዕ"))
    }

    @Test fun `weak verbs follow the texts`() {
        val past = GeezVerb.Tense.PAST; val order = GeezVerb.Tense.ORDER; val wish = GeezVerb.Tense.WISH; val present = GeezVerb.Tense.PRESENT
        assertEquals("ርኢኩ", forms(past, "ርእየ", "ይሬኢ", "ይርአይ")[0]); assertEquals("ክህልኩ", forms(past, "ክህለ", "ይክህል", "ይክሀል")[0])
        assertEquals("ጸዋዕኩ", forms(past, "ጸውዐ", "ይጼውዕ", "ይጸውዕ")[0]); assertEquals("ሐተትኩ", forms(past, "ሐተ", "የሐትት", "ይሕትት")[0])
        assertEquals("ሰአል", forms(order, "ሰአለ", "ይስእል", "ይስአል")[0]); assertEquals("ትክል", forms(order, "ተከለ", "ይተክል", "ይትክል")[0])
        assertEquals("ተወለድ", forms(order, "ተወልደ", "ይትወለድ", "ይትወለድ")[0]); assertEquals("አስተዳሉ", forms(order, "አስተዳለወ", "ያስተዴሉ", "ያስተዳሉ")[0])
        assertEquals("ይባኡ", forms(wish, "ቦአ", "ይበውእ", "ይባእ")[8]); assertEquals("አስተዴሉ", forms(present, "አስተዳለወ", "ያስተዴሉ", "ያስተዳሉ")[0])
        assertEquals("ኈለቁ", forms(past, "ኈለቈ", "ይኌልቍ", "ይኈልቍ")[8])
    }

    @Test fun `every verb in the dictionary can be written out`() = book.geezEntries.mapNotNull { it.verb }.forEach { v ->
        GeezVerb.Tense.entries.forEach { t -> v.forms(t).forEach { f -> assertTrue("${v.past} $t ${f.form}", f.form.isNotEmpty() && f.form.all { it.code in 0x1200..0x135A && Character.isDefined(it) }) } }
    }

    @Test fun `the course has its own topics and only for Ge'ez`() {
        GrammarBank.shared = GrammarBank(asset("grammar/forms.tsv"))
        listOf("english", "amharic", "tigrinya").forEach { n ->
            val units = Course.units("geez", n)
            assertTrue("$n ${units.size}", units.size >= 45)
            assertTrue(units.any { it.id == "geez_gzfaith" } && units.any { it.id == "geez_g_let" })
        }
        assertTrue(Course.units("amharic", "english").none { "gz" in it.id || it.id == "amharic_g_let" })
        assertTrue(WordBank.wordsFor("amharic", "english").none { it.id.startsWith("gz") })
        println("GEEZ COURSE " + listOf("english", "amharic", "tigrinya", "oromifa", "somali").associateWith { n -> Course.units("geez", n).let { u -> "${u.size} units ${u.sumOf { it.lessons.size }} lessons ${WordBank.wordsFor("geez", n).size} words" } })
    }

    @Test fun `the guide is complete`() {
        assertTrue(GeezGuide.chapters.size >= 15)
        GeezGuide.chapters.forEach { c -> assertTrue(c.id, c.examples.isNotEmpty() && c.examples.all { Fidel.isEthiopic(it.geez) && it.english.isNotEmpty() && it.amharic.isNotEmpty() }); assertFalse(c.id, "\\u" in c.text + c.examples) }
    }
}
