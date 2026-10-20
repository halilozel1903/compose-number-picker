package io.github.halilozel1903.numberpicker.wear

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import io.github.halilozel1903.numberpicker.DatePickerLabels
import io.github.halilozel1903.numberpicker.PickerHaptics
import io.github.halilozel1903.numberpicker.TimePickerLabels
import io.github.halilozel1903.numberpicker.WheelPickerLabels
import io.github.halilozel1903.numberpicker.WheelPickerStyle
import io.github.halilozel1903.numberpicker.core.DateField
import io.github.halilozel1903.numberpicker.core.DateFieldOrder
import io.github.halilozel1903.numberpicker.core.DateMath
import io.github.halilozel1903.numberpicker.core.DayPeriod
import io.github.halilozel1903.numberpicker.core.NumberSteps
import io.github.halilozel1903.numberpicker.core.PickerDate
import io.github.halilozel1903.numberpicker.core.PickerFormat
import io.github.halilozel1903.numberpicker.core.PickerTime
import io.github.halilozel1903.numberpicker.core.TimeMath
import io.github.halilozel1903.numberpicker.rememberDateFieldOrder
import io.github.halilozel1903.numberpicker.rememberIs24HourFormat
import io.github.halilozel1903.numberpicker.rememberMonthNames

/**
 * A full screen layout for a round watch: [title] at the top, the wheels in the middle and [caption] under them,
 * all kept inside the visible circle.
 */
