package dev.hossain.hilight.core.designsystem.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import kotlin.math.abs

/**
 * Returns a [State] that emits `true` when the [LazyGridState] is at the top or scrolling up,
 * and `false` when scrolling down.
 *
 * Commonly used with [androidx.compose.material3.ExtendedFloatingActionButton]
 * to collapse the text label on scroll-down and expand on scroll-up.
 */
@Composable
fun LazyGridState.isScrollingUp(): State<Boolean> {
    val gridState = this
    return produceState(initialValue = true, gridState) {
        var previousIndex = gridState.firstVisibleItemIndex
        var previousScrollOffset = gridState.firstVisibleItemScrollOffset
        snapshotFlow { gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset }
            .collect { (currentIndex, currentOffset) ->
                if (currentIndex == 0 && currentOffset == 0) {
                    value = true
                } else if (previousIndex != currentIndex || abs(currentOffset - previousScrollOffset) > 8) {
                    val isScrollingDown =
                        when {
                            currentIndex > previousIndex -> true
                            currentIndex < previousIndex -> false
                            else -> currentOffset > previousScrollOffset
                        }
                    value = !isScrollingDown
                }
                previousIndex = currentIndex
                previousScrollOffset = currentOffset
            }
    }
}

/**
 * Returns a [State] that emits `true` when the [LazyListState] is at the top or scrolling up,
 * and `false` when scrolling down.
 *
 * Commonly used with [androidx.compose.material3.ExtendedFloatingActionButton]
 * to collapse the text label on scroll-down and expand on scroll-up.
 */
@Composable
fun LazyListState.isScrollingUp(): State<Boolean> {
    val listState = this
    return produceState(initialValue = true, listState) {
        var previousIndex = listState.firstVisibleItemIndex
        var previousScrollOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (currentIndex, currentOffset) ->
                if (currentIndex == 0 && currentOffset == 0) {
                    value = true
                } else if (previousIndex != currentIndex || abs(currentOffset - previousScrollOffset) > 8) {
                    val isScrollingDown =
                        when {
                            currentIndex > previousIndex -> true
                            currentIndex < previousIndex -> false
                            else -> currentOffset > previousScrollOffset
                        }
                    value = !isScrollingDown
                }
                previousIndex = currentIndex
                previousScrollOffset = currentOffset
            }
    }
}

/**
 * Returns a [State] that emits `true` when the [ScrollState] is at the top or scrolling up,
 * and `false` when scrolling down.
 *
 * Commonly used with [androidx.compose.material3.ExtendedFloatingActionButton]
 * to collapse the text label on scroll-down and expand on scroll-up.
 */
@Composable
fun ScrollState.isScrollingUp(): State<Boolean> {
    val scrollState = this
    return produceState(initialValue = true, scrollState) {
        var previousScrollPosition = scrollState.value
        snapshotFlow { scrollState.value }
            .collect { currentPosition ->
                if (currentPosition == 0) {
                    value = true
                } else if (abs(currentPosition - previousScrollPosition) > 8) {
                    value = currentPosition < previousScrollPosition
                }
                previousScrollPosition = currentPosition
            }
    }
}
