package dev.hossain.hilight.core.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Utility for persisting rendered snippet bitmaps to internal cache storage and sharing them
 * via Android's [Intent.ACTION_SEND] with [FileProvider].
 *
 * ### Architectural & Security Invariants:
 * 1. **Zero Storage Permissions**: HiLight strictly avoids requesting broad storage permissions
 *    (`WRITE_EXTERNAL_STORAGE` or `READ_MEDIA_IMAGES`), keeping the app's permission surface restricted
 *    to `INTERNET` only (per `AGENTS.md`).
 * 2. **Ephemeral Cache Storage**: Rendered PNG cards are written directly to `context.cacheDir/exports/`.
 *    The Android OS can reclaim this cache space automatically if device storage runs low.
 * 3. **Secure Cross-App Sharing**: Files are exposed to external target apps via [FileProvider] using
 *    content URIs (`content://...fileprovider/exports/...`) guarded by [Intent.FLAG_GRANT_READ_URI_PERMISSION],
 *    granting ephemeral read-only access to only the receiving application.
 */
object SnippetImageExporter {
    /**
     * Compresses [bitmap] as PNG into the app's cache directory under "exports/" and returns a [Uri].
     */
    fun saveBitmapToCache(
        context: Context,
        bitmap: Bitmap,
        filename: String = "hilight_${System.currentTimeMillis()}.png",
    ): Uri {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportsDir, filename)
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
    }

    /**
     * Launches the system share chooser for the given image [uri].
     */
    fun shareImage(
        context: Context,
        uri: Uri,
        title: String? = null,
    ) {
        val shareIntent =
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                if (!title.isNullOrBlank()) {
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(Intent.EXTRA_TEXT, "Code snippet: $title (shared via Snippet)")
                }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        val chooser =
            Intent.createChooser(shareIntent, "Share Snippet Image").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        context.startActivity(chooser)
    }
}
