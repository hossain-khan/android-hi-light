package dev.hossain.hilight.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.hossain.hilight.di.AppWorkerFactory
import dev.hossain.hilight.di.WorkerKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding

/**
 * No-op worker satisfying the Metro worker multibinding until a real background worker is added.
 */
@AssistedInject
class NoOpWorker(
    context: Context,
    @Assisted params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success()

    @WorkerKey(NoOpWorker::class)
    @ContributesIntoMap(
        AppScope::class,
        binding = binding<AppWorkerFactory.WorkerInstanceFactory<*>>(),
    )
    @AssistedFactory
    abstract class Factory : AppWorkerFactory.WorkerInstanceFactory<NoOpWorker>
}
