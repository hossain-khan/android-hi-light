package dev.hossain.hilight.circuit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.screens.ChatScreen
import dev.zacsweers.metro.AppScope

data class ChatState(
    val title: String = "Chat",
) : CircuitUiState

@CircuitInject(ChatScreen::class, AppScope::class)
@Composable
fun ChatPresenter(): ChatState = ChatState()

@CircuitInject(ChatScreen::class, AppScope::class)
@Composable
fun ChatContent(
    state: ChatState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = state.title)
    }
}
