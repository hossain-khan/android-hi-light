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
    /**
     * Builds and provides the singleton [HiLightDatabase] instance for the application.
     */
    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(application: Application): HiLightDatabase =
        Room
            .databaseBuilder(
                application,
                HiLightDatabase::class.java,
                "hilight.db",
            ).addMigrations(
                HiLightDatabase.MIGRATION_1_2,
                HiLightDatabase.MIGRATION_2_3,
            ).build()

    /**
     * Provides the [SnippetDao] instance from the [database].
     */
    @Provides
    fun provideSnippetDao(database: HiLightDatabase): SnippetDao = database.snippetDao()

    /**
     * Provides the [GistDao] instance from the [database].
     */
    @Provides
    fun provideGistDao(database: HiLightDatabase): GistDao = database.gistDao()

    /**
     * Provides the [ChatDao] instance from the [database].
     */
    @Provides
    fun provideChatDao(database: HiLightDatabase): ChatDao = database.chatDao()
}
