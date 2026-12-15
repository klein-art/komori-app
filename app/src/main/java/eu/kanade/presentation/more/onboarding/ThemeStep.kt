package eu.kanade.presentation.more.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.domain.ui.model.setAppCompatDelegateThemeMode
import eu.kanade.presentation.more.settings.widget.AppThemeModePreferenceWidget
import eu.kanade.presentation.more.settings.widget.AppThemePreferenceWidget
import eu.kanade.presentation.more.settings.widget.CustomThemeStudioWidget
import mihon.app.di.appGraph
import tachiyomi.presentation.core.util.collectAsState

internal class ThemeStep : OnboardingStep {

    override val isComplete: Boolean = true

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val uiPreferences = remember { context.appGraph.uiPreferences }
        val themeModePref = uiPreferences.themeMode
        val themeMode by themeModePref.collectAsState()

        val appThemePref = uiPreferences.appTheme
        val appTheme by appThemePref.collectAsState()

        val amoledPref = uiPreferences.themeDarkAmoled
        val amoled by amoledPref.collectAsState()

        val customColorPref = uiPreferences.customThemeColor
        val customColor by customColorPref.collectAsState()

        val paletteStylePref = uiPreferences.customPaletteStyle
        val paletteStyle by paletteStylePref.collectAsState()

        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            AppThemeModePreferenceWidget(
                value = themeMode,
                onItemClick = {
                    themeModePref.set(it)
                    setAppCompatDelegateThemeMode(it)
                },
            )

            AppThemePreferenceWidget(
                value = appTheme,
                amoled = amoled,
                customSeedColor = Color(customColor),
                customPaletteStyle = paletteStyle,
                onItemClick = { appThemePref.set(it) },
            )

            CustomThemeStudioWidget(
                isCustomSelected = appTheme == AppTheme.CUSTOM,
                selectedColorArgb = customColor,
                paletteStyle = paletteStyle,
                onSelectColor = { newColorArgb ->
                    customColorPref.set(newColorArgb)
                    if (appTheme != AppTheme.CUSTOM) {
                        appThemePref.set(AppTheme.CUSTOM)
                    }
                },
                onSelectPaletteStyle = { newStyle ->
                    paletteStylePref.set(newStyle)
                    if (appTheme != AppTheme.CUSTOM) {
                        appThemePref.set(AppTheme.CUSTOM)
                    }
                },
            )
        }
    }
}
