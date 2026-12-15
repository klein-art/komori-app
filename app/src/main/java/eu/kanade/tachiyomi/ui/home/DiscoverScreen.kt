package eu.kanade.tachiyomi.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.theme.KomoriType
import mihon.core.navigation.GlobalSearchRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KomoriHairline
import tachiyomi.presentation.core.components.KomoriSectionHeader
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KomoriRadius
import tachiyomi.presentation.core.theme.KomoriSpacing
import tachiyomi.presentation.core.theme.LocalKomoriColors

@Composable
fun DiscoverScreen() {
    val viewModel = metroViewModel<DiscoverViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current

    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(MR.strings.komori_discover),
                largeTitle = true,
                actions = {
                    IconButton(onClick = { navigator.push(GlobalSearchRoute()) }) {
                        Icon(
                            MaterialSymbols.Rounded.Search,
                            contentDescription = stringResource(MR.strings.action_search),
                        )
                    }
                    IconButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                        Icon(
                            MaterialSymbols.Rounded.Refresh,
                            contentDescription = stringResource(MR.strings.action_webview_refresh),
                        )
                    }
                },
            )
        },
    ) { padding ->
        val hero = state.latest.firstOrNull() ?: state.popular.firstOrNull()
        LazyColumn(
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + KomoriSpacing.sm,
                bottom = padding.calculateBottomPadding() + 120.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(KomoriSpacing.xxl),
        ) {
            if (hero == null) {
                item { DiscoverPlaceholder(loading = state.isLoading) }
            } else {
                item(key = "hero:${hero.id}") {
                    DiscoverHero(
                        manga = hero,
                        sourceName = state.sourceNames[hero.source].orEmpty(),
                        onClick = { navigator.push(MangaRoute(hero.id, true)) },
                    )
                }
                if (state.latest.isNotEmpty()) {
                    item(key = "latest") {
                        LatestRail(
                            titles = state.latest,
                            sourceNames = state.sourceNames,
                            onClick = { navigator.push(MangaRoute(it.id, true)) },
                        )
                    }
                }
                if (state.popular.isNotEmpty()) {
                    item(key = "popular") {
                        PopularList(
                            titles = state.popular,
                            sourceNames = state.sourceNames,
                            onClick = { navigator.push(MangaRoute(it.id, true)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverHero(
    manga: Manga,
    sourceName: String,
    onClick: () -> Unit,
) {
    val colors = LocalKomoriColors.current
    val coverShape = RoundedCornerShape(KomoriRadius.cover)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = KomoriSpacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(KomoriSpacing.lg),
    ) {
        Box(
            modifier = Modifier
                .width(136.dp)
                .shadow(12.dp, coverShape),
        ) {
            MangaCover.Book(
                data = manga.asMangaCover(),
                modifier = Modifier.fillMaxWidth(),
                contentDescription = manga.title,
                shape = coverShape,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(MR.strings.komori_discover).uppercase(),
                style = KomoriType.meta,
                color = colors.live,
            )
            Spacer(Modifier.height(KomoriSpacing.sm))
            Text(
                text = manga.title,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (sourceName.isNotEmpty()) {
                Spacer(Modifier.height(KomoriSpacing.sm))
                Text(
                    text = sourceName.uppercase(),
                    style = KomoriType.meta,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(KomoriSpacing.lg))
            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = KomoriSpacing.lg,
                        vertical = KomoriSpacing.sm + 2.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KomoriSpacing.sm),
                ) {
                    Icon(
                        imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(MR.strings.action_start),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun LatestRail(
    titles: List<Manga>,
    sourceNames: Map<Long, String>,
    onClick: (Manga) -> Unit,
) {
    Column {
        KomoriSectionHeader(
            title = stringResource(MR.strings.komori_latest),
            eyebrow = stringResource(MR.strings.komori_discover),
            modifier = Modifier.padding(horizontal = KomoriSpacing.gutter),
        )
        Spacer(Modifier.height(KomoriSpacing.md))
        LazyRow(
            contentPadding = PaddingValues(horizontal = KomoriSpacing.gutter),
            horizontalArrangement = Arrangement.spacedBy(KomoriSpacing.md),
        ) {
            itemsIndexed(titles, key = { _, manga -> manga.id }) { index, manga ->
                CoverRailItem(
                    manga = manga,
                    sourceName = sourceNames[manga.source].orEmpty(),
                    width = if (index == 0) 168.dp else 132.dp,
                    onClick = { onClick(manga) },
                )
            }
        }
    }
}

@Composable
private fun CoverRailItem(
    manga: Manga,
    sourceName: String,
    width: Dp,
    onClick: () -> Unit,
) {
    val coverShape = RoundedCornerShape(KomoriRadius.cover)
    Column(
        modifier = Modifier
            .width(width)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, coverShape),
        ) {
            MangaCover.Book(
                data = manga.asMangaCover(),
                modifier = Modifier.fillMaxWidth(),
                contentDescription = manga.title,
                shape = coverShape,
            )
        }
        Spacer(Modifier.height(KomoriSpacing.sm))
        Text(
            text = manga.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (sourceName.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = sourceName.uppercase(),
                style = KomoriType.meta,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PopularList(
    titles: List<Manga>,
    sourceNames: Map<Long, String>,
    onClick: (Manga) -> Unit,
) {
    val colors = LocalKomoriColors.current
    Column {
        KomoriSectionHeader(
            title = stringResource(MR.strings.komori_most_viewed),
            eyebrow = stringResource(MR.strings.komori_discover),
            modifier = Modifier.padding(horizontal = KomoriSpacing.gutter),
        )
        Spacer(Modifier.height(KomoriSpacing.sm))
        titles.take(10).forEachIndexed { index, manga ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick(manga) }
                    .padding(horizontal = KomoriSpacing.gutter, vertical = KomoriSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KomoriSpacing.lg),
            ) {
                Text(
                    text = (index + 1).toString().padStart(2, '0'),
                    style = KomoriType.numeralMedium,
                    color = if (index < 3) colors.live else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(28.dp),
                )
                MangaCover.Book(
                    data = manga.asMangaCover(),
                    modifier = Modifier.width(42.dp),
                    contentDescription = manga.title,
                    shape = RoundedCornerShape(KomoriRadius.cover),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = manga.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val source = sourceNames[manga.source].orEmpty()
                    if (source.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = source.uppercase(),
                            style = KomoriType.meta,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (index < titles.take(10).lastIndex) {
                KomoriHairline(modifier = Modifier.padding(start = KomoriSpacing.gutter + 28.dp + KomoriSpacing.lg))
            }
        }
    }
}

@Composable
private fun DiscoverPlaceholder(loading: Boolean) {
    val block = MaterialTheme.colorScheme.surfaceContainerLow
    val coverShape = RoundedCornerShape(KomoriRadius.cover)
    Column(
        modifier = Modifier.padding(horizontal = KomoriSpacing.gutter),
        verticalArrangement = Arrangement.spacedBy(KomoriSpacing.md),
    ) {
        if (loading) {
            Row(horizontalArrangement = Arrangement.spacedBy(KomoriSpacing.lg)) {
                Box(
                    Modifier
                        .width(136.dp)
                        .height(204.dp)
                        .clip(coverShape)
                        .background(block),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(KomoriSpacing.sm),
                ) {
                    Box(Modifier.fillMaxWidth(0.4f).height(10.dp).clip(CircleShape).background(block))
                    Box(Modifier.fillMaxWidth().height(26.dp).clip(CircleShape).background(block))
                    Box(Modifier.fillMaxWidth(0.7f).height(26.dp).clip(CircleShape).background(block))
                    Spacer(Modifier.height(KomoriSpacing.xs))
                    Box(Modifier.width(104.dp).height(36.dp).clip(CircleShape).background(block))
                }
            }
            Spacer(Modifier.height(KomoriSpacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(KomoriSpacing.md)) {
                repeat(3) {
                    Box(
                        Modifier
                            .width(132.dp)
                            .height(198.dp)
                            .clip(coverShape)
                            .background(block),
                    )
                }
            }
        } else {
            Text(
                text = stringResource(MR.strings.komori_no_titles),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
