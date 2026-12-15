package eu.kanade.presentation.more.stats.data

sealed interface ProfileScreenState {
    data object Loading : ProfileScreenState

    data class Success(
        val displayName: String,
        val bio: String,
        val avatar: String,
        val totalReadDuration: Long,
        val totalReadChapters: Int,
        val currentYearReadChapters: Int,
        val previousYearReadChapters: Int,
        val longSeriesFinished: Int,
        val categories: List<ProfileCategoryStats>,
        val shelves: List<ProfileShelf>,
        val monthly: List<ProfileMonthStats>,
    ) : ProfileScreenState
}

data class ProfileCategoryStats(
    val name: String,
    val readCount: Int,
)

data class ProfileMonthStats(
    val month: Int,
    val readCount: Int,
)

data class ProfileShelf(
    val name: String,
    val mangaCount: Int,
    val shareContent: String,
)
