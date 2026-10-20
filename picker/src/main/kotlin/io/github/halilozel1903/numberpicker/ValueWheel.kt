package io.github.halilozel1903.numberpicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first

/**
 * Keeps [state] and a value from outside in step: items the user scrolls to are reported through [onIndexChange],
 * and when the value changes from outside the wheel animates to [index] (once it is not moving).
 */
@Composable
public fun SyncWheelWithValue(state: WheelPickerState, index: Int, onIndexChange: (Int) -> Unit) {
    val currentOnChange by rememberUpdatedState(onIndexChange)
    LaunchedEffect(state) {
        snapshotFlow { state.selectedIndex }.drop(1).collect { selected ->
            if (!state.isSyncing) currentOnChange(selected)
        }
    }
    LaunchedEffect(state, index) {
        snapshotFlow { state.isScrollInProgress }.first { !it }
        if (state.selectedIndex != index) state.syncTo(index)
    }
}

/** A wheel bound to a value: its own state, kept in step with [index]. */
@Composable
internal fun ValueWheel(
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
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
    state: WheelPickerState = rememberWheelPickerState(index),
) {
    WheelPicker(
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
        itemLabel = itemLabel,
    )
    SyncWheelWithValue(state, index, onIndexChange)
}
