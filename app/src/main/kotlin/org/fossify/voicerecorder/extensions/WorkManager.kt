package org.fossify.voicerecorder.extensions

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import org.fossify.voicerecorder.workers.DriveUploadWorker

fun Context.scheduleGoogleDriveUpload(filePath: String, fileName: String) {
    // Check if auto-backup is enabled
    if (!config.googleDriveAutoBackup) {
        return
    }

    // Build constraints
    val constraintsBuilder = Constraints.Builder()
        .setRequiredNetworkType(
            if (config.googleDriveBackupOnWifiOnly) {
                NetworkType.UNMETERED // WiFi only
            } else {
                NetworkType.CONNECTED // Any network
            }
        )

    // Create the upload work request
    val uploadWorkRequest = OneTimeWorkRequestBuilder<DriveUploadWorker>()
        .setInputData(
            workDataOf(
                DriveUploadWorker.KEY_FILE_PATH to filePath,
                DriveUploadWorker.KEY_FILE_NAME to fileName
            )
        )
        .setConstraints(constraintsBuilder.build())
        .build()

    // Enqueue the work
    WorkManager.getInstance(this).enqueue(uploadWorkRequest)
}
