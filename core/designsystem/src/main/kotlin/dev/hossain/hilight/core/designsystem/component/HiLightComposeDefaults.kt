package dev.hossain.hilight.core.designsystem.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

/**
 * Shared Compose UI defaults for Snippet across core and feature modules.
 */
object HiLightComposeDefaults {
    /**
     * Adaptive cache window for heavy lazy lists and grids (e.g., code previews, Markdown, Gists).
     */
    @OptIn(ExperimentalFoundationApi::class)
    val DefaultListCacheWindow: LazyLayoutCacheWindow =
        LazyLayoutCacheWindow(aheadFraction = 1f, behindFraction = 0.5f)

    /**
     * Default modal dialog properties with subtle background blur (Compose 1.13.0+).
     */
    val DefaultDialogProperties: DialogProperties =
        DialogProperties(blurBehindRadius = 12.dp)
}
