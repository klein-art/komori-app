package eu.kanade.tachiyomi.ui.browse.source

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import eu.kanade.presentation.components.TabbedScreen
import kotlinx.serialization.Serializable
import tachiyomi.i18n.MR

@Serializable
data object BrowseSourcesRoute : NavKey

@Composable
fun BrowseSourcesScreen() {
    val tabs = listOf(sourcesTab())
    TabbedScreen(
        titleRes = MR.strings.label_sources,
        tabs = tabs,
        state = rememberPagerState { tabs.size },
    )
}
