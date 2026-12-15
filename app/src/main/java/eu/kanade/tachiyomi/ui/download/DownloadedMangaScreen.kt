package eu.kanade.tachiyomi.ui.download

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.download.DownloadCache
import eu.kanade.tachiyomi.data.download.DownloadManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.domain.manga.repository.MangaRepository
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun DownloadedMangaScreen(showNavigationUp: Boolean = true) {
    val viewModel = metroViewModel<DownloadedMangaViewModel>()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current

    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(MR.strings.label_downloaded),
                navigateUp = if (showNavigationUp) ({ navigator.pop() }) else null,
            )
        },
    ) { padding ->
        if (entries == null) {
            LoadingScreen()
        } else if (entries!!.isEmpty()) {
            Text(
                text = stringResource(MR.strings.komori_no_titles),
                modifier = Modifier.padding(padding).padding(24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(entries!!, key = { it.manga.id }) { entry ->
                    val cardShape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow, cardShape)
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), cardShape)
                            .clickable {
                                navigator.push(MangaRoute(entry.manga.id))
                            }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MangaCover.Book(
                            entry.manga.asMangaCover(),
                            Modifier.size(width = 60.dp, height = 88.dp),
                            entry.manga.title,
                            shape = RoundedCornerShape(10.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = entry.manga.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${entry.chapterCount} ${stringResource(MR.strings.label_downloaded)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class DownloadedMangaViewModel(
    private val mangaRepository: MangaRepository,
    private val downloadManager: DownloadManager,
    downloadCache: DownloadCache,
) : ViewModel() {

    private val _entries = MutableStateFlow<List<DownloadedManga>?>(null)
    val entries: StateFlow<List<DownloadedManga>?> = _entries.asStateFlow()

    init {
        viewModelScope.launch {
            downloadCache.changes.collectLatest {
                _entries.value = withContext(Dispatchers.IO) {
                    val sourceIds = downloadManager.getSourceIdsWithDownloads()
                    val mangas = if (sourceIds.isEmpty()) {
                        emptyList()
                    } else {
                        mangaRepository.getMangaBySourceIds(sourceIds.toList())
                    }
                    val counts = downloadManager.getDownloadCounts(mangas)
                    mangas.mapNotNull { manga ->
                        counts[manga.id]?.takeIf { it > 0 }?.let { DownloadedManga(manga, it) }
                    }.sortedBy { it.manga.title.lowercase() }
                }
            }
        }
    }
}

data class DownloadedManga(val manga: Manga, val chapterCount: Int)
