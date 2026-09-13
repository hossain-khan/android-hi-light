package dev.hossain.hilight.core.data

/**
 * Service interface for retrieving application version information.
 *
 * Abstracting this behind an interface allows presenters to depend on an abstraction
 * rather than a concrete Android platform class, making them easy to test in
 * plain JVM unit tests.
 */
interface AppVersionService {
    /**
     * Returns the human-readable application version with build type, e.g. "0.4.0 (debug)".
     */
    fun getApplicationVersion(): String
}
