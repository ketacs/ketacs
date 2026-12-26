package dev.ketacs.api

/**
 * A declaration in the current file, as the Structure tool window of the IDE
 * lists it.
 *
 * @property name the name in the code, for example `UserRepository`.
 * @property kind what the IDE calls it, for example `class`, `function` or
 *   `method`. The words differ between languages.
 * @property span all of its text, body included.
 * @property nameOffset where its name is in the text.
 * @property depth how many symbols it is in: 0 at the top of the file.
 */
data class CodeSymbol(
    val name: String,
    val kind: String,
    val span: TextSpan,
    val nameOffset: Int,
    val depth: Int,
)

/** The symbols around the caret, from the outermost to the innermost, for example a class and its function. */
suspend fun CommandContext.symbolsAtCaret(): List<CodeSymbol> {
    val caret = caretOffset()
    return symbols().filter { caret in it.span.start..it.span.end }
}

/** The innermost symbol around the caret, or `null` when the caret is in none. */
suspend fun CommandContext.symbolAtCaret(): CodeSymbol? = symbolsAtCaret().lastOrNull()
