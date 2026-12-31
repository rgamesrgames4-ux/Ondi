package com.example.ui.studio

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Lightweight VS Code Dark+ inspired syntax highlighter for Dart, TSX, and Kotlin snippets.
 */
class CodeSyntaxVisualTransformation : VisualTransformation {
    private val keywordColor = Color(0xFF569CD6)
    private val stringColor = Color(0xFFCE9178)
    private val commentColor = Color(0xFF6A9955)
    private val typeColor = Color(0xFF4EC9B0)
    private val propertyColor = Color(0xFF9CDCFE)
    private val numberColor = Color(0xFFB5CEA8)
    private val functionColor = Color(0xFFDCDCAA)
    private val tagBracketColor = Color(0xFF808080)

    private val keywordRegex = Regex(
        """\b(class|extends|final|const|val|var|export|function|return|true|false|new|if|else|import|from)\b"""
    )
    private val typeRegex = Regex("""\b([A-Z][A-Za-z0-9_]*)\b""")
    private val propertyRegex = Regex("""\b([a-z][A-Za-z0-9_]*)(?=\s*=|\s*:)""")
    private val functionRegex = Regex("""\b([a-z][A-Za-z0-9_]*)(?=\s*\()""")
    private val numberRegex = Regex("""\b\d+(\.\d+)?\b""")
    private val stringRegex = Regex(""""[^"\n]*"|'[^'\n]*'""")
    private val commentRegex = Regex("""//.*""")
    private val bracketRegex = Regex("""[<>/{}\[\]()]""")

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val highlighted = buildAnnotatedString {
            append(raw)

            bracketRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = tagBracketColor), m.range.first, m.range.last + 1)
            }
            typeRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = typeColor), m.range.first, m.range.last + 1)
            }
            functionRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = functionColor), m.range.first, m.range.last + 1)
            }
            propertyRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = propertyColor), m.range.first, m.range.last + 1)
            }
            numberRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = numberColor), m.range.first, m.range.last + 1)
            }
            keywordRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = keywordColor), m.range.first, m.range.last + 1)
            }
            stringRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = stringColor), m.range.first, m.range.last + 1)
            }
            commentRegex.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = commentColor), m.range.first, m.range.last + 1)
            }
        }
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}
