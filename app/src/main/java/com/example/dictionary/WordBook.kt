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
    val conceptId: String? = null
) {
    fun word(languageId: String): String? = if (languageId == "english") id else senses[languageId]?.firstOrNull()?.text
}

/**
 * The offline dictionary: about 6,700 headwords, most common first.
 *
 * Built by tools/content/dictionary from word lists and translations made by people. docs/DATA-SOURCES.md has the
 * sources and licences. It is plain text in memory, small enough to search on every key press.
 */
class WordBook(words: String, sentences: String, taught: Collection<Concept> = WordBank.words) {
    private val sentences: List<Map<String, String>> = sentences.lineSequence().filter { it.isNotBlank() }
        .map { SENTENCE_COLUMNS.zip(it.split('\t')).toMap() }.toList()

    val entries: List<Headword>
    private val byId: Map<String, Headword>
    private val index: List<Keys>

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

    /** The course's own word leads, because that is the one the learner has practised. */
    private fun merge(lesson: Concept, senses: Map<String, List<Sense>>) = LANGUAGES.mapNotNull { l ->
        val own = lesson.inLanguage(l)
        val rest = senses[l].orEmpty().filter { own == null || fold(it.text) != fold(own) }
        (listOfNotNull(own?.let { Sense(it, true, l) }) + rest).takeIf { it.isNotEmpty() }?.let { l to it }
    }.toMap()

    operator fun get(id: String): Headword? = byId[id]

    /** Example sentences as pairs of target and native. */
    fun examples(word: Headword, targetId: String, nativeId: String): List<Pair<String, String>> =
        word.examples.mapNotNull { i -> sentences.getOrNull(i)?.let { s -> s[targetId]?.let { t -> s[nativeId]?.let { n -> Spelling.show(targetId, t) to Spelling.show(nativeId, n) } } } }

    /**
     * Finds [query] typed in any language, in fidel or in Latin letters. Spelling variants that sound the same
     * (ሰ and ሠ, ሀ and ሐ) match each other, and a small typing slip still finds the word.
     */
    fun search(query: String, limit: Int = 150): List<Headword> {
        val q = fold(query)
        if (q.isEmpty()) return entries
        val sound = loose(q)
        val found = index.mapIndexedNotNull { i, k -> k.score(q, sound)?.let { it to i } }
        val hits = found.ifEmpty {
            val slack = when { q.length < 4 -> return emptyList(); q.length < 7 -> 1; else -> 2 }
            index.mapIndexedNotNull { i, k -> k.typo(q, slack)?.let { it to i } }
        }
        return hits.sortedWith(compareBy({ it.first }, { it.second })).take(limit).map { entries[it.second] }
    }

    private class Keys(h: Headword) {
        val words: List<String> = (listOf(h.id) + h.senses.values.flatten().map { it.text }).map(::fold).distinct()
        val sounds: List<String> = h.senses.values.flatten().filter { Fidel.isEthiopic(it.text) }
            .map { loose(fold(Fidel.romanize(it.text))) }.distinct()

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
        private val SENTENCE_COLUMNS = listOf("english", "amharic", "tigrinya", "oromifa", "somali")

        @Volatile private var shared: WordBook? = null

        /** Reads about a megabyte, so call it away from the main thread. */
        fun get(context: Context): WordBook = shared ?: synchronized(this) {
            shared ?: context.assets.let { a ->
                fun text(name: String) = a.open("dictionary/$name").bufferedReader().use { it.readText() }
                WordBook(text("words.tsv"), text("sentences.tsv")).also { shared = it }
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
            return if (sb.any { it.code in 0x80..0x24F }) MARKS.replace(Normalizer.normalize(sb, Normalizer.Form.NFD), "") else sb.toString()
        }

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
