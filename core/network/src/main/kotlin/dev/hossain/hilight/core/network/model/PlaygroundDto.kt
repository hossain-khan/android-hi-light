package dev.hossain.hilight.core.network.model

import dev.hossain.hilight.core.model.LanguageAttribution
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundServiceInfo
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request payload sent to the Edge Code Playground gateway (`POST /api/v1/execute`).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class PlaygroundExecuteRequest(
    @SerialName("language") val language: String,
    @SerialName("code") val code: String,
    @EncodeDefault @SerialName("version") val version: String = "stable",
    @SerialName("edition") val edition: String? = null,
    @EncodeDefault @SerialName("optimize") val optimize: String = "0",
    @EncodeDefault @SerialName("args") val args: List<String> = emptyList(),
    @EncodeDefault @SerialName("bypassCache") val bypassCache: Boolean = false,
    @EncodeDefault @SerialName("autoWrapMain") val autoWrapMain: Boolean = true,
)

/**
 * Standardized response payload returned by the Edge Code Playground gateway.
 */
@Serializable
data class PlaygroundExecuteResponse(
    @SerialName("status") val status: String,
    @SerialName("language") val language: String? = null,
    @SerialName("version") val version: String? = null,
    @SerialName("output") val output: String = "",
    @SerialName("error") val error: String? = null,
    @SerialName("cached") val cached: Boolean = false,
    @SerialName("executionTimeMs") val executionTimeMs: Long = 0,
    @SerialName("timestamp") val timestamp: Long = 0,
)

/**
 * Top-level response returned by `GET /api/v1/attributions`.
 */
@Serializable
data class PlaygroundAttributionsResponse(
    @SerialName("status") val status: String,
    @SerialName("timestamp") val timestamp: Long = 0,
    @SerialName("service") val service: PlaygroundServiceInfoDto,
    @SerialName("attributions") val attributions: List<LanguageAttributionDto>,
) {
    fun toDomain(): PlaygroundAttributions =
        PlaygroundAttributions(
            service = service.toDomain(),
            attributions = attributions.map { it.toDomain() },
        )
}

/**
 * Service metadata DTO for the playground proxy gateway.
 */
@Serializable
data class PlaygroundServiceInfoDto(
    @SerialName("name") val name: String,
    @SerialName("description") val description: String,
    @SerialName("license") val license: String,
) {
    fun toDomain(): PlaygroundServiceInfo =
        PlaygroundServiceInfo(
            name = name,
            description = description,
            license = license,
        )
}

/**
 * Upstream runner attribution metadata DTO for a specific language.
 */
@Serializable
data class LanguageAttributionDto(
    @SerialName("language") val language: String,
    @SerialName("name") val name: String,
    @SerialName("aliases") val aliases: List<String> = emptyList(),
    @SerialName("upstreamService") val upstreamService: String,
    @SerialName("upstreamUrl") val upstreamUrl: String,
    @SerialName("repositoryUrl") val repositoryUrl: String,
    @SerialName("maintainer") val maintainer: String,
    @SerialName("license") val license: String,
    @SerialName("attributionNotice") val attributionNotice: String,
) {
    fun toDomain(): LanguageAttribution =
        LanguageAttribution(
            language = language,
            name = name,
            aliases = aliases,
            upstreamService = upstreamService,
            upstreamUrl = upstreamUrl,
            repositoryUrl = repositoryUrl,
            maintainer = maintainer,
            license = license,
            attributionNotice = attributionNotice,
        )
}
