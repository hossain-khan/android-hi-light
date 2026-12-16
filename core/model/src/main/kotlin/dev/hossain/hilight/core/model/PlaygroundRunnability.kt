package dev.hossain.hilight.core.model

/**
 * Outcome of checking whether a code snippet has an entry point required by remote compiler sandboxes.
 */
enum class RunnabilityStatus {
    RUNNABLE,
    MISSING_ENTRY_POINT,
}

/**
 * Result of [PlaygroundRunnabilityChecker.check] with user-facing guidance when an entry point is missing.
 */
data class PlaygroundRunnabilityResult(
    val status: RunnabilityStatus,
    val language: PlaygroundLanguage,
    val title: String,
    val message: String,
    val expectedEntryPoint: String? = null,
)

/**
 * Pure JVM validator that checks whether a snippet includes a `main()` entry point
 * for compiled languages that require one in remote playground sandboxes.
 */
object PlaygroundRunnabilityChecker {
    private val KOTLIN_MAIN_REGEX = Regex("""\bfun\s+main\s*\(""")
    private val RUST_MAIN_REGEX = Regex("""\bfn\s+main\s*\(""")
    private val GO_MAIN_REGEX = Regex("""\bfunc\s+main\s*\(""")
    private val JAVA_MAIN_REGEX = Regex("""\bvoid\s+main\s*\(""")

    fun check(
        code: String,
        language: String?,
    ): PlaygroundRunnabilityResult? {
        val playgroundLang = PlaygroundLanguage.fromLanguage(language) ?: return null
        val (hasEntryPoint, expectedSignature) =
            when (playgroundLang) {
                PlaygroundLanguage.KOTLIN -> KOTLIN_MAIN_REGEX.containsMatchIn(code) to "fun main()"

                PlaygroundLanguage.RUST -> RUST_MAIN_REGEX.containsMatchIn(code) to "fn main()"

                PlaygroundLanguage.GO -> GO_MAIN_REGEX.containsMatchIn(code) to "func main()"

                PlaygroundLanguage.JAVA -> JAVA_MAIN_REGEX.containsMatchIn(code) to "public static void main(String[] args)"

                PlaygroundLanguage.PYTHON,
                PlaygroundLanguage.TYPESCRIPT,
                PlaygroundLanguage.SWIFT,
                -> true to null
            }

        return if (hasEntryPoint) {
            PlaygroundRunnabilityResult(
                status = RunnabilityStatus.RUNNABLE,
                language = playgroundLang,
                title = "Ready to run",
                message = "Code is ready to run in ${playgroundLang.displayName} Playground.",
                expectedEntryPoint = expectedSignature,
            )
        } else {
            PlaygroundRunnabilityResult(
                status = RunnabilityStatus.MISSING_ENTRY_POINT,
                language = playgroundLang,
                title = "Missing ${playgroundLang.displayName} entry point",
                message =
                    "This ${playgroundLang.displayName} snippet doesn't include a `$expectedSignature` entry point, " +
                        "so the remote playground cannot execute it directly. Ask AI to make it runnable or open it in the editor.",
                expectedEntryPoint = expectedSignature,
            )
        }
    }
}
