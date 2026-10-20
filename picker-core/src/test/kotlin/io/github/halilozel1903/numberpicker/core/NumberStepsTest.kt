package io.github.halilozel1903.numberpicker.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NumberStepsTest {

    @Test
    fun countAndLastFollowTheStep() {
        val steps = NumberSteps(0..99, 5)
        assertEquals(20, steps.count)
        assertEquals(95, steps.last)
        assertEquals(1, NumberSteps(7..7).count)
    }

    @Test
    fun valueAtAndIndexOfRoundTrip() {
        val steps = NumberSteps(-10..10, 2)
        for (i in 0 until steps.count) assertEquals(i, steps.indexOf(steps.valueAt(i)))
        assertEquals(-10, steps.valueAt(-3))
        assertEquals(10, steps.valueAt(99))
    }

    @Test
    fun indexOfPicksTheNearestStep() {
        val steps = NumberSteps(0..60, 15)
        assertEquals(0, steps.indexOf(7))
        assertEquals(1, steps.indexOf(8))
        assertEquals(4, steps.indexOf(1000))
        assertEquals(0, steps.indexOf(-5))
        assertEquals(30, steps.snap(29))
    }

    @Test
    fun containsOnlyMatchesSteps() {
        val steps = NumberSteps(1..10, 3)
        assertTrue(4 in steps)
        assertFalse(5 in steps)
        assertFalse(13 in steps)
    }

    @Test
    fun hugeRangesDoNotOverflow() {
        val steps = NumberSteps(Int.MIN_VALUE..Int.MAX_VALUE, 10_000)
        assertEquals(Int.MIN_VALUE, steps.valueAt(0))
        assertTrue(steps.last <= Int.MAX_VALUE && steps.last > Int.MAX_VALUE - 10_000)
        assertFailsWith<IllegalArgumentException> { NumberSteps(0..Int.MAX_VALUE) }
    }

    @Test
    fun rejectsBadInput() {
        assertFailsWith<IllegalArgumentException> { NumberSteps(0..10, 0) }
        assertFailsWith<IllegalArgumentException> { NumberSteps(10..0) }
    }
}
