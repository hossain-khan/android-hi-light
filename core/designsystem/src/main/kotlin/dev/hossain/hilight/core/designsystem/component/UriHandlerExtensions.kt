package dev.hossain.hilight.core.designsystem.component

import android.content.ActivityNotFoundException
import androidx.compose.ui.platform.UriHandler

/**
 * Opens [uri] via [UriHandler.openUri], ignoring missing browser/handler errors or invalid URIs
 * so external link buttons do not crash on devices without a matching activity.
 */
fun UriHandler.openUriSafely(uri: String) {
    try {
        openUri(uri)
    } catch (_: ActivityNotFoundException) {
        // No activity available on the device to handle this URI scheme
    } catch (_: IllegalArgumentException) {
        // Malformed or unsupported URI
    }
}
