package io.github.halilozel1903.numberpicker

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.numberpicker.core.DayPeriod
import io.github.halilozel1903.numberpicker.core.NumberSteps
import io.github.halilozel1903.numberpicker.core.PickerFormat
import io.github.halilozel1903.numberpicker.core.PickerTime
import io.github.halilozel1903.numberpicker.core.TimeMath
import java.text.DateFormatSymbols

/** Texts of a [TimePicker], so apps can translate them. AM and PM default to the device locale. */
@Immutable
public data class TimePickerLabels(
    val hour: String = "Hour",
    val minute: String = "Minute",
    val second: String = "Second",
    val period: String = "AM or PM",
    val am: String = DateFormatSymbols.getInstance().amPmStrings[0],
    val pm: String = DateFormatSymbols.getInstance().amPmStrings[1],
)

/** Whether the user chose the 24 hour clock in the system settings. */
@Composable
public fun rememberIs24HourFormat(): Boolean {
    val context = LocalContext.current
    return remember(context) { DateFormat.is24HourFormat(context) }
}

/**
 * A time picker with looping hour and minute wheels (and seconds with [showSeconds]). On the 12 hour clock
 * ([is24Hour] false) the hour wheel runs 12, 1 ... 11 and an AM/PM wheel follows; the value is always on the 24
 * hour clock.
 *
 * ```kotlin
 * var alarm by rememberSaveable(stateSaver = ...) { mutableStateOf(PickerTime(7, 30)) }
 * TimePicker(value = alarm, onValueChange = { alarm = it }, is24Hour = false, minuteStep = 5)
 * ```
 *
 * @param minuteStep minutes between items, for example 5 or 15; the value's minute moves to the nearest step.
 */
@Composable
public fun TimePicker(
    value: PickerTime,
    onValueChange: (PickerTime) -> Unit,
    modifier: Modifier = Modifier,
    is24Hour: Boolean = rememberIs24HourFormat(),
    minuteStep: Int = 1,
    showSeconds: Boolean = false,
    enabled: Boolean = true,
    style: WheelPickerStyle = WheelPickerDefaults.style(),
    haptics: PickerHaptics? = rememberPickerHaptics(),
    labels: TimePickerLabels = TimePickerLabels(),
    wheelLabels: WheelPickerLabels = WheelPickerLabels(),
) {
    val current by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val minutes = remember(minuteStep) { NumberSteps(0..59, minuteStep) }
    val seconds = remember { NumberSteps(0..59) }
    val wheelStyle = style.copy(highlight = WheelHighlight.None)
    Row(
        modifier = modifier.wheelHighlight(style.highlight, style.itemHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (is24Hour) {
            ValueWheel(
                itemCount = 24,
                index = value.hour,
                onIndexChange = { currentOnValueChange(current.copy(hour = it)) },
                style = wheelStyle, loop = true, enabled = enabled, haptics = haptics,
                contentDescription = labels.hour, labels = wheelLabels,
                itemLabel = { PickerFormat.twoDigits(it) },
            )
        } else {
            ValueWheel(
                itemCount = 12,
                index = TimeMath.hour12Index(value.hour),
                onIndexChange = { currentOnValueChange(current.copy(hour = TimeMath.hourAt(it, current.period))) },
                style = wheelStyle, loop = true, enabled = enabled, haptics = haptics,
                contentDescription = labels.hour, labels = wheelLabels,
                itemLabel = { TimeMath.hour12Labels[it].toString() },
            )
        }
        Separator(":", wheelStyle)
        ValueWheel(
            itemCount = minutes.count,
            index = minutes.indexOf(value.minute),
            onIndexChange = { currentOnValueChange(current.copy(minute = minutes.valueAt(it))) },
            style = wheelStyle, loop = true, enabled = enabled, haptics = haptics,
            contentDescription = labels.minute, labels = wheelLabels,
            itemLabel = { PickerFormat.twoDigits(minutes.valueAt(it)) },
        )
        if (showSeconds) {
            Separator(":", wheelStyle)
            ValueWheel(
                itemCount = seconds.count,
                index = value.second,
                onIndexChange = { currentOnValueChange(current.copy(second = it)) },
                style = wheelStyle, loop = true, enabled = enabled, haptics = haptics,
                contentDescription = labels.second, labels = wheelLabels,
                itemLabel = { PickerFormat.twoDigits(it) },
            )
        }
        if (!is24Hour) {
            val periods = listOf(labels.am, labels.pm)
            ValueWheel(
                itemCount = 2,
                index = value.period.ordinal,
                onIndexChange = { currentOnValueChange(TimeMath.withPeriod(current, DayPeriod.entries[it])) },
                style = wheelStyle, loop = false, enabled = enabled, haptics = haptics,
                contentDescription = labels.period, labels = wheelLabels,
                itemLabel = { periods[it] },
            )
        }
    }
}

@Composable
internal fun Separator(text: String, style: WheelPickerStyle) {
    BasicText(
        text = text,
        modifier = Modifier.clearAndSetSemantics { },
        style = style.selectedTextStyle.copy(color = style.selectedTextColor),
    )
}
