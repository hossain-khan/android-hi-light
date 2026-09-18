package dev.hossain.hilight.core.datastore

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences",
)

/**
 * Metro binding module that provides [DataStore] instance for user preferences.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object DataStoreBindings {
    @Provides
    @SingleIn(AppScope::class)
    fun provideDataStore(application: Application): DataStore<Preferences> = application.userPreferencesDataStore

    @Provides
    @SingleIn(AppScope::class)
    fun provideSecureCredentialStore(application: Application): SecureCredentialStore {
        val storageDir = application.filesDir.resolve("credentials")
        return EncryptedSecureCredentialStore(
            storageDir = storageDir,
            cipher = AndroidKeyStoreCipher(),
        )
    }
}
