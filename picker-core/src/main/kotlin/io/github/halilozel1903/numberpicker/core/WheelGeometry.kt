package io.github.halilozel1903.numberpicker.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Where an item of a wheel is drawn.
 *
 * @property offset vertical offset from the center of the wheel, in items (negative is above).
 * @property rotationX tilt around the horizontal axis in degrees, for a drum seen from the front.
 * @property alpha opacity, fading toward the edges and reaching 0 where the item would be cut by the wheel's edge.
 * @property visible false when the item is behind the drum or outside the wheel.
 */
public data class WheelItemTransform(
    val offset: Float,
    val rotationX: Float,
    val alpha: Float,
    val visible: Boolean,
)

/**
 * The 3D look of a wheel. Items sit on a drum: an item [distance] items away from the center is drawn at
 * `R * sin(distance / R)` and tilted by `distance / R` radians, so items keep their spacing near the center and
 * crowd together toward the edges. The radius `R` follows from the curvature: at curvature 1 the drum just fills
 * the wheel's height; at 0 the wheel is flat.
 */
public object WheelGeometry {

    /** Half the height of a wheel showing [visibleItemCount] items, in items. */
    public fun halfHeight(visibleItemCount: Int): Float = visibleItemCount / 2f

    /** The drum radius in items, or infinity for a flat wheel. */
    public fun radius(visibleItemCount: Int, curvature: Float): Float {
        val c = curvature.coerceIn(0f, 1f)
        return if (c == 0f) Float.POSITIVE_INFINITY else halfHeight(visibleItemCount) / c
    }

    /** Where to draw the item [distance] items (fractional) away from the center. */
    public fun transform(
        distance: Float,
        visibleItemCount: Int,
        curvature: Float,
        minAlpha: Float = 0.3f,
    ): WheelItemTransform {
        val half = halfHeight(visibleItemCount)
        val r = radius(visibleItemCount, curvature)
        val offset: Float
        val rotation: Float
        val visible: Boolean
        if (r.isInfinite()) {
            offset = distance
            rotation = 0f
            visible = abs(distance) < half + 0.5f
        } else {
            val theta = distance / r
            offset = r * sin(theta)
            rotation = -(theta * 180f / PI.toFloat())
            visible = abs(theta) < PI.toFloat() / 2f && abs(offset) < half + 0.5f
        }
        val fade = min(1f, abs(offset) / half.coerceAtLeast(0.5f))
        // Items fade out completely as they cross the wheel's edge, so no half clipped row shows.
        val edge = ((half - abs(offset)) / 0.5f).coerceIn(0f, 1f)
        val alpha = ((1f - (1f - minAlpha.coerceIn(0f, 1f)) * fade) * edge).coerceIn(0f, 1f)
        return WheelItemTransform(offset, rotation, if (visible) alpha else 0f, visible)
    }

    /** How far from the center (in items) an item can still be visible. */
    public fun maxVisibleDistance(visibleItemCount: Int, curvature: Float): Float {
        val half = halfHeight(visibleItemCount)
        val r = radius(visibleItemCount, curvature)
        if (r.isInfinite()) return half + 0.5f
        val edge = half + 0.5f
        return if (edge >= r) r * PI.toFloat() / 2f else r * asin(edge / r)
    }

    /** How many items to compose on each side of the center. */
    public fun slotsPerSide(visibleItemCount: Int, curvature: Float): Int =
        ceil(maxVisibleDistance(visibleItemCount, curvature)).toInt() + 1

    /**
     * The inverse of [transform]: the distance in items of the item drawn at [offset] items from the center, for
     * example where a tap landed. Offsets beyond the drum map to its edge.
     */
    public fun distanceAt(offset: Float, visibleItemCount: Int, curvature: Float): Float {
        val r = radius(visibleItemCount, curvature)
        if (r.isInfinite()) return offset
        val s = (offset / r).coerceIn(-1f, 1f)
        return r * asin(s)
    }

    /** The vertical squash of an item at [rotationX] degrees, seen straight on. */
    public fun projectedScale(rotationX: Float): Float = cos(rotationX * PI.toFloat() / 180f)
}
