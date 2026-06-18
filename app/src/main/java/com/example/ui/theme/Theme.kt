package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// --- COLOR PALETTES (LIGHT & DARK DUAL MATRIX) ---

// 1. Classic Mint (Friendly & Playful)
private val ClassicPrimary = Color(0xFF10B981) // Emerald mint
private val ClassicSecondary = Color(0xFF4F46E5) // Indigo
private val ClassicOnPrimary = Color.White

private val ClassicLightColorScheme = lightColorScheme(
    primary = ClassicPrimary,
    secondary = ClassicSecondary,
    background = Color(0xFFF9FAFB),
    surface = Color(0xFFFFFFFF),
    onPrimary = ClassicOnPrimary,
    onSecondary = Color.White,
    onBackground = Color(0xFF111827),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF4B5563)
)

private val ClassicDarkColorScheme = darkColorScheme(
    primary = Color(0xFF34D399), // Bright mint
    secondary = Color(0xFF818CF8), // Pastel Indigo
    background = Color(0xFF0F172A), // Deep Slate Navy
    surface = Color(0xFF1E293B), // Soft Dark Surface
    onPrimary = Color(0xFF064E3B),
    onSecondary = Color(0xFF1E1B4B),
    onBackground = Color(0xFFF3F4F6),
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFF94A3B8)
)

// 2. Cyberpunk (Obsidian / Neon Retro)
private val CyberPrimary = Color(0xFF00FF66) // Electric Neon Green
private val CyberSecondary = Color(0xFF00FFFF) // Cyber Cyan

private val CyberLightColorScheme = lightColorScheme(
    primary = Color(0xFFFF007F), // Neon Pink Vaporwave
    secondary = CyberSecondary,
    background = Color(0xFFFFF0FA), // Sweet Vaporwave Shell pink
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color(0xFF0A0B10),
    onBackground = Color(0xFF2C001E),
    onSurface = Color(0xFF2C001E),
    surfaceVariant = Color(0xFFFFE5F0),
    onSurfaceVariant = Color(0xFFFF007F)
)

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberPrimary,
    secondary = CyberSecondary,
    background = Color(0xFF0A0B10), // Matte Obsidian
    surface = Color(0xFF121420), // Deep Steel
    onPrimary = Color(0xFF000000),
    onSecondary = Color(0xFF000000),
    onBackground = Color(0xFFE2E8F0),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF1E2235),
    onSurfaceVariant = Color(0xFF94A3B8)
)

// 3. Earth Vintage (Organic & Antique Bookhouse)
private val EarthPrimary = Color(0xFF4E6E58) // Sage Olive
private val EarthSecondary = Color(0xFFD97706) // Warm Amber Sand

private val EarthLightColorScheme = lightColorScheme(
    primary = EarthPrimary,
    secondary = EarthSecondary,
    background = Color(0xFFFAF6EE), // Rice Paper
    surface = Color(0xFFF3EFE3),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF2C251E),
    onSurface = Color(0xFF2C251E),
    surfaceVariant = Color(0xFFECE6D2),
    onSurfaceVariant = Color(0xFF5C4F3E)
)

private val EarthDarkColorScheme = darkColorScheme(
    primary = Color(0xFF81A28A), // Warm Sage Olive
    secondary = Color(0xFFFBBF24), // Glowing Amber Sand
    background = Color(0xFF1B1814), // Dark Coffee Husk
    surface = Color(0xFF29241E), // Soft Espresso Wood
    onPrimary = Color(0xFF1E2F23),
    onSecondary = Color(0xFF451A03),
    onBackground = Color(0xFFF5EFE6),
    onSurface = Color(0xFFF5EFE6),
    surfaceVariant = Color(0xFF3B352D),
    onSurfaceVariant = Color(0xFFB5A99B)
)

// 4. Minimalist Slate (Sleek Developer Console)
private val SlatePrimary = Color(0xFF475569) // Charcoal Steel
private val SlateSecondary = Color(0xFF334155) // Dark Slate

private val SlateLightColorScheme = lightColorScheme(
    primary = SlatePrimary,
    secondary = SlateSecondary,
    background = Color(0xFFF1F5F9), // Ice grey
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569)
)

private val SlateDarkColorScheme = darkColorScheme(
    primary = Color(0xFF94A3B8), // Pastel Slate Steel
    secondary = Color(0xFFCBD5E1), // Light Slate
    background = Color(0xFF0F172A), // Midnight slate abyss
    surface = Color(0xFF1E293B), // Slate container
    onPrimary = Color(0xFF0F172A),
    onSecondary = Color(0xFF0F172A),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFF94A3B8)
)

@Composable
fun LanguagesTheme(
    selectedTheme: String = "classic",
    isDyslexicMode: Boolean = false,
    textScale: Float = 1.0f,
    darkModeOption: String = "system",
    content: @Composable () -> Unit
) {
    // 1. Resolve active status of the Light / Dark mode toggler
    val isDark = when (darkModeOption.lowercase()) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    // 2. Map theme scheme depending on theme & dark/light matrix selection
    val colorScheme = when (selectedTheme.lowercase()) {
        "cyber" -> if (isDark) CyberDarkColorScheme else CyberLightColorScheme
        "earth" -> if (isDark) EarthDarkColorScheme else EarthLightColorScheme
        "slate" -> if (isDark) SlateDarkColorScheme else SlateLightColorScheme
        else -> if (isDark) ClassicDarkColorScheme else ClassicLightColorScheme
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
