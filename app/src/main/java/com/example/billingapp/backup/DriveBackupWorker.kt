package com.example.billingapp.backup

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.FileContent
import com.google.api.client.json.gson.GsonFactory
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import java.io.File
import java.util.concurrent.TimeUnit

object DriveAuthHelper {
    const val DB_NAME = "billing_database.db"

    fun createDriveService(context: Context, accountName: String): Drive {
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf(DriveScopes.DRIVE_APPDATA)
        ).apply {
            selectedAccountName = accountName
        }

        return Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("BillingInvoiceApp")
            .build()
    }

    fun scheduleDailyBackup(context: Context, accountName: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<DriveBackupWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setInputData(
                androidx.work.workDataOf("account_name" to accountName)
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "DailyDriveBackup",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

class DriveBackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val accountName = inputData.getString("account_name") ?: return Result.failure()
        return try {
            val dbFile = applicationContext.getDatabasePath(DriveAuthHelper.DB_NAME)
            if (!dbFile.exists()) return Result.success()

            val drive = DriveAuthHelper.createDriveService(applicationContext, accountName)
            val metadata = com.google.api.services.drive.model.File().apply {
                name = "billing_backup.db"
                parents = listOf("appDataFolder")
            }
            val content = FileContent("application/octet-stream", dbFile)

            drive.files().create(metadata, content)
                .setFields("id")
                .execute()

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
