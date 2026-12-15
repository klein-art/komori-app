package eu.kanade.presentation.more.stats

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import eu.kanade.presentation.more.stats.data.ProfileScreenState
import eu.kanade.presentation.more.stats.data.ProfileShelf
import eu.kanade.presentation.theme.KomoriType
import eu.kanade.presentation.util.toDurationString
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Settings
import mihon.icons.materialsymbols.rounded.Share
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SectionCard
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import java.time.Month
import java.time.format.TextStyle
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Composable
fun ProfileScreenContent(
    state: ProfileScreenState.Success,
    paddingValues: PaddingValues,
    onNameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onAvatarChange: (String) -> Unit,
    onPickAvatar: () -> Unit,
    onImportList: () -> Unit,
    onShareShelf: (ProfileShelf) -> Unit,
    onClickDownloads: () -> Unit,
    onClickDownloadQueue: () -> Unit,
    onClickSettings: () -> Unit,
) {
    LazyColumn(
        contentPadding = paddingValues,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
    ) {
        item {
            ProfileCard(state, onNameChange, onBioChange, onAvatarChange, onPickAvatar)
        }
        item {
            ProfileActionsCard(
                onClickDownloads = onClickDownloads,
                onClickDownloadQueue = onClickDownloadQueue,
                onClickSettings = onClickSettings,
            )
        }
        item {
            ReadingTimeCard(state.totalReadDuration)
        }
        item {
            MonthlyReadingCard(state)
        }
        item {
            CategoryReadingCard(state)
        }
        item {
            ShelvesCard(state.shelves, onImportList, onShareShelf)
        }
        item {
            BadgesCard(state)
        }
    }
}

