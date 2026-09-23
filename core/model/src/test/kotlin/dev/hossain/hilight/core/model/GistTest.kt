package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class GistTest {
    @Test
    fun `totalSize computes sum of all file sizes`() {
        val gist =
            Gist(
                id = "gist-1",
                description = "Demo",
                isPublic = true,
                createdAt = 0L,
                updatedAt = 0L,
                htmlUrl = "https://gist.github.com/1",
                files =
                    listOf(
                        GistFile(filename = "file1.kt", size = 1000L),
                        GistFile(filename = "file2.kt", size = 2500L),
                    ),
            )

        assertThat(gist.totalSize).isEqualTo(3500L)
    }

    @Test
    fun `distinctLanguages extracts unique non-blank languages`() {
        val gist =
            Gist(
                id = "gist-1",
                description = "Demo",
                isPublic = true,
                createdAt = 0L,
                updatedAt = 0L,
                htmlUrl = "https://gist.github.com/1",
                files =
                    listOf(
                        GistFile(filename = "a.kt", language = "Kotlin"),
                        GistFile(filename = "b.kt", language = "Kotlin"),
                        GistFile(filename = "c.json", language = "JSON"),
                        GistFile(filename = "d.txt", language = ""),
                        GistFile(filename = "e.bin", language = null),
                    ),
            )

        assertThat(gist.distinctLanguages).containsExactly("Kotlin", "JSON").inOrder()
    }

    @Test
    fun `hasCustomDescription returns true only when description is not blank`() {
        val withDesc =
            Gist(
                id = "1",
                description = "My Custom Title",
                isPublic = true,
                createdAt = 0L,
                updatedAt = 0L,
                htmlUrl = "https://gist.github.com/1",
            )
        val withBlankDesc =
            Gist(
                id = "2",
                description = "   ",
                isPublic = true,
                createdAt = 0L,
                updatedAt = 0L,
                htmlUrl = "https://gist.github.com/2",
            )
        val withNullDesc =
            Gist(
                id = "3",
                description = null,
                isPublic = true,
                createdAt = 0L,
                updatedAt = 0L,
                htmlUrl = "https://gist.github.com/3",
            )

        assertThat(withDesc.hasCustomDescription).isTrue()
        assertThat(withBlankDesc.hasCustomDescription).isFalse()
        assertThat(withNullDesc.hasCustomDescription).isFalse()
    }
}
