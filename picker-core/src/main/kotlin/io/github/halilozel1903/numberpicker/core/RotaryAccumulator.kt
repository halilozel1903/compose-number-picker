package io.github.halilozel1903.numberpicker.core

import kotlin.math.sign

/**
 * Turns rotary input (a watch crown or rotating bezel) into whole wheel steps. Scroll pixels add up until they
 * reach [pixelsPerStep]; the rest carries over to the next event. Turning the other way, or pausing longer than
 * [resetAfterMillis], starts over, so a half turn never adds to a later one. One event moves at most
 * [maxStepsPerEvent] steps, so a fast spin stays controllable.
 */
public class RotaryAccumulator(
    public val pixelsPerStep: Float,
    public val maxStepsPerEvent: Int = 4,
    public val resetAfterMillis: Long = 400L,
) {
    init {
        require(pixelsPerStep > 0f) { "pixelsPerStep must be positive" }
        require(maxStepsPerEvent > 0) { "maxStepsPerEvent must be positive" }
    }

    private var pending = 0f
    private var lastEventMillis = Long.MIN_VALUE

    /** The pixels collected toward the next step. */
    public val pendingPixels: Float get() = pending

    /** Adds one rotary event and returns how many steps to move (negative is backward). */
    public fun accumulate(deltaPixels: Float, uptimeMillis: Long): Int {
        if (lastEventMillis != Long.MIN_VALUE && uptimeMillis - lastEventMillis > resetAfterMillis) pending = 0f
        if (pending != 0f && deltaPixels != 0f && sign(deltaPixels) != sign(pending)) pending = 0f
        lastEventMillis = uptimeMillis
        pending += deltaPixels
        val steps = (pending / pixelsPerStep).toInt()
        if (steps == 0) return 0
        pending -= steps * pixelsPerStep
        return steps.coerceIn(-maxStepsPerEvent, maxStepsPerEvent)
    }

    /** Forgets collected pixels. */
    public fun reset() {
        pending = 0f
        lastEventMillis = Long.MIN_VALUE
    }
}
