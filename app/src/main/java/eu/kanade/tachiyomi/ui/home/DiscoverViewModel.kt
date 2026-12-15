package eu.kanade.tachiyomi.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingSource
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.domain.source.interactor.GetEnabledSources
import eu.kanade.tachiyomi.source.model.FilterList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.source.interactor.GetRemoteManga
import kotlin.time.Duration.Companion.seconds

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class DiscoverViewModel(
    private val getEnabledSources: GetEnabledSources,
    private val getRemoteManga: GetRemoteManga,
) : ViewModel() {

    val state: StateFlow<State>
        field = MutableStateFlow(State())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val sources = getEnabledSources.subscribe().first().filterNot { it.isStub }
            state.update {
                it.copy(
                    isLoading = true,
                    sourceNames = sources.associate { source ->
                        source.id to
                            source.name
                    },
                )
            }
            val semaphore = Semaphore(5)
            val latestBySource = mutableMapOf<Long, List<Manga>>()
            val popularBySource = mutableMapOf<Long, List<Manga>>()
            sources.map { source ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val latest = if (source.supportsLatest) {
                            fetch(
                                source.id,
                                GetRemoteManga.QUERY_LATEST,
                            )
                        } else {
                            emptyList()
                        }
                        val popular = fetch(source.id, GetRemoteManga.QUERY_POPULAR)
                        synchronized(latestBySource) { latestBySource[source.id] = latest }
                        synchronized(popularBySource) { popularBySource[source.id] = popular }
                        state.update {
                            it.copy(
                                latest = synchronized(latestBySource) {
                                    merge(sources.mapNotNull { latestBySource[it.id] })
                                },
                                popular = synchronized(popularBySource) {
                                    merge(sources.mapNotNull { popularBySource[it.id] })
                                },
                            )
                        }
                    }
                }
            }.awaitAll()
            state.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun fetch(sourceId: Long, query: String): List<Manga> = try {
        withTimeoutOrNull(12.seconds) {
            when (
                val result = withContext(Dispatchers.IO) {
                    getRemoteManga(sourceId, query, FilterList()).load(
                        PagingSource.LoadParams.Refresh(key = null, loadSize = 12, placeholdersEnabled = false),
                    )
                }
            ) {
                is PagingSource.LoadResult.Page -> result.data
                is PagingSource.LoadResult.Error -> throw result.throwable
                is PagingSource.LoadResult.Invalid -> emptyList()
            }
        }.orEmpty()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        emptyList()
    }

    private fun merge(groups: List<List<Manga>>): List<Manga> {
        val result = mutableListOf<Manga>()
        val seen = mutableSetOf<String>()
        for (index in 0 until (groups.maxOfOrNull { it.size } ?: 0)) {
            groups.forEach { group ->
                val manga = group.getOrNull(index) ?: return@forEach
                val key = manga.title.filter(Char::isLetterOrDigit).lowercase()
                if (key.isNotBlank() && seen.add(key)) result += manga
            }
        }
        return result.take(48)
    }

    data class State(
        val latest: List<Manga> = emptyList(),
        val popular: List<Manga> = emptyList(),
        val sourceNames: Map<Long, String> = emptyMap(),
        val isLoading: Boolean = false,
    )
}
