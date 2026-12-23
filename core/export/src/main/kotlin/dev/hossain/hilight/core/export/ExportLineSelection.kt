package dev.hossain.hilight.core.export

/**
 * Parses a comma-separated line selection expression such as `"3, 5-7"` into a sorted set of
 * 1-indexed line numbers clamped to `1..maxLine`.
 *
 * Invalid tokens, reversed ranges, and out-of-bounds numbers are ignored.
 */
internal fun parseLineSelection(
    input: String,
    maxLine: Int,
): Set<Int> {
    if (input.isBlank() || maxLine < 1) return emptySet()

    val result = sortedSetOf<Int>()
    for (rawToken in input.split(',')) {
        val token = rawToken.trim()
        if (token.isEmpty()) continue

        if ('-' in token) {
            val parts = token.split('-')
            if (parts.size != 2) continue
            val start = parts[0].trim().toIntOrNull() ?: continue
            val end = parts[1].trim().toIntOrNull() ?: continue
            if (start > end) continue
            val clampedStart = start.coerceAtLeast(1)
            val clampedEnd = end.coerceAtMost(maxLine)
            if (clampedStart <= clampedEnd) {
                for (line in clampedStart..clampedEnd) {
                    result.add(line)
                }
            }
        } else {
            val line = token.toIntOrNull() ?: continue
            if (line in 1..maxLine) {
                result.add(line)
            }
        }
    }
    return result
}

/**
 * Parses optional 1-indexed [startInput] and [endInput] text values into a cropped [IntRange]
 * within `1..maxLine`.
 *
 * Returns `null` when both inputs are blank, when values are invalid/inverted, or when the
 * resulting range covers the full `1..maxLine` snippet.
 */
internal fun parseLineRange(
    startInput: String,
    endInput: String,
    maxLine: Int,
): IntRange? {
    if (maxLine < 1) return null
    val trimmedStart = startInput.trim()
    val trimmedEnd = endInput.trim()
    if (trimmedStart.isEmpty() && trimmedEnd.isEmpty()) return null

    val start =
        if (trimmedStart.isEmpty()) {
            1
        } else {
            trimmedStart.toIntOrNull() ?: return null
        }
    val end =
        if (trimmedEnd.isEmpty()) {
            maxLine
        } else {
            trimmedEnd.toIntOrNull() ?: return null
        }

    val clampedStart = start.coerceIn(1, maxLine)
    val clampedEnd = end.coerceIn(1, maxLine)
    if (clampedStart > clampedEnd) return null
    if (clampedStart == 1 && clampedEnd == maxLine) return null
    return clampedStart..clampedEnd
}

/**
 * Returns the subset of [code] displayed when [lineRange] is applied, used to compute natural
 * export card width without reserving space for cropped-out lines.
 */
internal fun visibleCodeForWidth(
    code: String,
    lineRange: IntRange?,
): String {
    if (lineRange == null) return code
    val lines = code.lines()
    if (lines.isEmpty()) return code
    val startIdx = (lineRange.first - 1).coerceIn(0, lines.lastIndex)
    val endIdx = (lineRange.last - 1).coerceIn(startIdx, lines.lastIndex)
    return lines.subList(startIdx, endIdx + 1).joinToString("\n")
}
