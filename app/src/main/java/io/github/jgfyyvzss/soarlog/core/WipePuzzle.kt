package io.github.jgfyyvzss.soarlog.core

import kotlin.random.Random

/** The sum the pilot solves before Wipe all data: two whole numbers from 1 to 20 (see Wipe all data). */
data class WipePuzzle(val a: Int, val b: Int) {
    init {
        require(a in RANGE && b in RANGE)
    }

    /** True only for the exact sum, written in digits; spaces around it are ignored. */
    fun accepts(answer: String): Boolean = answer.trim().toIntOrNull() == a + b

    companion object {
        val RANGE = 1..20

        /** A random sum, never the same as [after], so a wrong answer is always followed by a different sum. */
        fun next(after: WipePuzzle? = null, random: Random = Random.Default): WipePuzzle {
            while (true) {
                val p = WipePuzzle(random.nextInt(RANGE.first, RANGE.last + 1), random.nextInt(RANGE.first, RANGE.last + 1))
                if (p != after) return p
            }
        }
    }
}
