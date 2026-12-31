package com.example.dictionary

/** One form of a verb. [seen] is true when it was found in the Ge'ez texts. */
data class VerbForm(val person: String, val form: String, val seen: Boolean)

/**
 * Conjugates a Ge'ez verb from the three forms dictionaries give: ገብረ, ይገብር, ይግበር.
 *
 * Everything irregular sits in those three. What is left is adding endings and changing the first letter,
 * so this only needs to know how endings join weak letters. tools/content/geez/morph.py is the same code.
 */
class GeezVerb(val past: String, val present: String, val wish: String, private val seen: String) {
    enum class Tense { PAST, PRESENT, WISH, ORDER }

    fun forms(tense: Tense): List<VerbForm> {
        val (all, from) = when (tense) {
            Tense.PAST -> past() to 0
            Tense.PRESENT -> prefixed(present) to 10
            Tense.WISH -> prefixed(wish) to 20
            Tense.ORDER -> order() to 30
        }
        val people = if (tense == Tense.ORDER) listOf(1, 2, 6, 7) else PEOPLE.indices.toList()
        return all.mapIndexed { i, f -> VerbForm(PEOPLE[people[i]], f, seen.getOrNull(from + i) == '1') }
    }

    private fun past(): List<String> {
        val start = past.dropLast(1); val last = past.last(); val base = order(last, 0)
        val throat = base in THROAT
        var stem = start
        if (past.length >= 3) {
            val middle = past[past.length - 2]
            if (vowel(middle) == 5 && (throat || (middle !in "ይው" && order(middle, 0) !in THROAT))) stem = start.dropLast(1) + order(middle, if (throat) 3 else 0)
            else if (vowel(middle) == 0 && throat) stem = start.dropLast(1) + order(middle, 3)
        } else if (present.length > 3 && order(present.last(), 0) == base && order(present[present.length - 2], 0) == base) {
            stem = start + base // ሐተ is ሐተተ written short: the letter comes back, ሐተትኩ.
        }
        // ክህለ keeps its throat letter closed: ክህልኩ. With የ the two melt together: ርእየ, ርኢኩ.
        val closedThroat = past.length >= 3 && past[past.length - 2].let { order(it, 0) in THROAT && vowel(it) == 5 }
        val tail = if (closedThroat && base == 'የ') start.dropLast(1) + order(start.last(), 2) else if (base == 'ወ' && past.length >= 3 && !closedThroat) stem.dropLast(1) + order(stem.last(), 6) else stem + order(last, 5)
        // ከ meets the endings that begin with k and is written once.
        fun join(end: String) = when {
            base != 'ከ' -> tail + end
            end.length == 1 -> tail.dropLast(1) + end
            else -> tail + end.drop(1)
        }
        val we = if (base == 'ነ') tail.dropLast(1) + 'ነ' else tail + 'ነ'
        return listOf(join("ኩ"), join("ከ"), join("ኪ"), past, past + 'ት', we, join("ክሙ"), join("ክን"), start + order(last, 1), start + order(last, 3))
    }

    private fun prefixed(f: String) = listOf(
        front(f, 'አ'), front(f, 'ተ'), end(front(f, 'ተ'), 2), f, front(f, 'ተ'), front(f, 'ነ'),
        end(front(f, 'ተ'), 1), end(front(f, 'ተ'), 3), end(f, 1), end(f, 3)
    )

    private fun order(): List<String> {
        fun bare(f: String) = f.drop(1).let {
            when {
                past.first() == 'አ' && wish.first() == 'ያ' -> "አ$it"
                it.first() == 'ት' && it.length > 2 && past.first() == 'ተ' && past.length > 3 -> "ተ" + it.drop(1)
                // ስአል opens before the throat letter: ሰአል.
                it.length == 3 && vowel(it[0]) == 5 && order(it[1], 0) in THROAT && vowel(it[1]) == 0 -> order(it[0], 0) + it.drop(1)
                else -> it
            }
        }
        return listOf(bare(wish), bare(end(wish, 2)), bare(end(wish, 1)), bare(end(wish, 3)))
    }

    companion object {
        val PEOPLE = listOf("አነ", "አንተ", "አንቲ", "ውእቱ", "ይእቲ", "ንሕነ", "አንትሙ", "አንትን", "እሙንቱ", "እማንቱ")
        private const val THROAT = "ሀሐኀአዐ"

        /** Ethiopic letters come in rows of eight: ä u i a e ə o, and a spare. */
        private fun vowel(c: Char) = (c.code - 0x1200) % 8
        /** ቈ ኈ ኰ ጐ have no u or o letter of their own and borrow ቁ ቆ. */
        private fun order(c: Char, v: Int): Char = (c - vowel(c) + v) - if ((v == 1 || v == 6) && (c.code - vowel(c)) in LIP_ROWS) 8 else 0
        private val LIP_ROWS = setOf(0x1248, 0x1258, 0x1288, 0x12B0, 0x1310)
        private fun front(f: String, letter: Char) = order(letter, vowel(f.first()).let { if (letter == 'አ' && it == 3) 0 else it }) + f.drop(1)

        private fun end(f: String, v: Int): String {
            val l = f.last(); val n = vowel(l)
            if (n == 2 && f.length > 1) return f.dropLast(1) + order(l, 5) + order('የ', v)
            if (n == 1 && f.length > 1) return f.dropLast(1) + order(l, 5) + order('ወ', v)
            // ይስማዕ, but ይስምዑ: the a before a throat letter closes when a vowel follows.
            if (order(l, 0) in THROAT && f.length > 3 && vowel(f[f.length - 2]) == 3 && n == 5) return f.dropLast(2) + order(f[f.length - 2], 5) + order(l, v)
            return f.dropLast(1) + order(l, v)
        }
    }
}
