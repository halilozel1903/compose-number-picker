package io.github.halilozel1903.numberpicker.wear

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.MaterialTheme
import io.github.halilozel1903.numberpicker.PickerHaptics
import io.github.halilozel1903.numberpicker.WheelHighlight
import io.github.halilozel1903.numberpicker.WheelPickerStyle

/** Defaults for the Wear OS pickers, from the Wear Material 3 theme. */
public object WearPickerDefaults {

    /** Rotation for one item of rotary input. */
    public val RotaryStepSize: Dp = DefaultRotaryStepSize

    /**
     * A wheel style for a watch: three items, large digits and a band in the theme's container color. The band of
     * the focused wheel (the one the crown turns) uses [focusedHighlight].
     */
    @Composable
    public fun style(
        visibleItemCount: Int = 3,
        itemHeight: Dp = 42.dp,
        curvature: Float = 0.7f,
        textStyle: TextStyle = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
        selectedTextStyle: TextStyle = textStyle.copy(fontSize = 30.sp, fontWeight = FontWeight.SemiBold),
        textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedTextColor: Color = MaterialTheme.colorScheme.onSurface,
        highlight: WheelHighlight = WheelHighlight.Band(MaterialTheme.colorScheme.surfaceContainer, cornerRadius = 21.dp),
        minWidth: Dp = 52.dp,
    ): WheelPickerStyle = WheelPickerStyle(
        textStyle = textStyle,
        selectedTextStyle = selectedTextStyle,
        textColor = textColor,
        selectedTextColor = selectedTextColor,
        highlight = highlight,
        visibleItemCount = visibleItemCount,
        itemHeight = itemHeight,
        curvature = curvature,
        minItemAlpha = 0.35f,
        minWidth = minWidth,
    )

    /** The band of the focused wheel. */
    @Composable
    public fun focusedHighlight(): WheelHighlight =
        WheelHighlight.Band(MaterialTheme.colorScheme.primaryContainer, cornerRadius = 21.dp)

    /** The text color of the focused wheel's center item. */
    @Composable
    public fun focusedTextColor(): Color = MaterialTheme.colorScheme.onPrimaryContainer

    /**
     * Padding that keeps content inside the visible circle of a round screen: about 5 % of the width at the sides
     * and 10 % of the height at the top and bottom. Square screens get a small even margin.
     */
    @Composable
    public fun screenPadding(): PaddingValues {
        val configuration = LocalConfiguration.current
        return if (configuration.isScreenRound) {
            PaddingValues(
                horizontal = (configuration.screenWidthDp * 0.052f).dp,
                vertical = (configuration.screenHeightDp * 0.1f).dp,
            )
        } else {
            PaddingValues(8.dp)
        }
    }
}

/**
 * Haptics made for rotary input: the system's rotary scroll tick on Wear OS 5 (API 34) and newer, the clock tick
 * before. Through the view, so they follow the watch's touch feedback setting.
 */
@Composable
public fun rememberRotaryHaptics(): PickerHaptics {
    val view = LocalView.current
    return remember(view) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.ROTARY_SCROLL_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        PickerHaptics { view.performHapticFeedback(constant) }
    }
}
