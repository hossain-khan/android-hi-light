package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class GitHubAuthRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : GitHubAuthRepository {
    private object Keys {
        val GITHUB_TOKEN = stringPreferencesKey("github_token")
        val GITHUB_LOGIN = stringPreferencesKey("github_login")
        val GITHUB_NAME = stringPreferencesKey("github_name")
        val GITHUB_AVATAR_URL = stringPreferencesKey("github_avatar_url")
        val GITHUB_HTML_URL = stringPreferencesKey("github_html_url")
        val GITHUB_PUBLIC_GISTS = intPreferencesKey("github_public_gists")
        val GITHUB_PRIVATE_GISTS = intPreferencesKey("github_private_gists")
    }

    override val authState: Flow<GitHubAuthState> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }.map { prefs ->
                val token = prefs[Keys.GITHUB_TOKEN]?.takeIf { it.isNotBlank() }
                val login = prefs[Keys.GITHUB_LOGIN]

                if (token != null && login != null) {
                    val user =
                        GitHubUser(
                            login = login,
                            name = prefs[Keys.GITHUB_NAME],
                            avatarUrl = prefs[Keys.GITHUB_AVATAR_URL],
                            htmlUrl = prefs[Keys.GITHUB_HTML_URL],
                            publicGists = prefs[Keys.GITHUB_PUBLIC_GISTS] ?: 0,
                            totalPrivateGists = prefs[Keys.GITHUB_PRIVATE_GISTS] ?: 0,
                        )
                    GitHubAuthState(
                        isAuthenticated = true,
                        token = token,
                        user = user,
                    )
                } else {
                    GitHubAuthState.Unauthenticated
                }
            }

    override suspend fun saveAuth(
        token: String,
        user: GitHubUser,
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.GITHUB_TOKEN] = token
            prefs[Keys.GITHUB_LOGIN] = user.login
            user.name?.let { prefs[Keys.GITHUB_NAME] = it } ?: prefs.remove(Keys.GITHUB_NAME)
            user.avatarUrl?.let { prefs[Keys.GITHUB_AVATAR_URL] = it } ?: prefs.remove(Keys.GITHUB_AVATAR_URL)
            user.htmlUrl?.let { prefs[Keys.GITHUB_HTML_URL] = it } ?: prefs.remove(Keys.GITHUB_HTML_URL)
            prefs[Keys.GITHUB_PUBLIC_GISTS] = user.publicGists
            prefs[Keys.GITHUB_PRIVATE_GISTS] = user.totalPrivateGists
        }
    }

    override suspend fun clearAuth() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.GITHUB_TOKEN)
            prefs.remove(Keys.GITHUB_LOGIN)
            prefs.remove(Keys.GITHUB_NAME)
            prefs.remove(Keys.GITHUB_AVATAR_URL)
            prefs.remove(Keys.GITHUB_HTML_URL)
            prefs.remove(Keys.GITHUB_PUBLIC_GISTS)
            prefs.remove(Keys.GITHUB_PRIVATE_GISTS)
        }
    }
}
