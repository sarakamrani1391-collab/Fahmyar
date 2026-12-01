package com.example.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.content.ContentPackLoader
import com.example.data.content.ContentUpdateRepository
import com.example.data.content.UpdateCheckResult
import com.example.data.local.datastore.UserPreferencesDataStore
import com.example.data.local.db.AppDatabase
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class ContentUpdateWorker(
  appContext: Context,
  workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result {
    val db = AppDatabase.getInstance(applicationContext)
    val dao = db.learningDao()
    val prefs = UserPreferencesDataStore(applicationContext)
    val loader = ContentPackLoader(applicationContext)
    val updater = ContentUpdateRepository(applicationContext, loader, dao)

    val url = prefs.contentUpdateUrl.first()
    val currentVersion = dao.getContentVersionOnce()?.versionCode ?: 1

    return when (updater.checkAndApplyUpdate(url, currentVersion)) {
      is UpdateCheckResult.Updated,
      is UpdateCheckResult.AlreadyUpToDate -> Result.success()
      is UpdateCheckResult.Failed -> Result.retry()
    }
  }

  companion object {
    private const val UNIQUE_WORK_NAME = "karagah_content_pack_sync"

    fun schedulePeriodic(context: Context, enabled: Boolean) {
      val workManager = WorkManager.getInstance(context)
      if (!enabled) {
        workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
        return
      }
      val constraints =
        Constraints.Builder()
          .setRequiredNetworkType(NetworkType.UNMETERED)
          .build()

      val request =
        PeriodicWorkRequestBuilder<ContentUpdateWorker>(7, TimeUnit.DAYS)
          .setConstraints(constraints)
          .build()

      workManager.enqueueUniquePeriodicWork(
        UNIQUE_WORK_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        request,
      )
    }
  }
}
