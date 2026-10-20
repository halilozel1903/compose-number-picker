package io.github.halilozel1903.numberpicker.core

/**
 * The values of a number wheel: [range] walked in steps of [step], for example `0..100` by 5. The last value is the
 * last step that fits, so `0..99` by 5 ends at 95.
 */
public class NumberSteps(public val range: IntRange, public val step: Int = 1) {

    init {
        require(step > 0) { "step must be positive, was $step" }
        require(!range.isEmpty()) { "range must not be empty" }
        val count = (range.last.toLong() - range.first.toLong()) / step + 1
        require(count <= MAX_COUNT) { "$range by $step has $count values; at most $MAX_COUNT are supported" }
    }

    /** How many values the wheel shows. */
    public val count: Int = ((range.last.toLong() - range.first.toLong()) / step + 1).toInt()

    /** The first value. */
    public val first: Int get() = range.first

    /** The last value that a step reaches. */
    public val last: Int = (range.first.toLong() + (count - 1).toLong() * step).toInt()

    /** The value at [index], clamped into the wheel. */
    public fun valueAt(index: Int): Int = (first.toLong() + index.coerceIn(0, count - 1).toLong() * step).toInt()

    /** The index of the step nearest to [value]; values outside the range go to the first or last step. */
    public fun indexOf(value: Int): Int {
        val clamped = value.coerceIn(first, last).toLong()
        val index = (clamped - first + step / 2) / step
        return index.toInt().coerceIn(0, count - 1)
    }

    /** [value] moved onto the nearest step inside the range. */
    public fun snap(value: Int): Int = valueAt(indexOf(value))

    /** True when [value] is one of the steps. */
    public operator fun contains(value: Int): Boolean =
        value in first..last && (value.toLong() - first) % step == 0L

    override fun equals(other: Any?): Boolean =
        other is NumberSteps && other.first == first && other.last == last && other.step == step

    override fun hashCode(): Int = (first * 31 + last) * 31 + step

    override fun toString(): String = "NumberSteps($first..$last step $step)"

    public companion object {
        /** The most values one wheel may hold. */
        public const val MAX_COUNT: Long = 1_000_000L
    }
}
