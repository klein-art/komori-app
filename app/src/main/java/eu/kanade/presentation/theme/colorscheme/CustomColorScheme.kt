package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.ktx.DynamicScheme
import com.materialkolor.toColorScheme
import eu.kanade.domain.ui.model.CustomPaletteStyle

internal class CustomColorScheme(
    seedColor: Color,
    paletteStyle: CustomPaletteStyle,
) : BaseColorScheme() {

    override val lightScheme: ColorScheme = DynamicScheme(
        seedColor = seedColor,
        isDark = false,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        style = paletteStyle.kolorStyle,
    ).toColorScheme(isAmoled = false)

    override val darkScheme: ColorScheme = DynamicScheme(
        seedColor = seedColor,
        isDark = true,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        style = paletteStyle.kolorStyle,
    ).toColorScheme(isAmoled = false)
}
