package com.example.update

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.CatalogRepository
import java.util.concurrent.TimeUnit

class CatalogAlertWorker(
  appContext: Context,
  params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

  override suspend fun doWork(): Result {
    return try {
      val repo = CatalogRepository(applicationContext)
      val result = repo.fetchCatalogue(forceNetwork = true)
      val loaded = result.getOrNull() ?: return Result.retry()
      CatalogAlerts.checkAndNotify(applicationContext, repo, loaded.catalog.products)
      Result.success()
    } catch (_: Exception) {
      Result.retry()
    }
  }

  companion object {
    private const val UNIQUE_NAME = "gb_catalog_alerts"

    fun schedule(context: Context) {
      val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()
      // Minimum periodic interval is 15 minutes (WorkManager limit). This gives near-real-time
      // alerts without FCM. For truly instant "publish -> notification" push, FCM/server is needed.
      val req = PeriodicWorkRequestBuilder<CatalogAlertWorker>(15, TimeUnit.MINUTES)
        .setConstraints(constraints)
        .build()
      WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
        UNIQUE_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        req,
      )

      // Also enqueue an immediate one-time check so a fresh install/update starts watching soon.
      val now = OneTimeWorkRequestBuilder<CatalogAlertWorker>()
        .setConstraints(constraints)
        .build()
      WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
        UNIQUE_NAME + "_now",
        ExistingWorkPolicy.REPLACE,
        now,
      )
    }
  }
}
