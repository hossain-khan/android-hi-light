package dev.hossain.hilight.core.model

/**
 * Describes the origin or entry method through which a code snippet was created or imported.
 */
enum class SnippetSource {
    /** Received via Android system Share sheet. */
    SHARED,

    /** Imported from a local source code or text file. */
    FILE,

    /** Imported or downloaded from a remote web URL. */
    URL,

    /** Generated during an AI Assistant chat session. */
    CHAT,

    /** Authored or edited directly by the user within HiLight. */
    AUTHORED,
}
