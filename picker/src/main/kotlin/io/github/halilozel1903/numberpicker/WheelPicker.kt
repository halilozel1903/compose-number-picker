package io.github.halilozel1903.numberpicker

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import io.github.halilozel1903.numberpicker.core.WheelGeometry
import io.github.halilozel1903.numberpicker.core.WheelMath
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** What a wheel item knows about itself. */
@Stable
public interface WheelItemScope {
    /** True for the item in the center. */
    public val isSelected: Boolean

    /** The style of the wheel. */
    public val style: WheelPickerStyle
}

private class WheelItemScopeImpl(
    override val isSelected: Boolean,
    override val style: WheelPickerStyle,
) : WheelItemScope

/** The default item: [text] centered, in the selected or normal text style of the wheel. */
@Composable
public fun WheelItemScope.WheelItemText(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = (if (isSelected) style.selectedTextStyle else style.textStyle).copy(
            color = if (isSelected) style.selectedTextColor else style.textColor,
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
    )
}

/**
 * A wheel of [itemCount] items that scrolls vertically and snaps to the item in the center.
 *
 * - Flings decay and land exactly on an item; tapping an item above or below scrolls it to the center.
 * - Items sit on a 3D drum ([WheelPickerStyle.curvature]) and fade toward the edges.
 * - With [loop] the wheel wraps around (59 → 0); otherwise it stops at the first and last item.
 * - Every new item in the center plays a [haptics] tick.
 * - Screen readers read [contentDescription] and the selected item's [itemLabel], and can move to the next or
 *   previous item (swipe up or down in TalkBack, or the custom actions in [labels]).
 * - With focus, the up and down arrow keys (or a D-pad) move one item. Rotary input on Wear OS comes from the
 *   `picker-wear` module, attached through [modifier].
 *
 * Read the selection from [state] ([WheelPickerState.selectedIndex]).
 */
