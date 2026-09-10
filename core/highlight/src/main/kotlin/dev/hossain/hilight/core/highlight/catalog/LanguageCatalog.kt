package dev.hossain.hilight.core.highlight.catalog

import dev.hossain.highlight.engine.HighlightLanguage

/**
 * Catalog of syntax highlighting languages supported by HiLight and compose-highlight.
 * Exposes language listings and extension mapping so features do not depend directly on the library.
 */
object LanguageCatalog {
    /**
     * Primary supported languages, curated for high visibility and quick access in pickers.
     */
    val primaryLanguages: List<String> =
        listOf(
            "kotlin",
            "java",
            "python",
            "typescript",
            "javascript",
            "rust",
            "go",
            "swift",
            "c",
            "cpp",
            "csharp",
            "sql",
            "json",
            "yaml",
            "html",
            "css",
            "markdown",
            "bash",
            "xml",
            "dockerfile",
        )

    /**
     * Full list of recognized languages in sorted order.
     */
    val allLanguages: List<String> =
        listOf(
            "applescript",
            "awk",
            "bash",
            "c",
            "clojure",
            "cmake",
            "coffeescript",
            "cpp",
            "crystal",
            "csharp",
            "css",
            "d",
            "dart",
            "diff",
            "dockerfile",
            "elixir",
            "elm",
            "erlang",
            "fortran",
            "fsharp",
            "glsl",
            "go",
            "gradle",
            "graphql",
            "groovy",
            "haml",
            "handlebars",
            "haskell",
            "haxe",
            "html",
            "ini",
            "java",
            "javascript",
            "json",
            "julia",
            "kotlin",
            "latex",
            "less",
            "lisp",
            "lua",
            "makefile",
            "markdown",
            "nginx",
            "nim",
            "nix",
            "ocaml",
            "perl",
            "php",
            "plaintext",
            "powershell",
            "prolog",
            "protobuf",
            "python",
            "qml",
            "r",
            "ruby",
            "rust",
            "scala",
            "scheme",
            "scss",
            "sql",
            "stylus",
            "swift",
            "tcl",
            "toml",
            "typescript",
            "vbnet",
            "vbscript",
            "vim",
            "wasm",
            "xml",
            "yaml",
        ).sorted()

    /**
     * Checks if the given language identifier is supported.
     */
    fun isSupported(language: String): Boolean = allLanguages.any { it.equals(language.trim(), ignoreCase = true) }

    /**
     * Resolves a file extension (without leading dot) to a supported language identifier.
     */
    fun fromExtension(extension: String): String? = HighlightLanguage.fromExtension(extension)
}
