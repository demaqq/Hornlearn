package com.example.dictionary

import android.content.Context
import com.example.course.Concept
import com.example.course.Fidel
import com.example.course.Spelling
import com.example.course.WordBank
import java.text.Normalizer

/** One translation. [confirmed] is false when only a single word list supports it. */
class Sense(private val stored: String, val confirmed: Boolean, private val languageId: String) {
    val text: String get() = Spelling.show(languageId, stored)
}

class Headword(
    /** The English headword. It is also the key bookmarks are saved under. */
    val id: String,
    val partOfSpeech: String,
    val senses: Map<String, List<Sense>>,
    internal val examples: List<Int>,
    /** Set when the word is taught in a lesson, so recordings made for the lesson play here too. */
    val conceptId: String? = null,
    /** Ge'ez entries only: plurals from the dictionary, and the verb's three main forms. */
    val plurals: List<String> = emptyList(),
    val verb: GeezVerb? = null,
    internal val verses: List<Int> = emptyList()
) {
    fun word(languageId: String): String? = all(languageId).firstOrNull()?.text

    fun all(languageId: String): List<Sense> =
        senses[languageId] ?: if (languageId == "english" && !isGeez) listOf(Sense(id, true, "english")) else emptyList()

    /** Ge'ez has a dictionary of its own, listed by the Ge'ez word and not by the English one. */
    val isGeez: Boolean get() = id.startsWith(GEEZ_ID)

    companion object { const val GEEZ_ID = "gez:" }
}

/**
 * The offline dictionary: about 7,900 headwords, most common first, and a Ge'ez dictionary of about 11,900.
 *
 * Built by tools/content/dictionary from word lists and translations made by people. docs/DATA-SOURCES.md has the
 * sources and licences. It is plain text in memory, small enough to search on every key press.
 */
class WordBook(words: String, sentences: String, taught: Collection<Concept> = WordBank.words, geez: () -> String = { "" }, verses: () -> String = { "" }) {
    private val sentences: List<Map<String, String>> = sentences.lineSequence().filter { it.isNotBlank() }
        .map { SENTENCE_COLUMNS.zip(it.split('\t')).toMap() }.toList()

    val entries: List<Headword>
    private val byId: Map<String, Headword>
    private val index: List<Keys>

    /** The Ge'ez dictionary, words with an English meaning first, most used first. */
    // Read only when Ge'ez is looked up: it is most of the memory, and most learners never open it.
    val geezEntries: List<Headword> by lazy { readGeez(geez()) }
    private val geezIndex: List<Keys> by lazy { geezEntries.map(::Keys) }
    private val verses: List<List<String>> by lazy { verses().lineSequence().filter { it.isNotBlank() }.map { it.split('\t') }.toList() }

    init {
        val lessons = taught.associateBy { key(it.text.getValue("english")) }.toMutableMap()
        val read = words.lineSequence().filter { it.isNotBlank() }.map { line ->
            val c = line.split('\t')
            val senses = LANGUAGES.mapIndexedNotNull { i, l ->
                c[i + 2].takeIf { it.isNotEmpty() }?.split('|')?.map { Sense(it.removePrefix("~"), !it.startsWith("~"), l) }?.let { l to it }
            }.toMap()
            val lesson = lessons.remove(key(c[0]))
            Headword(c[0], c[1], lesson?.let { merge(it, senses) } ?: senses, c[7].split(',').mapNotNull(String::toIntOrNull), lesson?.id)
        }.toList()
        // Everything taught can be looked up, even phrases the word lists do not have.
        val extra = lessons.values.map { Headword(key(it.text.getValue("english")), "", merge(it, emptyMap()), emptyList(), it.id) }
        // Browsing starts with the words from the lessons, in the order they are taught. The rest follow by frequency.
        val order = taught.withIndex().associate { (i, c) -> c.id to i }
        val (inLessons, others) = (extra.distinctBy { it.id } + read).partition { it.conceptId != null }
        entries = inLessons.sortedBy { order.getValue(it.conceptId!!) } + others
        byId = entries.associateBy { it.id }
        index = entries.map(::Keys)
    }

    private fun readGeez(tsv: String): List<Headword> {
        val lessons = WordBank.topics.flatMap { it.words }.filter { it.text["geez"] != null }.groupBy { it.text.getValue("geez") }
        return tsv.lineSequence().filter { it.isNotBlank() }.map { line ->
            val c = line.split('\t')
            fun read(l: String, cell: String) = cell.takeIf { it.isNotEmpty() }?.split('|')?.map { Sense(it.removePrefix("~"), !it.startsWith("~"), l) }?.let { l to it }
            val senses = listOfNotNull("geez" to listOf(Sense(c[0], true, "geez")), read("english", c[2]), read("amharic", c[3]), read("tigrinya", c[4]), read("oromifa", c[5]), read("somali", c[6])).toMap()
            val v = c[7].split(' ')
            Headword(Headword.GEEZ_ID + c[0], c[1], senses, emptyList(), lessons[c[0]]?.first()?.id, c[8].split(' ').filter { it.isNotEmpty() },
                if (v.size == 3) GeezVerb(c[0], v[0], v[1], v[2]) else null, c[10].split(',').mapNotNull(String::toIntOrNull))
        }.toList()
    }

