package dev.hossain.hilight.circuit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.designsystem.component.SnippetCard
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.zacsweers.metro.AppScope

data class SnippetListState(
    val title: String = "HiLight Notebook",
    val sampleCode: String =
        """
        // Welcome to HiLight - Personal Code Notebook
        data class Snippet(
            val id: Long = 0,
            val title: String,
            val language: String,
            val code: String,
            val tags: List<String> = emptyList(),
        )

        fun createSample(): Snippet {
            return Snippet(
                title = "Compose Syntax Highlight",
                language = "kotlin",
                code = "fun hello() = println(\"Hello, HiLight!\")",
                tags = listOf("android", "compose", "highlight"),
            )
        }
        """.trimIndent(),
) : CircuitUiState

@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetListPresenter(): SnippetListState = SnippetListState()

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetListContent(
    state: SnippetListState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SnippetCard(
                title = "Compose Syntax Highlight Demo",
                language = "kotlin",
                updatedAtFormatted = "Just now",
                tags = listOf("android", "compose", "m2"),
                isFavorite = true,
                codePreview = {
                    CodeBlock(
                        code = state.sampleCode,
                        language = "kotlin",
                    )
                },
            )
        }
    }
}
