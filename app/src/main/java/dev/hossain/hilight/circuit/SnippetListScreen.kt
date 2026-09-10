package dev.hossain.hilight.circuit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.zacsweers.metro.AppScope

data class SnippetListState(
    val title: String = "Snippets",
) : CircuitUiState

@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetListPresenter(): SnippetListState = SnippetListState()

@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetListContent(
    state: SnippetListState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = state.title)
    }
}
