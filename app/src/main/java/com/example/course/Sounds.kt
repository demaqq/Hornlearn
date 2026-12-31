package com.example.course

/** One word of a pair. [exact] is true when only a recording can tell it from its partner. */
data class SoundSide(val id: String, private val stored: String, val languageId: String, val sound: String, val meaning: Map<String, String>, val exact: Boolean) {
    val text: String get() = Spelling.show(languageId, stored)
    val label: String get() = if (exact) sound else text
}

/**
 * Two words that are easy to mix up: a doubled consonant, a long vowel, a raised pitch or a neighbouring sound.
 * Often the spelling is the same and only the voice tells them apart.
 */
data class SoundPair(val id: String, val languageId: String, val a: SoundSide, val b: SoundSide) {
    val sides get() = listOf(a, b)
}

class SoundBank(tsv: String) {
    val pairs: List<SoundPair> = tsv.lineSequence().filter { it.isNotBlank() }.map { line ->
        val c = line.split('\t')
        val same = c[3] == c[10]
        fun side(n: Int): SoundSide {
            val at = 3 + n * 7
            // A reading in fidel carries the doubling mark; one in Latin letters is shown as it stands.
            val sound = c[at + 1].let { if (Fidel.isEthiopic(it)) Fidel.romanize(it) else it }
            return SoundSide("x${c[0]}.$n", c[at], c[1], sound, NATIVES.zip(c.subList(at + 2, at + 7)).filter { it.second.isNotEmpty() }.toMap(), same)
        }
        SoundPair(c[0], c[1], side(0), side(1))
    }.toList()

    fun pairs(languageId: String, nativeId: String) =
        pairs.filter { p -> p.languageId == languageId && p.sides.all { nativeId in it.meaning } }

    companion object {
        private val NATIVES = listOf("english", "amharic", "tigrinya", "oromifa", "somali")
        @Volatile var shared = SoundBank("")
    }
}

/** A Somali noun with "the" attached. The ending shows whether it is masculine or feminine, which has to be learned word by word. */
data class SomaliNoun(val word: String, val the: String, val feminine: Boolean, val wrong: String)

class NounBank(tsv: String) {
    private val nouns = tsv.lineSequence().filter { it.isNotBlank() }.map { it.split('\t') }
        .associate { it[0] to SomaliNoun(it[0], it[1], it[2] == "f", it[3]) }

    operator fun get(word: String?): SomaliNoun? = word?.lowercase()?.let(nouns::get)

    companion object { @Volatile var shared = NounBank("") }
}

/** Short grammar units that are not about verbs. */
enum class Drill(val after: String, val emoji: String, val languageId: String, title: String) {
    THE("home", "📖", "somali", "The book, the house|መጽሐፉ፣ ቤቱ|እቲ መጽሓፍ፣ እታ ገዛ|Kitaabicha, manicha|Buugga, guriga"),
    FOCUS("city", "🔦", "somali", "What the sentence stresses: baa, ayaa|አጽንዖት፦ baa, ayaa|ትኹረት፦ baa, ayaa|Xiyyeeffannoo: baa, ayaa|Diiradda: baa, ayaa"),
    OBJECT("home", "🎯", "geez", "I see a house: the object ending|ተሳቢ፦ ቤተ፣ ምድረ|ተሳቢ፦ ቤተ፣ ምድረ|Antima: ቤተ, ምድረ|Shey-u-eedka: ቤተ, ምድረ");

    val title: Map<String, String> = listOf("english", "amharic", "tigrinya", "oromifa", "somali").zip(title.split('|')).toMap()

    companion object {
        /** Ge'ez nouns whose object form was seen in the Ge'ez Bible text. */
        val GEEZ_OBJECTS = mapOf("ቤት" to "ቤተ", "ምድር" to "ምድረ", "ሰማይ" to "ሰማየ", "ማይ" to "ማየ", "ብእሲ" to "ብእሴ", "ኅብስት" to "ኅብስተ")

        private val FOCUS_WORDS = setOf("baa", "baan", "baad", "ayaa", "ayaan", "ayaad", "ayay", "ayuu")
        private val TOPICS = setOf("Isagu", "Iyadu", "Anigu", "Aniga")

        /** The word that baa or ayaa points at, or null when the sentence has none or more than one word is stressed. */
        fun stressed(sentence: String): String? {
            val words = tokens(sentence)
            val i = words.indexOfFirst { it.lowercase() in FOCUS_WORDS }
            return when {
                i == 1 -> words[0]
                i == 2 && words[0] in TOPICS -> words[1]
                else -> null
            }
        }

        fun tokens(sentence: String) = sentence.split(' ').map { it.trim('.', '?', '!', ',') }.filter { it.isNotEmpty() }
        fun isFocusWord(word: String) = word.lowercase() in FOCUS_WORDS
    }
}
