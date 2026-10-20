package io.github.halilozel1903.numberpicker

import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/** Plays the tick a wheel makes when a new item reaches the center. */
public fun interface PickerHaptics {
    public fun tick()
}

/**
 * The classic clock tick of Android's time pickers, through the view so it follows the system's touch feedback
 * setting.
 */
@Composable
public fun rememberPickerHaptics(): PickerHaptics {
    val view = LocalView.current
    return remember(view) { PickerHaptics { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) } }
}
