# compose-number-picker

[![CI](https://github.com/halilozel1903/compose-number-picker/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/compose-number-picker/actions/workflows/ci.yml)
[![JitPack](https://jitpack.io/v/halilozel1903/compose-number-picker.svg)](https://jitpack.io/#halilozel1903/compose-number-picker)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Wear OS](https://img.shields.io/badge/Wear%20OS-rotary%20input-34A853?logo=wearos&logoColor=white)](https://developer.android.com/training/wearables)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

![compose-number-picker](docs/banner.svg)

Wheel pickers for Jetpack Compose on phone and Wear OS: number, time, date and custom wheels with snapping, haptics and rotary input.

- **`WheelPicker`**: a generic wheel for any items. Flings decay and land exactly on an item, items sit on a 3D drum and fade toward the edges, the center item gets a band or lines, and an optional loop wraps the wheel around (59 → 00).
- **Ready-made pickers**: `NumberPicker` (range and step), `TimePicker` (12 or 24 hour, minute steps, seconds), `DatePicker` (day, month and year in the user's order, the day always clamped to the month) and `DurationPicker` (hours, minutes, seconds with units).
- **Haptics**: a clock tick for every item that reaches the center; on Wear OS a lighter segment tick suited to the crown.
- **Accessibility**: each wheel is one TalkBack node that reads its name and selected item, moves with swipe up and down, and has "Next" and "Previous" actions. Arrow keys and D-pads work when the wheel has focus.
- **Wear OS**: rotary crown and bezel input, focus that follows the wheel you touch (the focused band lights up), and layouts that keep the wheels inside a round screen.
- **Pure logic in a JVM module**: index, loop, snapping, 3D geometry, stepped ranges, 12/24 hour conversions, calendar clamping and rotary step math live in `picker-core`, with unit tests.

> This library is about pickers. Countdown timers and interval workouts on Wear OS are in [compose-wear-timer](https://github.com/halilozel1903/compose-wear-timer).

## Screenshots

The sample apps show generic **demo values** (an alarm at 7:30 AM, a date, a weight); nothing comes from real data. CI captures the screenshots on a Pixel 7 emulator and a large round Wear OS emulator.

| Time (phone) | Date (phone) | Number (phone) |
| --- | --- | --- |
| ![Time pickers](docs/screenshots/phone-time.png) | ![Date pickers](docs/screenshots/phone-date.png) | ![Number and duration pickers](docs/screenshots/phone-number.png) |

| Number (Wear OS) | Time (Wear OS) |
| --- | --- |
| ![Number wheel on a watch](docs/screenshots/wear-number.png) | ![Time picker on a watch](docs/screenshots/wear-time.png) |

## Installation

Add JitPack to your repositories in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the module you need:

```kotlin
dependencies {
    // Phone and tablet pickers (includes picker-core)
    implementation("com.github.halilozel1903.compose-number-picker:picker:1.1.0")
    // Wear OS pickers with rotary input (includes picker)
    implementation("com.github.halilozel1903.compose-number-picker:picker-wear:1.1.0")
    // Only the platform independent math, for JVM code and tests
    implementation("com.github.halilozel1903.compose-number-picker:picker-core:1.1.0")
}
```

| Module | Platform | Min SDK | Contents |
| --- | --- | --- | --- |
| `picker-core` | JVM | – | Wheel math, fling projection, 3D geometry, `NumberSteps`, `PickerTime`, `PickerDate`, `DurationParts`, `RotaryAccumulator` |
| `picker` | Android | 24 | `WheelPicker`, `NumberPicker`, `TimePicker`, `DatePicker`, `DurationPicker` (Material 3 defaults) |
| `picker-wear` | Wear OS | 30 | `WearWheelPicker`, `WearNumberPicker`, `WearTimePicker`, `WearDatePicker`, `WearPickerScreen`, rotary input (Wear Material 3 defaults) |

## Usage

### Numbers

```kotlin
var weight by rememberSaveable { mutableIntStateOf(72) }
NumberPicker(value = weight, onValueChange = { weight = it }, range = 30..200, unit = "kg")

// Steps of 5, flat wheel with lines
NumberPicker(
    value = tip,
    onValueChange = { tip = it },
    range = 0..30,
    step = 5,
    style = WheelPickerDefaults.style(
        visibleItemCount = 3,
        curvature = 0f,
        highlight = WheelHighlight.Lines(MaterialTheme.colorScheme.primary),
    ),
)
```

### Time

`PickerTime` is always on the 24 hour clock; the picker shows 12 or 24 hours (the system setting by default).

```kotlin
var alarm by remember { mutableStateOf(PickerTime(7, 30)) }
TimePicker(value = alarm, onValueChange = { alarm = it }, is24Hour = false, minuteStep = 5)
Text("Alarm at ${alarm.format12()}")
```

### Date

Wheels follow the user's date order unless you pass `order`. Turning January 31 to February gives February 28 (or 29), and `onValueChange` receives the clamped date.

```kotlin
var date by remember { mutableStateOf(PickerDate(2026, 10, 16)) }
DatePicker(value = date, onValueChange = { date = it }, yearRange = 1950..2050)
```

### Duration

```kotlin
var rest by remember { mutableStateOf(90.seconds) }
DurationPicker(value = rest, onValueChange = { rest = it }, showHours = false, secondStep = 5)
```

### Any items

```kotlin
val sizes = listOf("XS", "S", "M", "L", "XL")
val state = rememberWheelPickerState(initialIndex = 2)
WheelPicker(items = sizes, state = state, loop = true, contentDescription = "Size")
Text("Size ${sizes[state.selectedIndex]}")

// Your own item content
WheelPicker(itemCount = 12, state = monthState, loop = true) { index ->
    Text(monthNames[index], color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray)
}
```

`WheelPickerState` is a `ScrollableState` in pixels, so you can drive it from code:

```kotlin
scope.launch { state.animateScrollToIndex(5) }  // short way around on a looping wheel
scope.launch { state.animateScrollBy(-1) }      // one item back
```

### Wear OS

The crown turns the focused wheel. `WearNumberPicker` and the first wheel of `WearTimePicker` and `WearDatePicker` take focus when they appear; touching another wheel moves the crown to it.

```kotlin
MaterialTheme { // androidx.wear.compose.material3
    var laps by rememberSaveable { mutableIntStateOf(8) }
    WearPickerScreen(title = "Laps", caption = "Goal: $laps laps") {
        WearNumberPicker(value = laps, onValueChange = { laps = it }, range = 1..40)
    }
}

WearPickerScreen(title = "Alarm") {
    WearTimePicker(value = alarm, onValueChange = { alarm = it }, is24Hour = false)
}
```

Rotary input for your own wheel:

```kotlin
val state = rememberWheelPickerState()
WearWheelPicker(itemCount = 60, state = state, loop = true, requestFocusOnLaunch = true)

// or on a plain WheelPicker
val rotary = rememberRotaryWheelController(state)
WheelPicker(itemCount = 60, state = state, modifier = Modifier.rotaryWheel(rotary))
```

## API

| API | Description |
| --- | --- |
| `WheelPicker(itemCount, state, ...)` / `WheelPicker(items, state, ...)` | Generic wheel: snapping fling, 3D drum, highlight, `loop`, `haptics`, `contentDescription`, custom `itemContent` |
| `rememberWheelPickerState(initialIndex)` | Saveable state: `selectedIndex`, `position`, `isFocused`, `scrollToIndex`, `animateScrollToIndex`, `animateScrollBy` |
| `WheelPickerStyle` / `WheelPickerDefaults.style()` | Visible items (odd), item height, curvature (0 flat to 1 full drum), text styles and colors, highlight, friction |
| `WheelHighlight.Band` / `Lines` / `None` | Center marker; `Modifier.wheelHighlight()` draws one band across a row of wheels |
| `NumberPicker(value, onValueChange, range, step)` | Numbers with steps, optional `unit` and `loop` |
| `TimePicker(value, onValueChange, is24Hour, minuteStep, showSeconds)` | 12/24 hour time, `PickerTime` value |
| `DatePicker(value, onValueChange, yearRange, order, monthNames)` | Day, month, year with day clamping, `PickerDate` value |
| `DurationPicker(value, onValueChange, maxHours, showHours, showSeconds)` | `kotlin.time.Duration` value with unit labels |
| `PickerHaptics`, `rememberPickerHaptics()` | Tick on every new center item; pass `null` to turn it off |
| `WheelPickerLabels`, `TimePickerLabels`, `DatePickerLabels`, `DurationPickerLabels` | Translatable accessibility and unit texts |
| `SyncWheelWithValue(state, index, onIndexChange)` | Binds your own wheel to a value, as the ready-made pickers do |
| `WearWheelPicker`, `WearNumberPicker`, `WearTimePicker`, `WearDatePicker` | Wear OS wheels with rotary input and focus highlight |
| `WearPickerScreen(title, caption)` | Round-screen layout for one picker |
| `rememberRotaryWheelController(state)`, `Modifier.rotaryWheel()` | Crown and bezel input for any wheel |
| `WearPickerDefaults.style()`, `screenPadding()`, `rememberRotaryHaptics()` | Wear OS defaults |
| `WheelMath`, `WheelFling`, `WheelGeometry`, `RotaryAccumulator` | Pure index, snapping, curvature and rotary math (`picker-core`) |
| `NumberSteps`, `PickerTime`, `TimeMath`, `PickerDate`, `DateMath`, `DurationParts` | Pure value types and conversions (`picker-core`) |

The names `TimePicker` and `DatePicker` also exist in Material 3. Import them from `io.github.halilozel1903.numberpicker` (or alias one of them) when a file uses both.

## Samples

- `sample`: a phone gallery with Time, Date, Number and More tabs.
- `sample-wear`: a Wear OS app with number, time and date screens, turned with the crown.

Both open one screen from `adb shell am start -n <package>/.MainActivity --es scene <id>`; `scripts/screenshots.sh phone|wear` uses this to capture the README screenshots.

## Building

```bash
./gradlew :picker-core:test
./gradlew :picker:assembleRelease :picker-wear:assembleRelease :sample:assembleDebug :sample-wear:assembleDebug
```

## Requirements

- Android with `minSdk` 24 or higher for the phone picker, `minSdk` 30 for `picker-wear`
- `compileSdk` 37.2 or higher
- For the pure Kotlin module: any JVM or Android project on Java 17
- To build this repository: JDK 17 or newer and Android SDK 37.2; the Gradle wrapper downloads the rest

## Contributing

Issues and pull requests are welcome. Please run `./gradlew test` before opening a PR.

## License

MIT License. Copyright (c) 2026 Halil Özel. See [LICENSE](LICENSE).
