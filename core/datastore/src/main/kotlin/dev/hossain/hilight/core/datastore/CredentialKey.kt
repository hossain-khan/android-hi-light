package dev.hossain.hilight.core.datastore

/**
 * Strongly-typed keys for sensitive credentials stored in [SecureCredentialStore].
 */
enum class CredentialKey(
    val keyName: String,
) {
    /**
     * GitHub Personal Access Token (PAT) used for Gist operations.
     */
    GITHUB_TOKEN("github_token"),

    /**
     * AI provider API key (BYOK) for chat completions and streaming.
     */
    CHAT_API_KEY("chat_api_key"),

    /**
     * Bearer authentication token for Edge Code Playground execution service.
     */
    PLAYGROUND_TOKEN("playground_token"),
}
