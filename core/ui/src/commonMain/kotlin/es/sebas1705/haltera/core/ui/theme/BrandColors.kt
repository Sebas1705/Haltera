package es.sebas1705.haltera.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The brand colours of one theme, named as in `brand/tokens.json` (docs/BRAND.md).
 * BrandTokensTest fails when these and the JSON disagree.
 *
 * - [accent] is iron orange for fills (logo, rest timer, prominent containers); [onAccent] goes on it.
 * - [accentText] is the accent for text and Material `primary` (darkened on light for WCAG AA).
 * - [prGold] marks personal records and progression; [prGoldContainer] is the badge fill.
 * - [secondary] and the surface-container ladder are the graphite neutrals: cards are [surface], inset tiles
 *   [surfaceContainerHigh]; Material `secondaryContainer` is the selection colour ([accentContainer]).
 */
@Immutable
data class BrandColors(
    val accent: Color,
    val onAccent: Color,
    val accentText: Color,
    val onAccentText: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val graphite: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val secondary: Color,
    val onSecondary: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val prGold: Color,
    val prGoldContainer: Color,
    val onPrGoldContainer: Color,
)

val LightBrandColors = BrandColors(
    accent = Color(0xFFFF5A1F),
    onAccent = Color(0xFF1E2126),
    accentText = Color(0xFFC2410C),
    onAccentText = Color(0xFFFFFFFF),
    accentContainer = Color(0xFFFFDBCC),
    onAccentContainer = Color(0xFF3A1000),
    graphite = Color(0xFF1E2126),
    background = Color(0xFFF4F4F5),
    onBackground = Color(0xFF1E2126),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E2126),
    surfaceVariant = Color(0xFFE4E4E7),
    onSurfaceVariant = Color(0xFF4B5059),
    secondary = Color(0xFF4B5059),
    onSecondary = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEFEFF1),
    surfaceContainerHighest = Color(0xFFE4E4E7),
    outline = Color(0xFF767B84),
    outlineVariant = Color(0xFFC9CBD0),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    error = Color(0xFFB91C1C),
    prGold = Color(0xFF854D0E),
    prGoldContainer = Color(0xFFFEF3C7),
    onPrGoldContainer = Color(0xFF713F12),
)

val DarkBrandColors = BrandColors(
    accent = Color(0xFFFF5A1F),
    onAccent = Color(0xFF1E2126),
    accentText = Color(0xFFFF5A1F),
    onAccentText = Color(0xFF1E2126),
    accentContainer = Color(0xFF6B2307),
    onAccentContainer = Color(0xFFFFDBCC),
    graphite = Color(0xFF1E2126),
    background = Color(0xFF141619),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF1E2126),
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF2D3138),
    onSurfaceVariant = Color(0xFFB6BAC1),
    secondary = Color(0xFFB6BAC1),
    onSecondary = Color(0xFF1E2126),
    surfaceContainerLowest = Color(0xFF0F1113),
    surfaceContainerLow = Color(0xFF1A1C20),
    surfaceContainer = Color(0xFF1E2126),
    surfaceContainerHigh = Color(0xFF272A30),
    surfaceContainerHighest = Color(0xFF2D3138),
    outline = Color(0xFF8B9098),
    outlineVariant = Color(0xFF3F444C),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171),
    prGold = Color(0xFFFACC15),
    prGoldContainer = Color(0xFF422006),
    onPrGoldContainer = Color(0xFFFEF08A),
)
