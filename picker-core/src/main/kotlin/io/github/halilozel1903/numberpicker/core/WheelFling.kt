package io.github.halilozel1903.numberpicker.core

/**
 * Snapping fling math. Flings decay exponentially (the curve of Compose's `exponentialDecay`): a fling at velocity
 * `v` travels `v / (4.2 * friction)` before it stops. The wheel projects where a fling would stop, picks the
 * nearest item there and then flings with exactly the velocity that stops on it, so it lands without a correction
 * at the end.
 */
public object WheelFling {

    /** The decay rate of Compose's exponential decay with a friction multiplier of 1. */
    public const val DECAY_RATE: Float = 4.2f

    /** How far a fling at [velocity] travels before it stops (same unit as the velocity, per second). */
    public fun decayDistance(velocity: Float, frictionMultiplier: Float = 1f): Float {
        require(frictionMultiplier > 0f) { "frictionMultiplier must be positive" }
        return velocity / (DECAY_RATE * frictionMultiplier)
    }

    /** The fling velocity that travels exactly [distance]; the inverse of [decayDistance]. */
    public fun velocityForDistance(distance: Float, frictionMultiplier: Float = 1f): Float {
        require(frictionMultiplier > 0f) { "frictionMultiplier must be positive" }
        return distance * DECAY_RATE * frictionMultiplier
    }

    /**
     * The raw item a fling from [position] at [velocityItems] (items per second) should stop on: the item nearest
     * to where the fling would stop, kept inside the items unless the wheel loops. [maxItems] limits how many
     * items one fling may travel.
     */
    public fun snapTarget(
        position: Float,
        velocityItems: Float,
        count: Int,
        loop: Boolean,
        frictionMultiplier: Float = 1f,
        maxItems: Int = Int.MAX_VALUE,
    ): Int {
        if (count <= 0) return 0
        val travel = decayDistance(velocityItems, frictionMultiplier)
            .coerceIn(-maxItems.toFloat(), maxItems.toFloat())
        val target = WheelMath.nearest(position + travel)
        return if (loop) target else target.coerceIn(0, count - 1)
    }
}
