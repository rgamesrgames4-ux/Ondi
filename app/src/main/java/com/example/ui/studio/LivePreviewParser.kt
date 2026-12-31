package com.example.ui.studio

import androidx.compose.ui.graphics.Color

object LivePreviewParser {

    fun parseOndiConfig(code: String): OndiPreviewConfig {
        val base = OndiPreviewConfig()
        val darkMode = extractBoolean(code, "darkMode") ?: base.darkMode
        val parsedBg = extractColor(code, "bgColor")
        val bgColor = when {
            darkMode && (parsedBg == null || parsedBg == base.bgColor) -> Color(0xFF121517)
            else -> parsedBg ?: base.bgColor
        }
        return base.copy(
            modelName = extractString(code, "modelName") ?: base.modelName,
            avatarLetter = (extractString(code, "avatarLetter") ?: base.avatarLetter).take(2),
            greeting = extractString(code, "greeting") ?: base.greeting,
            subtitle = extractString(code, "subtitle") ?: base.subtitle,
            arcText = extractString(code, "arcText") ?: base.arcText,
            talkTitle = extractString(code, "talkTitle") ?: base.talkTitle,
            talkHint = extractString(code, "talkHint") ?: base.talkHint,
            newChatTitle = extractString(code, "newChatTitle") ?: base.newChatTitle,
            badgeText = (extractString(code, "badgeText") ?: base.badgeText).take(10),
            showBadge = extractBoolean(code, "showBadge") ?: base.showBadge,
            imageTitle = extractString(code, "imageTitle") ?: base.imageTitle,
            recentTitle = extractString(code, "recentTitle") ?: base.recentTitle,
            chatOne = extractString(code, "chatOne") ?: base.chatOne,
            chatTwo = extractString(code, "chatTwo") ?: base.chatTwo,
            promptHint = extractString(code, "promptHint") ?: base.promptHint,
            darkMode = darkMode,
            bgColor = bgColor,
            mintColor = extractColor(code, "mintColor") ?: base.mintColor,
            peachColor = extractColor(code, "peachColor") ?: base.peachColor,
            charcoalColor = extractColor(code, "charcoalColor") ?: base.charcoalColor,
            badgeColor = extractColor(code, "badgeColor") ?: base.badgeColor,
            avatarColor = extractColor(code, "avatarColor") ?: base.avatarColor
        )
    }

    fun parseChatListConfig(code: String): ChatListPreviewConfig {
        val base = ChatListPreviewConfig()
        val darkMode = extractBoolean(code, "darkMode") ?: base.darkMode
        val palette = listOf(
            Color(0xFF25D366),
            Color(0xFFF06A3E),
            Color(0xFF4A90E2),
            Color(0xFF9B59B6),
            Color(0xFFE67E22)
        )
        val parsedChats = (1..5).mapNotNull { idx ->
            val raw = extractString(code, "chat$idx") ?: return@mapNotNull null
            val parts = raw.split("|").map { it.trim() }
            if (parts.isEmpty() || parts[0].isBlank()) return@mapNotNull null
            SimulatedChatItem(
                name = parts[0],
                message = parts.getOrElse(1) { "" },
                time = parts.getOrElse(2) { "Now" },
                unread = parts.getOrNull(3)?.toIntOrNull()?.coerceIn(0, 99) ?: 0,
                avatarColor = palette[(idx - 1) % palette.size]
            )
        }
        val rawBg = extractColor(code, "bgColor")
        val rawSurface = extractColor(code, "surfaceColor")
        return base.copy(
            headerTitle = extractString(code, "headerTitle") ?: base.headerTitle,
            accentColor = extractColor(code, "accentColor") ?: base.accentColor,
            bgColor = when {
                !darkMode && (rawBg == null || rawBg == base.bgColor) -> Color(0xFFFFFFFF)
                else -> rawBg ?: base.bgColor
            },
            surfaceColor = when {
                !darkMode && (rawSurface == null || rawSurface == base.surfaceColor) -> Color(0xFFF0F2F5)
                else -> rawSurface ?: base.surfaceColor
            },
            showSearchBar = extractBoolean(code, "showSearchBar") ?: base.showSearchBar,
            darkMode = darkMode,
            searchPlaceholder = extractString(code, "searchPlaceholder") ?: base.searchPlaceholder,
            chats = if (parsedChats.isNotEmpty()) parsedChats else defaultSimulatedChats
        )
    }

    fun isHtmlCode(code: String): Boolean {
        val trimmed = code.trimStart().lowercase()
        return trimmed.contains("<!doctype html") ||
            trimmed.contains("<html") ||
            trimmed.contains("<body") ||
            trimmed.contains("<canvas") ||
            trimmed.contains("<script") ||
            (trimmed.contains("<style") && trimmed.contains("<")) ||
            (trimmed.contains("<div") && trimmed.contains("</div>"))
    }

