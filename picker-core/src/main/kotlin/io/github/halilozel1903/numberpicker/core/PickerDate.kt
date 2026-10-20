package io.github.halilozel1903.numberpicker.core

/** A calendar date in the proleptic Gregorian calendar, as a date picker shows it. Months are 1 to 12. */
public data class PickerDate(val year: Int, val month: Int, val day: Int) : Comparable<PickerDate> {

    init {
        require(month in 1..12) { "month must be in 1..12, was $month" }
        require(day in 1..DateMath.daysInMonth(year, month)) {
            "day must be in 1..${DateMath.daysInMonth(year, month)} for $year-$month, was $day"
        }
    }

    /** This date in another year; February 29 becomes February 28 when that year is not a leap year. */
    public fun withYear(year: Int): PickerDate = of(year, month, day)

    /** This date in another month, the day clamped to that month's length (January 31 → February 28). */
    public fun withMonth(month: Int): PickerDate = of(year, month, day)

    /** This date on another day of its month, clamped to the month's length. */
    public fun withDay(day: Int): PickerDate = of(year, month, day)

    /** This date kept between [min] and [max]. */
    public fun coerceIn(min: PickerDate, max: PickerDate): PickerDate {
        require(min <= max) { "min $min is after max $max" }
        return if (this < min) min else if (this > max) max else this
    }

    override fun compareTo(other: PickerDate): Int = compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    /** ISO 8601, `2026-10-16`. */
    override fun toString(): String =
        "${year.toString().padStart(4, '0')}-${PickerFormat.twoDigits(month)}-${PickerFormat.twoDigits(day)}"

    public companion object {
        /** A date with the day clamped into the month, and the month into 1..12. */
        public fun of(year: Int, month: Int, day: Int): PickerDate {
            val m = month.coerceIn(1, 12)
            return PickerDate(year, m, DateMath.clampDay(year, m, day))
        }
    }
}

/** The fields of a date picker, in the order they are shown. */
public enum class DateField { Day, Month, Year }

/** The order of a date picker's wheels. */
public enum class DateFieldOrder(public val fields: List<DateField>) {
    DayMonthYear(listOf(DateField.Day, DateField.Month, DateField.Year)),
    MonthDayYear(listOf(DateField.Month, DateField.Day, DateField.Year)),
    YearMonthDay(listOf(DateField.Year, DateField.Month, DateField.Day)),
    ;

    public companion object {
        /**
         * The order of a date pattern's fields, for example from Android's `DateFormat.getDateFormatOrder`
         * (`['d', 'M', 'y']`). Unknown patterns fall back to [DayMonthYear].
         */
        public fun fromPattern(order: CharArray): DateFieldOrder {
            val letters = order.map { it.lowercaseChar() }.filter { it == 'd' || it == 'm' || it == 'y' }.distinct()
            return when (letters) {
                listOf('m', 'd', 'y') -> MonthDayYear
                listOf('y', 'm', 'd') -> YearMonthDay
                else -> DayMonthYear
            }
        }
    }
}

/** Calendar math for date wheels. */
public object DateMath {

    /** Gregorian leap years: every 4th year, except centuries not divisible by 400. */
    public fun isLeapYear(year: Int): Boolean = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

    /** 28 to 31. */
    public fun daysInMonth(year: Int, month: Int): Int {
        require(month in 1..12) { "month must be in 1..12, was $month" }
        return when (month) {
            2 -> if (isLeapYear(year)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
    }

    /** [day] kept inside the month: 31 in April becomes 30, 0 becomes 1. */
    public fun clampDay(year: Int, month: Int, day: Int): Int = day.coerceIn(1, daysInMonth(year, month))
}
