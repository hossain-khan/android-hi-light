package dev.hossain.hilight.core.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportLineSelectionTest {
    @Test
    fun `parseLineSelection parses single lines and ranges`() {
        assertEquals(
            listOf(2, 5, 6, 7, 10),
            parseLineSelection("2, 5-7, 10", maxLine = 12).toList(),
        )
    }

    @Test
    fun `parseLineSelection ignores invalid tokens and clamps to maxLine`() {
        assertEquals(
            listOf(1, 2, 8, 9, 10),
            parseLineSelection("abc, 0, 8-20, 5-3, 1-2", maxLine = 10).toList(),
        )
    }

    @Test
    fun `parseLineSelection returns empty for blank input`() {
        assertTrue(parseLineSelection("  ", maxLine = 10).isEmpty())
    }

    @Test
    fun `parseLineRange handles optional bounds and full-range normalization`() {
        assertNull(parseLineRange("", "", maxLine = 10))
        assertNull(parseLineRange("1", "10", maxLine = 10))
        assertEquals(3..10, parseLineRange("3", "", maxLine = 10))
        assertEquals(1..5, parseLineRange("", "5", maxLine = 10))
        assertEquals(4..7, parseLineRange("4", "7", maxLine = 10))
        assertNull(parseLineRange("8", "3", maxLine = 10))
    }

    @Test
    fun `visibleCodeForWidth slices lines according to lineRange`() {
        val code = "line1\nline2\nline3\nline4"
        assertEquals(code, visibleCodeForWidth(code, null))
        assertEquals("line2\nline3", visibleCodeForWidth(code, 2..3))
    }
}
