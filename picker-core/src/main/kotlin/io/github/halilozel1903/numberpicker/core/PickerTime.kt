package io.github.halilozel1903.numberpicker.core

/** Morning or afternoon on a 12 hour clock. */
public enum class DayPeriod { Am, Pm }

/** A time of day on the 24 hour clock, as a time picker shows it. */
public data class PickerTime(val hour: Int, val minute: Int, val second: Int = 0) : Comparable<PickerTime> {

    init {
        require(hour in 0..23) { "hour must be in 0..23, was $hour" }
        require(minute in 0..59) { "minute must be in 0..59, was $minute" }
        require(second in 0..59) { "second must be in 0..59, was $second" }
    }

    /** The hour on a 12 hour clock, 1 to 12. */
    public val hour12: Int get() = TimeMath.to12Hour(hour)

    /** AM or PM. */
    public val period: DayPeriod get() = TimeMath.periodOf(hour)

    /** Seconds since midnight. */
    public val secondOfDay: Int get() = hour * 3600 + minute * 60 + second

    override fun compareTo(other: PickerTime): Int = secondOfDay.compareTo(other.secondOfDay)

    /** `07:05`, or `07:05:09` with [withSeconds]. */
    public fun format24(withSeconds: Boolean = false): String = buildString {
        append(PickerFormat.twoDigits(hour)).append(':').append(PickerFormat.twoDigits(minute))
        if (withSeconds) append(':').append(PickerFormat.twoDigits(second))
    }

    /** `7:05 AM` with the given period labels. */
    public fun format12(am: String = "AM", pm: String = "PM"): String =
        "$hour12:${PickerFormat.twoDigits(minute)} ${if (period == DayPeriod.Am) am else pm}"

    public companion object {
        /** The time [secondOfDay] seconds after midnight, wrapped into one day. */
        public fun ofSecondOfDay(secondOfDay: Int): PickerTime {
            val s = Math.floorMod(secondOfDay, 86_400)
            return PickerTime(s / 3600, s / 60 % 60, s % 60)
        }
    }
}

/** Conversions between the 24 hour clock and the wheels of a 12 hour picker. */
public object TimeMath {

    /** The labels of a 12 hour wheel, in wheel order: 12, 1, 2 ... 11. */
    public val hour12Labels: List<Int> = listOf(12) + (1..11)

    /** 0 → 12, 13 → 1. */
    public fun to12Hour(hour24: Int): Int = (hour24 % 12).let { if (it == 0) 12 else it }

    /** AM for 0 to 11, PM for 12 to 23. */
    public fun periodOf(hour24: Int): DayPeriod = if (hour24 < 12) DayPeriod.Am else DayPeriod.Pm

    /** 12 AM → 0, 12 PM → 12, 1 PM → 13. */
    public fun to24Hour(hour12: Int, period: DayPeriod): Int {
        require(hour12 in 1..12) { "hour12 must be in 1..12, was $hour12" }
        return hour12 % 12 + if (period == DayPeriod.Pm) 12 else 0
    }

    /** The index of [hour24] on a 12 hour wheel ([hour12Labels]). */
    public fun hour12Index(hour24: Int): Int = hour24 % 12

    /** The 24 hour value of the 12 hour wheel's [index] in [period]. */
    public fun hourAt(index: Int, period: DayPeriod): Int =
        WheelMath.wrap(index, 12) + if (period == DayPeriod.Pm) 12 else 0

    /** [time] with its hour moved into [period], keeping the hour on the 12 hour clock. */
    public fun withPeriod(time: PickerTime, period: DayPeriod): PickerTime =
        time.copy(hour = hourAt(hour12Index(time.hour), period))
}
