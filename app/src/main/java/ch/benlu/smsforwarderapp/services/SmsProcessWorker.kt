package ch.benlu.smsforwarderapp.services

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

/**
 * WorkManager worker for processing SMS messages in the background.
 * This ensures reliable processing even when the app is killed or in background execution limits.
 */
@HiltWorker
class SmsProcessWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val smsProcessor: SmsProcessor
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val KEY_SENDER = "sender"
        const val KEY_BODY = "body"
        const val KEY_TIMESTAMP = "timestamp"
        const val WORK_NAME = "sms_process_work"
    }

    override suspend fun doWork(): Result {
        return try {
            val sender = inputData.getString(KEY_SENDER) ?: return Result.failure()
            val body = inputData.getString(KEY_BODY) ?: return Result.failure()
            val timestamp = inputData.getLong(KEY_TIMESTAMP, System.currentTimeMillis())

            Timber.d("WorkManager processing SMS from $sender")

            smsProcessor.processSms(sender, body, timestamp)

            Timber.d("SMS processing completed successfully")
            Result.success()

        } catch (e: Exception) {
            Timber.e(e, "Error processing SMS in worker")
            // Retry on failure (WorkManager will handle retry logic)
            Result.retry()
        }
    }
}
