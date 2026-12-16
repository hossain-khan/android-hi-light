package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PlaygroundRunnabilityCheckerTest {
    @Test
    fun check_unsupportedLanguage_returnsNull() {
        assertThat(PlaygroundRunnabilityChecker.check("SELECT * FROM users;", "sql")).isNull()
        assertThat(PlaygroundRunnabilityChecker.check("{}", "json")).isNull()
    }

    @Test
    fun check_compiledLanguages_detectMissingAndPresentMain() {
        assertThat(PlaygroundRunnabilityChecker.check("fun add(a: Int, b: Int) = a + b", "kotlin")?.status)
            .isEqualTo(RunnabilityStatus.MISSING_ENTRY_POINT)
        assertThat(PlaygroundRunnabilityChecker.check("fun main() { println(1) }", "kt")?.status)
            .isEqualTo(RunnabilityStatus.RUNNABLE)

        assertThat(PlaygroundRunnabilityChecker.check("let _ = foo();", "rust")?.status)
            .isEqualTo(RunnabilityStatus.MISSING_ENTRY_POINT)
        assertThat(PlaygroundRunnabilityChecker.check("fn main() { println!(\"hi\"); }", "rs")?.status)
            .isEqualTo(RunnabilityStatus.RUNNABLE)

        assertThat(PlaygroundRunnabilityChecker.check("func add(a, b int) int { return a + b }", "go")?.status)
            .isEqualTo(RunnabilityStatus.MISSING_ENTRY_POINT)
        assertThat(PlaygroundRunnabilityChecker.check("package main\nfunc main() {}", "golang")?.status)
            .isEqualTo(RunnabilityStatus.RUNNABLE)

        assertThat(PlaygroundRunnabilityChecker.check("class Foo { int x = 1; }", "java")?.status)
            .isEqualTo(RunnabilityStatus.MISSING_ENTRY_POINT)
        assertThat(
            PlaygroundRunnabilityChecker.check("class Main { public static void main(String[] args) {} }", "java")?.status,
        ).isEqualTo(RunnabilityStatus.RUNNABLE)
    }

    @Test
    fun check_scriptingAndTopLevelLanguages_areAlwaysRunnable() {
        assertThat(PlaygroundRunnabilityChecker.check("print('hello')", "python")?.status)
            .isEqualTo(RunnabilityStatus.RUNNABLE)
        assertThat(PlaygroundRunnabilityChecker.check("console.log('hi')", "ts")?.status)
            .isEqualTo(RunnabilityStatus.RUNNABLE)
        assertThat(PlaygroundRunnabilityChecker.check("print(\"hi\")", "swift")?.status)
            .isEqualTo(RunnabilityStatus.RUNNABLE)
    }
}
