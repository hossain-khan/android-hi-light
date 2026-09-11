package dev.hossain.hilight.core.highlight.catalog

import dev.hossain.highlight.engine.HighlightEngine
import dev.hossain.highlight.engine.HighlightLanguage

/**
 * Catalog of syntax highlighting languages supported by HiLight and compose-highlight.
 * Exposes language listings and extension mapping so features do not depend directly on the library.
 */
object LanguageCatalog {
    @Volatile
    private var cachedSupportedLanguages: List<String>? = null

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
     * Full list of recognized languages in sorted order (190+ languages supported by compose-highlight).
     * Serves as the synchronous baseline and fallback when [HighlightEngine] is not yet queried.
     */
    val allLanguages: List<String> =
        listOf(
            "1c",
            "abnf",
            "accesslog",
            "actionscript",
            "ada",
            "angelscript",
            "apache",
            "applescript",
            "arcade",
            "arduino",
            "armasm",
            "asciidoc",
            "aspectj",
            "autohotkey",
            "autoit",
            "avrasm",
            "awk",
            "axapta",
            "bash",
            "basic",
            "bnf",
            "brainfuck",
            "c",
            "cal",
            "capnproto",
            "ceylon",
            "clean",
            "clojure",
            "clojure-repl",
            "cmake",
            "coffeescript",
            "coq",
            "cos",
            "cpp",
            "crmsh",
            "crystal",
            "csharp",
            "csp",
            "css",
            "d",
            "dart",
            "delphi",
            "diff",
            "django",
            "dns",
            "dockerfile",
            "dos",
            "dsconfig",
            "dts",
            "dust",
            "ebnf",
            "elixir",
            "elm",
            "erb",
            "erlang",
            "erlang-repl",
            "excel",
            "fix",
            "flix",
            "fortran",
            "freedesktop",
            "fsharp",
            "gams",
            "gauss",
            "gcode",
            "gherkin",
            "glsl",
            "gml",
            "go",
            "golo",
            "gradle",
            "graphql",
            "groovy",
            "haml",
            "handlebars",
            "haskell",
            "haxe",
            "hsp",
            "html",
            "http",
            "hy",
            "inform7",
            "ini",
            "irpf90",
            "isbl",
            "java",
            "javascript",
            "jboss-cli",
            "json",
            "julia",
            "julia-repl",
            "kotlin",
            "lasso",
            "latex",
            "ldif",
            "leaf",
            "less",
            "lisp",
            "livecodeserver",
            "livescript",
            "llvm",
            "lsl",
            "lua",
            "makefile",
            "markdown",
            "mathematica",
            "matlab",
            "maxima",
            "mel",
            "mercury",
            "mipsasm",
            "mizar",
            "mojolicious",
            "monkey",
            "moonscript",
            "n1ql",
            "nestedtext",
            "nginx",
            "nim",
            "nix",
            "node-repl",
            "nsis",
            "objectivec",
            "ocaml",
            "openscad",
            "oxygene",
            "parser3",
            "perl",
            "pf",
            "pgsql",
            "php",
            "php-template",
            "plaintext",
            "pony",
            "powershell",
            "processing",
            "profile",
            "prolog",
            "properties",
            "protobuf",
            "puppet",
            "purebasic",
            "python",
            "python-repl",
            "q",
            "qml",
            "r",
            "reasonml",
            "rib",
            "roboconf",
            "routeros",
            "rsl",
            "ruby",
            "ruleslanguage",
            "rust",
            "sas",
            "scala",
            "scheme",
            "scilab",
            "scss",
            "shell",
            "smali",
            "smalltalk",
            "sml",
            "sqf",
            "sql",
            "stan",
            "stata",
            "step21",
            "stylus",
            "subunit",
            "swift",
            "taggerscript",
            "tap",
            "tcl",
            "thrift",
            "tp",
            "twig",
            "typescript",
            "vala",
            "vbnet",
            "vbscript",
            "vbscript-html",
            "verilog",
            "vhdl",
            "vim",
            "wasm",
            "wren",
            "x86asm",
            "xl",
            "xml",
            "xquery",
            "yaml",
            "zephir",
        ).sorted()

    /**
     * Retrieves the complete list of supported languages using compose-highlight's
     * [HighlightEngine.supportedLanguages] API.
     *
     * Caches the result in memory so subsequent calls return immediately without a JS bridge round-trip.
     * Falls back to [allLanguages] on failure.
     */
    suspend fun supportedLanguages(engine: HighlightEngine): List<String> {
        cachedSupportedLanguages?.let { return it }
        val languages =
            engine
                .supportedLanguages()
                .map { list ->
                    if ("html" !in list) (list + "html").sorted() else list
                }.getOrElse { allLanguages }
        if (languages.isNotEmpty()) {
            cachedSupportedLanguages = languages
        }
        return languages
    }

    /**
     * Checks if the given language identifier is supported.
     */
    fun isSupported(language: String): Boolean {
        val target = language.trim()
        val currentList = cachedSupportedLanguages ?: allLanguages
        return currentList.any { it.equals(target, ignoreCase = true) }
    }

    /**
     * Resolves a file extension (without leading dot) to a supported language identifier.
     */
    fun fromExtension(extension: String): String? = HighlightLanguage.fromExtension(extension)
}
