package dev.hossain.hilight.core.database

import android.app.Application
import androidx.room.Room
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

/**
 * Metro bindings for Room database and DAOs contributed to [AppScope].
 */
@ContributesTo(AppScope::class)
@BindingContainer
object DatabaseBindings {
    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(application: Application): HiLightDatabase =
        Room
            .databaseBuilder(
                application,
                HiLightDatabase::class.java,
                "hilight.db",
            ).build()

    @Provides
    fun provideSnippetDao(database: HiLightDatabase): SnippetDao = database.snippetDao()
}
