package io.github.halilozel1903.numberpicker.wearsample

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import io.github.halilozel1903.numberpicker.core.DateFieldOrder
import io.github.halilozel1903.numberpicker.core.PickerDate
import io.github.halilozel1903.numberpicker.core.PickerTime
import io.github.halilozel1903.numberpicker.rememberMonthNames
import io.github.halilozel1903.numberpicker.wear.WearDatePicker
import io.github.halilozel1903.numberpicker.wear.WearNumberPicker
import io.github.halilozel1903.numberpicker.wear.WearPickerDefaults
import io.github.halilozel1903.numberpicker.wear.WearPickerScreen
import io.github.halilozel1903.numberpicker.wear.WearTimePicker

enum class Screen(val title: String) { Number("Laps"), Time("Alarm"), Date("Date") }

@Composable
fun WearSampleApp(startScreen: Screen?) {
    var screen by rememberSaveable { mutableStateOf(startScreen) }
    val current = screen
    if (current == null) {
        Menu(onOpen = { screen = it })
    } else {
        BackHandler { screen = null }
        when (current) {
            Screen.Number -> NumberScreen()
            Screen.Time -> TimeScreen()
            Screen.Date -> DateScreen()
        }
    }
}

@Composable
private fun Menu(onOpen: (Screen) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(WearPickerDefaults.screenPadding()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Text("Wheel Pickers", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        Screen.entries.forEach { screen ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .clickable(role = Role.Button) { onOpen(screen) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(screen.title, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun NumberScreen() {
    var laps by remember { mutableIntStateOf(8) }
    WearPickerScreen(title = "Laps", caption = "Goal: $laps laps") {
        WearNumberPicker(value = laps, onValueChange = { laps = it }, range = 1..40)
    }
}

@Composable
private fun TimeScreen() {
    var alarm by remember { mutableStateOf(PickerTime(7, 30)) }
    WearPickerScreen(title = "Alarm", caption = "Rings at ${alarm.format12()}") {
        WearTimePicker(value = alarm, onValueChange = { alarm = it }, is24Hour = false)
    }
}

@Composable
private fun DateScreen() {
    val months = rememberMonthNames()
    var date by remember { mutableStateOf(PickerDate(2026, 10, 16)) }
    WearPickerScreen(title = "Date", caption = "${date.day} ${months[date.month - 1]} ${date.year}") {
        WearDatePicker(
            value = date,
            onValueChange = { date = it },
            yearRange = 2000..2050,
            order = DateFieldOrder.DayMonthYear,
        )
    }
}
