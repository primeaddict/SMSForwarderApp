package ch.benlu.smsforwarderapp.services

import android.app.Notification
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import ch.benlu.smsforwarderapp.data.model.MessageSource
import ch.benlu.smsforwarderapp.data.preferences.AppPreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Optional, off-by-default listener that relays message notifications from supported
 * messaging apps (for example RCS chats in Google Messages) into the normal forwarding
 * pipeline.
 *
 * Android does not expose RCS message content to third-party apps through SMS APIs, so
 * this service reads the notification content the messaging app posts and forwards
 * matching messages as SMS via [SmsProcessWorker].
 *
 * It is only active when the user explicitly enables the setting in the app and grants
 * notification access in system settings. Only packages in [SUPPORTED_PACKAGES] are read.
 */
@AndroidEntryPoint
class NotificationForwardingService : NotificationListenerService() {

    @Inject
    lateinit var appPreferences: AppPreferences

    @Inject
    lateinit var recentMessageTracker: RecentMessageTracker

    @Inject
    lateinit var smsProcessor: SmsProcessor

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (!appPreferences.isRcsNotificationForwardingEnabled()) return
        if (sbn.packageName !in SUPPORTED_PACKAGES) return
        if (sbn.isOngoing) return

        val notification = sbn.notification ?: return
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val messages = extractMessages(sbn, notification)
        if (messages.isEmpty()) return

        val now = System.currentTimeMillis()
        messages.forEach { message ->
            if (message.body.isBlank()) return@forEach

            val fingerprint = buildFingerprint(sbn.packageName, message)
            if (!recentMessageTracker.markNotificationProcessed(fingerprint, now)) {
                return@forEach
            }

            if (!recentMessageTracker.claimMessage(
                    sender = message.sender,
                    body = message.body,
                    source = MessageSource.NOTIFICATION,
                    now = now
                )
            ) {
                Timber.d("Skipping ${sbn.packageName} notification already handled as an SMS")
                return@forEach
            }

            val timestamp = message.timestamp.takeIf { it > 0L } ?: sbn.postTime
            Timber.d("Forwarding ${sbn.packageName} notification message")
            // Process immediately instead of waiting on WorkManager scheduling: the
            // listener service is already alive, so this avoids Doze/JobScheduler delays.
            serviceScope.launch {
                try {
                    smsProcessor.processSms(
                        sender = message.sender,
                        body = message.body,
                        timestamp = timestamp,
                        source = MessageSource.NOTIFICATION
                    )
                } catch (e: Exception) {
                    Timber.e(e, "Direct notification processing failed, scheduling fallback work")
                    SmsProcessWorker.enqueue(
                        context = applicationContext,
                        sender = message.sender,
                        body = message.body,
                        timestamp = timestamp,
                        source = MessageSource.NOTIFICATION
                    )
                }
            }
        }
    }

    private data class IncomingNotificationMessage(
        val sender: String,
        val body: String,
        val timestamp: Long
    )

    private fun extractMessages(
        sbn: StatusBarNotification,
        notification: Notification
    ): List<IncomingNotificationMessage> {
        val extras = notification.extras ?: return emptyList()
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()

        @Suppress("DEPRECATION")
        val rawMessages = extras.getParcelableArray(Notification.EXTRA_MESSAGES)

        val result = mutableListOf<IncomingNotificationMessage>()
        if (rawMessages != null) {
            rawMessages.forEach { parcelable ->
                val bundle = parcelable as? Bundle ?: return@forEach
                val body = bundle.getCharSequence("text")?.toString()?.trim().orEmpty()
                if (body.isBlank()) return@forEach

                val legacySender = bundle.getCharSequence("sender")?.toString()?.trim().orEmpty()
                var personName = ""
                var personUri = ""
                var hasPerson = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val person = bundle.getPersonOrNull("sender_person")
                    if (person != null) {
                        hasPerson = true
                        personName = person.name?.toString()?.trim().orEmpty()
                        personUri = person.uri?.toString()?.trim().orEmpty()
                    }
                }
                val personPhone = extractPhoneFromUri(personUri)

                // In Notification.MessagingStyle, a message with no sender is a message sent
                // by the device user; never forward those.
                if (!hasPerson && legacySender.isBlank()) return@forEach

                val sender = buildSender(title, personName, legacySender, personPhone)
                if (sender.isBlank()) return@forEach

                result.add(
                    IncomingNotificationMessage(
                        sender = sender,
                        body = body,
                        timestamp = bundle.getLong("time", 0L)
                    )
                )
            }
        }

        // Fallback for messaging notifications that do not use MessagingStyle extras.
        if (result.isEmpty() && (rawMessages == null || rawMessages.isEmpty())) {
            val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            if (body.isNotBlank() && title.isNotBlank()) {
                result.add(
                    IncomingNotificationMessage(
                        sender = title,
                        body = body,
                        timestamp = 0L
                    )
                )
            }
        }

        return result
    }

    private fun buildSender(
        title: String,
        personName: String,
        legacySender: String,
        phone: String
    ): String {
        val name = personName.ifBlank { legacySender }.ifBlank { title }
        return when {
            phone.isNotBlank() && name.isNotBlank() && !name.contains(phone) -> "$name ($phone)"
            phone.isNotBlank() -> phone
            name.isNotBlank() -> name
            title.isNotBlank() -> title
            else -> ""
        }
    }

    private fun extractPhoneFromUri(uri: String): String {
        if (!uri.startsWith("tel:", ignoreCase = true)) return ""
        return Uri.decode(uri.substring(4)).trim()
    }

    private fun buildFingerprint(packageName: String, message: IncomingNotificationMessage): String {
        val senderDigits = message.sender.replace(Regex("[^0-9]"), "").takeLast(10)
        val bodyKey = message.body.trim().replace(Regex("\\s+"), " ")
        return "$packageName|$senderDigits|${bodyKey.hashCode()}|${bodyKey.length}|${message.timestamp}"
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.P)
    private fun Bundle.getPersonOrNull(key: String): android.app.Person? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelable(key, android.app.Person::class.java)
        } else {
            @Suppress("DEPRECATION")
            (getParcelable(key) as? android.app.Person)
        }

    companion object {
        /**
         * Messaging apps whose notifications may be relayed. Restricting the list avoids
         * reading notifications from unrelated apps.
         */
        val SUPPORTED_PACKAGES = setOf(
            "com.google.android.apps.messaging", // Google Messages (SMS + RCS)
            "com.samsung.android.messaging",      // Samsung Messages
            "com.android.messaging",              // AOSP Messaging
            "com.android.mms"                     // Legacy AOSP MMS
        )
    }
}
