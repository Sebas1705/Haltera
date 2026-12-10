package es.sebas1705.haltera.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Material roles come from the brand colours (brand/tokens.json). The rules (docs/BRAND.md, "Using the accent"):
// - primary is the iron-orange fill (buttons, switches, checks, progress) with graphite content. It is too light
//   for text on light backgrounds, so text in the accent uses HalteraTheme.colors.accentText, and the text-coloured
//   components (AppTextButton, appTextFieldColors, tabs) are set up in core/ui.
// - secondaryContainer is the selection colour (selected chips, segmented buttons, navigation indicator).
// - Cards are surface (white on light) with no border or shadow: AppCard.
private fun brandColorScheme(brand: BrandColors, base: ColorScheme): ColorScheme = with(brand) {
    base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = onAccentContainer,
        inversePrimary = accentText,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = accentContainer,
        onSecondaryContainer = onAccentContainer,
        background = background,
        onBackground = onBackground,
        surface = background,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceBright = surface,
        surfaceDim = background,
        error = error,
        outline = outline,
        outlineVariant = outlineVariant,
    )
}

private val LightColors: ColorScheme = brandColorScheme(
    LightBrandColors,
    lightColorScheme(
        tertiary = Color(0xFF8A5100),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFDDB8),
        onTertiaryContainer = Color(0xFF2C1600),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFEE2E2),
        onErrorContainer = Color(0xFF450A0A),
    ),
)

private val DarkColors: ColorScheme = brandColorScheme(
    DarkBrandColors,
    darkColorScheme(
        tertiary = Color(0xFFFFB95C),
        onTertiary = Color(0xFF482900),
        tertiaryContainer = Color(0xFF673D00),
        onTertiaryContainer = Color(0xFFFFDDB8),
        onError = Color(0xFF450A0A),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2),
    ),
)

private val LocalBrandColors = staticCompositionLocalOf { LightBrandColors }

/** Brand values beyond Material 3 for features: iron-orange accent, PR gold, semantic colours. */
object HalteraTheme {
    /** The brand colours of the current (light or dark) theme. */
    val colors: BrandColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBrandColors.current
}

/** The Haltera Material 3 theme: iron orange on graphite, Barlow Semi Condensed and Inter, light and dark. */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceMotion: Boolean = rememberSystemReduceMotion(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalBrandColors provides if (darkTheme) DarkBrandColors else LightBrandColors,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = appTypography(),
            shapes = AppShapes,
            content = content,
        )
    }
}
