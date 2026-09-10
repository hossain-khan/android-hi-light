package dev.hossain.hilight.core.screens

import android.os.Parcelable
import com.slack.circuit.runtime.screen.Screen
import kotlinx.parcelize.Parcelize

@Parcelize
data object SnippetListScreen : Screen, Parcelable

@Parcelize
data class SnippetDetailScreen(
    val id: Long,
) : Screen,
    Parcelable

@Parcelize
data class SnippetEditorScreen(
    val id: Long? = null,
    val seedCode: String? = null,
) : Screen,
    Parcelable

@Parcelize
data object ChatScreen : Screen, Parcelable

@Parcelize
data object ShowcaseScreen : Screen, Parcelable

@Parcelize
data object SettingsScreen : Screen, Parcelable

@Parcelize
data object OssLicensesScreen : Screen, Parcelable
