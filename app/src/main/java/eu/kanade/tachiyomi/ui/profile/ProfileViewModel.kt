package eu.kanade.tachiyomi.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.presentation.more.stats.data.ProfileCategoryStats
import eu.kanade.presentation.more.stats.data.ProfileMonthStats
import eu.kanade.presentation.more.stats.data.ProfileScreenState
import eu.kanade.presentation.more.stats.data.ProfileShelf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import tachiyomi.domain.category.interactor.CreateCategoryWithName
import tachiyomi.domain.category.interactor.GetCategories
import tachiyomi.domain.category.interactor.SetMangaCategories
import tachiyomi.domain.history.interactor.GetHistory
import tachiyomi.domain.history.interactor.GetTotalReadDuration
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.interactor.GetLibraryManga
import java.time.Instant
import java.time.Year
import java.time.YearMonth
import java.time.ZoneId

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class ProfileViewModel(
    private val getCategories: GetCategories,
    private val getHistory: GetHistory,
    private val getLibraryManga: GetLibraryManga,
    private val getTotalReadDuration: GetTotalReadDuration,
    private val createCategoryWithName: CreateCategoryWithName,
    private val setMangaCategories: SetMangaCategories,
    private val profilePreferences: ProfilePreferences,
) : ViewModel() {

    val state: StateFlow<ProfileScreenState>
        field = MutableStateFlow<ProfileScreenState>(ProfileScreenState.Loading)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val library = getLibraryManga.await().distinctBy { it.id }
            val libraryById = library.associateBy { it.id }
            val history = getHistory.getReadEntriesForStats()
            val categories = getCategories.await().associateBy { it.id }
            val zone = ZoneId.systemDefault()
            val year = Year.now(zone)
            val firstMonth = YearMonth.now(zone).minusMonths(11)
            val monthCounts = IntArray(12)
            val categoryCounts = mutableMapOf<Long, Int>()
            var thisYearCount = 0
            var lastYearCount = 0

            history.forEach { entry ->
                val date = Instant.ofEpochMilli(entry.readAt.toEpochMilliseconds()).atZone(zone).toLocalDate()
                val monthIndex = YearMonth.from(date).toIntOffsetFrom(firstMonth)
                if (monthIndex in monthCounts.indices) monthCounts[monthIndex]++
                if (date.year == year.value) thisYearCount++
                if (date.year == year.value - 1) lastYearCount++

                libraryById[entry.mangaId]?.categories?.forEach { categoryId ->
                    categoryCounts[categoryId] = categoryCounts.getOrDefault(categoryId, 0) + 1
                }
            }

            val longSeriesFinished = library.count { it.isLongCompleted() }
            state.update {
                ProfileScreenState.Success(
                    displayName = profilePreferences.displayName.get(),
                    bio = profilePreferences.bio.get(),
                    avatar = profilePreferences.avatar.get(),
                    totalReadDuration = getTotalReadDuration.await(),
                    totalReadChapters = history.size,
                    currentYearReadChapters = thisYearCount,
                    previousYearReadChapters = lastYearCount,
                    longSeriesFinished = longSeriesFinished,
                    categories = categoryCounts.mapNotNull { (id, count) ->
                        categories[id]?.let { ProfileCategoryStats(it.name, count) }
                    }.sortedByDescending { it.readCount }.take(5),
                    shelves = categories.values
                        .filterNot { it.isSystemCategory }
                        .sortedBy { it.order }
                        .map { category ->
                            val items = library
                                .filter { category.id in it.categories }
                                .map { manga ->
                                    SharedReadingListItem(
                                        title = manga.manga.title,
                                        sourceId = manga.manga.source,
                                        url = manga.manga.url,
                                    )
                                }
                            ProfileShelf(
                                name = category.name,
                                mangaCount = items.size,
                                shareContent = Json.encodeToString(
                                    SharedReadingList(name = category.name, items = items),
                                ),
                            )
                        },
                    monthly = monthCounts.mapIndexed { index, count ->
                        ProfileMonthStats(firstMonth.plusMonths(index.toLong()).monthValue, count)
                    },
                )
            }
        }
    }

    fun updateDisplayName(value: String) {
        profilePreferences.displayName.set(value)
        state.update { current -> current.updateProfile(displayName = value) }
    }

    fun updateBio(value: String) {
        profilePreferences.bio.set(value)
        state.update { current -> current.updateProfile(bio = value) }
    }

    fun updateAvatar(value: String) {
        profilePreferences.avatar.set(value)
        state.update { current -> current.updateProfile(avatar = value) }
    }

    suspend fun importList(content: String): Int? {
        if (content.length > MAX_IMPORT_LENGTH) return null
        val shared = runCatching { Json.decodeFromString<SharedReadingList>(content) }.getOrNull() ?: return null
        if (shared.version != 1 || shared.items.size > MAX_IMPORT_ITEMS) return null

        val library = getLibraryManga.await()
        val bySourceAndUrl = library.associateBy { it.manga.source to it.manga.url }
        val matchedItems = shared.items.mapNotNull { item ->
            bySourceAndUrl[item.sourceId to item.url]?.let { item }
        }.distinctBy { it.sourceId to it.url }
        val mangaIds = matchedItems.mapNotNull { bySourceAndUrl[it.sourceId to it.url]?.id }.distinct()
        if (mangaIds.isEmpty()) return 0

        val existingNames = getCategories.await().map { it.name.lowercase() }.toSet()
        val baseName = shared.name.trim().take(MAX_CATEGORY_NAME_LENGTH).ifBlank { "Imported list" }
        val uniqueName = generateSequence(1) { it + 1 }
            .map { if (it == 1) baseName else "$baseName ($it)" }
            .first { it.lowercase() !in existingNames }
        if (createCategoryWithName.await(uniqueName) !is CreateCategoryWithName.Result.Success) return null

        val category = getCategories.await().firstOrNull { it.name == uniqueName } ?: return null
        mangaIds.forEach { mangaId ->
            val categoryIds = getCategories.await(mangaId).map { it.id }
            setMangaCategories.await(mangaId, (categoryIds + category.id).distinct())
        }
        state.update { current ->
            when (current) {
                ProfileScreenState.Loading -> current
                is ProfileScreenState.Success -> current.copy(
                    shelves = current.shelves + ProfileShelf(
                        name = uniqueName,
                        mangaCount = mangaIds.size,
                        shareContent = Json.encodeToString(SharedReadingList(name = uniqueName, items = matchedItems)),
                    ),
                )
            }
        }
        return mangaIds.size
    }

    private fun YearMonth.toIntOffsetFrom(first: YearMonth): Int =
        ((year - first.year) * 12) + monthValue - first.monthValue

    private fun LibraryManga.isLongCompleted(): Boolean =
        manga.status.toInt() == eu.kanade.tachiyomi.source.model.SManga.COMPLETED &&
            totalChapters >= LONG_SERIES_CHAPTER_COUNT &&
            unreadCount == 0L

    private fun ProfileScreenState.updateProfile(
        displayName: String? = null,
        bio: String? = null,
        avatar: String? = null,
    ): ProfileScreenState = when (this) {
        ProfileScreenState.Loading -> this
        is ProfileScreenState.Success -> copy(
            displayName = displayName ?: this.displayName,
            bio = bio ?: this.bio,
            avatar = avatar ?: this.avatar,
        )
    }

    private companion object {
        const val LONG_SERIES_CHAPTER_COUNT = 100
        const val MAX_IMPORT_LENGTH = 1_000_000
        const val MAX_IMPORT_ITEMS = 1_000
        const val MAX_CATEGORY_NAME_LENGTH = 40
    }
}
