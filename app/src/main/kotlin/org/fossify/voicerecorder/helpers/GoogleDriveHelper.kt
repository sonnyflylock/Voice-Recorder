package org.fossify.voicerecorder.helpers

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.net.Uri
import java.io.FileInputStream

class GoogleDriveHelper(private val context: Context) {

    companion object {
        const val REQUEST_SIGN_IN = 1001
        private const val VOICE_RECORDER_FOLDER_NAME = "Voice Recordings"
    }

    private var driveService: Drive? = null
    private var voiceRecorderFolderId: String? = null

    fun getSignInClient(): GoogleSignInClient {
        val signInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()
        return GoogleSignIn.getClient(context, signInOptions)
    }

    fun getSignInIntent(): Intent {
        return getSignInClient().signInIntent
    }

    fun isSignedIn(): Boolean {
        return GoogleSignIn.getLastSignedInAccount(context) != null
    }

    fun getSignedInAccount(): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }

    fun signOut(callback: () -> Unit) {
        getSignInClient().signOut().addOnCompleteListener {
            driveService = null
            voiceRecorderFolderId = null
            callback()
        }
    }

    suspend fun initializeDriveService(account: GoogleSignInAccount): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val credential = GoogleAccountCredential.usingOAuth2(
                    context,
                    setOf(DriveScopes.DRIVE_FILE)
                )
                credential.selectedAccount = account.account

                driveService = Drive.Builder(
                    NetHttpTransport(),
                    GsonFactory.getDefaultInstance(),
                    credential
                )
                    .setApplicationName("Voice Recorder")
                    .build()

                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    suspend fun uploadRecording(filePath: String, fileName: String, onProgress: (Int) -> Unit = {}): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val drive = driveService ?: run {
                    val account = getSignedInAccount()
                    if (account != null) {
                        initializeDriveService(account)
                        driveService
                    } else {
                        null
                    }
                } ?: return@withContext false

                // Get or create Voice Recordings folder
                val folderId = getOrCreateVoiceRecorderFolder(drive)

                // Check if file already exists
                if (fileExistsInDrive(drive, folderId, fileName)) {
                    onProgress(100)
                    return@withContext true // Skip upload, file already exists
                }

                // Create file metadata
                val fileMetadata = File().apply {
                    name = fileName
                    parents = listOf(folderId)
                }

                // Upload file - handle content URI
                val uri = Uri.parse(filePath)
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: return@withContext false

                // Get file size
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                val fileSize = cursor?.use {
                    val sizeIndex = it.getColumnIndex(android.provider.OpenableColumns.SIZE)
                    it.moveToFirst()
                    it.getLong(sizeIndex)
                } ?: -1L

                val mediaContent = com.google.api.client.http.InputStreamContent(
                    getMimeType(fileName),
                    inputStream
                ).apply {
                    length = fileSize
                }

                onProgress(50)

                drive.files().create(fileMetadata, mediaContent)
                    .setFields("id, name")
                    .execute()

                inputStream.close()
                onProgress(100)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    private fun getOrCreateVoiceRecorderFolder(drive: Drive): String {
        // Check if we already have the folder ID cached
        voiceRecorderFolderId?.let { return it }

        // Search for existing folder
        val query = "mimeType='application/vnd.google-apps.folder' and name='$VOICE_RECORDER_FOLDER_NAME' and trashed=false"
        val result = drive.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id, name)")
            .execute()

        val folderId = if (result.files.isNullOrEmpty()) {
            // Create new folder
            val folderMetadata = File().apply {
                name = VOICE_RECORDER_FOLDER_NAME
                mimeType = "application/vnd.google-apps.folder"
            }
            val folder = drive.files().create(folderMetadata)
                .setFields("id")
                .execute()
            folder.id
        } else {
            result.files[0].id
        }

        voiceRecorderFolderId = folderId
        return folderId
    }

    private fun fileExistsInDrive(drive: Drive, folderId: String, fileName: String): Boolean {
        return try {
            val query = "'$folderId' in parents and name='$fileName' and trashed=false"
            val result = drive.files().list()
                .setQ(query)
                .setSpaces("drive")
                .setFields("files(id, name)")
                .execute()

            !result.files.isNullOrEmpty()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun getMimeType(fileName: String): String {
        return when {
            fileName.endsWith(".m4a") -> "audio/mp4"
            fileName.endsWith(".mp3") -> "audio/mpeg"
            fileName.endsWith(".wav") -> "audio/wav"
            fileName.endsWith(".ogg") -> "audio/ogg"
            else -> "audio/*"
        }
    }

    suspend fun uploadMultipleRecordings(
        recordings: List<Pair<String, String>>, // List of (filePath, fileName)
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> }
    ): Int {
        var successCount = 0
        recordings.forEachIndexed { index, (filePath, fileName) ->
            if (uploadRecording(filePath, fileName)) {
                successCount++
            }
            onProgress(index + 1, recordings.size)
        }
        return successCount
    }
}
