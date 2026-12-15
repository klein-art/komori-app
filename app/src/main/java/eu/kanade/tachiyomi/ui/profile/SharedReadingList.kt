package eu.kanade.tachiyomi.ui.profile

import kotlinx.serialization.Serializable

@Serializable
data class SharedReadingList(
    val version: Int = 1,
    val name: String,
    val items: List<SharedReadingListItem>,
)

@Serializable
data class SharedReadingListItem(
    val title: String,
    val sourceId: Long,
    val url: String,
)
