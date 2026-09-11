package dev.hossain.hilight.core.model

data class AiModelInfo(
    val id: String,
    val name: String,
    val isFree: Boolean = false,
    val contextLength: Int? = null,
    val description: String? = null,
)

data class ProviderAccountInfo(
    val isValid: Boolean,
    val label: String? = null,
    val creditRemaining: Double? = null,
    val isFreeTier: Boolean = false,
    val message: String? = null,
)
