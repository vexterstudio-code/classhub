package com.example.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400

private enum class InlineTokenType {
    BOLD, UNDERLINE, STRIKE, HIGHLIGHT, CODE, ITALIC
}

private data class TokenMatch(
    val index: Int,
    val length: Int,
    val type: InlineTokenType,
    val inner: String
)

private val PATTERNS: List<Pair<InlineTokenType, Regex>> = listOf(
    InlineTokenType.BOLD to Regex("\\*\\*([^\\n]+?)\\*\\*"),
    InlineTokenType.UNDERLINE to Regex("__([^\\n]+?)__"),
    InlineTokenType.STRIKE to Regex("~~([^\\n]+?)~~"),
    InlineTokenType.HIGHLIGHT to Regex("==([^\\n]+?)=="),
    InlineTokenType.CODE to Regex("`([^`\\n]+?)`"),
    InlineTokenType.ITALIC to Regex("\\*(?!\\s)([^\\*\\n]+?)(?<!\\s)\\*")
)

fun stripFormattingMarkers(raw: String): String {
    if (raw.isEmpty()) return ""
    return raw
        .replace(Regex("\\*\\*([\\s\\S]+?)\\*\\*"), "$1")
        .replace(Regex("__([\\s\\S]+?)__"), "$1")
        .replace(Regex("~~([\\s\\S]+?)~~"), "$1")
        .replace(Regex("==([\\s\\S]+?)=="), "$1")
        .replace(Regex("`([^`\\n]+?)`"), "$1")
        .replace(Regex("\\*(?!\\s)([^\\*\\n]+?)(?<!\\s)\\*"), "$1")
}

private fun findNextToken(text: String): TokenMatch? {
    var best: TokenMatch? = null
    for ((type, regex) in PATTERNS) {
        val match = regex.find(text)
        if (match != null && match.groupValues[1].isNotEmpty()) {
            val start = match.range.first
            if (best == null || start < best.index) {
                best = TokenMatch(
                    index = start,
                    length = match.value.length,
                    type = type,
                    inner = match.groupValues[1]
                )
            }
        }
    }
    return best
}

private fun AnnotatedString.Builder.appendInlineNodes(text: String, depth: Int) {
    if (text.isEmpty() || depth > 3) {
        append(text)
        return
    }
    var remaining = text
    while (remaining.isNotEmpty()) {
        val token = findNextToken(remaining)
        if (token == null) {
            append(remaining)
            break
        }
        if (token.index > 0) {
            append(remaining.substring(0, token.index))
        }
        val style = when (token.type) {
            InlineTokenType.BOLD -> SpanStyle(fontWeight = FontWeight.ExtraBold, color = NavyPrimary)
            InlineTokenType.ITALIC -> SpanStyle(fontStyle = FontStyle.Italic)
            InlineTokenType.UNDERLINE -> SpanStyle(textDecoration = TextDecoration.Underline)
            InlineTokenType.STRIKE -> SpanStyle(textDecoration = TextDecoration.LineThrough, color = Slate400)
            InlineTokenType.HIGHLIGHT -> SpanStyle(background = AmberHighlight, color = NavyPrimary)
            InlineTokenType.CODE -> SpanStyle(
                background = Slate100,
                color = NavyPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            )
        }
        val start = length
        if (token.type == InlineTokenType.CODE) {
            append(" ${token.inner} ")
        } else {
            appendInlineNodes(token.inner, depth + 1)
        }
        addStyle(style, start, length)
        remaining = remaining.substring(token.index + token.length)
    }
}

fun buildFormattedAnnotatedString(text: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = text.split("\n")
        lines.forEachIndexed { idx, line ->
            if (line.isNotEmpty()) {
                appendInlineNodes(line, 0)
            }
            if (idx < lines.lastIndex) {
                append("\n")
            }
        }
    }
}

@Composable
fun FormattedText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val annotated = remember(text) { buildFormattedAnnotatedString(text) }
    Text(
        text = annotated,
        style = style,
        modifier = modifier
    )
}
