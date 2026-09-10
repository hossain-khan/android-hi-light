package dev.hossain.hilight.core.model

enum class ChatProvider {
    CLOUDFLARE_DEMO,
    OPENROUTER_BYOK,
    CUSTOM,
}

data class ChatSettings(
    val provider: ChatProvider = ChatProvider.CLOUDFLARE_DEMO,
    val apiKey: String = "",
    val customModel: String = DEFAULT_OPENROUTER_MODEL,
    val customEndpointUrl: String = "",
) {
    companion object {
        const val DEFAULT_OPENROUTER_MODEL = "meta-llama/llama-3.1-8b-instruct:free"
        val Default = ChatSettings()
    }
}
