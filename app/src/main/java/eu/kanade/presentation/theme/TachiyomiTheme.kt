package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.domain.ui.model.CustomPaletteStyle
import eu.kanade.domain.ui.model.ThemeMode
import eu.kanade.presentation.theme.colorscheme.BaseColorScheme
import eu.kanade.presentation.theme.colorscheme.CatppuccinColorScheme
import eu.kanade.presentation.theme.colorscheme.CustomColorScheme
import eu.kanade.presentation.theme.colorscheme.GreenAppleColorScheme
import eu.kanade.presentation.theme.colorscheme.LavenderColorScheme
import eu.kanade.presentation.theme.colorscheme.MidnightDuskColorScheme
import eu.kanade.presentation.theme.colorscheme.MonetColorScheme
import eu.kanade.presentation.theme.colorscheme.MonochromeColorScheme
import eu.kanade.presentation.theme.colorscheme.NordColorScheme
import eu.kanade.presentation.theme.colorscheme.StrawberryColorScheme
import eu.kanade.presentation.theme.colorscheme.TachiyomiColorScheme
import eu.kanade.presentation.theme.colorscheme.TakoColorScheme
import eu.kanade.presentation.theme.colorscheme.TealTurqoiseColorScheme
import eu.kanade.presentation.theme.colorscheme.TidalWaveColorScheme
import eu.kanade.presentation.theme.colorscheme.TokyoNightColorScheme
import eu.kanade.presentation.theme.colorscheme.YinYangColorScheme
import eu.kanade.presentation.theme.colorscheme.YotsubaColorScheme
import mihon.app.di.appGraph
import tachiyomi.presentation.core.theme.KomoriGlassStyle
import tachiyomi.presentation.core.theme.KomoriShapes
import tachiyomi.presentation.core.theme.KomoriVisualConfig
import tachiyomi.presentation.core.theme.LocalKomoriColors
import tachiyomi.presentation.core.theme.LocalKomoriVisualConfig
import tachiyomi.presentation.core.theme.rememberKomoriColors
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun TachiyomiTheme(
    appTheme: AppTheme? = null,
    amoled: Boolean? = null,
    customSeedColor: Color? = null,
    customPaletteStyle: CustomPaletteStyle? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember { context.appGraph.uiPreferences }

    val prefThemeMode by uiPreferences.themeMode.collectAsState()
    val prefAppTheme by uiPreferences.appTheme.collectAsState()
    val prefAmoled by uiPreferences.themeDarkAmoled.collectAsState()
    val prefCustomColor by uiPreferences.customThemeColor.collectAsState()
    val prefPaletteStyle by uiPreferences.customPaletteStyle.collectAsState()
    val prefGlassStyle by uiPreferences.liquidGlassStyle.collectAsState()
    val prefEyeComfort by uiPreferences.eyeComfortMode.collectAsState()
    val prefEyeComfortWarmth by uiPreferences.eyeComfortWarmth.collectAsState()
    val prefAmbientBackdrop by uiPreferences.ambientBackdrop.collectAsState()

    val systemDark = isSystemInDarkTheme()
    val isDark = when (prefThemeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val effectiveTheme = appTheme ?: prefAppTheme
    val effectiveAmoled = amoled ?: prefAmoled
    val effectiveSeedColor = customSeedColor ?: Color(prefCustomColor)
    val effectivePaletteStyle = customPaletteStyle ?: prefPaletteStyle

    val visualConfig = remember(
        prefGlassStyle,
        prefEyeComfort,
        prefEyeComfortWarmth,
        prefAmbientBackdrop,
        isDark,
        effectiveAmoled,
    ) {
        KomoriVisualConfig(
            glassStyle = prefGlassStyle,
            eyeComfortEnabled = prefEyeComfort,
            eyeComfortWarmth = prefEyeComfortWarmth,
            ambientBackdropEnabled = prefAmbientBackdrop,
            isDark = isDark,
            isAmoled = isDark && effectiveAmoled,
        )
    }

    BaseTachiyomiTheme(
        appTheme = effectiveTheme,
        isDark = isDark,
        isAmoled = effectiveAmoled,
        customSeedColor = effectiveSeedColor,
        customPaletteStyle = effectivePaletteStyle,
        visualConfig = visualConfig,
        content = content,
    )
}

@Composable
fun TachiyomiPreviewTheme(
    appTheme: AppTheme = AppTheme.DEFAULT,
    isAmoled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    BaseTachiyomiTheme(
        appTheme = appTheme,
        isDark = isDark,
        isAmoled = isAmoled,
        customSeedColor = Color(0xFF7B6EF6),
        customPaletteStyle = CustomPaletteStyle.EXPRESSIVE,
        visualConfig = KomoriVisualConfig(
            glassStyle = KomoriGlassStyle.LIQUID,
            isDark = isDark,
            isAmoled = isDark && isAmoled,
        ),
        content = content,
    )
}

@Composable
private fun BaseTachiyomiTheme(
    appTheme: AppTheme,
    isDark: Boolean,
    isAmoled: Boolean,
    customSeedColor: Color,
    customPaletteStyle: CustomPaletteStyle,
    visualConfig: KomoriVisualConfig,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = remember(
        appTheme,
        isDark,
        isAmoled,
        customSeedColor,
        customPaletteStyle,
        visualConfig.eyeComfortEnabled,
        visualConfig.eyeComfortWarmth,
    ) {
        val base = getThemeColorScheme(
            context = context,
            appTheme = appTheme,
            isDark = isDark,
            isAmoled = isAmoled,
            customSeedColor = customSeedColor,
            customPaletteStyle = customPaletteStyle,
        )
        if (visualConfig.eyeComfortEnabled) {
            applyEyeComfort(
                scheme = base,
                isDark = isDark,
                isAmoled = isAmoled,
                warmth = visualConfig.eyeComfortWarmth,
            )
        } else {
            base
        }
    }

    CompositionLocalProvider(LocalKomoriVisualConfig provides visualConfig) {
        CompositionLocalProvider(LocalKomoriColors provides rememberKomoriColors(colorScheme, isDark)) {
            MaterialExpressiveTheme(
                colorScheme = colorScheme,
                shapes = KomoriShapes,
                typography = KomoriTypography,
                content = content,
            )
        }
    }
}

private fun getThemeColorScheme(
    context: Context,
    appTheme: AppTheme,
    isDark: Boolean,
    isAmoled: Boolean,
    customSeedColor: Color,
    customPaletteStyle: CustomPaletteStyle,
): ColorScheme {
    val colorScheme = when (appTheme) {
        AppTheme.MONET -> MonetColorScheme(context)
        AppTheme.CUSTOM -> CustomColorScheme(
            seedColor = customSeedColor,
            paletteStyle = customPaletteStyle,
        )
        else -> colorSchemes.getOrDefault(appTheme, TachiyomiColorScheme)
    }
    return colorScheme.getColorScheme(
        isDark = isDark,
        isAmoled = isAmoled,
        overrideDarkSurfaceContainers = appTheme != AppTheme.MONET,
    )
}

private fun applyEyeComfort(
    scheme: ColorScheme,
    isDark: Boolean,
    isAmoled: Boolean,
    warmth: Float,
): ColorScheme {
    val factor = warmth.coerceIn(0.1f, 1f)
    return if (isDark) {
        val warmDarkBg = Color(0xFF171411)
        val warmDarkContainer = Color(0xFF211C17)
        val warmText = Color(0xFFEBE1D3)
        val surfaceFactor = factor * 0.55f
        val textFactor = factor * 0.45f
        scheme.copy(
            background = if (isAmoled) Color.Black else lerp(scheme.background, warmDarkBg, surfaceFactor),
            surface = if (isAmoled) Color.Black else lerp(scheme.surface, warmDarkBg, surfaceFactor),
            onBackground = lerp(scheme.onBackground, warmText, textFactor),
            onSurface = lerp(scheme.onSurface, warmText, textFactor),
            onSurfaceVariant = lerp(scheme.onSurfaceVariant, warmText, textFactor * 0.6f),
            surfaceContainerLowest = lerp(scheme.surfaceContainerLowest, warmDarkBg, surfaceFactor),
            surfaceContainerLow = lerp(scheme.surfaceContainerLow, warmDarkContainer, surfaceFactor),
            surfaceContainer = lerp(scheme.surfaceContainer, warmDarkContainer, surfaceFactor),
            surfaceContainerHigh = lerp(scheme.surfaceContainerHigh, warmDarkContainer, surfaceFactor * 0.85f),
            surfaceContainerHighest = lerp(scheme.surfaceContainerHighest, warmDarkContainer, surfaceFactor * 0.7f),
            primary = lerp(scheme.primary, Color(0xFFE6C89F), factor * 0.16f),
        )
    } else {
        val warmPaper = Color(0xFFF6EFE0)
        val warmPaperCard = Color(0xFFEFE6D4)
        val warmInk = Color(0xFF2B251F)
        val surfaceFactor = factor * 0.65f
        val textFactor = factor * 0.40f
        scheme.copy(
            background = lerp(scheme.background, warmPaper, surfaceFactor),
            surface = lerp(scheme.surface, warmPaper, surfaceFactor),
            onBackground = lerp(scheme.onBackground, warmInk, textFactor),
            onSurface = lerp(scheme.onSurface, warmInk, textFactor),
            surfaceContainerLowest = lerp(scheme.surfaceContainerLowest, warmPaper, surfaceFactor * 0.8f),
            surfaceContainerLow = lerp(scheme.surfaceContainerLow, warmPaperCard, surfaceFactor),
            surfaceContainer = lerp(scheme.surfaceContainer, warmPaperCard, surfaceFactor),
            surfaceContainerHigh = lerp(scheme.surfaceContainerHigh, warmPaperCard, surfaceFactor * 0.85f),
            surfaceContainerHighest = lerp(scheme.surfaceContainerHighest, warmPaperCard, surfaceFactor * 0.7f),
            primary = lerp(scheme.primary, Color(0xFF9E6B43), factor * 0.14f),
        )
    }
}

private val colorSchemes: Map<AppTheme, BaseColorScheme> = mapOf(
    AppTheme.DEFAULT to TachiyomiColorScheme,
    AppTheme.CATPPUCCIN to CatppuccinColorScheme,
    AppTheme.TOKYONIGHT to TokyoNightColorScheme,
    AppTheme.GREEN_APPLE to GreenAppleColorScheme,
    AppTheme.LAVENDER to LavenderColorScheme,
    AppTheme.MIDNIGHT_DUSK to MidnightDuskColorScheme,
    AppTheme.MONOCHROME to MonochromeColorScheme,
    AppTheme.NORD to NordColorScheme,
    AppTheme.STRAWBERRY_DAIQUIRI to StrawberryColorScheme,
    AppTheme.TAKO to TakoColorScheme,
    AppTheme.TEALTURQUOISE to TealTurqoiseColorScheme,
    AppTheme.TIDAL_WAVE to TidalWaveColorScheme,
    AppTheme.YINYANG to YinYangColorScheme,
    AppTheme.YOTSUBA to YotsubaColorScheme,
)
