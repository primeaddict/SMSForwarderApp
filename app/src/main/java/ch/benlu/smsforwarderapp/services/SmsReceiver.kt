package ch.benlu.smsforwarderapp.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import ch.benlu.smsforwarderapp.data.model.MessageSource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * BroadcastReceiver for incoming SMS messages.
 *
 * Processes matched messages directly (via goAsync) while the SMS_RECEIVED broadcast is
 * still being delivered. SMS broadcasts are allowed through Doze, so forwarding happens
 * immediately even when the phone is idle. WorkManager is only used as a fallback if
 * direct processing throws, because regular (non-expedited) WorkManager jobs can be
 * deferred until the device becomes active.
 */
@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var recentMessageTracker: RecentMessageTracker

    @Inject
    lateinit var smsProcessor: SmsProcessor

    private data class IncomingSms(
        val sender: String,
        val body: String,
        val timestamp: Long
    )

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

        val pendingMessages = mutableListOf<IncomingSms>()

        messages.forEach { smsMessage ->
            val sender = smsMessage.originatingAddress ?: "Unknown"
            val body = smsMessage.messageBody ?: ""
            val timestamp = smsMessage.timestampMillis

            // Claim synchronously so the optional notification listener cannot also
            // forward the messaging app's notification for this same SMS.
            if (!recentMessageTracker.claimMessage(
                    sender = sender,
                    body = body,
                    source = MessageSource.SMS
                )
            ) {
                Timber.d("Skipping SMS already handled from a messaging notification")
                return@forEach
            }

            pendingMessages.add(IncomingSms(sender, body, timestamp))
        }

        if (pendingMessages.isEmpty()) {
            return
        }

        // Use goAsync() so processing can outlive onReceive() without being tied to
        // WorkManager scheduling. Broadcast receivers get a short (but sufficient) window
        // to finish quick work such as saving a message and calling SmsManager.
        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        scope.launch {
            try {
                pendingMessages.forEach { message ->
                    try {
                        Timber.d("Processing SMS from ${message.sender} immediately")
                        smsProcessor.processSms(
                            sender = message.sender,
                            body = message.body,
                            timestamp = message.timestamp,
                            source = MessageSource.SMS
                        )
                    } catch (e: Exception) {
                        Timber.e(e, "Direct SMS processing failed, scheduling fallback work")
                        SmsProcessWorker.enqueue(
                            context = context.applicationContext,
                            sender = message.sender,
                            body = message.body,
                            timestamp = message.timestamp,
                            source = MessageSource.SMS
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
