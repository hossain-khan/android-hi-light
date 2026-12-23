package dev.hossain.hilight.core.model

/**
 * Extracts 1-indexed source line numbers referenced in compiler or runtime diagnostic output
 * produced by the Edge Code Playground runners (Kotlin, Java, Rust, Go, Python, TypeScript, Swift).
 */
object PlaygroundDiagnosticParser {
    private val FILE_COLON_LINE_REGEX = Regex("""\b\S+\.(?:kt|kts|java|rs|go|ts|tsx|js|swift):(\d+)(?::\d+)?\b""")
    private val TS_PAREN_LINE_REGEX = Regex("""\b\S+\.(?:ts|tsx|js)\((\d+),\d+\)""")
    private val PYTHON_LINE_REGEX = Regex("""\bline\s+(\d+)\b""", RegexOption.IGNORE_CASE)

    /**
     * Parses distinct, sorted 1-indexed line numbers from [diagnostic].
     *
     * @param diagnostic Raw compiler or runtime error output.
     * @param maxLine Optional upper bound (inclusive) matching the snippet's total line count.
     */
    fun extractErrorLines(
        diagnostic: String,
        maxLine: Int? = null,
    ): Set<Int> {
        if (diagnostic.isBlank()) return emptySet()

        val lines = sortedSetOf<Int>()
        for (match in FILE_COLON_LINE_REGEX.findAll(diagnostic)) {
            match.groupValues[1].toIntOrNull()?.let(lines::add)
        }
        for (match in TS_PAREN_LINE_REGEX.findAll(diagnostic)) {
            match.groupValues[1].toIntOrNull()?.let(lines::add)
        }
        for (match in PYTHON_LINE_REGEX.findAll(diagnostic)) {
            match.groupValues[1].toIntOrNull()?.let(lines::add)
        }

        return lines
            .filter { line -> line >= 1 && (maxLine == null || line <= maxLine) }
            .toSet()
    }
}
