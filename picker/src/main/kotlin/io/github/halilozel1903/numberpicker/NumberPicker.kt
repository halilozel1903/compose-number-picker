package io.github.halilozel1903.numberpicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import io.github.halilozel1903.numberpicker.core.NumberSteps

/**
 * A wheel of numbers from [range] in steps of [step], for example `0..100` by 5. [value] is moved onto the nearest
 * step; [onValueChange] reports every number that reaches the center.
 *
 * ```kotlin
 * var reps by rememberSaveable { mutableIntStateOf(12) }
 * NumberPicker(value = reps, onValueChange = { reps = it }, range = 1..50, unit = "reps")
 * ```
 *
 * @param label the text of each number, for example with a sign or thousands separators.
 * @param unit shown next to the wheel, in line with the center number.
 */
@Composable
public fun NumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    modifier: Modifier = Modifier,
    step: Int = 1,
    loop: Boolean = false,
    enabled: Boolean = true,
    style: WheelPickerStyle = WheelPickerDefaults.style(),
    haptics: PickerHaptics? = rememberPickerHaptics(),
    contentDescription: String? = null,
    labels: WheelPickerLabels = WheelPickerLabels(),
    unit: String? = null,
    label: (Int) -> String = { it.toString() },
) {
    val steps = remember(range, step) { NumberSteps(range, step) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ValueWheel(
            itemCount = steps.count,
            index = steps.indexOf(value),
            onIndexChange = { currentOnValueChange(steps.valueAt(it)) },
            style = style,
            loop = loop,
            enabled = enabled,
            haptics = haptics,
            contentDescription = contentDescription ?: unit,
            labels = labels,
            itemLabel = { label(steps.valueAt(it)) },
        )
        if (unit != null) UnitText(unit, style)
    }
}

@Composable
internal fun UnitText(text: String, style: WheelPickerStyle, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.textStyle.copy(
            color = style.selectedTextColor,
            fontSize = style.textStyle.fontSize.let { if (it.isSpecified) it * 0.75f else it },
        ),
        maxLines = 1,
    )
}
