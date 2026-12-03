package es.sebas1705.haltera.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * WCAG 2.2 contrast of the brand pairs the theme relies on (docs/BRAND.md, "Using the accent"):
 * 4.5:1 for text, 3:1 for UI parts such as borders and chart series. Both themes.
 */
class ContrastTest {
    private fun ratio(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + LUMINANCE_OFFSET) / (min(la, lb) + LUMINANCE_OFFSET)
    }

    private fun textPairs(c: BrandColors) = mapOf(
        "onAccent on accent" to (c.onAccent to c.accent),
        "accentText on background" to (c.accentText to c.background),
        "accentText on surface" to (c.accentText to c.surface),
        "accentText on surfaceContainerHigh" to (c.accentText to c.surfaceContainerHigh),
        "onAccentContainer on accentContainer" to (c.onAccentContainer to c.accentContainer),
        "onBackground on background" to (c.onBackground to c.background),
        "onSurface on surface" to (c.onSurface to c.surface),
        "onSurfaceVariant on background" to (c.onSurfaceVariant to c.background),
        "onSurfaceVariant on surface" to (c.onSurfaceVariant to c.surface),
        "onSurfaceVariant on surfaceContainerHigh" to (c.onSurfaceVariant to c.surfaceContainerHigh),
        "onSecondary on secondary" to (c.onSecondary to c.secondary),
        "prGold on surface" to (c.prGold to c.surface),
        "onPrGoldContainer on prGoldContainer" to (c.onPrGoldContainer to c.prGoldContainer),
        "error on surface" to (c.error to c.surface),
    )

    private fun uiPairs(c: BrandColors) = mapOf(
        "accent on surface" to (c.accent to c.surface),
        "secondary on surface" to (c.secondary to c.surface),
        "outline on surface" to (c.outline to c.surface),
    )

    private fun check(name: String, colors: BrandColors) {
        val failures = textPairs(colors).mapNotNull { (pair, fg) -> fail(pair, fg, TEXT) } +
            uiPairs(colors).mapNotNull { (pair, fg) -> fail(pair, fg, UI) }
        assertTrue(failures.isEmpty(), "$name theme below WCAG AA:\n" + failures.joinToString("\n"))
    }

    private fun fail(pair: String, colours: Pair<Color, Color>, minimum: Double): String? {
        val r = ratio(colours.first, colours.second)
        return if (r < minimum) "$pair: ${"%.2f".format(r)} < $minimum" else null
    }

    @Test
    fun lightPairsMeetAa() = check("Light", LightBrandColors)

    @Test
    fun darkPairsMeetAa() = check("Dark", DarkBrandColors)

    private companion object {
        const val LUMINANCE_OFFSET = 0.05
        const val TEXT = 4.5
        const val UI = 3.0
    }
}
