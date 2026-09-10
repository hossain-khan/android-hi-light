package dev.hossain.hilight.feature.showcase.model

data class ShowcaseSample(
    val id: String,
    val language: String,
    val displayName: String,
    val title: String,
    val description: String,
    val code: String,
)

object ShowcaseSamples {
    val kotlinSample =
        ShowcaseSample(
            id = "kotlin",
            language = "kotlin",
            displayName = "Kotlin",
            title = "Async Data Pipeline",
            description = "Coroutines Flow with StateFlow emission and error handling",
            code =
                """
                // Kotlin Coroutines StateFlow Pipeline
                data class UserProfile(val id: Long, val name: String, val role: String)

                class UserRepository(private val api: ApiClient) {
                    private val _users = MutableStateFlow<List<UserProfile>>(emptyList())
                    val users: StateFlow<List<UserProfile>> = _users.asStateFlow()

                    fun fetchUsers(): Flow<Result<List<UserProfile>>> = flow {
                        emit(Result.Loading)
                        try {
                            val response = api.getUsers()
                            _users.value = response
                            emit(Result.Success(response))
                        } catch (e: Exception) {
                            emit(Result.Error(e.localizedMessage ?: "Unknown error"))
                        }
                    }.flowOn(Dispatchers.IO)
                }
                """.trimIndent(),
        )

    val pythonSample =
        ShowcaseSample(
            id = "python",
            language = "python",
            displayName = "Python",
            title = "Async Context Manager & Decorator",
            description = "Type hints, dataclasses, and async generator patterns",
            code =
                """
                # Modern Python 3.12+ Async Pipeline
                from dataclasses import dataclass, field
                from typing import AsyncGenerator, Optional
                import asyncio

                @dataclass(frozen=True, slots=True)
                class MetricEvent:
                    timestamp: float
                    key: str
                    value: float
                    metadata: dict[str, str] = field(default_factory=dict)

                async def event_stream(source: str) -> AsyncGenerator[MetricEvent, None]:
                    '''Yields synthetic telemetry events at regular intervals.'''
                    for idx in range(10):
                        await asyncio.sleep(0.05)
                        yield MetricEvent(
                            timestamp=asyncio.get_running_loop().time(),
                            key=f"{source}.latency",
                            value=idx * 1.5,
                            metadata={"env": "production"}
                        )
                """.trimIndent(),
        )

    val rustSample =
        ShowcaseSample(
            id = "rust",
            language = "rust",
            displayName = "Rust",
            title = "Safe Memory & Pattern Matching",
            description = "Traits, Result<T, E> handling, and exhaustive match",
            code =
                """
                // Rust Safe Memory & Enums
                #[derive(Debug, Clone, PartialEq)]
                pub enum ConnectionState {
                    Connecting(String),
                    Established { session_id: u64, latency_ms: u32 },
                    Failed(String),
                }

                pub trait SessionHandler {
                    fn transition(&mut self, next: ConnectionState) -> Result<(), String>;
                }

                pub fn handle_packet(bytes: &[u8]) -> Result<ConnectionState, &'static str> {
                    match bytes.first() {
                        Some(&0x01) => Ok(ConnectionState::Connecting("127.0.0.1".into())),
                        Some(&0x02) => Ok(ConnectionState::Established {
                            session_id: 42,
                            latency_ms: 12,
                        }),
                        _ => Err("Invalid packet header"),
                    }
                }
                """.trimIndent(),
        )

    val swiftSample =
        ShowcaseSample(
            id = "swift",
            language = "swift",
            displayName = "Swift",
            title = "Actor & Structured Concurrency",
            description = "Thread-safe actor state and async/await task groups",
            code =
                """
                // Swift 6 Actor State Isolation
                import Foundation

                actor ImageCache {
                    private var storage: [URL: Data] = [:]

                    func image(for url: URL) -> Data? {
                        storage[url]
                    }

                    func cache(_ data: Data, for url: URL) {
                        storage[url] = data
                    }
                }

                func fetchImages(urls: [URL], cache: ImageCache) async throws -> [Data] {
                    try await withThrowingTaskGroup(of: Data.self) { group in
                        for url in urls {
                            group.addTask {
                                let (data, _) = try await URLSession.shared.data(from: url)
                                await cache.cache(data, for: url)
                                return data
                            }
                        }
                        return try await group.reduce(into: []) { ${'$'}0.append(${'$'}1) }
                    }
                }
                """.trimIndent(),
        )

