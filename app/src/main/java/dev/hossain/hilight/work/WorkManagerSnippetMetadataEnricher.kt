package dev.hossain.hilight.work

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.workDataOf
import dev.hossain.hilight.core.data.SnippetMetadataEnricher
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import java.util.concurrent.TimeUnit

/**
 * [SnippetMetadataEnricher] backed by [WorkManager] and [EnrichSnippetMetadataWorker].
 */
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class WorkManagerSnippetMetadataEnricher(
    private val workManager: WorkManager,
) : SnippetMetadataEnricher {
    override fun scheduleEnrichment(
        snippetId: Long,
        initialTitle: String,
    ) {
        val constraints =
            Constraints
                .Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

        val inputData =
            workDataOf(
                EnrichSnippetMetadataWorker.KEY_SNIPPET_ID to snippetId,
                EnrichSnippetMetadataWorker.KEY_INITIAL_TITLE to initialTitle,
            )

        val request =
            OneTimeWorkRequestBuilder<EnrichSnippetMetadataWorker>()
                .setConstraints(constraints)
                .setInputData(inputData)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS,
                ).build()

        workManager.enqueueUniqueWork(
            "enrich_snippet_$snippetId",
            ExistingWorkPolicy.KEEP,
            request,
        )
    }
}
