package io.github.halilozel1903.numberpicker

import androidx.compose.animation.core.FloatExponentialDecaySpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import io.github.halilozel1903.numberpicker.core.WheelFling
import kotlin.math.abs

/**
 * Flings a wheel and lands exactly on an item: it projects where the fling would stop, picks the nearest item there
 * and decays with the velocity that stops on it (see [WheelFling]).
 */
internal class WheelFlingBehavior(
    private val state: WheelPickerState,
    private val frictionMultiplier: Float,
) : FlingBehavior {

    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val size = state.itemSizePx
        if (size <= 0f || state.itemCount == 0) return initialVelocity
        val start = state.position
        val target = WheelFling.snapTarget(
            position = start,
            velocityItems = initialVelocity / size,
            count = state.itemCount,
            loop = state.isLooping,
            frictionMultiplier = frictionMultiplier,
        )
        val distance = (target - start) * size
        if (abs(distance) >= 0.5f) {
            val velocity = WheelFling.velocityForDistance(distance, frictionMultiplier)
            var previous = 0f
            animateDecay(
                initialValue = 0f,
                initialVelocity = velocity,
                animationSpec = FloatExponentialDecaySpec(frictionMultiplier = frictionMultiplier, absVelocityThreshold = 1f),
            ) { value, _ ->
                scrollBy(value - previous)
                previous = value
            }
        }
        scrollBy((target - state.position) * size)
        return 0f
    }
}
