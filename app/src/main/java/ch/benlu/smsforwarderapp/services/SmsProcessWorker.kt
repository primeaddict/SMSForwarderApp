package ch.benlu.smsforwarderapp.services

import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ch.benlu.smsforwarderapp.data.model.MessageSource
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

/**
 * WorkManager worker for processing incoming SMS messages.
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
        const val KEY_SOURCE = "source"
        const val WORK_NAME = "sms_process_work"

        /**
         * Enqueue one incoming message for rule evaluation and forwarding. Used by both
         * the SMS broadcast receiver and the optional notification listener.
         */
        fun enqueue(
            context: Context,
            sender: String,
            body: String,
            timestamp: Long,
            source: MessageSource = MessageSource.SMS
        ) {
            val inputData = Data.Builder()
                .putString(KEY_SENDER, sender)
                .putString(KEY_BODY, body)
                .putLong(KEY_TIMESTAMP, timestamp)
                .putString(KEY_SOURCE, source.name)
                .build()

            val requestBuilder = OneTimeWorkRequestBuilder<SmsProcessWorker>()
                .setInputData(inputData)

            // Ask WorkManager to run this immediately as an expedited job on Android 12+.
            // Without this, JobScheduler/Doze can delay work while the phone is idle,
            // which makes forwarding appear to happen only when the phone becomes active.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                requestBuilder.setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            }

            WorkManager.getInstance(context).enqueue(requestBuilder.build())
        }
    }

    override suspend fun doWork(): Result {
        return try {
            val sender = inputData.getString(KEY_SENDER) ?: return Result.failure()
            val body = inputData.getString(KEY_BODY) ?: return Result.failure()
            val timestamp = inputData.getLong(KEY_TIMESTAMP, System.currentTimeMillis())
            val source = inputData.getString(KEY_SOURCE)
                ?.let { runCatching { MessageSource.valueOf(it) }.getOrNull() }
                ?: MessageSource.SMS

            Timber.d("WorkManager processing $source message from $sender")

            smsProcessor.processSms(sender, body, timestamp, source)

            Timber.d("Message processing completed successfully")
            Result.success()

        } catch (e: Exception) {
            Timber.e(e, "Error processing message in worker")
            // Retry on failure (WorkManager will handle retry logic)
            Result.retry()
        }
    }
}