    val goSample =
        ShowcaseSample(
            id = "go",
            language = "go",
            displayName = "Go",
            title = "Goroutines & Channel Multiplexing",
            description = "Select statement with context cancellation and channels",
            code =
                """
                // Go Concurrent Worker Multiplexing
                package main

                import (
                    "context"
                    "fmt"
                    "time"
                )

                type TaskResult struct {
                    ID  int
                    Err error
                }

                func worker(ctx context.Context, id int, out chan<- TaskResult) {
                    select {
                    case <-ctx.Done():
                        out <- TaskResult{ID: id, Err: ctx.Err()}
                    case <-time.After(50 * time.Millisecond):
                        out <- TaskResult{ID: id, Err: nil}
                    }
                }
                """.trimIndent(),
        )

    val typeScriptSample =
        ShowcaseSample(
            id = "typescript",
            language = "typescript",
            displayName = "TypeScript",
            title = "Generic Discriminated Unions",
            description = "Strict typing, mapped types, and asynchronous handlers",
            code =
                """
                // TypeScript Discriminated Unions & Generics
                export type ApiResponse<T> =
                    | { status: "success"; data: T; timestamp: number }
                    | { status: "error"; message: string; code: number };

                export interface Repository<T> {
                    findById(id: string): Promise<ApiResponse<T>>;
                    save(entity: T): Promise<ApiResponse<void>>;
                }

                export function assertNever(x: never): never {
                    throw new Error(`Unexpected object: ${'$'}{x}`);
                }
                """.trimIndent(),
        )

    val jsonSample =
        ShowcaseSample(
            id = "json",
            language = "json",
            displayName = "JSON",
            title = "Schema & Configuration",
            description = "Nested keys, primitives, and boolean flags",
            code =
                """
                {
                  "${'$'}schema": "https://json-schema.org/draft/2020-12/schema",
                  "app": "HiLight",
                  "version": "1.0.0",
                  "features": {
                    "syntaxHighlighting": true,
                    "engine": "compose-highlight",
                    "offlineSupport": true,
                    "supportedLanguages": 190,
                    "bundledThemes": [
                      "tomorrow",
                      "tomorrowNight",
                      "atomOneDark",
                      "atomOneLight",
                      "githubLight",
                      "githubDark",
                      "draculaDark",
                      "alucardLight"
                    ]
                  },
                  "performance": {
                    "targetFrameBudgetMs": 16.6,
                    "preWarmEnabled": true
                  }
                }
                """.trimIndent(),
        )

    val sqlSample =
        ShowcaseSample(
            id = "sql",
            language = "sql",
            displayName = "SQL",
            title = "Analytical Window Query",
            description = "Common Table Expressions (CTE), JOINs, and aggregates",
            code =
                """
                -- Top active users by snippet creation
                WITH UserSnippetStats AS (
                    SELECT
                        u.id AS user_id,
                        u.username,
                        COUNT(s.id) AS total_snippets,
                        MAX(s.created_at) AS last_active,
                        DENSE_RANK() OVER (ORDER BY COUNT(s.id) DESC) as ranking
                    FROM users u
                    INNER JOIN snippets s ON u.id = s.author_id
                    WHERE s.is_archived = 0
                    GROUP BY u.id, u.username
                )
                SELECT user_id, username, total_snippets, last_active, ranking
                FROM UserSnippetStats
                WHERE ranking <= 10
                ORDER BY ranking ASC;
                """.trimIndent(),
        )

    val allSamples: List<ShowcaseSample> =
        listOf(
            kotlinSample,
            pythonSample,
            rustSample,
            swiftSample,
            goSample,
            typeScriptSample,
            jsonSample,
            sqlSample,
        )

    val streamingSample =
        """
        // Streaming Token Simulation
        fun calculateFibonacci(n: Int): Long {
            require(n >= 0) { "Index must be non-negative" }
            if (n <= 1) return n.toLong()
            var prev = 0L
            var current = 1L
            for (i in 2..n) {
                val next = prev + current
                prev = current
                current = next
            }
            return current
        }
        """.trimIndent()
}
