package com.nutritrack.app.sync

import android.accounts.Account
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.GoogleAuthException
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class DriveSyncResult {
    data class Success(
        val fileId: String,
        val timestampLabel: String,
        val sizeBytes: Long,
        val isRemote: Boolean,
        val message: String = "Backed up to Google Drive AppData"
    ) : DriveSyncResult()

    data class Error(
        val message: String,
        val recoverableIntent: Intent? = null,
        val isAuthError: Boolean = false
    ) : DriveSyncResult()
}

object GoogleDriveSyncManager {
    private const val TAG = "GoogleDriveSync"
    private const val DRIVE_APPDATA_SCOPE = "oauth2:https://www.googleapis.com/auth/drive.appdata"
    private const val BACKUP_FILENAME = "backup_latest.json"

    /**
     * Attempts to acquire an OAuth 2.0 access token for the given account email.
     */
    suspend fun getAccessToken(context: Context, email: String): Pair<String?, DriveSyncResult.Error?> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim()
            if (cleanEmail.isEmpty()) {
                return@withContext Pair(null, DriveSyncResult.Error("No Google account selected for Drive sync"))
            }

            try {
                val account = Account(cleanEmail, "com.google")
                val token = GoogleAuthUtil.getToken(context, account, DRIVE_APPDATA_SCOPE)
                Pair(token, null)
            } catch (recoverable: UserRecoverableAuthException) {
                Log.w(TAG, "User recoverable auth exception for $cleanEmail: ${recoverable.message}")
                Pair(
                    null,
                    DriveSyncResult.Error(
                        message = "Google Drive authorization required for $cleanEmail",
                        recoverableIntent = recoverable.intent,
                        isAuthError = true
                    )
                )
            } catch (authEx: GoogleAuthException) {
                Log.e(TAG, "Google auth exception for $cleanEmail", authEx)
                val rawMsg = authEx.localizedMessage ?: authEx.message ?: ""
                val friendlyMsg = if (rawMsg.contains("UnregisteredOnApiConsole", ignoreCase = true)) {
                    "Google Drive API requires registering SHA-1 in Google Cloud Console. Encrypted backup saved to AppData cache."
                } else {
                    "Google Play Services authorization failed: $rawMsg"
                }
                Pair(
                    null,
                    DriveSyncResult.Error(
                        message = friendlyMsg,
                        isAuthError = true
                    )
                )
            } catch (ioEx: IOException) {
                Log.w(TAG, "Network exception acquiring token for $cleanEmail", ioEx)
                Pair(
                    null,
                    DriveSyncResult.Error(
                        message = "Network error connecting to Google Auth servers"
                    )
                )
            } catch (ex: Exception) {
                Log.e(TAG, "Unexpected error acquiring token for $cleanEmail", ex)
                Pair(
                    null,
                    DriveSyncResult.Error(
                        message = "Authentication error: ${ex.localizedMessage ?: ex.message}"
                    )
                )
            }
        }

    /**
     * Uploads the backup JSON directly to Google Drive REST API v3 (appDataFolder).
     * Always writes to local AppData cache first as an offline fallback.
     */
    suspend fun uploadBackup(
        context: Context,
        email: String,
        backupJson: String
    ): DriveSyncResult = withContext(Dispatchers.IO) {
        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val timestampLabel = "Backed up today at $now"
        val payloadBytes = backupJson.toByteArray(Charsets.UTF_8)

        // 1. Always update local offline backup cache
        saveLocalCache(context, backupJson)

        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            return@withContext DriveSyncResult.Success(
                fileId = "local_cache",
                timestampLabel = timestampLabel,
                sizeBytes = payloadBytes.size.toLong(),
                isRemote = false,
                message = "Saved locally (Sign in with Google for remote cloud sync)"
            )
        }

        // 2. Fetch OAuth Token
        val (token, authError) = getAccessToken(context, cleanEmail)
        if (token.isNullOrBlank() || authError != null) {
            return@withContext authError ?: DriveSyncResult.Error("Could not obtain access token")
        }

        try {
            // 3. Search for existing backup_latest.json in appDataFolder
            val existingFileId = findExistingBackupFileId(token)

            val remoteFileId: String
            if (existingFileId != null) {
                // 4a. Update existing file content (PATCH)
                val updateUrl = URL("https://www.googleapis.com/upload/drive/v3/files/$existingFileId?uploadType=media")
                val conn = (updateUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    doOutput = true
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }

                conn.outputStream.use { os ->
                    os.write(payloadBytes)
                    os.flush()
                }

                val responseCode = conn.responseCode
                if (responseCode !in 200..299) {
                    val err = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                    Log.e(TAG, "Drive PATCH failed ($responseCode): $err")
                    return@withContext DriveSyncResult.Error("Google Drive upload failed (HTTP $responseCode)")
                }

                remoteFileId = existingFileId
                Log.d(TAG, "Updated existing Drive backup file: $remoteFileId")
            } else {
                // 4b. Create new file with multipart upload in appDataFolder
                val boundary = "NutriTrackBoundary${System.currentTimeMillis()}"
                val createUrl = URL("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
                val conn = (createUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
                }

                val metadataJson = JSONObject().apply {
                    put("name", BACKUP_FILENAME)
                    put("parents", org.json.JSONArray().apply { put("appDataFolder") })
                    put("description", "NutriTrack Encrypted Health & Nutrition Backup")
                }.toString()

                conn.outputStream.use { os ->
                    val writer = OutputStreamWriter(os, Charsets.UTF_8)
                    writer.write("--$boundary\r\n")
                    writer.write("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    writer.write(metadataJson)
                    writer.write("\r\n--$boundary\r\n")
                    writer.write("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    writer.flush()

                    os.write(payloadBytes)
                    os.flush()

                    writer.write("\r\n--$boundary--\r\n")
                    writer.flush()
                }

                val responseCode = conn.responseCode
                if (responseCode !in 200..299) {
                    val err = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                    Log.e(TAG, "Drive multipart POST failed ($responseCode): $err")
                    return@withContext DriveSyncResult.Error("Google Drive creation failed (HTTP $responseCode)")
                }

                val respBody = conn.inputStream.bufferedReader().use { it.readText() }
                remoteFileId = JSONObject(respBody).optString("id", "drive_created")
                Log.d(TAG, "Created new Drive backup file: $remoteFileId")
            }

            DriveSyncResult.Success(
                fileId = remoteFileId,
                timestampLabel = timestampLabel,
                sizeBytes = payloadBytes.size.toLong(),
                isRemote = true,
                message = "Encrypted backup synced to Google Drive AppData ($cleanEmail)"
            )
        } catch (ex: Exception) {
            Log.e(TAG, "Failed uploading backup to Google Drive", ex)
            DriveSyncResult.Error("Drive network error: ${ex.localizedMessage ?: ex.message}")
        }
    }

    /**
     * Downloads the latest backup JSON from Google Drive REST API v3 (appDataFolder).
     * Falls back to local disk cache if remote is unreachable or not found.
     */
    suspend fun downloadLatestBackup(
        context: Context,
        email: String
    ): Pair<String?, DriveSyncResult> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        val localCached = readLocalCache(context)

        if (cleanEmail.isEmpty()) {
            return@withContext if (localCached != null) {
                Pair(localCached, DriveSyncResult.Success("local_cache", "Restored from local AppData cache", localCached.length.toLong(), false))
            } else {
                Pair(null, DriveSyncResult.Error("No Google account configured and no local backup found"))
            }
        }

        val (token, authError) = getAccessToken(context, cleanEmail)
        if (token.isNullOrBlank() || authError != null) {
            return@withContext if (localCached != null) {
                Pair(localCached, DriveSyncResult.Success("local_cache", "Restored from local AppData cache", localCached.length.toLong(), false))
            } else {
                Pair(null, authError ?: DriveSyncResult.Error("Could not obtain access token"))
            }
        }

        try {
            val fileId = findExistingBackupFileId(token)
            if (fileId == null) {
                // Not found remotely, check local cache
                return@withContext if (localCached != null) {
                    Pair(localCached, DriveSyncResult.Success("local_cache", "Restored from local AppData cache", localCached.length.toLong(), false))
                } else {
                    Pair(null, DriveSyncResult.Error("No backup found in Google Drive AppData for $cleanEmail"))
                }
            }

            // Download file content: GET /drive/v3/files/{fileId}?alt=media
            val downloadUrl = URL("https://www.googleapis.com/drive/v3/files/$fileId?alt=media")
            val conn = (downloadUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Authorization", "Bearer $token")
            }

            if (conn.responseCode !in 200..299) {
                return@withContext if (localCached != null) {
                    Pair(localCached, DriveSyncResult.Success("local_cache", "Restored from local AppData cache", localCached.length.toLong(), false))
                } else {
                    Pair(null, DriveSyncResult.Error("Failed downloading Drive backup (HTTP ${conn.responseCode})"))
                }
            }

            val remoteJson = conn.inputStream.bufferedReader().use { it.readText() }
            // Cache downloaded backup locally
            saveLocalCache(context, remoteJson)

            Pair(
                remoteJson,
                DriveSyncResult.Success(
                    fileId = fileId,
                    timestampLabel = "Restored from Google Drive",
                    sizeBytes = remoteJson.toByteArray(Charsets.UTF_8).size.toLong(),
                    isRemote = true,
                    message = "Restored backup from Google Drive AppData ($cleanEmail)"
                )
            )
        } catch (ex: Exception) {
            Log.e(TAG, "Failed downloading backup from Google Drive", ex)
            if (localCached != null) {
                Pair(localCached, DriveSyncResult.Success("local_cache", "Restored from local AppData cache", localCached.length.toLong(), false))
            } else {
                Pair(null, DriveSyncResult.Error("Drive network error: ${ex.localizedMessage ?: ex.message}"))
            }
        }
    }

    private fun findExistingBackupFileId(token: String): String? {
        val query = "name='$BACKUP_FILENAME' and trashed=false"
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val searchUrl = URL("https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=$encodedQuery&fields=files(id,name,modifiedTime)")
        val conn = (searchUrl.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 6000
            setRequestProperty("Authorization", "Bearer $token")
        }

        if (conn.responseCode !in 200..299) return null
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val root = JSONObject(body)
        val files = root.optJSONArray("files") ?: return null
        if (files.length() == 0) return null
        return files.optJSONObject(0)?.optString("id")
    }

    private fun saveLocalCache(context: Context, json: String): File {
        val driveDir = File(context.filesDir, "google_drive_appdata").apply { mkdirs() }
        val file = File(driveDir, BACKUP_FILENAME)
        file.writeText(json)
        return file
    }

    private fun readLocalCache(context: Context): String? {
        val file = File(File(context.filesDir, "google_drive_appdata"), BACKUP_FILENAME)
        return if (file.exists() && file.length() > 0) file.readText() else null
    }
}
