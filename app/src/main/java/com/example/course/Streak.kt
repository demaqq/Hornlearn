package com.example.course

/** Pure date arithmetic on epoch days, so it can be tested without a clock. */
object Streak {
    data class State(val streak: Int, val freezes: Int, val lastActiveDay: Long?, val weekMask: Int)

    /** What to show today: a streak is lost only when the missed days exceed the freezes held. */
    fun current(s: State, today: Long): Int {
        val last = s.lastActiveDay ?: return 0
        val missed = today - last - 1
        return if (missed <= 0 || missed <= s.freezes) s.streak else 0
    }

    fun practise(s: State, today: Long): State {
        val last = s.lastActiveDay
        val sameWeek = last != null && weekOf(last) == weekOf(today)
        val mask = (if (sameWeek) s.weekMask else 0) or (1 shl dayOfWeek(today))
        if (last == null) return State(1, s.freezes, today, mask)
        if (today <= last) return s.copy(weekMask = s.weekMask or (1 shl dayOfWeek(last)), streak = s.streak.coerceAtLeast(1))
        val missed = (today - last - 1).toInt()
        return when {
            missed == 0 -> State(s.streak + 1, s.freezes, today, mask)
            missed <= s.freezes -> State(s.streak + 1, s.freezes - missed, today, mask)
            else -> State(1, s.freezes, today, mask)
        }
    }

    /** Monday = 0. Epoch day 0 was a Thursday. */
    fun dayOfWeek(epochDay: Long): Int = Math.floorMod(epochDay + 3, 7L).toInt()
    private fun weekOf(epochDay: Long): Long = Math.floorDiv(epochDay + 3, 7L)
}
