package com.example.course

/**
 * The Ethiopic script, computed from the Unicode block instead of typed by hand.
 * Every consonant family occupies eight code points: seven vowel orders plus one extra form.
 */
object Fidel {
    data class Family(val base: Char, val consonant: String) {
        /** The seven vowel orders, e.g. ለ ሉ ሊ ላ ሌ ል ሎ */
        val glyphs: List<Char> = (0..6).map { base + it }
        fun sound(order: Int): String = consonant + vowel(base, order)
    }

    private val gutturals = setOf('ሀ', 'ሐ', 'ኀ', 'አ', 'ዐ')
    private val vowels = listOf("ä", "u", "i", "a", "e", "ə", "o")

    private fun vowel(base: Char, order: Int): String =
        if (order == 0 && base in gutturals) "a" else vowels[order]

    val families: List<Family> = listOf(
        'ሀ' to "h", 'ለ' to "l", 'ሐ' to "ḥ", 'መ' to "m", 'ሠ' to "s", 'ረ' to "r", 'ሰ' to "s", 'ሸ' to "sh",
        'ቀ' to "q", 'ቐ' to "qh", 'በ' to "b", 'ቨ' to "v", 'ተ' to "t", 'ቸ' to "ch", 'ኀ' to "h", 'ነ' to "n",
        'ኘ' to "ny", 'አ' to "", 'ከ' to "k", 'ኸ' to "kh", 'ወ' to "w", 'ዐ' to "", 'ዘ' to "z", 'ዠ' to "zh",
        'የ' to "y", 'ደ' to "d", 'ጀ' to "j", 'ገ' to "g", 'ጠ' to "t'", 'ጨ' to "ch'", 'ጰ' to "p'",
        'ጸ' to "ts'", 'ፀ' to "ts'", 'ፈ' to "f", 'ፐ' to "p"
    ).map { (c, s) -> Family(c, s) }

    private val byBase = families.associateBy { it.base }

    /** Letters added after the classical period, so absent from Ge'ez. */
    private val notInGeez = setOf('ሸ', 'ቐ', 'ቨ', 'ቸ', 'ኘ', 'ኸ', 'ዠ', 'ጀ', 'ጨ')

    fun familiesFor(languageId: String): List<Family> = when (languageId) {
        "amharic" -> families.filter { it.base != 'ቐ' }
        "tigrinya" -> families.filter { it.base !in setOf('ሠ', 'ኀ', 'ፀ') }
        "geez" -> families.filter { it.base !in notInGeez }
        else -> emptyList()
    }

    fun isEthiopic(c: Char) = c in '\u1200'..'\u137F'
    fun isEthiopic(s: String) = s.any(::isEthiopic)

    private fun split(c: Char): Pair<Family, Int>? {
        if (c !in '\u1200'..'\u1357') return null
        val order = (c - '\u1200') % 8
        val family = byBase[c - order] ?: return null
        return if (order > 6) null else family to order
    }

    /** Letters with a rounded sound, such as ቋ qwa, ጓ gwa and ሟ mwa. They sit outside the seven regular orders. */
    private fun rounded(c: Char): String? {
        if (c !in '\u1200'..'\u1357') return null
        val order = (c - '\u1200') % 8
        byBase[c - order]?.let { return if (order == 7) it.consonant.ifEmpty { return null } + "wa" else null }
        // ቈ, ኈ, ኰ and ጐ each follow their plain family by eight code points.
        val plain = byBase[c - order - 8] ?: return null
        return when (order) { 0 -> "wä"; 2 -> "wi"; 3 -> "wa"; 4 -> "we"; 5 -> "wə"; else -> return null }.let { plain.consonant + it }
    }

    /**
     * Approximate reading aid. The sixth order can be a short "ə" or silent and the script does not
     * say which, so this uses the usual syllable pattern. Doubled consonants are not written either,
     * unless the word carries the doubling mark ፟ that dictionaries use.
     */
    fun romanize(text: String): String = text.split(' ').joinToString(" ", transform = ::romanizeWord)

    private fun romanizeWord(word: String): String {
        val sb = StringBuilder()
        var previousHadVowel = false
        val letters = word.toList()
        letters.forEachIndexed { i, c ->
            val parts = split(c)
            if (parts == null) {
                rounded(c)?.let { sb.append(it); previousHadVowel = true; return@forEachIndexed }
                if (c != DOUBLED) sb.append(PUNCTUATION[c] ?: c)
                return@forEachIndexed
            }
            val (family, order) = parts
            val doubled = letters.getOrNull(i + 1) == DOUBLED && family.consonant.isNotEmpty()
            if (doubled) sb.append(family.consonant[0])
            val isLast = letters.drop(i + 1).none { split(it) != null || rounded(it) != null }
            if (order != 5) {
                sb.append(family.sound(order)); previousHadVowel = true
            } else {
                val silent = family.consonant.isNotEmpty() && (isLast || (i > 0 && previousHadVowel && !doubled))
                sb.append(family.consonant)
                if (!silent) sb.append("ə")
                previousHadVowel = !silent
            }
        }
        return sb.toString()
    }

    /** Ethiopic combining gemination mark. Never shown, only used to work out the reading. */
    const val DOUBLED = '\u135F'

    /** Amharic words with their doubled letters marked. Two entries mean the spelling has two readings. */
    @Volatile private var marked: Map<String, List<String>> = emptyMap()
    @Volatile var showDoubling = true

    fun loadDoubling(tsv: String) {
        marked = tsv.lineSequence().filter { it.isNotBlank() }.map { it.split('|') }.associateBy { it[0].filter { c -> c != DOUBLED } }
    }

    /** The reading aid as learners see it, with doubled consonants where they are known. */
    fun reading(text: String, languageId: String): String {
        if (languageId != "amharic" || !showDoubling) return romanize(text)
        val words = text.split(' ')
        return words.joinToString(" ") { w ->
            val bare = w.trim('።', '፣', '?', '!', '.', ',')
            val forms = marked[bare].orEmpty()
            when {
                forms.size == 1 -> romanize(w.replace(bare, forms[0]))
                forms.size > 1 && words.size == 1 -> forms.joinToString(" / ", transform = ::romanize)
                else -> romanize(w)
            }
        }
    }

    /** The vowelless letter of the same family: ቤ gives ብ. */
    fun bare(c: Char): Char? = if (c.code in 0x1200..0x135A) c - (c.code - 0x1200) % 8 + 5 else null

    private val SIMILAR = mapOf('ሐ' to 'ሀ', 'ኀ' to 'ሀ', 'ኸ' to 'ከ', 'ሠ' to 'ሰ', 'ዐ' to 'አ', 'ፀ' to 'ጸ', 'ቐ' to 'ቀ')

    /** True when two words written in fidel share their consonants, give or take one, such as ልብ and ልቢ. */
    fun alike(a: String, b: String): Boolean {
        fun frame(s: String) = s.mapNotNull { c -> split(c)?.first?.base?.let { SIMILAR[it] ?: it } }
        val x = frame(a); val y = frame(b)
        if (x.isEmpty() || y.isEmpty() || ' ' in a || ' ' in b) return false
        if (x == y) return true
        if (minOf(x.size, y.size) < 3 || kotlin.math.abs(x.size - y.size) > 1) return false
        val (short, long) = if (x.size <= y.size) x to y else y to x
        return if (short.size == long.size) short.indices.count { short[it] != long[it] } == 1
        else long.indices.any { long.filterIndexed { i, _ -> i != it } == short }
    }

    private val PUNCTUATION = mapOf('።' to ".", '፣' to ",", '፤' to ";", '፡' to " ")
}
