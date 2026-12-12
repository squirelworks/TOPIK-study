package com.squirelworks.topik.ui

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** How far a horizontal swipe must travel, in dp, to count as previous or next. */
const val SWIPE_NAV_THRESHOLD_DP = 64f

/**
 * Turns a finished horizontal drag of [dx] pixels into a step: -1 for previous
 * (swipe left), +1 for next (swipe right), or 0 when it was too short.
 */
fun swipeNavStep(dx: Float, thresholdPx: Float): Int = when {
    dx <= -thresholdPx -> -1
    dx >= thresholdPx -> 1
    else -> 0
}

/**
 * A horizontal swipe does what Previous and Next do on this screen.
 * Swipe left goes to the previous item, or back when there is no previous item.
 * Swipe right goes to the next item. A drag that starts on the system-back edge
 * is left alone so that gesture stays the in-app Back action.
 */
fun Modifier.swipePrevNext(enabled: Boolean = true, onStep: (Int) -> Unit): Modifier = composed {
    if (!enabled) return@composed this
    val step by rememberUpdatedState(onStep)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val threshold = with(density) { SWIPE_NAV_THRESHOLD_DP.dp.toPx() }
    val edge = with(density) { 32.dp.toPx() }
    pointerInput(threshold, edge, rtl) {
        var total = 0f
        var armed = true
        detectHorizontalDragGestures(
            onDragStart = { offset ->
                total = 0f
                val onBackEdge = if (rtl) offset.x > size.width - edge else offset.x < edge
                armed = !onBackEdge
            },
            onHorizontalDrag = { change, amount ->
                if (!armed) return@detectHorizontalDragGestures
                total += amount
                change.consume()
            },
            onDragEnd = {
                if (!armed) return@detectHorizontalDragGestures
                val direction = swipeNavStep(total, threshold)
                if (direction != 0) step(direction)
            },
        )
    }
}
