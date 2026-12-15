package eu.kanade.domain.ui.model

import com.materialkolor.PaletteStyle
import dev.icerock.moko.resources.StringResource
import tachiyomi.i18n.MR

enum class CustomPaletteStyle(
    val kolorStyle: PaletteStyle,
    val titleRes: StringResource,
) {
    EXPRESSIVE(PaletteStyle.Expressive, MR.strings.palette_style_expressive),
    TONAL_SPOT(PaletteStyle.TonalSpot, MR.strings.palette_style_tonal),
    VIBRANT(PaletteStyle.Vibrant, MR.strings.palette_style_vibrant),
    NEUTRAL(PaletteStyle.Neutral, MR.strings.palette_style_soft),
    RAINBOW(PaletteStyle.Rainbow, MR.strings.palette_style_rainbow),
    MONOCHROME(PaletteStyle.Monochrome, MR.strings.palette_style_monochrome),
}
