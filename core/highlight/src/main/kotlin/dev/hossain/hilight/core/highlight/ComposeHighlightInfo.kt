package dev.hossain.hilight.core.highlight

/**
 * Information about the integrated `dev.hossain:compose-highlight` library.
 *
 * The version is injected at build time from `gradle/libs.versions.toml`
 * so features (such as `:feature:showcase`) always stay in sync automatically.
 */
object ComposeHighlightInfo {
    /**
     * The resolved version of `dev.hossain:compose-highlight` from the version catalog.
     */
    val VERSION: String = BuildConfig.COMPOSE_HIGHLIGHT_VERSION

    /**
     * Full copyable Maven/Gradle coordinate for the library (e.g. `dev.hossain:compose-highlight:0.37.1`).
     */
    val GRADLE_COORDINATE: String = "dev.hossain:compose-highlight:$VERSION"
}
