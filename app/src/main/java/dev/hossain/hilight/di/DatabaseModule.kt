package dev.hossain.hilight.di

import android.content.Context
import androidx.room.Room
import dev.hossain.hilight.core.database.HiLightDatabase
import dev.hossain.hilight.core.database.SnippetDao
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

/**
 * Metro binding module that provides Room database and DAOs for HiLight.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object DatabaseModule {
    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): HiLightDatabase =
        Room
            .databaseBuilder(
                context,
                HiLightDatabase::class.java,
                "hilight.db",
            ).build()

    @Provides
    fun provideSnippetDao(database: HiLightDatabase): SnippetDao = database.snippetDao()
}
