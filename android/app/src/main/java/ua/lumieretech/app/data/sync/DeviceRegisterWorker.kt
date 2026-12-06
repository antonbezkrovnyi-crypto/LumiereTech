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
import java.util.concurrent.TimeUnit

class DeviceRegisterWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as LumiereApp
        return if (app.deviceRegistrar.register()) Result.success() else Result.retry()
    }
}

object DeviceScheduler {
    fun enqueue(context: Context) {
        val request = OneTimeWorkRequestBuilder<DeviceRegisterWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork("device-register", ExistingWorkPolicy.REPLACE, request)
    }
}