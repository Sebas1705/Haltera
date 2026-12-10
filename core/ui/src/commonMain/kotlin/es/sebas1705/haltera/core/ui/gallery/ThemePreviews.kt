package es.sebas1705.haltera.core.ui.gallery

import androidx.compose.ui.tooling.preview.Preview

/** `Configuration.UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL`, spelled out because this is common code. */
private const val UI_MODE_NIGHT = 0x21

/** Light, dark and large text (font scale 1.5): the three cases every shared component is checked in. */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = UI_MODE_NIGHT)
@Preview(name = "Font scale 1.5", showBackground = true, fontScale = 1.5f)
annotation class ThemePreviews
