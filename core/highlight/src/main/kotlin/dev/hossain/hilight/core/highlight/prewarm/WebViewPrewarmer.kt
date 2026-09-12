package dev.hossain.hilight.core.highlight.prewarm

import android.content.Context
import android.util.Log
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewCompat.WebViewStartUpCallback
import androidx.webkit.WebViewStartUpConfig
import androidx.webkit.WebViewStartUpResult
import java.util.concurrent.Executors

/**
 * Pre-warms the Android System WebView runtime asynchronously at application startup.
 *
 * ### Architectural Rationale (Decision D11):
 * - **Cold-Start Latency**: The underlying `dev.hossain:compose-highlight` engine utilizes an off-screen
 *   headless WebView runtime to execute Highlight.js. Initializing Chromium on the first code block render
 *   imposes an unavoidable ~150–200ms overhead on mid-tier Android hardware.
 * - **Background Execution**: By calling [prewarm] during `Application.onCreate()`, [WebViewCompat.startUpWebView]
 *   initializes the renderer process on a background thread pool before any Compose screen requests syntax styling.
 * - **Graceful Degradation**: On customized ROMs, emulators lacking modern WebView packages, or during active
 *   Play Store WebView updates, startup may fail or throw. Failures are caught and logged as non-fatal warnings;
 *   code blocks will safely fall back to on-demand initialization or plain text rendering.
 */
object WebViewPrewarmer {
    private const val TAG = "WebViewPrewarmer"

    /**
     * Triggers asynchronous background initialization of the Android System WebView runtime.
     *
     * @param context Application context used for initialization.
     */
    @Suppress("DEPRECATION", "UnsafeOptInUsageError")
    fun prewarm(context: Context) {
        try {
            val executor = Executors.newSingleThreadExecutor()
            val config = WebViewStartUpConfig.Builder(executor).build()
            WebViewCompat.startUpWebView(
                context.applicationContext,
                config,
                object : WebViewStartUpCallback {
                    override fun onSuccess(result: WebViewStartUpResult) {
                        Log.d(TAG, "WebView pre-warmed successfully")
                    }
                },
            )
        } catch (t: Throwable) {
            Log.w(TAG, "WebView pre-warming unavailable or failed", t)
        }
    }
}
