package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PlaygroundDiagnosticParserTest {
    @Test
    fun `extracts kotlin compiler error lines`() {
        val diagnostic =
            """
            File.kt:4:13: error: unresolved reference 'foo'
                println(foo)
                        ^
            File.kt:9:5: error: expecting '}'
            """.trimIndent()

        assertThat(PlaygroundDiagnosticParser.extractErrorLines(diagnostic))
            .containsExactly(4, 9)
            .inOrder()
    }

    @Test
    fun `extracts rust compiler error lines`() {
        val diagnostic =
            """
            error[E0425]: cannot find value `x` in this scope
             --> src/main.rs:5:20
              |
            5 |     println!("{}", x);
              |                    ^ not found in this scope
            """.trimIndent()

        assertThat(PlaygroundDiagnosticParser.extractErrorLines(diagnostic))
            .containsExactly(5)
    }

    @Test
    fun `extracts go and python error lines`() {
        val goError = "./prog.go:7:2: undefined: fmt"
        val pyError =
            """
            Traceback (most recent call last):
              File "script.py", line 12, in <module>
                print(missing_var)
            NameError: name 'missing_var' is not defined
            """.trimIndent()

        assertThat(PlaygroundDiagnosticParser.extractErrorLines(goError)).containsExactly(7)
        assertThat(PlaygroundDiagnosticParser.extractErrorLines(pyError)).containsExactly(12)
    }

    @Test
    fun `extracts typescript paren format and respects maxLine`() {
        val tsError = "script.ts(3,10): error TS2304: Cannot find name 'bar'."
        assertThat(PlaygroundDiagnosticParser.extractErrorLines(tsError, maxLine = 10)).containsExactly(3)
        assertThat(PlaygroundDiagnosticParser.extractErrorLines(tsError, maxLine = 2)).isEmpty()
    }

    @Test
    fun `extracts java and swift compiler error lines`() {
        val javaError = "Main.java:12: error: ';' expected"
        val swiftError = "main.swift:7:9: error: cannot find 'value' in scope"

        assertThat(PlaygroundDiagnosticParser.extractErrorLines(javaError)).containsExactly(12)
        assertThat(PlaygroundDiagnosticParser.extractErrorLines(swiftError)).containsExactly(7)
    }

    @Test
    fun `ignores bare line references in prose diagnostics`() {
        val proseDiagnostic = "Compilation failed: see documentation note on line 42 for details"

        assertThat(PlaygroundDiagnosticParser.extractErrorLines(proseDiagnostic)).isEmpty()
    }

    @Test
    fun `returns empty set for blank or non-line diagnostics`() {
        assertThat(PlaygroundDiagnosticParser.extractErrorLines("")).isEmpty()
        assertThat(PlaygroundDiagnosticParser.extractErrorLines("Network timeout")).isEmpty()
    }
}
