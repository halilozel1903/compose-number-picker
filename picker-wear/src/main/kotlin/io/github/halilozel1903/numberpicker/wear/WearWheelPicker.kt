package io.github.halilozel1903.numberpicker.wear

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import io.github.halilozel1903.numberpicker.PickerHaptics
import io.github.halilozel1903.numberpicker.SyncWheelWithValue
import io.github.halilozel1903.numberpicker.WheelItemScope
import io.github.halilozel1903.numberpicker.WheelHighlight
import io.github.halilozel1903.numberpicker.WheelItemText
import io.github.halilozel1903.numberpicker.WheelPicker
import io.github.halilozel1903.numberpicker.WheelPickerLabels
import io.github.halilozel1903.numberpicker.WheelPickerState
import io.github.halilozel1903.numberpicker.WheelPickerStyle
import io.github.halilozel1903.numberpicker.rememberWheelPickerState

/**
 * A [WheelPicker] for Wear OS: the crown or rotating bezel turns it while it has focus, touching it gives it focus,
 * and the focused wheel's band switches to the [focusedHighlight] so it is clear which wheel the crown moves.
 *
 * Rotary events only reach a focused element. Pass [requestFocusOnLaunch] for the wheel that should take the crown
 * when the screen opens, or call [FocusRequester.requestFocus] on [focusRequester] yourself.
 */
@Composable
public fun WearWheelPicker(
    itemCount: Int,
    state: WheelPickerState,
    modifier: Modifier = Modifier,
    style: WheelPickerStyle = WearPickerDefaults.style(),
    focusedHighlight: WheelHighlight = WearPickerDefaults.focusedHighlight(),
    loop: Boolean = false,
    enabled: Boolean = true,
    haptics: PickerHaptics? = rememberRotaryHaptics(),
    contentDescription: String? = null,
    labels: WheelPickerLabels = WheelPickerLabels(),
    focusRequester: FocusRequester = remember { FocusRequester() },
    requestFocusOnLaunch: Boolean = false,
    itemLabel: (index: Int) -> String = { it.toString() },
    itemContent: @Composable WheelItemScope.(index: Int) -> Unit = { index -> WheelItemText(itemLabel(index)) },
) {
    val controller = rememberRotaryWheelController(state)
    val focused = state.isFocused
    WheelPicker(
        itemCount = itemCount,
        state = state,
        modifier = modifier.rotaryWheel(controller),
        style = if (focused) style.copy(highlight = focusedHighlight, selectedTextColor = WearPickerDefaults.focusedTextColor()) else style,
        loop = loop,
        enabled = enabled,
        haptics = haptics,
        contentDescription = contentDescription,
        labels = labels,
        focusRequester = focusRequester,
        itemLabel = itemLabel,
        itemContent = itemContent,
    )
    if (requestFocusOnLaunch) {
        LaunchedEffect(focusRequester) { focusRequester.requestFocusSafely() }
    }
}

/** A [WearWheelPicker] bound to a value through its index, with its own state. */
@Composable
internal fun WearValueWheel(
    itemCount: Int,
    index: Int,
    onIndexChange: (Int) -> Unit,
    style: WheelPickerStyle,
    loop: Boolean,
    enabled: Boolean,
    haptics: PickerHaptics?,
    contentDescription: String?,
    labels: WheelPickerLabels,
    itemLabel: (Int) -> String,
    focusRequester: FocusRequester,
    requestFocusOnLaunch: Boolean,
    modifier: Modifier = Modifier,
) {
    val state = rememberWheelPickerState(index)
    WearWheelPicker(
        itemCount = itemCount,
        state = state,
        modifier = modifier,
        style = style,
        loop = loop,
        enabled = enabled,
        haptics = haptics,
        contentDescription = contentDescription,
        labels = labels,
        focusRequester = focusRequester,
        requestFocusOnLaunch = requestFocusOnLaunch,
        itemLabel = itemLabel,
    )
    SyncWheelWithValue(state, index, onIndexChange)
}

internal fun FocusRequester.requestFocusSafely() {
    try {
        requestFocus()
    } catch (_: IllegalStateException) {
        // Not attached yet; nothing to focus.
    }
}
