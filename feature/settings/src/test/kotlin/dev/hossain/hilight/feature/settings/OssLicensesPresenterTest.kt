package dev.hossain.hilight.feature.settings

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.screens.OssLicensesScreen
import dev.hossain.hilight.feature.settings.licenses.OssLicensesEvent
import dev.hossain.hilight.feature.settings.licenses.OssLicensesPresenter
import kotlinx.coroutines.test.runTest
import org.junit.Test

class OssLicensesPresenterTest {
    @Test
    fun `emits licenses including Highlight js with BSD-3 license text`() =
        runTest {
            val navigator = FakeNavigator(root = OssLicensesScreen)

            presenterTestOf({ OssLicensesPresenter(navigator) }) {
                val state = awaitItem()
                assertThat(state.licenses).isNotEmpty()

                val highlightJs = state.licenses.firstOrNull { it.name == "Highlight.js" }
                assertThat(highlightJs).isNotNull()
                assertThat(highlightJs!!.licenseType).isEqualTo("BSD 3-Clause")
                assertThat(highlightJs.licenseText).contains("Ivan Sagalaev")
                assertThat(highlightJs.licenseText).contains("Redistribution and use in source and binary forms")

                val composeHighlight = state.licenses.firstOrNull { it.name == "compose-highlight" }
                assertThat(composeHighlight).isNotNull()
                assertThat(composeHighlight!!.licenseType).isEqualTo("Apache 2.0")
            }
        }

    @Test
    fun `navigate back pops navigator`() =
        runTest {
            val navigator = FakeNavigator(root = OssLicensesScreen)

            presenterTestOf({ OssLicensesPresenter(navigator) }) {
                val state = awaitItem()
                state.eventSink(OssLicensesEvent.NavigateBack)

                navigator.awaitPop()
            }
        }
}
