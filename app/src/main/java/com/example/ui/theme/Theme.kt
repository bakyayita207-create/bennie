package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeStyle

private val DarkColorScheme = darkColorScheme(
    primary = DarkBatWhitePrimary,
    onPrimary = DarkBatBlackOnPrimary,
    primaryContainer = DarkBatCharcoalContainer,
    onPrimaryContainer = DarkBatWhiteOnContainer,
    secondary = DarkBatSecondary,
    onSecondary = DarkBatOnSecondary,
    secondaryContainer = DarkBatSecondaryContainer,
    onSecondaryContainer = DarkBatOnSecondaryContainer,
    tertiary = DarkBatTertiary,
    onTertiary = DarkBatOnTertiary,
    tertiaryContainer = DarkBatTertiaryContainer,
    onTertiaryContainer = DarkBatOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = BatBlackPrimary,
    onPrimary = BatWhiteOnPrimary,
    primaryContainer = BatCharcoalContainer,
    onPrimaryContainer = BatBlackOnContainer,
    secondary = BatSecondaryLight,
    onSecondary = BatOnSecondaryLight,
    secondaryContainer = BatSecondaryContainerLight,
    onSecondaryContainer = BatOnSecondaryContainerLight,
    tertiary = BatTertiaryLight,
    onTertiary = BatOnTertiaryLight,
    tertiaryContainer = BatTertiaryContainerLight,
    onTertiaryContainer = BatOnTertiaryContainerLight,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

private val SlateLightScheme = lightColorScheme(
    primary = SlateBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SlateLightContainer,
    onPrimaryContainer = Color(0xFF0F172A),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF1E293B),
    tertiary = Color(0xFF1E293B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF1F5F9),
    onTertiaryContainer = Color(0xFF0F172A),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

private val SlateDarkScheme = darkColorScheme(
    primary = SlateDarkPrimary,
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFF1F5F9),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFCBD5E1),
    onTertiary = Color(0xFF0F172A),
    tertiaryContainer = Color(0xFF1E293B),
    onTertiaryContainer = Color(0xFFF8FAFC),
    background = SlateDarkBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = SlateDarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155)
)

private val FrostLightScheme = lightColorScheme(
    primary = FrostInkPrimary,
    onPrimary = Color.White,
    primaryContainer = FrostInkContainer,
    onPrimaryContainer = Color(0xFF0B1F3A),
    secondary = Color(0xFF1D4ED8),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFF6FF),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF0F172A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = Color(0xFFF4F8FF),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE5EEF9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFBFDBFE)
)

private val FrostDarkScheme = darkColorScheme(
    primary = FrostInkDarkPrimary,
    onPrimary = Color(0xFF06162E),
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF60A5FA),
    onSecondary = Color(0xFF06162E),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFFBAE6FD),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0F172A),
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = FrostInkDarkBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0D1424),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF182238),
    onSurfaceVariant = Color(0xFF93A5BE),
    outline = Color(0xFF283552)
)

private val GoldenBatLightScheme = lightColorScheme(
    primary = Color(0xFF1A1405),
    onPrimary = GoldenBatBrightGold,
    primaryContainer = GoldenBatLightContainer,
    onPrimaryContainer = Color(0xFF2B2000),
    secondary = GoldenBatGold,
    onSecondary = Color(0xFF1B1402),
    secondaryContainer = Color(0xFFFAF0CE),
    onSecondaryContainer = Color(0xFF261C04),
    tertiary = Color(0xFF9E7B14),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF8EAC0),
    onTertiaryContainer = Color(0xFF261C04),
    background = GoldenBatLightSurface,
    onBackground = Color(0xFF14110A),
    surface = Color.White,
    onSurface = Color(0xFF14110A),
    surfaceVariant = Color(0xFFF3EBD2),
    onSurfaceVariant = Color(0xFF5A5138),
    outline = Color(0xFFD6C386)
)

private val GoldenBatDarkScheme = darkColorScheme(
    primary = GoldenBatBrightGold,
    onPrimary = Color(0xFF141003),
    primaryContainer = GoldenBatSoftContainer,
    onPrimaryContainer = GoldenBatBrightGold,
    secondary = GoldenBatGold,
    onSecondary = Color(0xFF120E02),
    secondaryContainer = GoldenBatCharcoal,
    onSecondaryContainer = Color(0xFFFBE7A1),
    tertiary = GoldenBatGold,
    onTertiary = Color(0xFF141003),
    tertiaryContainer = Color(0xFF221C09),
    onTertiaryContainer = Color(0xFFFFE58F),
    background = GoldenBatDeepObsidian,
    onBackground = Color(0xFFF8F2DF),
    surface = Color(0xFF12100B),
    onSurface = Color(0xFFF8F2DF),
    surfaceVariant = Color(0xFF221E14),
    onSurfaceVariant = Color(0xFFCBBF99),
    outline = Color(0xFF4F421D)
)

private val CrimsonLightScheme = lightColorScheme(
    primary = CrimsonEclipsePrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonEclipseContainer,
    onPrimaryContainer = Color(0xFF3E0412),
    secondary = Color(0xFF4A1824),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF9E4E9),
    onSecondaryContainer = Color(0xFF3D0A16),
    tertiary = StoryMaroonRing,
    onTertiary = Color.White,
    tertiaryContainer = MaroonSoftContainer,
    onTertiaryContainer = Color(0xFF3D0412),
    background = Color(0xFFFCF7F8),
    onBackground = Color(0xFF1B0C10),
    surface = Color.White,
    onSurface = Color(0xFF1B0C10),
    surfaceVariant = Color(0xFFF2E4E7),
    onSurfaceVariant = Color(0xFF5F484D),
    outline = Color(0xFFDEC4C9)
)

private val CrimsonDarkScheme = darkColorScheme(
    primary = CrimsonEclipseDarkPrimary,
    onPrimary = Color(0xFF2D030C),
    primaryContainer = CrimsonEclipseDarkContainer,
    onPrimaryContainer = Color(0xFFFFD9E1),
    secondary = Color(0xFFE996A6),
    onSecondary = Color(0xFF2A0710),
    secondaryContainer = Color(0xFF2B0E17),
    onSecondaryContainer = Color(0xFFFCDDE3),
    tertiary = Color(0xFFFF9DB0),
    onTertiary = Color(0xFF2E040E),
    tertiaryContainer = Color(0xFF2B0D15),
    onTertiaryContainer = Color(0xFFFFDCE3),
    background = Color(0xFF0A0507),
    onBackground = Color(0xFFF8ECEF),
    surface = Color(0xFF140B0E),
    onSurface = Color(0xFFF8ECEF),
    surfaceVariant = Color(0xFF25151A),
    onSurfaceVariant = Color(0xFFC4A8AF),
    outline = Color(0xFF4B2832)
)

val BennieShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun BennieChatTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.CLASSIC_BW,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeStyle) {
        AppThemeStyle.CLASSIC_BW -> if (darkTheme) DarkColorScheme else LightColorScheme
        AppThemeStyle.SLATE_FREE -> if (darkTheme) SlateDarkScheme else SlateLightScheme
        AppThemeStyle.ROYAL_ICE_FREE -> if (darkTheme) FrostDarkScheme else FrostLightScheme
        AppThemeStyle.GOLDEN_BAT -> if (darkTheme) GoldenBatDarkScheme else GoldenBatLightScheme
        AppThemeStyle.CRIMSON_ECLIPSE -> if (darkTheme) CrimsonDarkScheme else CrimsonLightScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BennieShapes,
        content = content
    )
}
