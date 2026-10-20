package io.github.halilozel1903.numberpicker.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WheelMathTest {

    @Test
    fun wrapHandlesNegativeAndLargeIndices() {
        assertEquals(0, WheelMath.wrap(0, 12))
        assertEquals(11, WheelMath.wrap(-1, 12))
        assertEquals(1, WheelMath.wrap(25, 12))
        assertEquals(0, WheelMath.wrap(-24, 12))
        assertFailsWith<IllegalArgumentException> { WheelMath.wrap(1, 0) }
    }

    @Test
    fun nearestRoundsHalvesUp() {
        assertEquals(3, WheelMath.nearest(3.49f))
        assertEquals(4, WheelMath.nearest(3.5f))
        assertEquals(-1, WheelMath.nearest(-0.51f))
        assertEquals(0, WheelMath.nearest(-0.5f))
    }

    @Test
    fun selectedIndexClampsOrWraps() {
        assertEquals(4, WheelMath.selectedIndex(12.2f, 5, loop = false))
        assertEquals(0, WheelMath.selectedIndex(-3f, 5, loop = false))
        assertEquals(2, WheelMath.selectedIndex(12.2f, 5, loop = true))
        assertEquals(4, WheelMath.selectedIndex(-1f, 5, loop = true))
        assertEquals(0, WheelMath.selectedIndex(3f, 0, loop = true))
    }

    @Test
    fun clampPositionOnlyLimitsNonLoopingWheels() {
        assertEquals(9f, WheelMath.clampPosition(9.7f, 10, loop = false))
        assertEquals(0f, WheelMath.clampPosition(-0.2f, 10, loop = false))
        assertEquals(-25.5f, WheelMath.clampPosition(-25.5f, 10, loop = true))
    }

    @Test
    fun closestRawIndexTakesTheShortWayAround() {
        assertEquals(62, WheelMath.closestRawIndex(58f, 2, 60, loop = true))
        assertEquals(57, WheelMath.closestRawIndex(62f, 57, 60, loop = true))
        assertEquals(-5, WheelMath.closestRawIndex(-3f, 55, 60, loop = true))
        assertEquals(7, WheelMath.closestRawIndex(130f, 7, 10, loop = false))
        assertEquals(9, WheelMath.closestRawIndex(0f, 20, 10, loop = false))
    }

    @Test
    fun rebaseKeepsTheSelectedIndexAndClampsIt() {
        // Day 31 (index 30) on a 31 day wheel; February has 28 days.
        assertEquals(27f, WheelMath.rebase(30f, 31, 28, loop = false))
        // Looping: the raw position stays near where it was and shows the clamped index.
        val raw = WheelMath.rebase(31f * 4 + 30f, 31, 28, loop = true)
        assertEquals(27, WheelMath.selectedIndex(raw, 28, loop = true))
        assertTrue(kotlin.math.abs(raw - (31f * 4 + 30f)) <= 14f)
        // An index that still fits does not move.
        assertEquals(14, WheelMath.selectedIndex(WheelMath.rebase(14f, 31, 30, loop = true), 30, loop = true))
        // A wheel that had no items yet keeps its initial position.
        assertEquals(6f, WheelMath.rebase(6f, 0, 12, loop = true))
        assertEquals(11f, WheelMath.rebase(40f, 0, 12, loop = false))
    }

    @Test
    fun settled() {
        assertTrue(WheelMath.isSettled(3f))
        assertTrue(WheelMath.isSettled(2.9995f))
        assertFalse(WheelMath.isSettled(3.2f))
    }
}
