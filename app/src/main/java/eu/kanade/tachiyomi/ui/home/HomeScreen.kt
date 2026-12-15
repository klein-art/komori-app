package eu.kanade.tachiyomi.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import eu.kanade.presentation.util.rememberAnimatedVectorPainter
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.browse.BrowseShowExtensionsEvent
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.GlobalSearchScreen
import eu.kanade.tachiyomi.ui.download.DownloadedMangaScreen
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.library.LibrarySearchEvent
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.profile.ProfileScreen
import kotlinx.coroutines.flow.collectLatest
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.DownloadQueueRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.Navigator
import mihon.core.navigation.NavigatorDisplay
import mihon.core.navigation.rememberNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Person
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.rounded.TravelExplore
import mihon.presentation.core.util.isTabletUi
import soup.compose.material.motion.animation.materialFadeThroughIn
import soup.compose.material.motion.animation.materialFadeThroughOut
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KomoriAmbientBackdrop
import tachiyomi.presentation.core.theme.KomoriRadius
import tachiyomi.presentation.core.theme.komoriLiquidGlass

@Serializable
sealed interface TopLevelRoute : NavKey {

    val reselectEventKey: String
        get() = "TabReselectEvent:$this"

    @Composable
    fun options(isSelected: Boolean): TabOptions

    @Serializable
    data object Library : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_library)
            return TabOptions(
                title = stringResource(MR.strings.label_library),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object Discover : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions = TabOptions(
            title = stringResource(MR.strings.komori_discover),
            icon = rememberVectorPainter(MaterialSymbols.Rounded.TravelExplore),
        )
    }

    @Serializable
    data object Downloads : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions = TabOptions(
            title = stringResource(MR.strings.label_downloaded),
            icon = rememberVectorPainter(MaterialSymbols.Rounded.Download),
        )
    }

    @Serializable
    data object Search : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions = TabOptions(
            title = stringResource(MR.strings.action_search),
            icon = rememberVectorPainter(MaterialSymbols.Rounded.Search),
        )
    }

    @Serializable
    data object History : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_history)
            return TabOptions(
                title = stringResource(MR.strings.label_recent_manga),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object Browse : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val enter = AnimatedImageVector.animatedVectorResource(R.drawable.animated_browse_enter)
            val exit = AnimatedImageVector.animatedVectorResource(R.drawable.animated_browse_exit)
            return TabOptions(
                title = stringResource(MR.strings.browse),
                icon = rememberAnimatedVectorPainter(enter, exit, isSelected),
            )
        }
    }

    @Serializable
    data object More : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val enter = AnimatedImageVector.animatedVectorResource(R.drawable.animated_more_enter)
            val exit = AnimatedImageVector.animatedVectorResource(R.drawable.animated_more_exit)
            return TabOptions(
                title = stringResource(MR.strings.label_more),
                icon = rememberAnimatedVectorPainter(enter, exit, isSelected),
            )
        }
    }

    @Serializable
    data object Profile : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions = TabOptions(
            title = stringResource(MR.strings.profile_title),
            icon = rememberVectorPainter(MaterialSymbols.Rounded.Person),
        )
    }
}

