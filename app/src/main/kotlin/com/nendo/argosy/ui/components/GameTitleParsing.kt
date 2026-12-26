package com.nendo.argosy.ui.components

data class ParsedTitle(
    val seriesName: String?,
    val gameName: String
)

private val SEPARATOR = Regex("""(?<=\S)(?::(?=\s)|\s+([-–—−~〜～])(?=\s*\S))""")

private const val TILDES = "~〜～"

fun parseGameTitle(title: String): ParsedTitle {
    val trimmed = title.trim()
    val whole = ParsedTitle(seriesName = null, gameName = title)
    val separator = SEPARATOR.find(trimmed) ?: return whole
    val rest = trimmed.substring(separator.range.last + 1)
    val mark = separator.groupValues[1].firstOrNull()
    val entry = if (mark != null && (mark in TILDES || !rest.first().isWhitespace())) {
        rest.withoutClosing(mark) ?: return whole
    } else {
        rest
    }.trim()
    if (entry.isEmpty()) return whole
    return ParsedTitle(seriesName = trimmed.substring(0, separator.range.first).trim(), gameName = entry)
}

private fun String.withoutClosing(mark: Char): String? {
    val closing = indices.firstOrNull { index ->
        index > 0 && this[index] == mark && !this[index - 1].isWhitespace() &&
            getOrNull(index + 1)?.isLetterOrDigit() != true
    }
    return when {
        closing == null -> removeSuffix(mark.toString())
        closing == lastIndex -> dropLast(1)
        else -> null
    }
}
