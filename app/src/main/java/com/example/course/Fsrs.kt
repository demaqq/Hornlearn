package com.example.course

import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToLong

/** How well the learner knows one word: days until recall drops to 90%, and how hard the word is (1-10). */
data class Memory(
    val stability: Double,
    val difficulty: Double,
    val lastReview: Long,
    val due: Long,
    val reps: Int,
    val lapses: Int
)

enum class Grade(val value: Int) { AGAIN(1), HARD(2), GOOD(3), EASY(4) }

/**
 * FSRS-5, the open scheduler also used by Anki, with its published default weights.
 * Reference: github.com/open-spaced-repetition/awesome-fsrs/wiki/The-Algorithm
 */
object Fsrs {
    private val w = doubleArrayOf(
        0.40255, 1.18385, 3.173, 15.69105, 7.1949, 0.5345, 1.4604, 0.0046, 1.54575, 0.1192,
        1.01925, 1.9395, 0.11, 0.29605, 2.2698, 0.2315, 2.9898, 0.51655, 0.6621
    )
    private const val DECAY = -0.5
    private const val FACTOR = 19.0 / 81.0
    const val DAY = 86_400_000L
    private const val RETENTION = 0.9
    private const val MAX_DAYS = 365.0

    fun retrievability(m: Memory, now: Long): Double {
        val days = ((now - m.lastReview).coerceAtLeast(0)).toDouble() / DAY
        return (1 + FACTOR * days / m.stability).pow(DECAY)
    }

    private fun initialDifficulty(g: Int) = (w[4] - exp(w[5] * (g - 1)) + 1).coerceIn(1.0, 10.0)

    fun review(old: Memory?, grade: Grade, now: Long): Memory {
        val g = grade.value
        if (old == null) {
            val s = w[g - 1]
            return schedule(Memory(s, initialDifficulty(g), now, now, 1, if (g == 1) 1 else 0), grade)
        }
        val r = retrievability(old, now)
        val s = if (now - old.lastReview < DAY) {
            // Seeing a word again the same day says little about next week. FSRS-5 would grow stability about 1.4 times
            // on every same-day success, so a few lessons on day one pushed a new word weeks away and counted it as strong.
            if (g >= 3) old.stability else old.stability * exp(w[17] * (g - 3 + w[18]))
        } else if (g == 1) {
            (w[11] * old.difficulty.pow(-w[12]) * ((old.stability + 1).pow(w[13]) - 1) * exp(w[14] * (1 - r)))
                .coerceAtMost(old.stability)
        } else {
            val hard = if (g == 2) w[15] else 1.0
            val easy = if (g == 4) w[16] else 1.0
            old.stability * (1 + exp(w[8]) * (11 - old.difficulty) * old.stability.pow(-w[9]) *
                (exp(w[10] * (1 - r)) - 1) * hard * easy)
        }
        val damped = old.difficulty + (-w[6] * (g - 3)) * (10 - old.difficulty) / 9
        val d = (w[7] * initialDifficulty(4) + (1 - w[7]) * damped).coerceIn(1.0, 10.0)
        return schedule(
            Memory(s.coerceIn(0.1, MAX_DAYS), d, now, now, old.reps + 1, old.lapses + if (g == 1) 1 else 0), grade
        )
    }

    private fun schedule(m: Memory, grade: Grade): Memory {
        val days = m.stability / FACTOR * (RETENTION.pow(1 / DECAY) - 1)
        val wait = if (grade == Grade.AGAIN) 10 * 60_000L else (days.coerceIn(1.0, MAX_DAYS) * DAY).roundToLong()
        return m.copy(due = m.lastReview + wait)
    }

    /** A word counts as strong once it should survive three weeks without review. */
    fun isStrong(stability: Double) = stability >= 21.0
}
