package io.github.halilozel1903.numberpicker

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How the item in the center of a wheel is marked. */
@Immutable
public sealed interface WheelHighlight {

    /** A filled, rounded band behind the center item. */
    @Immutable
    public data class Band(
        val color: Color,
        val cornerRadius: Dp = 12.dp,
        val horizontalInset: Dp = 0.dp,
    ) : WheelHighlight

    /** Two thin lines above and below the center item. */
    @Immutable
    public data class Lines(
        val color: Color,
        val thickness: Dp = 1.dp,
        val horizontalInset: Dp = 8.dp,
    ) : WheelHighlight

    /** No mark; for example when a row of wheels shares one highlight drawn with [wheelHighlight]. */
    public data object None : WheelHighlight
}

/**
 * The look of a wheel.
 *
 * @param visibleItemCount items shown at once; odd, so one sits in the center.
 * @param itemHeight the height of one item; the wheel is `visibleItemCount * itemHeight` tall.
 * @param curvature 0 for a flat list, 1 for a drum that just fills the wheel.
 * @param minItemAlpha the opacity of items at the edge.
 * @param frictionMultiplier higher values make flings travel less far.
 */
@Immutable
public data class WheelPickerStyle(
    val textStyle: TextStyle,
    val selectedTextStyle: TextStyle,
    val textColor: Color,
    val selectedTextColor: Color,
    val highlight: WheelHighlight,
    val visibleItemCount: Int = 5,
    val itemHeight: Dp = 44.dp,
    val curvature: Float = 0.8f,
    val minItemAlpha: Float = 0.3f,
    val minWidth: Dp = 48.dp,
    val frictionMultiplier: Float = 1.2f,
) {
    init {
        require(visibleItemCount >= 1 && visibleItemCount % 2 == 1) { "visibleItemCount must be odd and positive" }
        require(curvature in 0f..1f) { "curvature must be in 0..1" }
        require(frictionMultiplier > 0f) { "frictionMultiplier must be positive" }
    }

    /** The height of the whole wheel. */
    val height: Dp get() = itemHeight * visibleItemCount
}

/** Defaults for [WheelPicker] and the pickers built on it, taken from the Material 3 theme. */
public object WheelPickerDefaults {

    /** A style from the Material 3 color scheme and type scale. */
    @Composable
    public fun style(
        visibleItemCount: Int = 5,
        itemHeight: Dp = 44.dp,
        curvature: Float = 0.8f,
        textStyle: TextStyle = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
        selectedTextStyle: TextStyle = textStyle.copy(fontWeight = FontWeight.SemiBold),
        textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedTextColor: Color = MaterialTheme.colorScheme.onSurface,
        highlight: WheelHighlight = WheelHighlight.Band(MaterialTheme.colorScheme.surfaceContainerHighest),
        minItemAlpha: Float = 0.3f,
        minWidth: Dp = 48.dp,
    ): WheelPickerStyle = WheelPickerStyle(
        textStyle = textStyle,
        selectedTextStyle = selectedTextStyle,
        textColor = textColor,
        selectedTextColor = selectedTextColor,
        highlight = highlight,
        visibleItemCount = visibleItemCount,
        itemHeight = itemHeight,
        curvature = curvature,
        minItemAlpha = minItemAlpha,
        minWidth = minWidth,
    )
}

/** Accessibility labels of a wheel's actions, so apps can translate them. */
@Immutable
public data class WheelPickerLabels(
    val increase: String = "Next",
    val decrease: String = "Previous",
)

/**
 * Draws [highlight] across the vertical center of this element, one [itemHeight] tall. Use it on a row of wheels
 * that share one band, with [WheelHighlight.None] on the wheels themselves.
 */
public fun Modifier.wheelHighlight(highlight: WheelHighlight, itemHeight: Dp): Modifier = when (highlight) {
    WheelHighlight.None -> this
    is WheelHighlight.Band -> drawBehind {
        val h = itemHeight.toPx()
        val inset = highlight.horizontalInset.toPx()
        val r = highlight.cornerRadius.toPx()
        drawRoundRect(
            color = highlight.color,
            topLeft = Offset(inset, (size.height - h) / 2f),
            size = Size((size.width - 2 * inset).coerceAtLeast(0f), h),
            cornerRadius = CornerRadius(r, r),
        )
    }
    is WheelHighlight.Lines -> drawBehind {
        val h = itemHeight.toPx()
        val inset = highlight.horizontalInset.toPx()
        val t = highlight.thickness.toPx()
        val top = (size.height - h) / 2f
        listOf(top, top + h - t).forEach { y ->
            drawRect(highlight.color, topLeft = Offset(inset, y), size = Size((size.width - 2 * inset).coerceAtLeast(0f), t))
        }
    }
}
