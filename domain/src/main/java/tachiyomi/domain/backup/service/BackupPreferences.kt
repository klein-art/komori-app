package tachiyomi.domain.backup.service

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

@Inject
@SingleIn(AppScope::class)
class BackupPreferences(
    preferenceStore: PreferenceStore,
) {

    val backupInterval: Preference<Int> = preferenceStore.getInt("backup_interval", 12)

    val lastAutoBackupTimestamp: Preference<Long> = preferenceStore.getLong(
        Preference.appStateKey("last_auto_backup_timestamp"),
        0L,
    )

    // Device-local because the account still needs to be authorized on each device.
    val googleDriveAccount: Preference<String> = preferenceStore.getString(
        Preference.appStateKey("google_drive_account"),
        "",
    )

    val googleDriveAutoUpload: Preference<Boolean> = preferenceStore.getBoolean("google_drive_auto_upload", true)

    val lastGoogleDriveSyncTimestamp: Preference<Long> = preferenceStore.getLong(
        Preference.appStateKey("last_google_drive_sync_timestamp"),
        0L,
    )
}
