package dev.hossain.hilight.core.model

/**
 * User preferences for code execution via the Edge Code Playground gateway.
 *
 * @property isEnabled Whether remote code execution is opted-in and enabled. Defaults to `false`.
 * @property hasAcceptedDisclaimer Whether the user has viewed and accepted the remote execution disclaimer.
 */
data class PlaygroundSettings(
    val isEnabled: Boolean = false,
    val hasAcceptedDisclaimer: Boolean = false,
) {
    companion object {
        val Default = PlaygroundSettings()
    }
}
