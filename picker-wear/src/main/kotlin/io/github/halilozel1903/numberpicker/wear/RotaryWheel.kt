package io.github.halilozel1903.numberpicker.wear

import androidx.compose.foundation.MutatePriority
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.numberpicker.WheelPickerState
import io.github.halilozel1903.numberpicker.core.RotaryAccumulator
import io.github.halilozel1903.numberpicker.core.WheelMath
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Moves a [WheelPickerState] with rotary input: every [RotaryAccumulator.pixelsPerStep] of crown or bezel rotation
 * moves one item, and quick turns add up to a target the wheel animates to. Attach it with [rotaryWheel]; the
 * wheel must have focus to receive rotary events.
 */
@Stable
public class RotaryWheelController internal constructor(
    private val state: WheelPickerState,
    private val scope: CoroutineScope,
    private val accumulator: RotaryAccumulator,
) {
    private var target: Int = 0
    private var job: Job? = null

    /** Handles one rotary event; returns true because the wheel always consumes rotary input. */
    public fun onRotaryScroll(deltaPixels: Float, uptimeMillis: Long): Boolean {
        val steps = accumulator.accumulate(deltaPixels, uptimeMillis)
        if (steps == 0 || state.itemCount == 0) return true
        val base = if (job?.isActive == true) target else WheelMath.nearest(state.position)
        val next = if (state.isLooping) base + steps else (base + steps).coerceIn(0, state.itemCount - 1)
        if (next == base && job?.isActive == true) return true
        target = next
        job = scope.launch {
            // User input priority: takes over from a settling or syncing animation of the wheel.
            state.animateScrollBy(next - WheelMath.nearest(state.position), priority = MutatePriority.UserInput)
        }
        return true
    }
}

/**
 * Remembers a [RotaryWheelController] for [state]. One [stepSize] of rotation moves one item; the default suits
 * both high resolution crowns and rotating bezels.
 */
@Composable
public fun rememberRotaryWheelController(
    state: WheelPickerState,
    stepSize: Dp = WearPickerDefaults.RotaryStepSize,
): RotaryWheelController {
    val scope = rememberCoroutineScope()
    val pixels = with(LocalDensity.current) { stepSize.toPx() }
    return remember(state, scope, pixels) {
        RotaryWheelController(state, scope, RotaryAccumulator(pixelsPerStep = pixels))
    }
}

/**
 * Sends rotary scroll events (crown or bezel) to [controller]. Put it on the wheel's modifier: the wheel is
 * focusable and rotary events go to the focused element and its parents.
 */
public fun Modifier.rotaryWheel(controller: RotaryWheelController): Modifier =
    onRotaryScrollEvent { event -> controller.onRotaryScroll(event.verticalScrollPixels, event.uptimeMillis) }

/** The default rotation for one item. */
internal val DefaultRotaryStepSize: Dp = 24.dp
