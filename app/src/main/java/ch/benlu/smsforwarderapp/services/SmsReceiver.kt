package ch.benlu.smsforwarderapp.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import timber.log.Timber

/**
 * BroadcastReceiver for incoming SMS messages.
 * Listens for SMS_RECEIVED broadcasts and schedules processing via WorkManager.
 *
 * This receiver is lightweight and immediately delegates to WorkManager for reliable
 * background processing, even when the app is killed or background execution is limited.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        Timber.d("SMS received broadcast")

        // Extract SMS messages from intent
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) {
            Timber.w("No SMS messages in intent")
            return
        }

        // Use goAsync() to allow asynchronous work beyond onReceive() completion
        val pendingResult = goAsync()

        try {
            // Schedule WorkManager job for each SMS message
            // WorkManager handles background execution limits and ensures reliable processing
            messages.forEach { smsMessage ->
                val sender = smsMessage.originatingAddress ?: "Unknown"
                val body = smsMessage.messageBody ?: ""
                val timestamp = smsMessage.timestampMillis

                Timber.d("Scheduling SMS processing from $sender: ${body.take(50)}...")

                // Create work request with SMS data
                val inputData = Data.Builder()
                    .putString(SmsProcessWorker.KEY_SENDER, sender)
                    .putString(SmsProcessWorker.KEY_BODY, body)
                    .putLong(SmsProcessWorker.KEY_TIMESTAMP, timestamp)
                    .build()

                val workRequest = OneTimeWorkRequestBuilder<SmsProcessWorker>()
                    .setInputData(inputData)
                    .build()

                // Enqueue work
                WorkManager.getInstance(context).enqueue(workRequest)

                Timber.d("SMS processing work scheduled for $sender")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error scheduling SMS processing")
        } finally {
            // Signal that the async operation is complete
            pendingResult.finish()
        }
    }
}
