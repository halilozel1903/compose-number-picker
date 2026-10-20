package io.github.halilozel1903.numberpicker.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DateMathTest {

    @Test
    fun leapYears() {
        assertTrue(DateMath.isLeapYear(2024))
        assertTrue(DateMath.isLeapYear(2000))
        assertFalse(DateMath.isLeapYear(1900))
        assertFalse(DateMath.isLeapYear(2026))
    }

    @Test
    fun monthLengths() {
        assertEquals(31, DateMath.daysInMonth(2026, 1))
        assertEquals(28, DateMath.daysInMonth(2026, 2))
        assertEquals(29, DateMath.daysInMonth(2028, 2))
        assertEquals(30, DateMath.daysInMonth(2026, 4))
        assertEquals((1..12).sumOf { DateMath.daysInMonth(2026, it) }, 365)
    }

    @Test
    fun dayClamping() {
        assertEquals(PickerDate(2026, 2, 28), PickerDate(2026, 1, 31).withMonth(2))
        assertEquals(PickerDate(2028, 2, 29), PickerDate(2028, 3, 31).withMonth(2))
        assertEquals(PickerDate(2027, 2, 28), PickerDate(2028, 2, 29).withYear(2027))
        assertEquals(PickerDate(2026, 4, 30), PickerDate(2026, 4, 1).withDay(31))
        assertEquals(PickerDate(2026, 12, 1), PickerDate.of(2026, 13, 0))
    }

    @Test
    fun orderingAndBounds() {
        val min = PickerDate(2026, 1, 1)
        val max = PickerDate(2026, 12, 31)
        assertTrue(PickerDate(2026, 3, 1) > PickerDate(2026, 2, 28))
        assertEquals(min, PickerDate(2025, 6, 1).coerceIn(min, max))
        assertEquals(max, PickerDate(2027, 6, 1).coerceIn(min, max))
        assertEquals("2026-10-16", PickerDate(2026, 10, 16).toString())
    }

    @Test
    fun fieldOrderFromPattern() {
        assertEquals(DateFieldOrder.MonthDayYear, DateFieldOrder.fromPattern(charArrayOf('M', 'd', 'y')))
        assertEquals(DateFieldOrder.YearMonthDay, DateFieldOrder.fromPattern(charArrayOf('y', 'M', 'd')))
        assertEquals(DateFieldOrder.DayMonthYear, DateFieldOrder.fromPattern(charArrayOf('d', 'M', 'y')))
        assertEquals(DateFieldOrder.DayMonthYear, DateFieldOrder.fromPattern(charArrayOf()))
    }

    @Test
    fun rejectsInvalidDates() {
        assertFailsWith<IllegalArgumentException> { PickerDate(2026, 2, 29) }
        assertFailsWith<IllegalArgumentException> { PickerDate(2026, 0, 1) }
    }
}