    /** What can be looked up for this language. */
    fun entriesFor(targetId: String): List<Headword> = if (targetId == "geez" && geezEntries.isNotEmpty()) geezEntries else entries

    /** The course's own word leads, because that is the one the learner has practised. */
    private fun merge(lesson: Concept, senses: Map<String, List<Sense>>) = LANGUAGES.mapNotNull { l ->
        val own = lesson.inLanguage(l)
        val rest = senses[l].orEmpty().filter { own == null || fold(it.text) != fold(own) }
        (listOfNotNull(own?.let { Sense(it, true, l) }) + rest).takeIf { it.isNotEmpty() }?.let { l to it }
    }.toMap()

    operator fun get(id: String): Headword? = byId[id] ?: if (id.startsWith(Headword.GEEZ_ID)) geezEntries.firstOrNull { it.id == id } else null

    /** Example sentences as pairs of target and native. */
    fun examples(word: Headword, targetId: String, nativeId: String): List<Pair<String, String>> =
        if (word.isGeez) word.verses.mapNotNull { i -> verses.getOrNull(i)?.let { it[1] to "${it[0]}  (${it[2]})" } } else word.examples.mapNotNull { i -> sentences.getOrNull(i)?.let { s -> s[targetId]?.let { t -> s[nativeId]?.let { n -> Spelling.show(targetId, t) to Spelling.show(nativeId, n) } } } }

    /**
     * Finds [query] typed in any language, in fidel or in Latin letters. Spelling variants that sound the same
     * (ሰ and ሠ, ሀ and ሐ) match each other, and a small typing slip still finds the word.
     */
    fun search(query: String, targetId: String = "", limit: Int = Int.MAX_VALUE): List<Headword> {
        val entries = entriesFor(targetId)
        val index = if (entries === geezEntries) geezIndex else index
        val q = fold(query)
        if (q.isEmpty()) return entries
        val sound = loose(q)
        val found = index.mapIndexedNotNull { i, k -> k.score(q, sound)?.let { it to i } }
        val hits = found.ifEmpty {
            if (entries === geezEntries) withoutAdditions(q).takeIf { it.isNotEmpty() }?.let { return it }
            val slack = when { q.length < 4 -> return emptyList(); q.length < 7 -> 1; else -> 2 }
            index.mapIndexedNotNull { i, k -> k.typo(q, slack)?.let { it to i } }
        }
        if (hits.isEmpty() && entries === geezEntries) return withoutAdditions(q)
        return hits.sortedWith(compareBy({ it.first }, { it.second })).take(limit).map { entries[it.second] }
    }

    /** Ge'ez texts join small words to the front and back: ወበቤቱ is ወ + በ + ቤት + his. This takes them off again. */
    private fun withoutAdditions(q: String): List<Headword> {
        if (!Fidel.isEthiopic(q)) return emptyList()
        fun bare(w: String) = w.dropLast(1) + (Fidel.bare(w.last()) ?: w.last())
        val known = byShape ?: geezEntries.withIndex().filter { ' ' !in it.value.word("geez")!! }.groupBy({ bare(fold(it.value.word("geez")!!)) }, { it.index }).also { byShape = it }
        val fronts = FRONTS.filter { q.startsWith(it) }.map { q.drop(it.length) }
        val shapes = fronts.flatMap { f -> ENDS.filter { f.endsWith(it) }.map { f.dropLast(it.length) } }.filter { it.length > 1 }
        return shapes.sortedByDescending { it.length }.flatMap { known[bare(it)].orEmpty() }.distinct().take(12).map { geezEntries[it] }
    }
    private var byShape: Map<String, List<Int>>? = null

    private class Keys(h: Headword) {
        val words: List<String> = ((if (h.isGeez) h.plurals else listOf(h.id)) + h.senses.values.flatten().map { it.text } +
            // "to go, to walk" is found by walk as well.
            (if (h.isGeez) h.all("english").flatMap { it.text.split(", ") }.map { it.removePrefix("to ") } else emptyList())).map(::fold).distinct()
        val sounds: List<String> = (if (h.isGeez) h.senses.filterKeys { it == "geez" } else h.senses).values.flatten().filter { Fidel.isEthiopic(it.text) }
            .flatMap { listOf(loose(fold(Fidel.romanize(it.text))), loose(fold(asTyped(it.text)))) }.distinct()

