package eu.kanade.tachiyomi.ui.profile

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import tachiyomi.core.common.preference.PreferenceStore

@Inject
@SingleIn(AppScope::class)
class ProfilePreferences(
    preferenceStore: PreferenceStore,
) {
    val displayName = preferenceStore.getString("profile_display_name")
    val bio = preferenceStore.getString("profile_bio")
    val avatar = preferenceStore.getString("profile_avatar", "🌙")
}
