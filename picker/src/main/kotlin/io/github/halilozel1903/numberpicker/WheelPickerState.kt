package io.github.halilozel1903.numberpicker

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.halilozel1903.numberpicker.core.WheelMath

/**
 * The scroll state of a [WheelPicker]. Read [selectedIndex] for the item in the center; it updates while the wheel
 * moves. Scroll it from code with [scrollToIndex], [animateScrollToIndex] and [animateScrollBy].
 *
 * The state is a [ScrollableState] whose deltas are pixels (positive scrolls toward later items), so it also works
 * with other scroll input, such as Wear OS rotary modifiers.
 */
@Stable
public class WheelPickerState(initialIndex: Int = 0) : ScrollableState {

    private val positionState = mutableFloatStateOf(initialIndex.coerceAtLeast(0).toFloat())

    /**
     * The fractional item in the center: `3.0` centers item 3, `3.5` is halfway to item 4. A looping wheel's
     * position is not wrapped.
     */
    public val position: Float get() = positionState.floatValue

    /** How many items the wheel has, as last composed. */
    public var itemCount: Int by mutableIntStateOf(0)
        private set

    /** Whether the wheel loops, as last composed. */
    public var isLooping: Boolean by mutableStateOf(false)
        private set

    /** The index (into the items) of the item in the center. */
    public val selectedIndex: Int by derivedStateOf { WheelMath.selectedIndex(position, itemCount, isLooping) }

    /** True while the wheel has input focus, for example to receive rotary input on Wear OS. */
    public var isFocused: Boolean by mutableStateOf(false)
        internal set

    /** The height of one item in pixels, set by the [WheelPicker] showing this state. */
    internal var itemSizePx: Float = 0f

    /** True while the wheel moves to match a value set from outside; such moves are not reported back. */
    internal var isSyncing: Boolean by mutableStateOf(false)
        private set

    private val scrollableState = ScrollableState { delta -> consume(delta) }

    private fun consume(deltaPx: Float): Float {
        val size = itemSizePx
        if (size <= 0f || itemCount == 0) return 0f
        val old = position
        val new = WheelMath.clampPosition(old + deltaPx / size, itemCount, isLooping)
        positionState.floatValue = new
        return (new - old) * size
    }

    /** Called by [WheelPicker] whenever it composes, before anything reads the position. */
    internal fun updateItems(count: Int, loop: Boolean) {
        if (count != itemCount || loop != isLooping) {
            positionState.floatValue = WheelMath.rebase(position, itemCount, count, loop)
            itemCount = count
            isLooping = loop
        }
    }

    override val isScrollInProgress: Boolean get() = scrollableState.isScrollInProgress

    override val canScrollForward: Boolean get() = isLooping || position < itemCount - 1

    override val canScrollBackward: Boolean get() = isLooping || position > 0f

    override fun dispatchRawDelta(delta: Float): Float = scrollableState.dispatchRawDelta(delta)

    override suspend fun scroll(scrollPriority: MutatePriority, block: suspend ScrollScope.() -> Unit) {
        scrollableState.scroll(scrollPriority, block)
    }

    /** Moves to [index] at once. On a looping wheel it goes the short way around. */
    public suspend fun scrollToIndex(index: Int) {
        val target = rawTarget(index)
        scroll { setPosition(target.toFloat()) }
    }

    /** Animates to [index]. On a looping wheel it goes the short way around. */
    public suspend fun animateScrollToIndex(
        index: Int,
        animationSpec: AnimationSpec<Float> = DefaultSpring,
    ) {
        animateToPosition(rawTarget(index).toFloat(), animationSpec)
    }

    /**
     * Animates [steps] items forward (or backward when negative) from the item in the center. A non looping wheel
     * stops at its first and last item. Input handlers such as rotary input pass [MutatePriority.UserInput], so
     * they take over from other animations of the wheel.
     */
    public suspend fun animateScrollBy(
        steps: Int,
        animationSpec: AnimationSpec<Float> = DefaultSpring,
        priority: MutatePriority = MutatePriority.Default,
    ) {
        val target = WheelMath.nearest(position) + steps
        animateToPosition(WheelMath.clampPosition(target.toFloat(), itemCount, isLooping), animationSpec, priority)
    }

    /** Animates to the raw [target] position (not wrapped). */
    internal suspend fun animateToPosition(
        target: Float,
        animationSpec: AnimationSpec<Float> = DefaultSpring,
        priority: MutatePriority = MutatePriority.Default,
    ) {
        scroll(priority) {
            val size = itemSizePx
            if (size <= 0f) {
                setPosition(target)
                return@scroll
            }
            var current = position
            animate(current, target, animationSpec = animationSpec) { value, _ ->
                scrollBy((value - current) * size)
                current = value
            }
            // Land exactly on the item, whatever rounding the animation left.
            scrollBy((target - position) * size)
        }
    }

    /** Moves to [index] to match a value set from outside, without reporting the items passed on the way. */
    internal suspend fun syncTo(index: Int) {
        if (itemCount == 0 || index == selectedIndex) return
        isSyncing = true
        try {
            if (itemSizePx <= 0f) scrollToIndex(index) else animateScrollToIndex(index)
        } finally {
            isSyncing = false
        }
    }

    private fun ScrollScope.setPosition(target: Float) {
        val size = itemSizePx
        if (size > 0f) {
            scrollBy((target - position) * size)
        }
        // Before the first layout (or if scrollBy was clamped) write the position directly.
        positionState.floatValue = WheelMath.clampPosition(target, itemCount.coerceAtLeast(1), isLooping || itemCount == 0)
    }

    private fun rawTarget(index: Int): Int =
        if (itemCount == 0) index.coerceAtLeast(0) else WheelMath.closestRawIndex(position, index, itemCount, isLooping)

    public companion object {
        internal val DefaultSpring: AnimationSpec<Float> =
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)

        /** Saves the selected index. */
        public val Saver: Saver<WheelPickerState, Int> = Saver(
            save = { it.selectedIndex },
            restore = { WheelPickerState(it) },
        )
    }
}

/** Remembers a [WheelPickerState] that survives configuration changes and process death. */
@Composable
public fun rememberWheelPickerState(initialIndex: Int = 0): WheelPickerState =
    rememberSaveable(saver = WheelPickerState.Saver) { WheelPickerState(initialIndex) }
