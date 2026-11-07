package dev.hossain.hilight.core.network.model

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
