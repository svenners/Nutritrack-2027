package com.nutritrack.app.data

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

object PersistentBackupManager {

    private const val BACKUP_FILENAME = "nutritrack_backup.json"
    private const val BACKUP_DIR_NAME = "NutriTrack"

    /**
     * Persistently saves a mirror backup of the user's data to public device storage (Downloads/NutriTrack).
     * Files saved to public Downloads survive app uninstallation and reinstallation.
     */
    fun savePublicBackup(context: Context, jsonPayload: String): Boolean {
        if (jsonPayload.isBlank()) return false
        var savedSuccessfully = false

        // 1. Save via MediaStore.Downloads (Supported on Android 10+ / API 29+)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collectionUri = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

                // Query for existing backup file created by NutriTrack
                val projection = arrayOf(MediaStore.MediaColumns._ID)
                val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
                val selectionArgs = arrayOf(BACKUP_FILENAME, "%${BACKUP_DIR_NAME}%")

                var targetUri: Uri? = null
                try {
                    resolver.query(collectionUri, projection, selection, selectionArgs, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                            targetUri = ContentUris.withAppendedId(collectionUri, id)
                        }
                    }
                } catch (_: Exception) {}

                // If not found, insert a new entry
                if (targetUri == null) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, BACKUP_FILENAME)
                        put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$BACKUP_DIR_NAME")
                    }
                    targetUri = resolver.insert(collectionUri, values)
                }

                targetUri?.let { dest ->
                    resolver.openOutputStream(dest, "wt")?.use { out ->
                        out.write(jsonPayload.toByteArray(Charsets.UTF_8))
                        out.flush()
                        savedSuccessfully = true
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Direct File writing to Downloads/NutriTrack (fallback / direct access)
        try {
            val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val nutDir = File(publicDownloads, BACKUP_DIR_NAME).apply { mkdirs() }
            val backupFile = File(nutDir, BACKUP_FILENAME)
            backupFile.writeText(jsonPayload)
            savedSuccessfully = true
        } catch (_: Exception) {}

        // 3. App-specific external files dir (survives updates, extra copy)
        try {
            val extDir = context.getExternalFilesDir(null)
            if (extDir != null) {
                File(extDir, BACKUP_FILENAME).writeText(jsonPayload)
            }
        } catch (_: Exception) {}

        return savedSuccessfully
    }

    /**
     * Attempts to find and load a persistent backup from public storage when the internal state is missing
     * (e.g. after a fresh installation or reinstallation).
     */
    fun tryFindPublicBackup(context: Context): String? {
        // 1. Try MediaStore.Downloads
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collectionUri = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val projection = arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DATE_MODIFIED)
                val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
                val selectionArgs = arrayOf(BACKUP_FILENAME)
                val sortOrder = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"

                resolver.query(collectionUri, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                        val fileUri = ContentUris.withAppendedId(collectionUri, id)
                        val text = resolver.openInputStream(fileUri)?.bufferedReader()?.use { it.readText() }
                        if (isValidBackupJson(text)) {
                            return text
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Try direct File paths in Downloads and Documents
        val candidatePaths = listOf(
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "$BACKUP_DIR_NAME/$BACKUP_FILENAME"),
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), BACKUP_FILENAME),
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "$BACKUP_DIR_NAME/$BACKUP_FILENAME"),
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), BACKUP_FILENAME)
        )

        for (candidate in candidatePaths) {
            try {
                if (candidate.exists() && candidate.canRead()) {
                    val content = candidate.readText()
                    if (isValidBackupJson(content)) {
                        return content
                    }
                }
            } catch (_: Exception) {}
        }

        // 3. Try app-specific external files dir
        try {
            val extFile = File(context.getExternalFilesDir(null), BACKUP_FILENAME)
            if (extFile.exists() && extFile.canRead()) {
                val content = extFile.readText()
                if (isValidBackupJson(content)) {
                    return content
                }
            }
        } catch (_: Exception) {}

        return null
    }

    /**
     * Checks if a public backup file is currently present in public Downloads/Documents.
     */
    fun hasPublicBackup(context: Context): Boolean {
        return tryFindPublicBackup(context) != null
    }

    private fun isValidBackupJson(text: String?): Boolean {
        if (text.isNullOrBlank()) return false
        return (text.contains("\"goals\"") || text.contains("\"userProfile\"") || text.contains("\"loggedMeals\"")) &&
            text.contains("{") && text.contains("}")
    }
}
