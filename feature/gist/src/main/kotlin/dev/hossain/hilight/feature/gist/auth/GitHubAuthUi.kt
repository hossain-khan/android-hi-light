package dev.hossain.hilight.feature.gist.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.core.screens.GitHubAuthScreen
import dev.zacsweers.metro.AppScope

private const val GITHUB_PAT_URL =
    "https://github.com/settings/tokens/new?scopes=gist,read:user&description=Snippet%20Code%20Notebook"

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(GitHubAuthScreen::class, AppScope::class)
@Composable
fun GitHubAuthUi(
    state: GitHubAuthUiState,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            state.eventSink(GitHubAuthEvent.DismissMessage)
        }
    }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            state.eventSink(GitHubAuthEvent.DismissMessage)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("GitHub Integration") },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(GitHubAuthEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            val currentUser = state.authState.user
            if (state.authState.isAuthenticated && currentUser != null) {
                ConnectedAccountCard(
                    user = currentUser,
                    onDisconnect = { state.eventSink(GitHubAuthEvent.Disconnect) },
                )
            } else {
                UnauthenticatedSetupCard(
                    tokenInput = state.tokenInput,
                    isTokenVisible = state.isTokenVisible,
                    isValidating = state.isValidating,
                    onTokenChanged = { state.eventSink(GitHubAuthEvent.TokenChanged(it)) },
                    onToggleVisibility = { state.eventSink(GitHubAuthEvent.ToggleTokenVisibility) },
                    onOpenGitHubTokenPage = { uriHandler.openUri(GITHUB_PAT_URL) },
                    onConnect = { state.eventSink(GitHubAuthEvent.ValidateAndSave) },
                )
            }

            TokenSecurityNoticeCard()
        }
    }
}

@Composable
private fun ConnectedAccountCard(
    user: GitHubUser,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = user.name ?: user.login,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "@${user.login}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GistCountBadge(
                    label = "Public Gists",
                    count = user.publicGists,
                    modifier = Modifier.weight(1f),
                )
                GistCountBadge(
                    label = "Secret Gists",
                    count = user.totalPrivateGists,
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedButton(
                onClick = onDisconnect,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
            ) {
                Text("Disconnect Account")
            }
        }
    }
}

@Composable
private fun GistCountBadge(
    label: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun UnauthenticatedSetupCard(
    tokenInput: String,
    isTokenVisible: Boolean,
    isValidating: Boolean,
    onTokenChanged: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    onOpenGitHubTokenPage: () -> Unit,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp),
                    )
                }

                Column {
                    Text(
                        text = "Personal Access Token",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Connect with gist permission",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text =
                    "Snippet connects directly to the GitHub Gist REST API from your device. " +
                        "Generate a token with 'gist' and 'read:user' scopes to browse, edit, and sync your code snippets and statistics.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedButton(
                onClick = onOpenGitHubTokenPage,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Generate Token on GitHub")
            }

            val tokenFieldState = rememberTextFieldState(initialText = tokenInput)
            LaunchedEffect(tokenInput) {
                if (tokenFieldState.text.toString() != tokenInput) {
                    tokenFieldState.setTextAndPlaceCursorAtEnd(tokenInput)
                }
            }
            LaunchedEffect(tokenFieldState) {
                snapshotFlow { tokenFieldState.text.toString() }.collect { currentText ->
                    if (currentText != tokenInput) {
                        onTokenChanged(currentText)
                    }
                }
            }

            OutlinedSecureTextField(
                state = tokenFieldState,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("GitHub Token (ghp_... or github_pat_...)") },
                textObfuscationMode =
                    if (isTokenVisible) {
                        TextObfuscationMode.Visible
                    } else {
                        TextObfuscationMode.RevealLastTyped
                    },
                trailingIcon = {
                    IconButton(onClick = onToggleVisibility) {
                        Icon(
                            imageVector =
                                if (isTokenVisible) {
                                    Icons.Default.Info
                                } else {
                                    Icons.Default.Lock
                                },
                            contentDescription = if (isTokenVisible) "Hide token" else "Show token",
                        )
                    }
                },
            )

            Button(
                onClick = onConnect,
                enabled = tokenInput.isNotBlank() && !isValidating,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isValidating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Validating...")
                } else {
                    Text("Connect & Validate")
                }
            }
        }
    }
}

@Composable
private fun TokenSecurityNoticeCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Security & Privacy",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text =
                        "Your Personal Access Token is stored securely in on-device storage. " +
                            "Snippet never routes your GitHub traffic through intermediate servers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun GitHubAuthUiUnauthenticatedPreview() {
    HiLightTheme {
        GitHubAuthUi(
            state =
                GitHubAuthUiState(
                    authState = GitHubAuthState.Unauthenticated,
                    tokenInput = "ghp_mock_token_123",
                ),
        )
    }
}

@ThemePreviews
@Composable
private fun GitHubAuthUiConnectedPreview() {
    HiLightTheme {
        GitHubAuthUi(
            state =
                GitHubAuthUiState(
                    authState =
                        GitHubAuthState(
                            isAuthenticated = true,
                            user =
                                GitHubUser(
                                    login = "octocat",
                                    name = "Mona Lisa Octocat",
                                    publicGists = 14,
                                    totalPrivateGists = 4,
                                ),
                        ),
                ),
        )
    }
}
