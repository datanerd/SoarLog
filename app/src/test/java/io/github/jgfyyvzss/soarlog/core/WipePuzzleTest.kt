package io.github.jgfyyvzss.soarlog.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WipePuzzleTest {
    @Test fun numbersStayFrom1To20() {
        val random = Random(42)
        val seen = (1..5000).flatMap { WipePuzzle.next(random = random).let { p -> listOf(p.a, p.b) } }.toSet()
        assertTrue(seen.all { it in 1..20 })
        assertTrue("both ends are reached", 1 in seen && 20 in seen)
    }

    @Test fun outOfRangeNumbersAreRefused() {
        assertThrows(IllegalArgumentException::class.java) { WipePuzzle(0, 5) }
        assertThrows(IllegalArgumentException::class.java) { WipePuzzle(5, 21) }
    }

    @Test fun correctAnswerIsAccepted() {
        val p = WipePuzzle(7, 15)
        assertTrue(p.accepts("22"))
        assertTrue(p.accepts(" 22 "))
    }

    @Test fun wrongAnswerIsRejected() {
        val p = WipePuzzle(7, 15)
        listOf("21", "23", "", "abc", "22.0", "7+15", "-22").forEach { assertFalse(it, p.accepts(it)) }
    }

    @Test fun aWrongAnswerGetsANewSum() {
        val random = Random(1)
        var p = WipePuzzle.next(random = random)
        repeat(2000) {
            val n = WipePuzzle.next(after = p, random = random)
            assertNotEquals(p, n)
            p = n
        }
    }
}
