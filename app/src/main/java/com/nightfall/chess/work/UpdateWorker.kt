package com.nightfall.chess.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nightfall.chess.NightfallApp
import java.util.concurrent.TimeUnit

/**
 * Periodic WorkManager task polling GitHub Releases & update.json only when network connectivity exists.
 * Never touches chess engine or offline gameplay state.
 */
class UpdateWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? NightfallApp ?: return Result.failure()
        val settings = app.container.updateRepository.currentSettingsSnapshot()
        if (!settings.backgroundUpdateChecksEnabled) return Result.success()

        val outcome = app.container.updateRepository.checkForUpdates(forceManual = false)
        return if (outcome.uiState.status == com.nightfall.chess.core.update.UpdateStatus.FAILED) {
            Result.retry()
        } else {
            Result.success()
        }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "nightfall_periodic_update_check"

        fun schedule(context: Context, enabled: Boolean, intervalHours: Int = 12) {
            val wm = WorkManager.getInstance(context.applicationContext)
            if (!enabled) {
                wm.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }
            val safeHours = intervalHours.coerceIn(6, 72).toLong()
            val constraints =
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            val req =
                PeriodicWorkRequestBuilder<UpdateWorker>(safeHours, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                    .build()
            wm.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                req,
            )
        }
    }
}
