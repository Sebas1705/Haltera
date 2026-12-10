package es.sebas1705.haltera.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The app's own glyphs, for what `material-icons-core` lacks. All are filled 24 dp glyphs on a 24-unit grid, the
 * same style as the Material filled set the app uses everywhere else (docs/BRAND.md, "Icons"). The Material ones
 * are Apache 2.0 paths from material-design-icons.
 */
object HalteraIcons {
    /** Material "fitness_center": the Exercises tab. */
    val Dumbbell: ImageVector by lazy {
        glyph(
            "Dumbbell",
            "M20.57,14.86L22,13.43 20.57,12 17,15.57 8.43,7 12,3.43 10.57,2 9.14,3.43 7.71,2 5.57,4.14 4.14,2.71 " +
                "2.71,4.14l1.43,1.43L2,7.71l1.43,1.43L2,10.57 3.43,12 7,8.43 15.57,17 12,20.57 13.43,22l1.43,-1.43" +
                "L16.29,22l2.14,-2.14 1.43,1.43 1.43,-1.43 -1.43,-1.43L22,16.29z",
        )
    }

    /** Material "trending_up": the Progress tab. */
    val TrendingUp: ImageVector by lazy {
        glyph("TrendingUp", "M16,6l2.29,2.29 -4.88,4.88 -4,-4L2,16.59 3.41,18l6,-6 4,4 6.3,-6.29L22,12V6z")
    }

    /** Material "restaurant" (fork and knife): the Nutrition tab. */
    val Nutrition: ImageVector by lazy {
        glyph(
            "Nutrition",
            "M11,9H9V2H7v7H5V2H3v7c0,2.12 1.66,3.84 3.75,3.97V22h2.5v-9.03C11.34,12.84 13,11.12 13,9V2h-2V9z" +
                "M16,6v8h2.5v8H21V2C18.24,2 16,4.24 16,6z",
        )
    }

    /** Material "file_download" (an arrow into a tray): import from a file. */
    val FileImport: ImageVector by lazy { glyph("FileImport", "M19,9h-4V3H9v6H5l7,7 7,-7zM5,18v2h14v-2H5z") }

    /** Bars between four corner brackets: scan a barcode. */
    val Barcode: ImageVector by lazy {
        glyph(
            "Barcode",
            "M5,7h1v10H5zM7,7h2v10H7zM10,7h1v10h-1zM12,7h2v10h-2zM15,7h1v10h-1zM17,7h2v10h-2z" +
                "M2,2h5v2H4v3H2zM22,2h-5v2h3v3h2zM2,22h5v-2H4v-3H2zM22,22h-5v-2h3v-3h2z",
        )
    }

    /** Three finder squares and four modules: scan or show a QR code. */
    val QrCode: ImageVector by lazy {
        glyph(
            "QrCode",
            // Finders at (3,3), (15,3) and (3,15): a 6x6 ring (the 3x3 hole runs the other way round) and a centre.
            "M3,3h6v6h-6zM4.5,4.5v3h3v-3zM5.25,5.25h1.5v1.5h-1.5z" +
                "M15,3h6v6h-6zM16.5,4.5v3h3v-3zM17.25,5.25h1.5v1.5h-1.5z" +
                "M3,15h6v6h-6zM4.5,16.5v3h3v-3zM5.25,17.25h1.5v1.5h-1.5z" +
                "M13,13h3v3h-3zM18,13h3v3h-3zM13,18h3v3h-3zM18,18h3v3h-3z",
        )
    }

    /** Three rising bars on a baseline: an exercise's statistics. */
    val Statistics: ImageVector by lazy {
        glyph("Statistics", "M4,18h16v2H4zM5,12h3v5H5zM10.5,8h3v9h-3zM16,4h3v13h-3z")
    }

    private fun glyph(name: String, path: String): ImageVector =
        ImageVector.Builder(name, SIZE.dp, SIZE.dp, SIZE.toFloat(), SIZE.toFloat())
            .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
            .build()

    private const val SIZE = 24
}
