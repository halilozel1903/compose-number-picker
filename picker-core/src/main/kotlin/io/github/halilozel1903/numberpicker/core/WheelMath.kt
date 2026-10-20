package io.github.halilozel1903.numberpicker.core

import kotlin.math.abs
import kotlin.math.floor

/**
 * Index math of a wheel. A wheel scrolls over a fractional *position* measured in items: `3.0` shows item 3 in the
 * center, `3.4` is on its way to item 4. A looping wheel's position is unbounded and wraps onto the items.
 */
public object WheelMath {

    /** [index] wrapped into `0 until count`, also for negative indices. */
    public fun wrap(index: Int, count: Int): Int {
        require(count > 0) { "count must be positive, was $count" }
        return Math.floorMod(index, count)
    }

    /** The raw (unwrapped) item nearest to [position]; halves round up. */
    public fun nearest(position: Float): Int = floor(position + 0.5f).toInt()

    /** The item index shown in the center at [position], or 0 for an empty wheel. */
    public fun selectedIndex(position: Float, count: Int, loop: Boolean): Int {
        if (count <= 0) return 0
        val nearest = nearest(position)
        return if (loop) wrap(nearest, count) else nearest.coerceIn(0, count - 1)
    }

    /** [position] kept inside the items of a non looping wheel; a looping wheel is not limited. */
    public fun clampPosition(position: Float, count: Int, loop: Boolean): Float =
        if (loop || count <= 0) position else position.coerceIn(0f, (count - 1).toFloat())

    /**
     * The raw position that shows [index] and is closest to [from]. On a looping wheel this takes the short way
     * around: going from item 58 to item 2 of 60 moves 4 items forward, not 56 back.
     */
    public fun closestRawIndex(from: Float, index: Int, count: Int, loop: Boolean): Int {
        if (count <= 0) return 0
        if (!loop) return index.coerceIn(0, count - 1)
        val base = nearest(from)
        var diff = wrap(index, count) - wrap(base, count)
        if (diff > count / 2) diff -= count else if (diff < -(count / 2)) diff += count
        return base + diff
    }

    /**
     * The position to keep when a wheel's item count changes from [oldCount] to [newCount], for example the day
     * wheel when February follows March. The selected index stays, clamped to the new last item, so day 31 becomes
     * day 28 or 29 instead of jumping elsewhere.
     */
    public fun rebase(position: Float, oldCount: Int, newCount: Int, loop: Boolean): Float {
        if (newCount <= 0) return 0f
        if (oldCount <= 0) return nearest(position).coerceIn(0, newCount - 1).toFloat()
        val selected = selectedIndex(position, oldCount, loop).coerceAtMost(newCount - 1)
        return closestRawIndex(position, selected, newCount, loop).toFloat()
    }

    /** True when [position] rests exactly on an item (within [tolerance] items). */
    public fun isSettled(position: Float, tolerance: Float = 0.001f): Boolean =
        abs(position - nearest(position)) <= tolerance
}
