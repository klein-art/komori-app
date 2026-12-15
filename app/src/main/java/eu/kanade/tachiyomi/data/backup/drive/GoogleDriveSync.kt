package eu.kanade.tachiyomi.data.backup.drive

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.google.android.gms.auth.api.identity.AuthorizationResult
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.data.backup.create.BackupCreator
import eu.kanade.tachiyomi.data.backup.create.BackupOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.backup.service.BackupPreferences
import java.io.File
import java.io.IOException
import kotlin.time.Clock

@Inject
@SingleIn(AppScope::class)
class GoogleDriveSync(
    private val context: Context,
    private val auth: GoogleDriveAuth,
    private val client: GoogleDriveClient,
    private val backupCreatorFactory: BackupCreator.Factory,
    private val backupPreferences: BackupPreferences,
) {

    val isAvailable: Boolean
        get() = auth.isAvailable

    val isConnected: Boolean
        get() = backupPreferences.googleDriveAccount.get().isNotBlank()

    /**
     * Starts the sign-in flow. When [GoogleDriveConnectResult.NeedsResolution] is returned, the caller must launch its
     * pending intent and pass the returned data to [finishConnect].
     */
    suspend fun connect(activity: Activity): GoogleDriveConnectResult {
        val result = auth.authorize(activity, accountEmail = null, forceAccountSelection = true)
        if (!result.hasResolution()) {
            return if (storeAccount(result)) GoogleDriveConnectResult.Connected else GoogleDriveConnectResult.Failed
        }
        val intent = result.pendingIntent ?: return GoogleDriveConnectResult.Failed
        return GoogleDriveConnectResult.NeedsResolution(intent)
    }

    suspend fun finishConnect(intent: Intent?): Boolean {
        val result = auth.resultFromIntent(intent) ?: return false
        return storeAccount(result)
    }

    private suspend fun storeAccount(result: AuthorizationResult): Boolean {
        if (result.hasResolution()) return false
        val token = result.accessToken ?: return false
        val email = auth.emailFor(token) ?: return false
        backupPreferences.googleDriveAccount.set(email)
        return true
    }

    /**
     * Creates a fresh backup of the library and uploads it to the app's private Google Drive folder.
     */
    suspend fun uploadCurrentBackup() {
        val account = requireAccount()
        val token = auth.authorizeSilently(account) ?: throw GoogleDriveAuthRequiredException()

        val file = createBackup()
        try {
            client.upload(token, file)
            markSynced()
        } finally {
            file.delete()
        }
    }

    /**
     * Uploads an existing backup file when automatic upload is enabled. Used after automatic and manual backups;
     * returns `false` when Drive isn't connected or needs user interaction, in which case the local backup is still
     * valid.
     */
    suspend fun maybeUploadBackup(uri: Uri): Boolean {
        if (!backupPreferences.googleDriveAutoUpload.get()) return false
        return uploadBackup(uri)
    }

    private suspend fun uploadBackup(uri: Uri): Boolean {
        if (!isConnected) return false
        val token = auth.authorizeSilently(backupPreferences.googleDriveAccount.get()) ?: return false

        val file = copyToCache(uri)
        try {
            client.upload(token, file)
            markSynced()
            return true
        } finally {
            file.delete()
        }
    }

    /**
     * Downloads the latest cloud backup to the cache directory so the normal restore screen can handle it.
     */
    suspend fun downloadLatestBackup(): Uri? {
        val account = requireAccount()
        val token = auth.authorizeSilently(account) ?: throw GoogleDriveAuthRequiredException()

        val remote = client.findBackupFile(token) ?: return null
        val file = File(driveCacheDir(), RESTORE_FILE_NAME)
        if (file.exists()) file.delete()

        return try {
            client.download(token, remote, file)
            file.toUri()
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }

    suspend fun disconnect() {
        val account = backupPreferences.googleDriveAccount.get()
        if (account.isNotBlank()) {
            runCatching { auth.revoke(account) }
                .onFailure { logcat(LogPriority.WARN, it) { "Couldn't revoke Google Drive access" } }
        }
        backupPreferences.googleDriveAccount.set("")
        backupPreferences.lastGoogleDriveSyncTimestamp.set(0L)
    }

    private fun requireAccount(): String {
        val account = backupPreferences.googleDriveAccount.get()
        if (account.isBlank()) throw GoogleDriveAuthRequiredException()
        return account
    }

    private suspend fun createBackup(): File = withContext(Dispatchers.IO) {
        val file = File.createTempFile("komori_drive_", ".tachibk", driveCacheDir())
        backupCreatorFactory.create(isAutoBackup = false).backup(file.toUri(), BackupOptions())
        file
    }

    private suspend fun copyToCache(uri: Uri): File = withContext(Dispatchers.IO) {
        val file = File.createTempFile("komori_upload_", ".tachibk", driveCacheDir())
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IOException("Couldn't open $uri")
            file
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }

    private fun driveCacheDir(): File {
        return File(context.cacheDir, "google_drive").apply { mkdirs() }
    }

    private fun markSynced() {
        backupPreferences.lastGoogleDriveSyncTimestamp.set(Clock.System.now().toEpochMilliseconds())
    }

    companion object {
        private const val RESTORE_FILE_NAME = "restore.tachibk"
    }
}

sealed interface GoogleDriveConnectResult {
    data object Connected : GoogleDriveConnectResult
    data class NeedsResolution(val pendingIntent: PendingIntent) : GoogleDriveConnectResult
    data object Failed : GoogleDriveConnectResult
}

class GoogleDriveAuthRequiredException : IOException("Google Drive access needs user approval")
