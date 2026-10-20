package io.github.halilozel1903.numberpicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.numberpicker.core.DurationParts
import io.github.halilozel1903.numberpicker.core.NumberSteps
import io.github.halilozel1903.numberpicker.core.PickerFormat
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Unit texts and descriptions of a [DurationPicker], so apps can translate them. */
@Immutable
public data class DurationPickerLabels(
    val hoursUnit: String = "h",
    val minutesUnit: String = "min",
    val secondsUnit: String = "s",
    val hours: String = "Hours",
    val minutes: String = "Minutes",
    val seconds: String = "Seconds",
)

/**
 * A duration picker with hour, minute and second wheels, each followed by its unit. Minutes and seconds loop;
 * hours run from 0 to [maxHours]. The value is clamped to what the wheels can show and has whole seconds.
 *
 * ```kotlin
 * var rest by remember { mutableStateOf(90.seconds) }
 * DurationPicker(value = rest, onValueChange = { rest = it }, showHours = false)
 * ```
 */
@Composable
public fun DurationPicker(
    value: Duration,
    onValueChange: (Duration) -> Unit,
    modifier: Modifier = Modifier,
    maxHours: Int = 23,
    showHours: Boolean = true,
    showSeconds: Boolean = true,
    minuteStep: Int = 1,
    secondStep: Int = 1,
    enabled: Boolean = true,
    style: WheelPickerStyle = WheelPickerDefaults.style(),
    haptics: PickerHaptics? = rememberPickerHaptics(),
    labels: DurationPickerLabels = DurationPickerLabels(),
    wheelLabels: WheelPickerLabels = WheelPickerLabels(),
) {
    require(maxHours >= 0) { "maxHours must not be negative" }
    val hoursLimit = if (showHours) maxHours else 0
    val parts = DurationParts.fromSeconds(value.inWholeSeconds, hoursLimit)
    val currentParts by rememberUpdatedState(parts)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val minutes = remember(minuteStep) { NumberSteps(0..59, minuteStep) }
    val seconds = remember(secondStep) { NumberSteps(0..59, secondStep) }
    val wheelStyle = style.copy(highlight = WheelHighlight.None)
    val emit: (DurationParts) -> Unit = { currentOnValueChange(it.totalSeconds.seconds) }
    Row(
        modifier = modifier.wheelHighlight(style.highlight, style.itemHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showHours) {
            ValueWheel(
                itemCount = hoursLimit + 1,
                index = parts.hours,
                onIndexChange = { emit(currentParts.copy(hours = it)) },
                style = wheelStyle, loop = false, enabled = enabled, haptics = haptics,
                contentDescription = labels.hours, labels = wheelLabels,
                itemLabel = { it.toString() },
            )
            UnitText(labels.hoursUnit, wheelStyle)
        }
        ValueWheel(
            itemCount = minutes.count,
            index = minutes.indexOf(parts.minutes),
            onIndexChange = { emit(currentParts.copy(minutes = minutes.valueAt(it))) },
            style = wheelStyle, loop = true, enabled = enabled, haptics = haptics,
            contentDescription = labels.minutes, labels = wheelLabels,
            itemLabel = { PickerFormat.twoDigits(minutes.valueAt(it)) },
        )
        UnitText(labels.minutesUnit, wheelStyle)
        if (showSeconds) {
            ValueWheel(
                itemCount = seconds.count,
                index = seconds.indexOf(parts.seconds),
                onIndexChange = { emit(currentParts.copy(seconds = seconds.valueAt(it))) },
                style = wheelStyle, loop = true, enabled = enabled, haptics = haptics,
                contentDescription = labels.seconds, labels = wheelLabels,
                itemLabel = { PickerFormat.twoDigits(seconds.valueAt(it)) },
            )
            UnitText(labels.secondsUnit, wheelStyle)
        }
    }
}
