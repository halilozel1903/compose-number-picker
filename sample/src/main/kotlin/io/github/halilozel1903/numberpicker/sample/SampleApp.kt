package io.github.halilozel1903.numberpicker.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.numberpicker.DatePicker
import io.github.halilozel1903.numberpicker.DurationPicker
import io.github.halilozel1903.numberpicker.NumberPicker
import io.github.halilozel1903.numberpicker.TimePicker
import io.github.halilozel1903.numberpicker.WheelHighlight
import io.github.halilozel1903.numberpicker.WheelPicker
import io.github.halilozel1903.numberpicker.WheelPickerDefaults
import io.github.halilozel1903.numberpicker.core.DateFieldOrder
import io.github.halilozel1903.numberpicker.core.DateMath
import io.github.halilozel1903.numberpicker.core.DurationParts
import io.github.halilozel1903.numberpicker.core.PickerDate
import io.github.halilozel1903.numberpicker.core.PickerTime
import io.github.halilozel1903.numberpicker.rememberMonthNames
import io.github.halilozel1903.numberpicker.rememberWheelPickerState
import kotlin.time.Duration.Companion.seconds

enum class SampleTab(val title: String) { Time("Time"), Date("Date"), Number("Number"), More("More") }

@Composable
fun SampleApp(initialTab: SampleTab) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text("Wheel Pickers", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "compose-number-picker sample · demo values",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TabSwitcher(tab, onSelect = { tab = it })
        when (tab) {
            SampleTab.Time -> TimeTab()
            SampleTab.Date -> DateTab()
            SampleTab.Number -> NumberTab()
            SampleTab.More -> MoreTab()
        }
    }
}

@Composable
private fun TabSwitcher(selected: SampleTab, onSelect: (SampleTab) -> Unit) {
    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SampleTab.entries.forEach { tab ->
                val isSelected = tab == selected
                Surface(
                    onClick = { onSelect(tab) },
                    modifier = Modifier.weight(1f).semantics {
                        role = Role.Tab
                        this.selected = isSelected
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Text(
                        tab.title,
                        modifier = Modifier.padding(vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerCard(title: String, caption: String, summary: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 1.dp,
    ) {
        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.fillMaxWidth()) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, content = content)
            Text(summary, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun TimeTab() {
    var alarm by remember { mutableStateOf(PickerTime(7, 30)) }
    PickerCard("Wake-up alarm", "12-hour clock, 5 minute steps", "Alarm at ${alarm.format12()}") {
        TimePicker(value = alarm, onValueChange = { alarm = it }, is24Hour = false, minuteStep = 5)
    }
    var departure by remember { mutableStateOf(PickerTime(18, 45, 0)) }
    PickerCard("Departure", "24-hour clock with seconds", "Leaves at ${departure.format24(withSeconds = true)}") {
        TimePicker(
            value = departure,
            onValueChange = { departure = it },
            is24Hour = true,
            showSeconds = true,
            style = WheelPickerDefaults.style(visibleItemCount = 3),
        )
    }
}

@Composable
private fun DateTab() {
    val months = rememberMonthNames()
    var date by remember { mutableStateOf(PickerDate(2026, 10, 16)) }
    PickerCard("Pick a date", "Day and month loop, years 1950 to 2050", "${date.day} ${months[date.month - 1]} ${date.year}") {
        DatePicker(
            value = date,
            onValueChange = { date = it },
            yearRange = 1950..2050,
            order = DateFieldOrder.DayMonthYear,
        )
    }
    var leap by remember { mutableStateOf(PickerDate(2028, 2, 29)) }
    val leapNote = if (DateMath.isLeapYear(leap.year)) "leap year" else "not a leap year"
    PickerCard(
        "Day clamping",
        "The day wheel follows the month: Jan 31 → Feb 28 or 29",
        "${months[leap.month - 1]} ${leap.day}, ${leap.year} · ${DateMath.daysInMonth(leap.year, leap.month)} days, $leapNote",
    ) {
        DatePicker(
            value = leap,
            onValueChange = { leap = it },
            yearRange = 2020..2035,
            order = DateFieldOrder.MonthDayYear,
            style = WheelPickerDefaults.style(visibleItemCount = 3),
        )
    }
}

@Composable
private fun NumberTab() {
    var weight by remember { mutableIntStateOf(72) }
    PickerCard("Body weight", "30 to 200, curved wheel", "$weight kg") {
        NumberPicker(value = weight, onValueChange = { weight = it }, range = 30..200, unit = "kg")
    }
    var tip by remember { mutableIntStateOf(15) }
    PickerCard("Tip", "Steps of 5, flat wheel with lines", "$tip % tip") {
        NumberPicker(
            value = tip,
            onValueChange = { tip = it },
            range = 0..30,
            step = 5,
            unit = "%",
            style = WheelPickerDefaults.style(
                visibleItemCount = 3,
                curvature = 0f,
                highlight = WheelHighlight.Lines(MaterialTheme.colorScheme.primary, thickness = 2.dp),
            ),
        )
    }
    var rest by remember { mutableStateOf(90.seconds) }
    PickerCard("Rest timer", "Duration picker, minutes and seconds", "Rest ${DurationParts.fromSeconds(rest.inWholeSeconds).format()}") {
        DurationPicker(
            value = rest,
            onValueChange = { rest = it },
            showHours = false,
            secondStep = 5,
            style = WheelPickerDefaults.style(visibleItemCount = 3),
        )
    }
}

@Composable
private fun MoreTab() {
    var timer by remember { mutableStateOf(3725.seconds) }
    PickerCard("Countdown", "Hours, minutes and seconds", DurationParts.fromSeconds(timer.inWholeSeconds).format()) {
        DurationPicker(value = timer, onValueChange = { timer = it })
    }
    val sizes = listOf("XS", "S", "M", "L", "XL", "XXL")
    val sizeState = rememberWheelPickerState(initialIndex = 2)
    PickerCard("Any items", "WheelPicker with a list of strings", "Size ${sizes[sizeState.selectedIndex]}") {
        WheelPicker(items = sizes, state = sizeState, contentDescription = "Size")
    }
}
