package io.github.halilozel1903.numberpicker.core

import kotlin.test.Test
import kotlin.test.assertEquals

class DurationAndRotaryTest {

    @Test
    fun durationParts() {
        val parts = DurationParts.fromSeconds(3725)
        assertEquals(DurationParts(1, 2, 5), parts)
        assertEquals(3725L, parts.totalSeconds)
        assertEquals("1:02:05", parts.format())
        assertEquals("2:05", DurationParts(0, 2, 5).format())
        assertEquals(DurationParts(0, 0, 0), DurationParts.fromSeconds(-5))
        assertEquals(DurationParts(2, 59, 59), DurationParts.fromSeconds(100_000, maxHours = 2))
    }

    @Test
    fun rotaryCarriesTheRemainder() {
        val rotary = RotaryAccumulator(pixelsPerStep = 30f)
        assertEquals(0, rotary.accumulate(20f, 0))
        assertEquals(1, rotary.accumulate(20f, 10))
        assertEquals(10f, rotary.pendingPixels, 0.001f)
        assertEquals(2, rotary.accumulate(55f, 20))
    }

    @Test
    fun rotaryResetsOnDirectionChangeAndPause() {
        val rotary = RotaryAccumulator(pixelsPerStep = 30f, resetAfterMillis = 100)
        rotary.accumulate(25f, 0)
        assertEquals(0, rotary.accumulate(-10f, 10))
        assertEquals(-10f, rotary.pendingPixels, 0.001f)
        rotary.accumulate(-25f, 20)
        assertEquals(0, rotary.accumulate(-10f, 500))
        assertEquals(-10f, rotary.pendingPixels, 0.001f)
    }

    @Test
    fun rotaryLimitsFastSpins() {
        val rotary = RotaryAccumulator(pixelsPerStep = 10f, maxStepsPerEvent = 3)
        assertEquals(-3, rotary.accumulate(-500f, 0))
    }

    @Test
    fun formatting() {
        assertEquals("07", PickerFormat.twoDigits(7))
        assertEquals("-07", PickerFormat.twoDigits(-7))
        assertEquals("123", PickerFormat.twoDigits(123))
        assertEquals("0042", PickerFormat.padded(42, 4))
    }
}
