package tachiyomi.domain.history.model

import kotlin.time.Instant

data class ReadHistoryEntry(
    val mangaId: Long,
    val readAt: Instant,
)