@Composable
public fun WheelPicker(
    itemCount: Int,
    state: WheelPickerState,
    modifier: Modifier = Modifier,
    style: WheelPickerStyle = WheelPickerDefaults.style(),
    loop: Boolean = false,
    enabled: Boolean = true,
    haptics: PickerHaptics? = rememberPickerHaptics(),
    contentDescription: String? = null,
    labels: WheelPickerLabels = WheelPickerLabels(),
    focusRequester: FocusRequester = remember { FocusRequester() },
    itemLabel: (index: Int) -> String = { it.toString() },
    itemContent: @Composable WheelItemScope.(index: Int) -> Unit = { index -> WheelItemText(itemLabel(index)) },
) {
    require(itemCount >= 0) { "itemCount must not be negative" }
    state.updateItems(itemCount, loop)
    val itemPx = with(LocalDensity.current) { style.itemHeight.toPx() }
    state.itemSizePx = itemPx

    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val flingBehavior = remember(state, style.frictionMultiplier) { WheelFlingBehavior(state, style.frictionMultiplier) }
    val center by remember(state) { derivedStateOf { WheelMath.nearest(state.position) } }
    val slots = WheelGeometry.slotsPerSide(style.visibleItemCount, style.curvature)
    val currentHaptics by rememberUpdatedState(haptics)

    // A tick for every item that reaches the center while the wheel moves.
    LaunchedEffect(state) {
        snapshotFlow { state.selectedIndex }.drop(1).collect {
            if (state.isScrollInProgress) currentHaptics?.tick()
        }
    }
    // Scroll input that does not fling (for example raw rotary pixels) still ends on an item.
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }.collect { scrolling ->
            if (!scrolling && state.itemCount > 0 && !WheelMath.isSettled(state.position)) {
                val target = WheelMath.clampPosition(WheelMath.nearest(state.position).toFloat(), state.itemCount, state.isLooping)
                // In a child job: input that takes over the wheel cancels it without ending this effect.
                launch { state.animateToPosition(target) }
            }
        }
    }
    // Touching the wheel gives it focus, so rotary input and arrow keys go to the wheel in use.
    LaunchedEffect(interactionSource, focusRequester) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) focusRequester.requestFocusSafely()
        }
    }

    val selected = state.selectedIndex
    val semantics = Modifier.clearAndSetSemantics {
        if (contentDescription != null) this.contentDescription = contentDescription
        if (itemCount > 0) stateDescription = itemLabel(selected)
        if (itemCount > 1) {
            progressBarRangeInfo = ProgressBarRangeInfo(
                current = selected.toFloat(),
                range = 0f..(itemCount - 1).toFloat(),
                steps = (itemCount - 2).coerceAtLeast(0),
            )
            if (enabled) {
                setProgress { target ->
                    val rounded = target.roundToInt()
                    val index = when {
                        rounded == selected && target > selected -> selected + 1
                        rounded == selected && target < selected -> selected - 1
                        else -> rounded
                    }.coerceIn(0, itemCount - 1)
                    if (index != selected) scope.launch { state.animateScrollToIndex(index) }
                    index != selected
                }
                customActions = listOf(
                    CustomAccessibilityAction(labels.increase) {
                        val can = state.canScrollForward
                        if (can) scope.launch { state.animateScrollBy(1) }
                        can
                    },
                    CustomAccessibilityAction(labels.decrease) {
                        val can = state.canScrollBackward
                        if (can) scope.launch { state.animateScrollBy(-1) }
                        can
                    },
                )
            }
        }
        if (!enabled) disabled()
    }

    Box(
        modifier = modifier
            .then(semantics)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val steps = when (event.key) {
                    Key.DirectionUp -> -1
                    Key.DirectionDown -> 1
                    else -> return@onKeyEvent false
                }
                val can = if (steps > 0) state.canScrollForward else state.canScrollBackward
                if (can) scope.launch { state.animateScrollBy(steps) }
                can
            }
            .focusRequester(focusRequester)
            .onFocusChanged { state.isFocused = it.isFocused }
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .scrollable(
                state = state,
                orientation = Orientation.Vertical,
                enabled = enabled && itemCount > 0,
                // Like lists: dragging up moves toward later items.
                reverseDirection = true,
                flingBehavior = flingBehavior,
                interactionSource = interactionSource,
            )
            .pointerInput(state, enabled, style.visibleItemCount, style.curvature, itemPx) {
                detectTapGestures { offset ->
                    if (!enabled || itemPx <= 0f) return@detectTapGestures
                    focusRequester.requestFocusSafely()
                    val fromCenter = (offset.y - size.height / 2f) / itemPx
                    val steps = WheelMath.nearest(
                        WheelGeometry.distanceAt(fromCenter, style.visibleItemCount, style.curvature),
                    )
                    if (steps != 0) scope.launch { state.animateScrollBy(steps) }
                }
            }
            .wheelHighlight(style.highlight, style.itemHeight)
            .height(style.height)
            .widthIn(min = style.minWidth)
            .clipToBounds()
            .alpha(if (enabled) 1f else 0.38f),
        contentAlignment = Alignment.Center,
    ) {
        if (itemCount > 0) {
            for (k in -slots..slots) {
                val raw = center + k
                if (!loop && raw !in 0 until itemCount) continue
                val index = if (loop) WheelMath.wrap(raw, itemCount) else raw
                key(raw) {
                    Box(
                        modifier = Modifier
                            .height(style.itemHeight)
                            .graphicsLayer {
                                val t = WheelGeometry.transform(
                                    distance = raw - state.position,
                                    visibleItemCount = style.visibleItemCount,
                                    curvature = style.curvature,
                                    minAlpha = style.minItemAlpha,
                                )
                                translationY = t.offset * itemPx
                                rotationX = t.rotationX
                                alpha = t.alpha
                                cameraDistance = 16f * density
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        WheelItemScopeImpl(isSelected = k == 0, style = style).itemContent(index)
                    }
                }
            }
        }
    }
}

/** A [WheelPicker] of [items], labeled with [itemLabel]. */
@Composable
public fun <T> WheelPicker(
    items: List<T>,
    state: WheelPickerState,
    modifier: Modifier = Modifier,
    style: WheelPickerStyle = WheelPickerDefaults.style(),
    loop: Boolean = false,
    enabled: Boolean = true,
    haptics: PickerHaptics? = rememberPickerHaptics(),
    contentDescription: String? = null,
    labels: WheelPickerLabels = WheelPickerLabels(),
    focusRequester: FocusRequester = remember { FocusRequester() },
    itemLabel: (item: T) -> String = { it.toString() },
    itemContent: @Composable WheelItemScope.(item: T) -> Unit = { item -> WheelItemText(itemLabel(item)) },
) {
    WheelPicker(
        itemCount = items.size,
        state = state,
        modifier = modifier,
        style = style,
        loop = loop,
        enabled = enabled,
        haptics = haptics,
        contentDescription = contentDescription,
        labels = labels,
        focusRequester = focusRequester,
        itemLabel = { index -> itemLabel(items[index]) },
        itemContent = { index -> itemContent(items[index]) },
    )
}

internal fun FocusRequester.requestFocusSafely() {
    try {
        requestFocus()
    } catch (_: IllegalStateException) {
        // Not attached yet; nothing to focus.
    }
}
