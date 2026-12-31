package com.example.course

/** Judges a traced letter by comparing two small black-and-white pictures of the same size. */
object Tracing {
    const val SIZE = 64

    data class Score(val covered: Float, val stray: Float) {
        /** Most of the letter is inked and most of the ink is on the letter. */
        val passed get() = covered >= .72f && stray <= .30f
    }

    fun score(letter: BooleanArray, ink: BooleanArray, reach: Int = 4): Score {
        val nearInk = grow(ink, reach)
        val nearLetter = grow(letter, reach)
        val total = letter.count { it }.coerceAtLeast(1)
        val inked = ink.count { it }.coerceAtLeast(1)
        return Score(
            letter.indices.count { letter[it] && nearInk[it] }.toFloat() / total,
            ink.indices.count { ink[it] && !nearLetter[it] }.toFloat() / inked
        )
    }

    private fun grow(source: BooleanArray, reach: Int): BooleanArray {
        val out = BooleanArray(source.size)
        for (y in 0 until SIZE) for (x in 0 until SIZE) if (source[y * SIZE + x])
            for (dy in -reach..reach) for (dx in -reach..reach) {
                val nx = x + dx; val ny = y + dy
                if (nx in 0 until SIZE && ny in 0 until SIZE && dx * dx + dy * dy <= reach * reach) out[ny * SIZE + nx] = true
            }
        return out
    }
}
