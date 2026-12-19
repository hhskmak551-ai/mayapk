package com.notein.notes.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.notein.notes.data.local.NoteinDatabase
import com.notein.notes.data.preferences.SettingsRepository
import com.notein.notes.data.repository.NoteinRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class TrashCleanupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = NoteinDatabase.getInstance(applicationContext)
        val settings = SettingsRepository(applicationContext).settingsFlow.first()
        val repo = NoteinRepository(db)
        repo.cleanupOldTrash(settings.trashAutoCleanupDays)
        return Result.success()
    }

    companion object {
        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<TrashCleanupWorker>(1, TimeUnit.DAYS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "notein_trash_cleanup",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
