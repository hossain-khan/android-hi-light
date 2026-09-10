package dev.hossain.hilight.core.highlight.prewarm

import android.content.Context
import android.util.Log
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewCompat.WebViewStartUpCallback
import androidx.webkit.WebViewStartUpConfig
import androidx.webkit.WebViewStartUpResult
import java.util.concurrent.Executors

/**
 * Pre-warms the WebView renderer process at application startup.
 */
object WebViewPrewarmer {
    private const val TAG = "WebViewPrewarmer"

    /**
     * Triggers asynchronous initialization of the Android System WebView runtime
     * to eliminate cold-start lag when rendering syntax highlighted code blocks.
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
