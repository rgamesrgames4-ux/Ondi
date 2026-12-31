package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class OndiExtendedColors(
    val mintCard: Color,
    val mintRay: Color,
    val mintCardInk: Color,
    val mintSubtleInk: Color,
    val mintArc: Color,
    val mintArcText: Color,
    val mintSendButton: Color,
    val mintSendIcon: Color,
    val peachCard: Color,
    val peachCardInk: Color,
    val imageCard: Color,
    val imageCardIconBg: Color,
    val imageCardInk: Color,
    val badgeNew: Color,
    val avatarBg: Color,
    val chatRowBg: Color,
    val chatRowBorder: Color,
    val pillBg: Color,
    val promptBarBg: Color,
    val promptBarHint: Color,
    val peachIconBg: Color,
    val peachIconInk: Color,
    val mintIconBg: Color,
    val mintIconInk: Color,
    val charcoalIconBg: Color,
    val charcoalIconInk: Color,
    val userBubbleBg: Color,
    val userBubbleInk: Color,
    val modelBubbleBg: Color,
    val modelBubbleInk: Color,
    val isDark: Boolean
)

private val LightExtendedColors = OndiExtendedColors(
    mintCard = MintCard,
    mintRay = MintRay,
    mintCardInk = MintDarkInk,
    mintSubtleInk = MintArcText,
    mintArc = MintArc,
    mintArcText = MintArcText,
    mintSendButton = MintSend,
    mintSendIcon = MintDarkInk,
    peachCard = PeachCard,
    peachCardInk = PeachDarkInk,
    imageCard = CharcoalInk,
    imageCardIconBg = CharcoalIconChip,
    imageCardInk = Color.White,
    badgeNew = CoralBadge,
    avatarBg = CoralAvatar,
    chatRowBg = CreamCard,
    chatRowBorder = CreamBorder,
    pillBg = CreamPill,
    promptBarBg = CharcoalInk,
    promptBarHint = Color(0xFF9EA4A9),
    peachIconBg = PeachChipBg,
    peachIconInk = PeachChipInk,
    mintIconBg = MintChipBg,
    mintIconInk = MintChipInk,
    charcoalIconBg = Color(0xFFE5E3DC),
    charcoalIconInk = CharcoalInk,
    userBubbleBg = CharcoalInk,
    userBubbleInk = Color.White,
    modelBubbleBg = Color.White,
    modelBubbleInk = CharcoalInk,
    isDark = false
)

private val DarkExtendedColors = OndiExtendedColors(
    mintCard = DarkMintCard,
    mintRay = DarkMintRay,
    mintCardInk = DarkMintInk,
    mintSubtleInk = DarkMintArcText,
    mintArc = DarkMintArc,
    mintArcText = DarkMintArcText,
    mintSendButton = MintSend,
    mintSendIcon = DarkSendIcon,
    peachCard = DarkPeachCard,
    peachCardInk = DarkPeachInk,
    imageCard = DarkCard,
    imageCardIconBg = Color(0xFF31383D),
    imageCardInk = DarkTextPrimary,
    badgeNew = CoralBadge,
    avatarBg = CoralAvatar,
    chatRowBg = DarkSurface,
    chatRowBorder = DarkBorder,
    pillBg = DarkCard,
    promptBarBg = DarkPromptBar,
    promptBarHint = DarkTextSecondary,
    peachIconBg = Color(0xFF472D20),
    peachIconInk = Color(0xFFFFB285),
    mintIconBg = Color(0xFF1E3E33),
    mintIconInk = Color(0xFF8BE2C2),
    charcoalIconBg = Color(0xFF2E3439),
    charcoalIconInk = DarkTextPrimary,
    userBubbleBg = MintSend,
    userBubbleInk = DarkSendIcon,
    modelBubbleBg = DarkSurface,
    modelBubbleInk = DarkTextPrimary,
    isDark = true
)

val LocalOndiColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = MintArcText,
    onPrimary = Color.White,
    primaryContainer = MintCard,
    onPrimaryContainer = MintDarkInk,
    secondary = PeachChipInk,
    onSecondary = Color.White,
    secondaryContainer = PeachCard,
    onSecondaryContainer = PeachDarkInk,
    tertiary = CoralBadge,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = CharcoalInk,
    surface = CreamSurface,
    onSurface = CharcoalInk,
    surfaceVariant = CreamCard,
    onSurfaceVariant = MutedStone,
    outline = CreamBorder,
    outlineVariant = Color(0xFFEDEAE3)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMintArcText,
    onPrimary = DarkSendIcon,
    primaryContainer = DarkMintCard,
    onPrimaryContainer = DarkMintInk,
    secondary = Color(0xFFFFB285),
    onSecondary = DarkPeachCard,
    secondaryContainer = DarkPeachCard,
    onSecondaryContainer = DarkPeachInk,
    tertiary = CoralBadge,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF262B2F)
)

@Composable
fun OndiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalOndiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OndiTypography,
            content = content
        )
    }
}

object OndiThemeTokens {
    val colors: OndiExtendedColors
        @Composable get() = LocalOndiColors.current
}
