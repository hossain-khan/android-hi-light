package dev.hossain.hilight.core.model

enum class ChatProvider {
    CLOUDFLARE_DEMO,
    OPENROUTER_BYOK,
    OPENCODE_BYOK,
    CUSTOM,
}

data class ChatSettings(
    val provider: ChatProvider = ChatProvider.CLOUDFLARE_DEMO,
    val apiKey: String = "",
    val providerApiKeys: Map<ChatProvider, String> = emptyMap(),
    val customModel: String = DEFAULT_OPENROUTER_MODEL,
    val customEndpointUrl: String = "",
    val autoTitleAndTagging: Boolean = true,
) {
    /**
     * Returns the API key saved for [targetProvider], falling back to [apiKey] only
     * when [targetProvider] is the currently active [provider] and no map entry exists.
     */
    fun apiKeyFor(targetProvider: ChatProvider): String = providerApiKeys[targetProvider] ?: if (provider == targetProvider) apiKey else ""

    companion object {
        const val DEFAULT_CLOUDFLARE_URL = "https://hossain.dev/api/ai-code-chat"
        const val DEFAULT_OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"
        const val DEFAULT_OPENCODE_URL = "https://opencode.ai/zen/go/v1/chat/completions"

        const val DEFAULT_OPENROUTER_MODEL = "thinkingmachines/inkling-small:free"
        const val DEFAULT_OPENCODE_MODEL = "moonshotai/kimi-k2.6"
        val Default = ChatSettings()
    }
}
