package io.github.halilozel1903.numberpicker.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TimeMathTest {

    @Test
    fun twelveHourConversions() {
        assertEquals(12, TimeMath.to12Hour(0))
        assertEquals(12, TimeMath.to12Hour(12))
        assertEquals(1, TimeMath.to12Hour(13))
        assertEquals(11, TimeMath.to12Hour(23))
        assertEquals(DayPeriod.Am, TimeMath.periodOf(11))
        assertEquals(DayPeriod.Pm, TimeMath.periodOf(12))
    }

    @Test
    fun backTo24Hours() {
        assertEquals(0, TimeMath.to24Hour(12, DayPeriod.Am))
        assertEquals(12, TimeMath.to24Hour(12, DayPeriod.Pm))
        assertEquals(13, TimeMath.to24Hour(1, DayPeriod.Pm))
        assertEquals(7, TimeMath.to24Hour(7, DayPeriod.Am))
        assertFailsWith<IllegalArgumentException> { TimeMath.to24Hour(0, DayPeriod.Am) }
    }

    @Test
    fun wheelIndicesMatchTheLabels() {
        for (hour in 0..23) {
            val index = TimeMath.hour12Index(hour)
            assertEquals(TimeMath.to12Hour(hour), TimeMath.hour12Labels[index])
            assertEquals(hour, TimeMath.hourAt(index, TimeMath.periodOf(hour)))
        }
        assertEquals(1, TimeMath.hourAt(13, DayPeriod.Am))
    }

    @Test
    fun switchingThePeriodKeepsTheClockHour() {
        assertEquals(19, TimeMath.withPeriod(PickerTime(7, 30), DayPeriod.Pm).hour)
        assertEquals(0, TimeMath.withPeriod(PickerTime(12, 0), DayPeriod.Am).hour)
        assertEquals(7, TimeMath.withPeriod(PickerTime(7, 30), DayPeriod.Am).hour)
    }

    @Test
    fun formatting() {
        assertEquals("07:05", PickerTime(7, 5).format24())
        assertEquals("23:59:09", PickerTime(23, 59, 9).format24(withSeconds = true))
        assertEquals("12:00 AM", PickerTime(0, 0).format12())
        assertEquals("1:30 PM", PickerTime(13, 30).format12())
    }

    @Test
    fun secondOfDay() {
        assertEquals(PickerTime(23, 59, 59), PickerTime.ofSecondOfDay(-1))
        assertEquals(PickerTime(1, 1, 1), PickerTime.ofSecondOfDay(3661))
        assertEquals(-1, PickerTime(6, 0).compareTo(PickerTime(6, 0, 1)))
    }

    @Test
    fun rejectsInvalidTimes() {
        assertFailsWith<IllegalArgumentException> { PickerTime(24, 0) }
        assertFailsWith<IllegalArgumentException> { PickerTime(0, 60) }
    }
}