        fun score(q: String, sound: String): Int? {
            var best: Int? = null
            fun offer(n: Int) { if (best == null || n < best!!) best = n }
            for (w in words) when {
                w == q -> offer(0)
                w.startsWith(q) -> offer(if (w.getOrNull(q.length) == ' ') 1 else 2)
                " $q" in w -> offer(3)
                q.length > 2 && q in w -> offer(5)
            }
            if (sound.length > 2) for (w in sounds) when {
                w == sound -> offer(1)
                w.startsWith(sound) -> offer(4)
            }
            return best
        }

        fun typo(q: String, slack: Int): Int? = (words + sounds).minOfOrNull { distance(q, it, slack) }?.takeIf { it <= slack }
    }

    companion object {
        val LANGUAGES = listOf("amharic", "tigrinya", "oromifa", "somali", "geez")
        private val FRONTS by lazy { listOf("ወ", "ዘ", "በ", "ለ", "እም", "ኢ", "ወዘ", "ወበ", "ወለ", "ወእም", "ወኢ", "ዘኢ", "ዘበ", "").map(::fold) }
        private val ENDS by lazy { listOf("ሰ", "ኒ", "ሂ", "ሁ", "ሃ", "ከ", "ኪ", "የ", "ነ", "ሙ", "ን", "ክሙ", "ክን", "ሆሙ", "ሆን", "ኒሁ", "ቲሁ", "ት", "").map(::fold) }
        private val SENTENCE_COLUMNS = listOf("english", "amharic", "tigrinya", "oromifa", "somali")

        @Volatile private var shared: WordBook? = null

        /** Reads about a megabyte, so call it away from the main thread. */
        fun get(context: Context): WordBook = shared ?: synchronized(this) {
            shared ?: context.assets.let { a ->
                fun text(name: String) = a.open("dictionary/$name").bufferedReader().use { it.readText() }
                WordBook(text("words.tsv"), text("sentences.tsv"), geez = { text("geez.tsv") }, verses = { text("geez_verses.tsv") }).also { shared = it }
            }
        }

        /** "go!" keeps its mark: an order is a different form from the verb "go". */
        fun key(english: String) = english.lowercase().trim('?', '.', ' ').let { if (it == "i") "I" else it }

        private val SAME_SOUND = listOf('ሐ' to 'ሀ', 'ኀ' to 'ሀ', 'ሠ' to 'ሰ', 'ዐ' to 'አ', 'ፀ' to 'ጸ')
        private val MARKS = Regex("\\p{Mn}+")

        fun fold(text: String): String {
            val sb = StringBuilder(text.length)
            for (c in text.trim().lowercase()) {
                val pair = SAME_SOUND.firstOrNull { c in it.first..it.first + 6 }
                val x = if (pair != null) pair.second + (c - pair.first) else c
                when (x) {
                    'ኣ' -> sb.append('አ')
                    'ሃ' -> sb.append('ሀ')
                    '\'', '’', '‘', 'ʼ', '`', '?', '!', '.', '።', ',' -> Unit
                    else -> sb.append(x)
                }
            }
            return if (sb.any { it.code in 0x80..0x24F || it.code in 0x1E00..0x1EFF }) MARKS.replace(Normalizer.normalize(sb, Normalizer.Form.NFD), "") else sb.toString()
        }

        /** People type ሰላም as selam: ä is an e, except after a throat letter, where it is heard as a. */
        private fun asTyped(fidel: String) = Regex("(^|[hḥḫʾʿ'’‘ ])ä").replace(Fidel.romanize(fidel), "$1a").replace('ä', 'e')

        /** People write the short vowel as i, e or nothing, and rarely double letters. */
        private fun loose(text: String): String {
            val sb = StringBuilder(text.length)
            for (c in text) {
                val x = when (c) { 'ə', 'e' -> 'i'; 'k' -> 'q'; else -> c }
                if (sb.isEmpty() || sb.last() != x) sb.append(x)
            }
            return sb.toString()
        }

        /** Edit distance, giving up as soon as it passes [max]. */
        private fun distance(a: String, b: String, max: Int): Int {
            if (kotlin.math.abs(a.length - b.length) > max) return max + 1
            var last = IntArray(b.length + 1) { it }
            for (i in 1..a.length) {
                val row = IntArray(b.length + 1)
                row[0] = i
                var low = i
                for (j in 1..b.length) {
                    row[j] = minOf(last[j] + 1, row[j - 1] + 1, last[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
                    if (row[j] < low) low = row[j]
                }
                if (low > max) return max + 1
                last = row
            }
            return last[b.length]
        }
    }
}