    /**
     * Strips accidental markdown code fences (```html ... ```) and trailing prose copied from chat,
     * and sets a virtual 360px mobile viewport so WebView scales cleanly like a mini Infinix Hot 60i.
     */
    fun cleanHtmlForPreview(rawCode: String, virtualWidthPx: Int = 360): String {
        var html = rawCode.trim()

        // If user pasted a full chat reply containing a ```html ... ``` fenced block, extract it cleanly.
        val fencedHtml = Regex("""```(?:html|htm)?\s*([\s\S]*?)```""", RegexOption.IGNORE_CASE)
            .find(html)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
        if (!fencedHtml.isNullOrBlank() && isHtmlCode(fencedHtml)) {
            html = fencedHtml
        } else {
            html = html
                .replace(Regex("""^\s*```(?:html|htm)?\s*""", RegexOption.IGNORE_CASE), "")
                .replace(Regex("""\s*```\s*$"""), "")
                .trim()
        }

        // Trim any stray chat prose before <!doctype/<html and after </html>.
        val startIdx = listOf(
            html.indexOf("<!doctype", ignoreCase = true),
            html.indexOf("<html", ignoreCase = true)
        ).filter { it >= 0 }.minOrNull()
        if (startIdx != null && startIdx > 0) {
            html = html.substring(startIdx)
        }
        val endTagIdx = html.lastIndexOf("</html>", ignoreCase = true)
        if (endTagIdx >= 0) {
            html = html.substring(0, endTagIdx + "</html>".length)
        }

        val viewportMeta =
            """<meta name="viewport" content="width=$virtualWidthPx, maximum-scale=5.0, user-scalable=yes">"""
        val existingViewport = Regex("""<meta[^>]*name=["']viewport["'][^>]*>""", RegexOption.IGNORE_CASE)
        html = when {
            existingViewport.containsMatchIn(html) ->
                html.replace(existingViewport, viewportMeta)
            html.contains("<head", ignoreCase = true) ->
                html.replaceFirst(Regex("""(<head[^>]*>)""", RegexOption.IGNORE_CASE), "$1\n$viewportMeta")
            html.contains("<html", ignoreCase = true) ->
                html.replaceFirst(Regex("""(<html[^>]*>)""", RegexOption.IGNORE_CASE), "$1\n<head>$viewportMeta</head>")
            else ->
                """<!DOCTYPE html><html lang="id"><head><meta charset="UTF-8">$viewportMeta</head><body>$html</body></html>"""
        }

        val guardCss = """<style id="ondi-sim-guard">html,body{max-width:${virtualWidthPx}px;overflow-x:hidden;box-sizing:border-box;}*,*::before,*::after{box-sizing:border-box;}</style>"""
        html = if (html.contains("</head>", ignoreCase = true)) {
            html.replaceFirst(Regex("""</head>""", RegexOption.IGNORE_CASE), "$guardCss\n</head>")
        } else {
            "$guardCss\n$html"
        }
        return html
    }

    fun toggleBooleanInCode(code: String, key: String): String {
        val current = extractBoolean(code, key) ?: false
        val regex = Regex("""(\b$key\s*[=:]\s*)(true|false)\b""")
        val match = regex.find(code) ?: return code
        return code.replaceRange(match.range, "${match.groupValues[1]}${!current}")
    }

    fun replaceStringInCode(code: String, key: String, newValue: String): String {
        val safe = newValue.replace("\"", "'")
        val regex = Regex("""(\b$key\s*[=:]\s*)(["'])(.*?)\2""")
        val match = regex.find(code) ?: return code
        return code.replaceRange(match.range, "${match.groupValues[1]}\"$safe\"")
    }

    private fun extractString(code: String, key: String): String? {
        val regex = Regex("""\b$key\s*[=:]\s*(["'])(.*?)\1""")
        return regex.find(code)?.groupValues?.getOrNull(2)
    }

    private fun extractBoolean(code: String, key: String): Boolean? {
        val regex = Regex("""\b$key\s*[=:]\s*(true|false)\b""")
        val direct = regex.find(code)?.groupValues?.getOrNull(1)?.toBooleanStrictOrNull()
        if (direct != null) return direct
        if (key == "darkMode") {
            val theme = extractString(code, "theme")?.lowercase()
            if (theme == "dark") return true
            if (theme == "light") return false
        }
        return null
    }

    private fun extractColor(code: String, key: String): Color? {
        val raw = extractString(code, key)?.trim() ?: return null
        return parseHexColor(raw)
    }

    fun parseHexColor(hex: String): Color? {
        val cleaned = hex.removePrefix("#").removePrefix("0x").removePrefix("0X").trim()
        return try {
            when (cleaned.length) {
                3 -> {
                    val expanded = "${cleaned[0]}${cleaned[0]}${cleaned[1]}${cleaned[1]}${cleaned[2]}${cleaned[2]}"
                    Color(("FF$expanded").toLong(16))
                }
                6 -> Color(("FF$cleaned").toLong(16))
                8 -> Color(cleaned.toLong(16))
                else -> null
            }
        } catch (_: NumberFormatException) {
            null
        }
    }
}
