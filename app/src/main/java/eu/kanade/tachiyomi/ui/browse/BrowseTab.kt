package eu.kanade.tachiyomi.ui.browse

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.result.ResultEffect
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.browse.GlobalSearchContent
import eu.kanade.presentation.components.TabContent
import eu.kanade.presentation.components.TabbedScreen
import eu.kanade.tachiyomi.ui.browse.extension.ExtensionsViewModel
import eu.kanade.tachiyomi.ui.browse.extension.extensionsTab
import eu.kanade.tachiyomi.ui.browse.migration.sources.migrateSourceTab
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.GlobalSearchViewModel
import eu.kanade.tachiyomi.ui.home.TopLevelRoute
import eu.kanade.tachiyomi.ui.main.MainActivity
import mihon.core.navigation.BrowseSourceRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import tachiyomi.i18n.MR

@Composable
fun BrowseTab() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    // Hoisted for extensions tab's search bar
    val extensionsViewModel = metroViewModel<ExtensionsViewModel>()
    val extensionsSearchQuery by extensionsViewModel.searchQuery.collectAsStateWithLifecycle()

    val globalSearchViewModel = assistedMetroViewModel<GlobalSearchViewModel, GlobalSearchViewModel.Factory> {
        create(initialQuery = "", initialExtensionFilter = null)
    }
    val globalSearchState by globalSearchViewModel.state.collectAsStateWithLifecycle()

    val tabs = listOf(
        TabContent(
            titleRes = MR.strings.action_search,
            searchEnabled = true,
            content = { contentPadding, _ ->
                GlobalSearchContent(
                    items = globalSearchState.filteredItems,
                    contentPadding = contentPadding,
                    getManga = globalSearchViewModel::getManga,
                    onClickSource = { navigator.push(BrowseSourceRoute(it.id, globalSearchState.searchQuery)) },
                    onClickItem = { navigator.push(MangaRoute(it.id, true)) },
                    onLongClickItem = { navigator.push(MangaRoute(it.id, true)) },
                )
            },
        ),
        extensionsTab(extensionsViewModel),
        migrateSourceTab(),
    )

    val state = rememberPagerState { tabs.size }

    TabbedScreen(
        titleRes = MR.strings.browse,
        tabs = tabs,
        state = state,
        searchQuery = if (state.currentPage == 0) globalSearchState.searchQuery else extensionsSearchQuery,
        onChangeSearchQuery = {
            if (state.currentPage == 0) globalSearchViewModel.updateSearchQuery(it) else extensionsViewModel.search(it)
        },
        onSearch = { if (state.currentPage == 0) globalSearchViewModel.search() },
    )

    LaunchedEffect(Unit) {
        (context as? MainActivity)?.ready = true
    }

    ResultEffect<BrowseShowExtensionsEvent> {
        state.scrollToPage(1)
    }

    ResultEffect<Unit>(resultKey = TopLevelRoute.Browse.reselectEventKey) {
        state.scrollToPage(0)
    }
}

data object BrowseShowExtensionsEvent
