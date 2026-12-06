package ua.lumieretech.app.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.SyncOutcome
import java.util.concurrent.TimeUnit

class OrderSyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as LumiereApp
        return when (app.orderRepository.syncPending()) {
            SyncOutcome.DONE -> {
                app.orderRepository.refreshFromServer()
                Result.success()
            }
            SyncOutcome.RETRY -> Result.retry()
        }
    }
}

object SyncScheduler {
    private const val WORK_NAME = "order-sync"

    fun enqueue(context: Context) {
        val request = OneTimeWorkRequestBuilder<OrderSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }
}