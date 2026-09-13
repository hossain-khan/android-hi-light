package dev.hossain.hilight.feature.chat

/**
 * Suggested prompt displayed in the empty state of the AI Tutor chat.
 */
data class SuggestedPrompt(
    val question: String,
    val language: String,
)

internal val SUGGESTED_PROMPTS_BY_LANGUAGE: Map<String, List<SuggestedPrompt>> =
    mapOf(
        "typescript" to
            listOf(
                SuggestedPrompt("Explain TypeScript narrowing with a discriminated union", "typescript"),
                SuggestedPrompt("When should I use interfaces versus type aliases?", "typescript"),
                SuggestedPrompt("Show a generic function constrained by keyof", "typescript"),
                SuggestedPrompt("How should strict mode shape a TypeScript project?", "typescript"),
            ),
        "go" to
            listOf(
                SuggestedPrompt("Explain Goroutines, Channels, and Select statements with code", "go"),
                SuggestedPrompt("How does Go interface satisfaction work without 'implements'?", "go"),
                SuggestedPrompt("Explain context.Context best practices for cancellation and timeouts", "go"),
                SuggestedPrompt("How does Go's garbage collector minimize latency?", "go"),
            ),
        "kotlin" to
            listOf(
                SuggestedPrompt("Explain Kotlin coroutine Dispatchers and when to use IO vs Default", "kotlin"),
                SuggestedPrompt("How does Compose State hoisting work with Unidirectional Data Flow?", "kotlin"),
                SuggestedPrompt("Show idiomatic error handling with Result and runCatching", "kotlin"),
                SuggestedPrompt("How do Kotlin inline value classes avoid runtime allocations?", "kotlin"),
            ),
        "python" to
            listOf(
                SuggestedPrompt("How do Python asyncio event loops handle concurrent HTTP requests?", "python"),
                SuggestedPrompt("Explain type hinting with Generics and Protocols in Python", "python"),
                SuggestedPrompt("Show how Python dataclasses and Pydantic differ for data validation", "python"),
                SuggestedPrompt("How does Python's GIL impact CPU-bound vs IO-bound tasks?", "python"),
            ),
        "rust" to
            listOf(
                SuggestedPrompt("Explain error handling in Rust using Result and the '?' operator", "rust"),
                SuggestedPrompt("How do Rust borrowing and lifetimes ensure memory safety without GC?", "rust"),
                SuggestedPrompt("Show how to implement the Iterator trait for a custom struct", "rust"),
                SuggestedPrompt("What is the difference between Arc<Mutex<T>> and channels?", "rust"),
            ),
        "swift" to
            listOf(
                SuggestedPrompt("How do Swift actors and @MainActor prevent data races in concurrency?", "swift"),
                SuggestedPrompt("Explain Swift opaque return types (some View) versus any View", "swift"),
                SuggestedPrompt("Show custom async sequence implementation with AsyncIterator", "swift"),
                SuggestedPrompt("How do Swift struct value semantics differ from class references?", "swift"),
            ),
        "sql" to
            listOf(
                SuggestedPrompt("Explain Common Table Expressions (CTEs) and Window Functions", "sql"),
                SuggestedPrompt("How do index scans differ from index seek and sequential scans?", "sql"),
                SuggestedPrompt("Show how to structure a recursive CTE for hierarchical tree data", "sql"),
                SuggestedPrompt("What are database isolation levels and dirty vs phantom reads?", "sql"),
            ),
        "json" to
            listOf(
                SuggestedPrompt("How do JSON Schema validation drafts handle polymorphic structures?", "json"),
                SuggestedPrompt("Show how to structure nested JSON for RESTful API pagination", "json"),
            ),
    )

internal val CURATED_GENERAL_PROMPTS: List<SuggestedPrompt> =
    listOf(
        SuggestedPrompt("Explain TypeScript narrowing with a discriminated union", "typescript"),
        SuggestedPrompt("Explain Goroutines, Channels, and Select statements with code", "go"),
        SuggestedPrompt("Explain Kotlin coroutine Dispatchers and when to use IO vs Default", "kotlin"),
        SuggestedPrompt("How do Python asyncio event loops handle concurrent HTTP requests?", "python"),
        SuggestedPrompt("Explain error handling in Rust using Result and the '?' operator", "rust"),
        SuggestedPrompt("How do Swift actors and @MainActor prevent data races in concurrency?", "swift"),
    )