@Composable
public fun WearPickerScreen(
    modifier: Modifier = Modifier,
    title: String? = null,
    caption: String? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(WearPickerDefaults.screenPadding()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (title != null) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
        }
        Box(contentAlignment = Alignment.Center) { content() }
        if (caption != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/**
 * A number wheel for Wear OS, turned with the crown. It takes focus when it appears, so the crown works at once.
 *
 * ```kotlin
 * var laps by rememberSaveable { mutableIntStateOf(8) }
 * WearPickerScreen(title = "Laps") {
 *     WearNumberPicker(value = laps, onValueChange = { laps = it }, range = 1..40)
 * }
 * ```
 */
@Composable
public fun WearNumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    modifier: Modifier = Modifier,
    step: Int = 1,
    loop: Boolean = false,
    enabled: Boolean = true,
    unit: String? = null,
    style: WheelPickerStyle = WearPickerDefaults.style(),
    haptics: PickerHaptics? = rememberRotaryHaptics(),
    contentDescription: String? = null,
    labels: WheelPickerLabels = WheelPickerLabels(),
    focusRequester: FocusRequester = remember { FocusRequester() },
    label: (Int) -> String = { it.toString() },
) {
    val steps = remember(range, step) { NumberSteps(range, step) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        WearValueWheel(
            itemCount = steps.count,
            index = steps.indexOf(value),
            onIndexChange = { currentOnValueChange(steps.valueAt(it)) },
            style = style.copy(minWidth = 88.dp),
            loop = loop,
            enabled = enabled,
            haptics = haptics,
            contentDescription = contentDescription ?: unit,
            labels = labels,
            itemLabel = { label(steps.valueAt(it)) },
            focusRequester = focusRequester,
            requestFocusOnLaunch = true,
        )
        if (unit != null) {
            Text(
                text = unit,
                modifier = Modifier.clearAndSetSemantics { },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

/**
 * A time picker for Wear OS: hour and minute wheels (and AM/PM on the 12 hour clock). The hour wheel takes the
 * crown first; touching another wheel moves the crown to it, and the focused wheel's band lights up.
 */
@Composable
public fun WearTimePicker(
    value: PickerTime,
    onValueChange: (PickerTime) -> Unit,
    modifier: Modifier = Modifier,
    is24Hour: Boolean = rememberIs24HourFormat(),
    minuteStep: Int = 1,
    enabled: Boolean = true,
    style: WheelPickerStyle = WearPickerDefaults.style(),
    haptics: PickerHaptics? = rememberRotaryHaptics(),
    labels: TimePickerLabels = TimePickerLabels(),
    wheelLabels: WheelPickerLabels = WheelPickerLabels(),
) {
    val current by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val minutes = remember(minuteStep) { NumberSteps(0..59, minuteStep) }
    val hourFocus = remember { FocusRequester() }
    val minuteFocus = remember { FocusRequester() }
    val periodFocus = remember { FocusRequester() }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        WearValueWheel(
            itemCount = if (is24Hour) 24 else 12,
            index = if (is24Hour) value.hour else TimeMath.hour12Index(value.hour),
            onIndexChange = {
                currentOnValueChange(current.copy(hour = if (is24Hour) it else TimeMath.hourAt(it, current.period)))
            },
            style = style, loop = true, enabled = enabled, haptics = haptics,
            contentDescription = labels.hour, labels = wheelLabels,
            itemLabel = { if (is24Hour) PickerFormat.twoDigits(it) else TimeMath.hour12Labels[it].toString() },
            focusRequester = hourFocus, requestFocusOnLaunch = true,
        )
        Text(
            text = ":",
            modifier = Modifier.clearAndSetSemantics { },
            color = MaterialTheme.colorScheme.onSurface,
            style = style.selectedTextStyle,
        )
        WearValueWheel(
            itemCount = minutes.count,
            index = minutes.indexOf(value.minute),
            onIndexChange = { currentOnValueChange(current.copy(minute = minutes.valueAt(it))) },
            style = style, loop = true, enabled = enabled, haptics = haptics,
            contentDescription = labels.minute, labels = wheelLabels,
            itemLabel = { PickerFormat.twoDigits(minutes.valueAt(it)) },
            focusRequester = minuteFocus, requestFocusOnLaunch = false,
        )
        if (!is24Hour) {
            val periods = listOf(labels.am, labels.pm)
            WearValueWheel(
                itemCount = 2,
                index = value.period.ordinal,
                onIndexChange = { currentOnValueChange(TimeMath.withPeriod(current, DayPeriod.entries[it])) },
                style = style.copy(
                    textStyle = style.textStyle.copy(fontSize = style.textStyle.fontSize.scaled(0.7f)),
                    selectedTextStyle = style.selectedTextStyle.copy(fontSize = style.selectedTextStyle.fontSize.scaled(0.7f)),
                    minWidth = 48.dp,
                ),
                loop = false, enabled = enabled, haptics = haptics,
                contentDescription = labels.period, labels = wheelLabels,
                itemLabel = { periods[it] },
                focusRequester = periodFocus, requestFocusOnLaunch = false,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

/**
 * A date picker for Wear OS with day, month and year wheels in the user's order. The day wheel follows the month's
 * length (January 31 → February 28). The first wheel takes the crown; touch another to move the crown there.
 */
@Composable
public fun WearDatePicker(
    value: PickerDate,
    onValueChange: (PickerDate) -> Unit,
    modifier: Modifier = Modifier,
    yearRange: IntRange = 1900..2100,
    order: DateFieldOrder = rememberDateFieldOrder(),
    monthNames: List<String> = rememberMonthNames(),
    enabled: Boolean = true,
    style: WheelPickerStyle = WearPickerDefaults.style(),
    haptics: PickerHaptics? = rememberRotaryHaptics(),
    labels: DatePickerLabels = DatePickerLabels(),
    wheelLabels: WheelPickerLabels = WheelPickerLabels(),
) {
    require(monthNames.size == 12) { "monthNames must have 12 names" }
    val current by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val years = remember(yearRange) { NumberSteps(yearRange) }
    val small = style.copy(
        textStyle = style.textStyle.copy(fontSize = style.textStyle.fontSize.scaled(0.75f)),
        selectedTextStyle = style.selectedTextStyle.copy(fontSize = style.selectedTextStyle.fontSize.scaled(0.75f)),
        minWidth = 44.dp,
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        order.fields.forEachIndexed { position, field ->
            key(field) {
                val focus = remember { FocusRequester() }
                when (field) {
                    DateField.Day -> WearValueWheel(
                        itemCount = DateMath.daysInMonth(value.year, value.month),
                        index = value.day - 1,
                        onIndexChange = { currentOnValueChange(current.withDay(it + 1)) },
                        style = small, loop = true, enabled = enabled, haptics = haptics,
                        contentDescription = labels.day, labels = wheelLabels,
                        itemLabel = { (it + 1).toString() },
                        focusRequester = focus, requestFocusOnLaunch = position == 0,
                    )
                    DateField.Month -> WearValueWheel(
                        itemCount = 12,
                        index = value.month - 1,
                        onIndexChange = { currentOnValueChange(current.withMonth(it + 1)) },
                        style = small.copy(minWidth = 56.dp), loop = true, enabled = enabled, haptics = haptics,
                        contentDescription = labels.month, labels = wheelLabels,
                        itemLabel = { monthNames[it] },
                        focusRequester = focus, requestFocusOnLaunch = position == 0,
                    )
                    DateField.Year -> WearValueWheel(
                        itemCount = years.count,
                        index = years.indexOf(value.year),
                        onIndexChange = { currentOnValueChange(current.withYear(years.valueAt(it))) },
                        style = small.copy(minWidth = 60.dp), loop = false, enabled = enabled, haptics = haptics,
                        contentDescription = labels.year, labels = wheelLabels,
                        itemLabel = { years.valueAt(it).toString() },
                        focusRequester = focus, requestFocusOnLaunch = position == 0,
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.unit.TextUnit.scaled(factor: Float): androidx.compose.ui.unit.TextUnit =
    if (isSpecified) this * factor else this
