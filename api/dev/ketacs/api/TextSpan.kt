package dev.ketacs.api

/**
 * A piece of the document, from offset [start] up to but not including [end].
 * Both are UTF-16 offsets, like the ones of [CommandContext.replaceRange].
 */
data class TextSpan(val start: Int, val end: Int) {
    init {
        require(start in 0..end) { "A span starts at 0 or later and ends after it starts, but this is $start to $end" }
    }
}
