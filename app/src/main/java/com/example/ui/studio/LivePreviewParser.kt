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

    fun toggleBooleanInCode(code: String, key: String): String {
        val current = extractBoolean(code, key) ?: false
        val regex = Regex("""\b$key\s*=\s*(true|false)""")
        return if (regex.containsMatchIn(code)) {
            code.replaceFirst(regex, "$key = ${!current}")
        } else {
            code
        }
    }

    fun replaceStringInCode(code: String, key: String, newValue: String): String {
        val safe = newValue.replace("\"", "'")
        val regex = Regex("""(\b$key\s*=\s*)(["'])(.*?)\2""")
        val match = regex.find(code) ?: return code
        return code.replaceRange(match.range, "${match.groupValues[1]}\"$safe\"")
    }

    private fun extractString(code: String, key: String): String? {
        val regex = Regex("""\b$key\s*=\s*(["'])(.*?)\1""")
        return regex.find(code)?.groupValues?.getOrNull(2)
    }

    private fun extractBoolean(code: String, key: String): Boolean? {
        val regex = Regex("""\b$key\s*=\s*(true|false)\b""")
        return regex.find(code)?.groupValues?.getOrNull(1)?.toBooleanStrictOrNull()
    }

    private fun extractColor(code: String, key: String): Color? {
        val raw = extractString(code, key)?.trim() ?: return null
        return parseHexColor(raw)
    }

    fun parseHexColor(hex: String): Color? {
        val cleaned = hex.removePrefix("#").removePrefix("0x").removePrefix("0X").trim()
        return try {
            when (cleaned.length) {
                6 -> Color(("FF$cleaned").toLong(16))
                8 -> Color(cleaned.toLong(16))
                else -> null
            }
        } catch (_: NumberFormatException) {
            null
        }
    }
}
