package io.github.halilozel1903.numberpicker.core

/** A duration split into the wheels of a duration picker. */
public data class DurationParts(val hours: Int, val minutes: Int, val seconds: Int) {

    init {
        require(hours >= 0) { "hours must not be negative, was $hours" }
        require(minutes in 0..59) { "minutes must be in 0..59, was $minutes" }
        require(seconds in 0..59) { "seconds must be in 0..59, was $seconds" }
    }

    /** The whole duration in seconds. */
    public val totalSeconds: Long get() = hours * 3600L + minutes * 60L + seconds

    /** `1:05:09`, or `5:09` without hours. */
    public fun format(): String =
        if (hours > 0) "$hours:${PickerFormat.twoDigits(minutes)}:${PickerFormat.twoDigits(seconds)}"
        else "$minutes:${PickerFormat.twoDigits(seconds)}"

    public companion object {
        /** [totalSeconds] split into parts; negative durations become zero and hours stop at [maxHours]. */
        public fun fromSeconds(totalSeconds: Long, maxHours: Int = Int.MAX_VALUE): DurationParts {
            require(maxHours >= 0) { "maxHours must not be negative" }
            val max = maxHours * 3600L + 3599L
            val s = totalSeconds.coerceIn(0L, max)
            return DurationParts((s / 3600).toInt(), (s / 60 % 60).toInt(), (s % 60).toInt())
        }
    }
}
