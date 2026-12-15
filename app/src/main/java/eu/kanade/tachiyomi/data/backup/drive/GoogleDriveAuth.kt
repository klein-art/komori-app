package eu.kanade.tachiyomi.data.backup.drive

import android.accounts.Account
import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.RevokeAccessRequest
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.network.NetworkHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import logcat.LogPriority
import okhttp3.Request
import tachiyomi.core.common.util.system.logcat
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Inject
@SingleIn(AppScope::class)
class GoogleDriveAuth(
    private val context: Context,
    private val networkHelper: NetworkHelper,
    private val json: Json,
) {

    val isAvailable: Boolean
        get() = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) ==
            ConnectionResult.SUCCESS

    /**
     * Asks Google for an access token. The returned result either has a token or a pending intent the caller must
     * launch to let the user pick an account or grant access.
     */
    suspend fun authorize(
        activity: Activity,
        accountEmail: String?,
        forceAccountSelection: Boolean,
    ): AuthorizationResult {
        return Identity.getAuthorizationClient(activity)
            .authorize(buildRequest(accountEmail, forceAccountSelection))
            .awaitResult()
    }

    /**
     * Tries to get an access token without showing any UI. Returns `null` when user interaction is required.
     */
    suspend fun authorizeSilently(accountEmail: String): String? {
        return try {
            val result = Identity.getAuthorizationClient(context)
                .authorize(buildRequest(accountEmail, forceAccountSelection = false))
                .awaitResult()
            result.accessToken?.takeUnless { result.hasResolution() }
        } catch (e: ApiException) {
            logcat(LogPriority.WARN, e) { "Couldn't get a Google Drive token without user interaction" }
            null
        }
    }

    fun resultFromIntent(intent: Intent?): AuthorizationResult? {
        if (intent == null) return null
        return try {
            Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(intent)
        } catch (e: ApiException) {
            logcat(LogPriority.WARN, e) { "Google Drive authorization was cancelled or failed" }
            null
        }
    }

    suspend fun revoke(accountEmail: String) {
        if (accountEmail.isBlank()) return
        val request = RevokeAccessRequest.builder()
            .setAccount(Account(accountEmail, GOOGLE_ACCOUNT_TYPE))
            .setScopes(SCOPES)
            .build()
        Identity.getAuthorizationClient(context).revokeAccess(request).awaitResult()
    }

    suspend fun emailFor(token: String): String? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(USERINFO_URL)
            .header("Authorization", "Bearer $token")
            .build()

        try {
            networkHelper.client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                json.decodeFromString(UserInfo.serializer(), response.body.string())
                    .email
                    ?.takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            logcat(LogPriority.WARN, e) { "Couldn't read the Google account email" }
            null
        }
    }

    private fun buildRequest(accountEmail: String?, forceAccountSelection: Boolean): AuthorizationRequest {
        val builder = AuthorizationRequest.builder()
            .setRequestedScopes(SCOPES)

        accountEmail
            ?.takeIf { it.isNotBlank() }
            ?.let { builder.setAccount(Account(it, GOOGLE_ACCOUNT_TYPE)) }

        if (forceAccountSelection) {
            builder.setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
        }

        return builder.build()
    }

    @Serializable
    private data class UserInfo(
        val email: String? = null,
    )

    companion object {
        // Android OAuth clients are identified by the app's package name and signing certificate, so no client ID
        // or secret is stored in the APK.
        private const val GOOGLE_ACCOUNT_TYPE = "com.google"
        private const val USERINFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo"

        // Hidden folder that only this app can access; it doesn't expose the rest of the user's Drive.
        private val SCOPES = listOf(
            Scope("https://www.googleapis.com/auth/drive.appdata"),
            Scope("https://www.googleapis.com/auth/userinfo.email"),
        )
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { if (continuation.isActive) continuation.resume(it) }
    addOnFailureListener { if (continuation.isActive) continuation.resumeWithException(it) }
    addOnCanceledListener { continuation.cancel() }
}