@Composable
fun HomeScreen() {
    val tabNavigator = rememberNavigator(TopLevelRoute.Discover)
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current
    val tabletUi = isTabletUi()
    var bottomNavVisible by remember { mutableStateOf(true) }

    ResultEffect<ShowBottomNavEvent> {
        bottomNavVisible = tabletUi || it.visible
    }

    val tabContent: @Composable (Modifier) -> Unit = { contentModifier ->
        Box(contentModifier) {
            val tabStateHolder = rememberSaveableStateHolder()
            NavigatorDisplay(
                navigator = tabNavigator,
                entryDecorators = listOf(
                    remember(tabStateHolder) {
                        NavEntryDecorator { entry ->
                            tabStateHolder.SaveableStateProvider(entry.contentKey) { entry.Content() }
                        }
                    },
                ),
                transitionSpec = { spec },
                popTransitionSpec = { spec },
                predictivePopTransitionSpec = { spec },
                entryProvider = entryProvider {
                    entry<TopLevelRoute.Library> {
                        LibraryTab()
                    }

                    entry<TopLevelRoute.Discover> {
                        DiscoverScreen()
                    }

                    entry<TopLevelRoute.Search> {
                        GlobalSearchScreen(searchQuery = "", extensionFilter = null, showNavigationUp = false)
                    }

                    entry<TopLevelRoute.History> {
                        HistoryTab()
                    }

                    entry<TopLevelRoute.Browse> {
                        BrowseTab()
                    }

                    entry<TopLevelRoute.More> {
                        MoreTab()
                    }

                    entry<TopLevelRoute.Profile> {
                        ProfileScreen(showNavigationUp = false)
                    }

                    entry<TopLevelRoute.Downloads> {
                        DownloadedMangaScreen(showNavigationUp = false)
                    }
                },
            )
        }
    }

    KomoriAmbientBackdrop {
        if (tabletUi) {
            Row(Modifier.fillMaxSize()) {
                if (bottomNavVisible) {
                    LiquidGlassNavigationRail(
                        tabNavigator = tabNavigator,
                        onReselect = { tab ->
                            resultEventBus.sendResult(resultKey = tab.reselectEventKey, result = Unit)
                        },
                    )
                }
                tabContent(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                tabContent(Modifier.weight(1f).fillMaxWidth())

                AnimatedVisibility(
                    visible = bottomNavVisible,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    LiquidGlassFloatingDock(
                        tabNavigator = tabNavigator,
                        onReselect = { tab ->
                            resultEventBus.sendResult(resultKey = tab.reselectEventKey, result = Unit)
                        },
                    )
                }
            }
        }
    }

    ResultEffect<TabEvent> {
        val route = when (it) {
            is TabEvent.Library -> {
                if (it.query != null) resultEventBus.sendResult(LibrarySearchEvent(it.query))
                TopLevelRoute.Library
            }
            TabEvent.History -> TopLevelRoute.History
            is TabEvent.Browse -> {
                if (it.toExtensions) resultEventBus.sendResult(BrowseShowExtensionsEvent)
                TopLevelRoute.Browse
            }
            is TabEvent.More -> TopLevelRoute.Profile
        }
        tabNavigator.replaceAll(route)

        if (it is TabEvent.Library && it.mangaIdToOpen != null) {
            navigator.push(MangaRoute(it.mangaIdToOpen))
        }
        if (it is TabEvent.More && it.toDownloads) {
            navigator.push(DownloadQueueRoute)
        }
    }
}

@Composable
private fun LiquidGlassFloatingDock(
    tabNavigator: Navigator,
    onReselect: (TopLevelRoute) -> Unit,
) {
    val dockShape = RoundedCornerShape(KomoriRadius.chrome)
    val itemShape = RoundedCornerShape(KomoriRadius.panel)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .komoriLiquidGlass(
                    shape = dockShape,
                    shadowElevation = 10.dp,
                    elevated = true,
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TABS.fastForEach { tab ->
                val selected = tabNavigator.current == tab
                val options = tab.options(selected)
                val badge = tabBadge(tab)
                val contentColor = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }

                Column(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(itemShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            role = Role.Tab,
                            onClick = {
                                if (!selected) tabNavigator.replaceAll(tab) else onReselect(tab)
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    BadgedBox(badge = { badge?.invoke() }) {
                        Icon(
                            painter = options.icon,
                            contentDescription = options.title,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
                    ) {
                        Text(
                            text = options.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassNavigationRail(
    tabNavigator: Navigator,
    onReselect: (TopLevelRoute) -> Unit,
) {
    val railShape = RoundedCornerShape(KomoriRadius.chrome)
    val itemShape = RoundedCornerShape(KomoriRadius.panel)
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
            .padding(start = 12.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .komoriLiquidGlass(
                    shape = railShape,
                    shadowElevation = 10.dp,
                    elevated = true,
                )
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TABS.fastForEach { tab ->
                val selected = tabNavigator.current == tab
                val options = tab.options(selected)
                val badge = tabBadge(tab)
                val contentColor = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }

                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .heightIn(min = 48.dp)
                        .clip(itemShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            role = Role.Tab,
                            onClick = {
                                if (!selected) tabNavigator.replaceAll(tab) else onReselect(tab)
                            },
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    BadgedBox(badge = { badge?.invoke() }) {
                        Icon(
                            painter = options.icon,
                            contentDescription = options.title,
                            tint = contentColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
                    ) {
                        Text(
                            text = options.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun tabBadge(tab: TopLevelRoute): (@Composable () -> Unit)? {
    val context = LocalContext.current
    val count by produceState(initialValue = 0, tab) {
        val graph = context.appGraph
        when (tab) {
            is TopLevelRoute.Browse -> {
                graph.sourcePreferences.extensionUpdatesCount.changes()
                    .collectLatest { value = it }
            }

            else -> value = 0
        }
    }
    if (count <= 0) return null
    return {
        Badge {
            val desc = when (tab) {
                is TopLevelRoute.Browse -> pluralStringResource(
                    MR.plurals.update_check_notification_ext_updates,
                    count = count,
                    count,
                )

                else -> null
            }
            Text(
                text = count.toString(),
                modifier = Modifier.semantics {
                    if (desc != null) contentDescription = desc
                },
            )
        }
    }
}

sealed interface TabEvent {
    data class Library(val mangaIdToOpen: Long? = null, val query: String? = null) : TabEvent
    data object History : TabEvent
    data class Browse(val toExtensions: Boolean = false) : TabEvent
    data class More(val toDownloads: Boolean) : TabEvent
}

@Suppress("ConstPropertyName")
private const val TabFadeDuration = 200

data class ShowBottomNavEvent(val visible: Boolean)

data class TabOptions(
    val title: String,
    val icon: Painter,
)

private val spec = materialFadeThroughIn(
    initialScale = 1f,
    durationMillis = TabFadeDuration,
) togetherWith materialFadeThroughOut(durationMillis = TabFadeDuration)

private val TABS: List<TopLevelRoute> = listOf(
    TopLevelRoute.Discover,
    TopLevelRoute.Search,
    TopLevelRoute.Library,
    TopLevelRoute.Browse,
    TopLevelRoute.History,
    TopLevelRoute.Profile,
)
