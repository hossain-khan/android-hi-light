package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.model.Tag

val sampleKotlinSnippet =
    Snippet(
        id = 1L,
        title = "Quicksort Algorithm",
        code =
            """
            fun <T : Comparable<T>> List<T>.quickSort(): List<T> {
                if (size <= 1) return this
                val pivot = first()
                val equal = filter { it == pivot }
                val less = drop(1).filter { it < pivot }
                val greater = drop(1).filter { it > pivot }
                return less.quickSort() + equal + greater.quickSort()
            }
            """.trimIndent(),
        language = "kotlin",
        detectedLanguage = "kotlin",
        source = SnippetSource.AUTHORED,
        sourceUrl = null,
        isSaved = true,
        createdAt = 1_700_000_000_000L,
        updatedAt = 1_700_000_050_000L,
        lastViewedAt = 1_700_000_050_000L,
        tags = listOf(Tag(1L, "algorithms"), Tag(2L, "kotlin")),
    )

val samplePythonSnippet =
    Snippet(
        id = 2L,
        title = "Fibonacci Generator",
        code =
            """
            def fibonacci():
                a, b = 0, 1
                while True:
                    yield a
                    a, b = b, a + b
            """.trimIndent(),
        language = "python",
        detectedLanguage = "python",
        source = SnippetSource.FILE,
        sourceUrl = null,
        isSaved = false,
        createdAt = 1_700_000_100_000L,
        updatedAt = 1_700_000_100_000L,
        lastViewedAt = 1_700_000_200_000L,
        tags = listOf(Tag(3L, "python"), Tag(4L, "math")),
    )

val sampleJavaScriptSnippet =
    Snippet(
        id = 3L,
        title = "Async Fetch With Retry",
        code =
            """
            async function fetchWithRetry(url, retries = 3) {
                for (let i = 0; i < retries; i++) {
                    try {
                        const response = await fetch(url);
                        if (response.ok) return await response.json();
                    } catch (err) {
                        if (i === retries - 1) throw err;
                    }
                }
            }
            """.trimIndent(),
        language = "javascript",
        detectedLanguage = "javascript",
        source = SnippetSource.SHARED,
        sourceUrl = "https://example.com/snippet",
        isSaved = false,
        createdAt = 1_700_000_300_000L,
        updatedAt = 1_700_000_300_000L,
        lastViewedAt = 1_700_000_400_000L,
        tags = listOf(Tag(5L, "javascript"), Tag(6L, "networking")),
    )

val sampleRustSnippet =
    Snippet(
        id = 4L,
        title = "Thread Safe Counter",
        code =
            """
            use std::sync::atomic::{AtomicUsize, Ordering};

            struct Counter {
                val: AtomicUsize,
            }

            impl Counter {
                fn increment(&self) -> usize {
                    self.val.fetch_add(1, Ordering::SeqCst)
                }
            }
            """.trimIndent(),
        language = "rust",
        detectedLanguage = "rust",
        source = SnippetSource.AUTHORED,
        sourceUrl = null,
        isSaved = true,
        createdAt = 1_700_000_500_000L,
        updatedAt = 1_700_000_600_000L,
        lastViewedAt = 1_700_000_600_000L,
        tags = listOf(Tag(7L, "rust"), Tag(8L, "concurrency")),
    )

val sampleSnippets: List<Snippet> =
    listOf(
        sampleKotlinSnippet,
        samplePythonSnippet,
        sampleJavaScriptSnippet,
        sampleRustSnippet,
    )