@Composable
private fun LazyItemScope.ProfileActionsCard(
    onClickDownloads: () -> Unit,
    onClickDownloadQueue: () -> Unit,
    onClickSettings: () -> Unit,
) {
    SectionCard(null) {
        TextPreferenceWidget(
            title = stringResource(MR.strings.label_downloaded),
            icon = MaterialSymbols.Rounded.Download,
            onPreferenceClick = onClickDownloads,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
        TextPreferenceWidget(
            title = stringResource(MR.strings.label_download_queue),
            icon = MaterialSymbols.Rounded.Download,
            onPreferenceClick = onClickDownloadQueue,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
        TextPreferenceWidget(
            title = stringResource(MR.strings.label_settings),
            icon = MaterialSymbols.Rounded.Settings,
            onPreferenceClick = onClickSettings,
        )
    }
}

@Composable
private fun LazyItemScope.ShelvesCard(
    shelves: List<ProfileShelf>,
    onImportList: () -> Unit,
    onShareShelf: (ProfileShelf) -> Unit,
) {
    SectionCard(MR.strings.profile_lists) {
        TextButton(onClick = onImportList) {
            Text(stringResource(MR.strings.profile_import_list))
        }
        if (shelves.isEmpty()) {
            Text(
                text = stringResource(MR.strings.profile_no_lists),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            shelves.forEach { shelf ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(shelf.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "${shelf.mangaCount} ${stringResource(MR.strings.profile_list_titles)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onShareShelf(shelf) }, enabled = shelf.mangaCount > 0) {
                        Icon(
                            MaterialSymbols.Rounded.Share,
                            contentDescription = stringResource(MR.strings.profile_share_list),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LazyItemScope.ProfileCard(
    state: ProfileScreenState.Success,
    onNameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onAvatarChange: (String) -> Unit,
    onPickAvatar: () -> Unit,
) {
    SectionCard(MR.strings.profile_title) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (state.avatar.startsWith("content://")) {
                    AsyncImage(
                        model = state.avatar,
                        contentDescription = stringResource(MR.strings.profile_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp),
                    )
                } else {
                    Text(text = state.avatar, fontSize = 32.sp)
                }
            }
            Spacer(Modifier.width(MaterialTheme.padding.medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.displayName.ifBlank { stringResource(MR.strings.profile_default_name) },
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "${state.totalReadChapters} ${stringResource(MR.strings.profile_read_chapters)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        OutlinedTextField(
            value = state.displayName,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(MR.strings.profile_name)) },
            singleLine = true,
        )
        OutlinedTextField(
            value = state.bio,
            onValueChange = onBioChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(MR.strings.profile_bio)) },
            minLines = 2,
            maxLines = 3,
        )
        TextButton(onClick = onPickAvatar) {
            Text(stringResource(MR.strings.profile_pick_avatar))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AVATARS.forEach { avatar ->
                AssistChip(
                    onClick = { onAvatarChange(avatar) },
                    label = { Text(avatar) },
                    shape = RoundedCornerShape(16.dp),
                )
            }
        }
    }
}

@Composable
private fun LazyItemScope.ReadingTimeCard(totalReadDuration: Long) {
    val context = LocalContext.current
    val locale = LocalLocale.current.platformLocale
    val duration = totalReadDuration.toDuration(DurationUnit.MILLISECONDS)
        .toDurationString(context, fallback = stringResource(MR.strings.none))
    val hours = totalReadDuration / MILLIS_PER_HOUR.toDouble()
    SectionCard(MR.strings.profile_reading_time_hours) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = String.format(locale, "%.1f", hours),
                style = KomoriType.numeralLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(8.dp))
            Text(text = "${stringResource(MR.strings.profile_hours)} · $duration")
        }
    }
}

@Composable
private fun LazyItemScope.MonthlyReadingCard(state: ProfileScreenState.Success) {
    val locale = LocalLocale.current.platformLocale
    val maxCount = state.monthly.maxOfOrNull { it.readCount }?.coerceAtLeast(1) ?: 1
    val currentYearPercent = when {
        state.previousYearReadChapters == 0 && state.currentYearReadChapters == 0 -> 0
        state.previousYearReadChapters == 0 -> null
        else -> (state.currentYearReadChapters * 100f / state.previousYearReadChapters).toInt()
    }
    SectionCard(MR.strings.profile_monthly_chapters) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            state.monthly.forEach { month ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = month.readCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((70f * month.readCount / maxCount).coerceAtLeast(3f).dp)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                MaterialTheme.colorScheme.primary.copy(
                                    alpha = 0.45f + 0.55f * month.readCount / maxCount,
                                ),
                            ),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = Month.of(month.month).getDisplayName(TextStyle.SHORT, locale),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.height(MaterialTheme.padding.medium))
        Text(
            text = stringResource(MR.strings.profile_year_progress),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "${currentYearPercent?.let { "$it%" } ?: stringResource(MR.strings.profile_new_year)} · " +
                "${state.currentYearReadChapters} ${stringResource(MR.strings.profile_chapters_this_year)} " +
                "· ${state.previousYearReadChapters} ${stringResource(MR.strings.profile_chapters_last_year)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LazyItemScope.CategoryReadingCard(state: ProfileScreenState.Success) {
    SectionCard(MR.strings.profile_top_categories) {
        if (state.categories.isEmpty()) {
            Text(
                text = stringResource(MR.strings.profile_no_category_data),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val maxCount = state.categories.first().readCount.coerceAtLeast(1)
            state.categories.forEach { category ->
                Column(modifier = Modifier.padding(vertical = 5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(category.name, maxLines = 1)
                        Text(category.readCount.toString(), color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((category.readCount.toFloat() / maxCount).coerceIn(0.08f, 1f))
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                    )
                }
            }
        }
    }
}

@Composable
private fun LazyItemScope.BadgesCard(state: ProfileScreenState.Success) {
    val badges = listOf(
        Triple("🌱", MR.strings.profile_badge_first, state.totalReadChapters >= 1),
        Triple("📚", MR.strings.profile_badge_100, state.totalReadChapters >= 100),
        Triple("🔥", MR.strings.profile_badge_500, state.totalReadChapters >= 500),
        Triple("🏆", MR.strings.profile_badge_1000, state.totalReadChapters >= 1000),
        Triple("🐉", MR.strings.profile_badge_long_series, state.longSeriesFinished > 0),
    )
    SectionCard(MR.strings.profile_badges) {
        badges.forEach { (emoji, label, unlocked) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = emoji, fontSize = 25.sp)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(label),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(
                        if (unlocked) MR.strings.profile_badge_unlocked else MR.strings.profile_badge_locked,
                    ),
                    color = if (unlocked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

private val AVATARS = listOf("🌙", "📖", "🌸", "🐉")
private const val MILLIS_PER_HOUR = 3_600_000L
