package dev.hossain.hilight.core.designsystem

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.hossain.hilight.core.designsystem.component.isScrollingUp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ScrollExtensionsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun scrollState_initialState_isScrollingUpTrue() {
        val scrollState = ScrollState(initial = 0)
        var isScrollingUp = false

        composeTestRule.setContent {
            val state = scrollState.isScrollingUp()
            isScrollingUp = state.value
        }

        assertTrue(isScrollingUp)
    }

    @Test
    fun lazyListState_initialState_isScrollingUpTrue() {
        val listState = LazyListState(firstVisibleItemIndex = 0, firstVisibleItemScrollOffset = 0)
        var isScrollingUp = false

        composeTestRule.setContent {
            val state = listState.isScrollingUp()
            isScrollingUp = state.value
        }

        assertTrue(isScrollingUp)
    }

    @Test
    fun lazyGridState_initialState_isScrollingUpTrue() {
        val gridState = LazyGridState(firstVisibleItemIndex = 0, firstVisibleItemScrollOffset = 0)
        var isScrollingUp = false

        composeTestRule.setContent {
            val state = gridState.isScrollingUp()
            isScrollingUp = state.value
        }

        assertTrue(isScrollingUp)
    }
}
