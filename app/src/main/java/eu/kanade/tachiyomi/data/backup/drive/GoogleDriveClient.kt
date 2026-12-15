package eu.kanade.tachiyomi.data.backup.drive

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.network.NetworkHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException

@Inject
@SingleIn(AppScope::class)
class GoogleDriveClient(
    private val networkHelper: NetworkHelper,
    private val json: Json,
) {

    suspend fun findBackupFile(token: String): DriveFile? = withContext(Dispatchers.IO) {
        findBackupFileBlocking(token)
    }

    suspend fun upload(token: String, file: File): DriveFile = withContext(Dispatchers.IO) {
        val existing = findBackupFileBlocking(token)
        if (existing != null) {
            updateFile(token, existing.id, file)
        } else {
            createFile(token, file)
        }
    }

    suspend fun download(token: String, remoteFile: DriveFile, destination: File) = withContext(Dispatchers.IO) {
        val url = FILES_URL.toHttpUrl().newBuilder()
            .addPathSegment(remoteFile.id)
            .addQueryParameter("alt", "media")
            .build()

        val request = authorizedRequest(url.toString(), token).get().build()
        networkHelper.client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw GoogleDriveException(
                    "Drive download failed (${response.code}): ${response.body.string().take(300)}",
                )
            }
            response.body.byteStream().use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }

    private fun findBackupFileBlocking(token: String): DriveFile? {
        val url = FILES_URL.toHttpUrl().newBuilder()
            .addQueryParameter("spaces", "appDataFolder")
            .addQueryParameter("q", "name = '$BACKUP_FILE_NAME' and trashed = false")
            .addQueryParameter("fields", "files(id,name,modifiedTime)")
            .addQueryParameter("pageSize", "1")
            .addQueryParameter("orderBy", "modifiedTime desc")
            .build()

        val request = authorizedRequest(url.toString(), token).get().build()
        return execute(request) { body ->
            json.decodeFromString(DriveFileList.serializer(), body).files.firstOrNull()
        }
    }

    private fun createFile(token: String, file: File): DriveFile {
        val metadata = json.encodeToString(
            FileMetadata.serializer(),
            FileMetadata(name = BACKUP_FILE_NAME, parents = listOf(APP_DATA_FOLDER)),
        )
        val body = MultipartBody.Builder()
            .setType(MULTIPART_RELATED)
            .addPart(metadata.toRequestBody(JSON_MEDIA_TYPE))
            .addPart(file.asRequestBody(BINARY_MEDIA_TYPE))
            .build()

        val url = "$UPLOAD_FILES_URL?uploadType=multipart&fields=id,name,modifiedTime"
        val request = authorizedRequest(url, token)
            .post(body)
            .build()

        return execute(request) { responseBody ->
            json.decodeFromString(DriveFile.serializer(), responseBody)
        }
    }

    private fun updateFile(token: String, fileId: String, file: File): DriveFile {
        val url = "$UPLOAD_FILES_URL/$fileId?uploadType=media&fields=id,name,modifiedTime"
        val request = authorizedRequest(url, token)
            .patch(file.asRequestBody(BINARY_MEDIA_TYPE))
            .build()

        return execute(request) { responseBody ->
            json.decodeFromString(DriveFile.serializer(), responseBody)
        }
    }

    private fun authorizedRequest(url: String, token: String): Request.Builder {
        return Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
    }

    private fun <T> execute(request: Request, transform: (String) -> T): T {
        networkHelper.client.newCall(request).execute().use { response ->
            val body = response.body.string()
            if (!response.isSuccessful) {
                throw GoogleDriveException("Drive request failed (${response.code}): ${body.take(300)}")
            }
            return transform(body)
        }
    }

    companion object {
        const val BACKUP_FILE_NAME = "komori_backup.tachibk"

        private const val APP_DATA_FOLDER = "appDataFolder"
        private const val FILES_URL = "https://www.googleapis.com/drive/v3/files"
        private const val UPLOAD_FILES_URL = "https://www.googleapis.com/upload/drive/v3/files"

        private val JSON_MEDIA_TYPE = "application/json; charset=UTF-8".toMediaType()
        private val BINARY_MEDIA_TYPE = "application/octet-stream".toMediaType()
        private val MULTIPART_RELATED = "multipart/related".toMediaType()
    }
}

@Serializable
data class DriveFile(
    val id: String,
    val name: String? = null,
    val modifiedTime: String? = null,
)

@Serializable
private data class DriveFileList(
    val files: List<DriveFile> = emptyList(),
)

@Serializable
private data class FileMetadata(
    val name: String,
    val parents: List<String>,
)

class GoogleDriveException(message: String) : IOException(message)
