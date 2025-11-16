package org.fossify.voicerecorder.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import org.fossify.voicerecorder.extensions.config
import org.fossify.voicerecorder.helpers.GoogleDriveHelper

class DriveUploadWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val KEY_FILE_PATH = "file_path"
        const val KEY_FILE_NAME = "file_name"
        const val WORK_NAME = "drive_upload_work"
    }

    override suspend fun doWork(): Result {
        // Check if auto-backup is enabled
        if (!context.config.googleDriveAutoBackup) {
            return Result.success()
        }

        val filePath = inputData.getString(KEY_FILE_PATH) ?: return Result.failure()
        val fileName = inputData.getString(KEY_FILE_NAME) ?: return Result.failure()

        val googleDriveHelper = GoogleDriveHelper(context)

        // Check if user is signed in
        if (!googleDriveHelper.isSignedIn()) {
            return Result.failure()
        }

        // Initialize Drive service
        val account = googleDriveHelper.getSignedInAccount()
        if (account != null) {
            googleDriveHelper.initializeDriveService(account)
        } else {
            return Result.failure()
        }

        // Upload the recording
        val success = googleDriveHelper.uploadRecording(filePath, fileName)

        return if (success) {
            // Mark as uploaded in shared preferences
            markAsUploaded(fileName)
            Result.success()
        } else {
            Result.retry()
        }
    }

    private fun markAsUploaded(fileName: String) {
        val prefs = context.getSharedPreferences("drive_uploads", Context.MODE_PRIVATE)
        prefs.edit().putBoolean(fileName, true).apply()
    }
}
