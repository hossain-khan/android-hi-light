package dev.hossain.hilight.core.datastore

import dev.hossain.hilight.core.model.ChatProvider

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
     * Legacy single AI provider API key (migrated to per-provider keys on read).
     */
    CHAT_API_KEY("chat_api_key"),

    /**
     * OpenRouter API key (BYOK) for chat completions and streaming.
     */
    CHAT_API_KEY_OPENROUTER("chat_api_key_openrouter"),

    /**
     * OpenCode API key (BYOK) for chat completions and streaming.
     */
    CHAT_API_KEY_OPENCODE("chat_api_key_opencode"),

    /**
     * Custom OpenAI-compatible endpoint bearer token (optional).
     */
    CHAT_API_KEY_CUSTOM("chat_api_key_custom"),

    /**
     * Bearer authentication token for Edge Code Playground execution service.
     */
    PLAYGROUND_TOKEN("playground_token"),
    ;

    companion object {
        fun forChatProvider(provider: ChatProvider): CredentialKey? =
            when (provider) {
                ChatProvider.CLOUDFLARE_DEMO -> null
                ChatProvider.OPENROUTER_BYOK -> CHAT_API_KEY_OPENROUTER
                ChatProvider.OPENCODE_BYOK -> CHAT_API_KEY_OPENCODE
                ChatProvider.CUSTOM -> CHAT_API_KEY_CUSTOM
            }
    }
}
