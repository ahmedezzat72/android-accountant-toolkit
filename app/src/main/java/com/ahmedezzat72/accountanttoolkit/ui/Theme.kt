package com.ahmedezzat.accountanttoolkit.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Identity: "Ledger Emerald" — deep emerald ink on warm ivory paper,
 * sand secondary, coral accent for checks/warnings. Distinct from the
 * charcoal-copper, navy-teal and plum-gold identities of sibling suites.
 */
val Emerald = Color(0xFF0E5A46)
val EmeraldDeep = Color(0xFF083D2F)
val EmeraldSoft = Color(0xFFDCEDE4)
val Sand = Color(0xFFE8DCC3)
val Coral = Color(0xFFE07856)
val Ivory = Color(0xFFFAF6EE)
val Ink = Color(0xFF1C2420)
val InkMuted = Color(0xFF5A665F)

private val LightColors = lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = Color(0xFF8A6D3B),
    onSecondary = Color.White,
    secondaryContainer = Sand,
    onSecondaryContainer = Color(0xFF4A3A1A),
    tertiary = Coral,
    onTertiary = Color.White,
    background = Ivory,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF0E9DA),
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFB9C4BC),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD1B4),
    onPrimary = Color(0xFF06382A),
    primaryContainer = Color(0xFF0E5A46),
    onPrimaryContainer = Color(0xFFDCEDE4),
    secondary = Color(0xFFE3C98F),
    onSecondary = Color(0xFF3D2E10),
    secondaryContainer = Color(0xFF57451F),
    onSecondaryContainer = Sand,
    tertiary = Color(0xFFF0A58C),
    onTertiary = Color(0xFF4A1E0E),
    background = Color(0xFF101613),
    onBackground = Color(0xFFE7EDE9),
    surface = Color(0xFF1A211D),
    onSurface = Color(0xFFE7EDE9),
    surfaceVariant = Color(0xFF26302A),
    onSurfaceVariant = Color(0xFFB7C2BA),
    outline = Color(0xFF4A5850),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

// System font family: renders Arabic well on every device without
// bundling a font file. Sizes keep body text >= 15sp for readability.
private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 26.sp, lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 21.sp, lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 20.sp
    )
)

@Composable
fun AccountantToolkitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
