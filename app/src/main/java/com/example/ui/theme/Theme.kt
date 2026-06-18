package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// --- COLOR PALETTES ---

// Classic Mint Theme (Friendly & Playful)
private val ClassicPrimary = Color(0xFF10B981) // Emerald mint
private val ClassicSecondary = Color(0xFF4F46E5) // Clean Indigo
private val ClassicBackground = Color(0xFFF9FAFB) // Snow white
private val ClassicSurface = Color(0xFFFFFFFF)
private val ClassicOnPrimary = Color.White
private val ClassicOnSecondary = Color.White
private val ClassicText = Color(0xFF1F2937)

// Cyberpunk Theme (Dark Mode Neon Retro)
private val CyberPrimary = Color(0xFF00FF66) // Electric Neon Green
private val CyberSecondary = Color(0xFF00FFFF) // Cyber Cyan
private val CyberBackground = Color(0xFF0A0B10) // Matte Obsidian
private val CyberSurface = Color(0xFF121420) // Deep steel
private val CyberOnPrimary = Color(0xFF000000)
private val CyberOnSecondary = Color(0xFF000000)
private val CyberText = Color(0xFFE2E8F0)

// Earth Vintage Theme (Organic & Antique Bookhouse)
private val EarthPrimary = Color(0xFF4E6E58) // Sage Olive
private val EarthSecondary = Color(0xFFD97706) // Warm Amber Sand
private val EarthBackground = Color(0xFFFAF6EE) // Vintage Rice Paper
private val EarthSurface = Color(0xFFF3EFE3)
private val EarthOnPrimary = Color.White
private val EarthOnSecondary = Color.White
private val EarthText = Color(0xFF2C251E)

// Minimalist Slate Theme (Focused & Sleek Developer Console)
private val SlatePrimary = Color(0xFF475569) // Charcoal Steel
private val SlateSecondary = Color(0xFF334155) // Dark Slate
private val SlateBackground = Color(0xFFF1F5F9) // Ice grey
private val SlateSurface = Color(0xFFFFFFFF)
private val SlateOnPrimary = Color.White
private val SlateOnSecondary = Color.White
private val SlateText = Color(0xFF0F172A)

@Composable
fun LanguagesTheme(
    selectedTheme: String = "classic",
    isDyslexicMode: Boolean = false,
    textScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    // 1. Resolve Color Scheme based on active selection
    val colorScheme = when (selectedTheme.lowercase()) {
        "cyber" -> darkColorScheme(
            primary = CyberPrimary,
            secondary = CyberSecondary,
            background = CyberBackground,
            surface = CyberSurface,
            onPrimary = CyberOnPrimary,
            onSecondary = CyberOnSecondary,
            onBackground = CyberText,
            onSurface = CyberText,
            surfaceVariant = Color(0xFF1E2235),
            onSurfaceVariant = Color(0xFF94A3B8)
        )
        "earth" -> lightColorScheme(
            primary = EarthPrimary,
            secondary = EarthSecondary,
            background = EarthBackground,
            surface = EarthSurface,
            onPrimary = EarthOnPrimary,
            onSecondary = EarthOnSecondary,
            onBackground = EarthText,
            onSurface = EarthText,
            surfaceVariant = Color(0xFFECE6D2),
            onSurfaceVariant = Color(0xFF5C4F3E)
        )
        "slate" -> lightColorScheme(
            primary = SlatePrimary,
            secondary = SlateSecondary,
            background = SlateBackground,
            surface = SlateSurface,
            onPrimary = SlateOnPrimary,
            onSecondary = SlateOnSecondary,
            onBackground = SlateText,
            onSurface = SlateText,
            surfaceVariant = Color(0xFFE2E8F0),
            onSurfaceVariant = Color(0xFF475569)
        )
        else -> lightColorScheme(
            primary = ClassicPrimary,
            secondary = ClassicSecondary,
            background = ClassicBackground,
            surface = ClassicSurface,
            onPrimary = ClassicOnPrimary,
            onSecondary = ClassicOnSecondary,
            onBackground = ClassicText,
            onSurface = ClassicText,
            surfaceVariant = Color(0xFFF3F4F6),
            onSurfaceVariant = Color(0xFF4B5563)
        )
    }

    // 2. Build customized Typography hierarchy (including dyslexia-friendly toggle & text scaling!)
    val fontFamily = if (isDyslexicMode) {
        FontFamily.Monospace // High-readability monospace font
    } else {
        FontFamily.SansSerif
    }

    val baseTypography = Typography(
        displayLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (57 * textScale).sp,
            lineHeight = (64 * textScale).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (32 * textScale).sp,
            lineHeight = (40 * textScale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (22 * textScale).sp,
            lineHeight = (28 * textScale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16 * textScale).sp,
            lineHeight = (24 * textScale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * textScale).sp,
            lineHeight = (20 * textScale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (14 * textScale).sp,
            lineHeight = (20 * textScale).sp
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = baseTypography,
        content = content
    )
}
