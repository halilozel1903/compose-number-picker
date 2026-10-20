package io.github.halilozel1903.numberpicker

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.numberpicker.core.DateField
import io.github.halilozel1903.numberpicker.core.DateFieldOrder
import io.github.halilozel1903.numberpicker.core.DateMath
import io.github.halilozel1903.numberpicker.core.NumberSteps
import io.github.halilozel1903.numberpicker.core.PickerDate
import java.text.DateFormatSymbols

/** Texts of a [DatePicker], so apps can translate them. */
@Immutable
public data class DatePickerLabels(
    val day: String = "Day",
    val month: String = "Month",
    val year: String = "Year",
)

/** The order of day, month and year in the user's date format. */
@Composable
public fun rememberDateFieldOrder(): DateFieldOrder {
    val context = LocalContext.current
    return remember(context) { DateFieldOrder.fromPattern(DateFormat.getDateFormatOrder(context)) }
}

/** The short month names of the current locale, January first. */
@Composable
public fun rememberMonthNames(): List<String> {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) { DateFormatSymbols.getInstance(locale).shortMonths.take(12) }
}

/**
 * A date picker with day, month and year wheels in the user's order. Day and month loop; the year stops at the
 * ends of [yearRange]. The day wheel always has as many days as the month: turning from January 31 to February
 * moves the day to 28 (or 29), and [onValueChange] gets the clamped date.
 *
 * ```kotlin
 * var date by remember { mutableStateOf(PickerDate(2026, 10, 16)) }
 * DatePicker(value = date, onValueChange = { date = it }, yearRange = 1950..2050)
 * ```
 */
@Composable
public fun DatePicker(
    value: PickerDate,
    onValueChange: (PickerDate) -> Unit,
    modifier: Modifier = Modifier,
    yearRange: IntRange = 1900..2100,
    order: DateFieldOrder = rememberDateFieldOrder(),
    monthNames: List<String> = rememberMonthNames(),
    enabled: Boolean = true,
    style: WheelPickerStyle = WheelPickerDefaults.style(),
    haptics: PickerHaptics? = rememberPickerHaptics(),
    labels: DatePickerLabels = DatePickerLabels(),
    wheelLabels: WheelPickerLabels = WheelPickerLabels(),
) {
    require(monthNames.size == 12) { "monthNames must have 12 names" }
    val current by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val years = remember(yearRange) { NumberSteps(yearRange) }
    val wheelStyle = style.copy(highlight = WheelHighlight.None)
    Row(
        modifier = modifier.wheelHighlight(style.highlight, style.itemHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        order.fields.forEach { field ->
            key(field) {
                when (field) {
                    DateField.Day -> ValueWheel(
                        itemCount = DateMath.daysInMonth(value.year, value.month),
                        index = value.day - 1,
                        onIndexChange = { currentOnValueChange(current.withDay(it + 1)) },
                        style = wheelStyle, loop = true, enabled = enabled, haptics = haptics,
                        contentDescription = labels.day, labels = wheelLabels,
                        itemLabel = { (it + 1).toString() },
                    )
                    DateField.Month -> ValueWheel(
                        itemCount = 12,
                        index = value.month - 1,
                        onIndexChange = { currentOnValueChange(current.withMonth(it + 1)) },
                        style = wheelStyle.copy(minWidth = 72.dp), loop = true, enabled = enabled, haptics = haptics,
                        contentDescription = labels.month, labels = wheelLabels,
                        itemLabel = { monthNames[it] },
                    )
                    DateField.Year -> ValueWheel(
                        itemCount = years.count,
                        index = years.indexOf(value.year),
                        onIndexChange = { currentOnValueChange(current.withYear(years.valueAt(it))) },
                        style = wheelStyle.copy(minWidth = 72.dp), loop = false, enabled = enabled, haptics = haptics,
                        contentDescription = labels.year, labels = wheelLabels,
                        itemLabel = { years.valueAt(it).toString() },
                    )
                }
            }
        }
    }
}
