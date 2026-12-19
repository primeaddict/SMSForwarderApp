package ch.benlu.smsforwarderapp.services

import android.content.Context
import android.content.SharedPreferences
import ch.benlu.smsforwarderapp.data.model.MessageSource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tracks recently processed messages so that an incoming SMS is forwarded only once even
 * though it can reach the app through two paths: the `SMS_RECEIVED` broadcast and the
 * optional messaging-app notification listener.
 *
 * Only timestamps, normalized sender digits, a body hash and the body length are stored
 * for dedupe; message text is never persisted. Notification fingerprints are stored for
 * the same reason so that updates to an existing messaging notification do not forward
 * older messages again after a service restart.
 */
@Singleton
class RecentMessageTracker @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val lock = Any()

    /**
     * Atomically claims a message for forwarding.
     *
     * Returns false when the same message (same body and, when both are available, the
     * same normalized sender) was already claimed from the other source within the
     * dedupe window. If the notification only exposes a contact name instead of a phone
     * number, a matching body is treated as the same message only within the shorter
     * name-mismatch window.
     */
    fun claimMessage(
        sender: String,
        body: String,
        source: MessageSource,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        val bodyKey = normalizeBody(body)
        if (bodyKey.isBlank()) return true

        val incoming = DedupeEntry(
            seenAt = now,
            source = source,
            senderDigits = normalizeSender(sender),
            bodyHash = bodyKey.hashCode(),
            bodyLength = bodyKey.length
        )

        synchronized(lock) {
            val entries = readEntries()
                .filter { now - it.seenAt <= DEDUPE_WINDOW_MS && it.seenAt - now <= CLOCK_SKEW_MS }
                .toMutableList()

            val duplicate = entries.any { existing ->
                existing.source != incoming.source && isSameMessage(existing, incoming, now)
            }
            if (duplicate) {
                return false
            }

            entries.add(incoming)
            writeEntries(entries.takeLast(MAX_DEDUPE_ENTRIES))
            return true
        }
    }

    /**
     * Atomically checks and records a notification message fingerprint.
     * Returns true the first time this fingerprint is seen within the retention window.
     */
    fun markNotificationProcessed(
        fingerprint: String,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        synchronized(lock) {
            val entries = readNotificationFingerprints()
                .filter { now - it.seenAt <= NOTIFICATION_RETENTION_MS && it.seenAt - now <= CLOCK_SKEW_MS }
                .toMutableList()

            if (entries.any { it.fingerprint == fingerprint }) {
                return false
            }

            entries.add(NotificationFingerprint(fingerprint, now))
            writeNotificationFingerprints(entries.takeLast(MAX_NOTIFICATION_FINGERPRINTS))
            return true
        }
    }

    private fun isSameMessage(
        existing: DedupeEntry,
        incoming: DedupeEntry,
        now: Long
    ): Boolean {
        if (existing.bodyHash != incoming.bodyHash || existing.bodyLength != incoming.bodyLength) {
            return false
        }
        val age = now - existing.seenAt
        if (age > DEDUPE_WINDOW_MS) return false

        if (existing.senderDigits.isNotEmpty() && incoming.senderDigits.isNotEmpty()) {
            return existing.senderDigits == incoming.senderDigits
        }
        return age <= NAME_SENDER_MISMATCH_WINDOW_MS
    }

    private fun normalizeBody(body: String): String =
        body.trim().replace(Regex("\\s+"), " ")

    private fun normalizeSender(sender: String): String =
        sender.replace(Regex("[^0-9]"), "").takeLast(10)

    private data class DedupeEntry(
        val seenAt: Long,
        val source: MessageSource,
        val senderDigits: String,
        val bodyHash: Int,
        val bodyLength: Int
    )

    private data class NotificationFingerprint(
        val fingerprint: String,
        val seenAt: Long
    )

    private fun readEntries(): List<DedupeEntry> {
        val raw = prefs.getString(KEY_RECENT_MESSAGES, null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(';').mapNotNull { part ->
            val fields = part.split('|')
            if (fields.size != 5) return@mapNotNull null
            val seenAt = fields[0].toLongOrNull() ?: return@mapNotNull null
            val source = when (fields[1]) {
                "s" -> MessageSource.SMS
                "n" -> MessageSource.NOTIFICATION
                else -> return@mapNotNull null
            }
            val senderDigits = fields[2]
            val bodyHash = fields[3].toIntOrNull() ?: return@mapNotNull null
            val bodyLength = fields[4].toIntOrNull() ?: return@mapNotNull null
            DedupeEntry(seenAt, source, senderDigits, bodyHash, bodyLength)
        }
    }

    private fun writeEntries(entries: List<DedupeEntry>) {
        val raw = entries.joinToString(";") { entry ->
            val sourceKey = if (entry.source == MessageSource.SMS) "s" else "n"
            "${entry.seenAt}|$sourceKey|${entry.senderDigits}|${entry.bodyHash}|${entry.bodyLength}"
        }
        prefs.edit().putString(KEY_RECENT_MESSAGES, raw).apply()
    }

    private fun readNotificationFingerprints(): List<NotificationFingerprint> {
        val raw = prefs.getString(KEY_NOTIFICATION_FINGERPRINTS, null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split('\n').mapNotNull { line ->
            val separator = line.indexOf('#')
            if (separator <= 0) return@mapNotNull null
            val seenAt = line.substring(0, separator).toLongOrNull() ?: return@mapNotNull null
            val fingerprint = line.substring(separator + 1)
            if (fingerprint.isBlank()) return@mapNotNull null
            NotificationFingerprint(fingerprint, seenAt)
        }
    }

    private fun writeNotificationFingerprints(entries: List<NotificationFingerprint>) {
        val raw = entries.joinToString("\n") { entry ->
            "${entry.seenAt}#${entry.fingerprint}"
        }
        prefs.edit().putString(KEY_NOTIFICATION_FINGERPRINTS, raw).apply()
    }

    companion object {
        private const val PREFS_NAME = "sms_forwarder_dedupe"
        private const val KEY_RECENT_MESSAGES = "recent_messages"
        private const val KEY_NOTIFICATION_FINGERPRINTS = "notification_fingerprints"

        /** How long an SMS and a notification for the same message may be linked. */
        private const val DEDUPE_WINDOW_MS = 2 * 60 * 1000L

        /** Shorter window used when the notification only shows a contact name. */
        private const val NAME_SENDER_MISMATCH_WINDOW_MS = 15 * 1000L

        /** How long a processed notification message is remembered. */
        private const val NOTIFICATION_RETENTION_MS = 24 * 60 * 60 * 1000L

        private const val CLOCK_SKEW_MS = 60 * 1000L
        private const val MAX_DEDUPE_ENTRIES = 20
        private const val MAX_NOTIFICATION_FINGERPRINTS = 128
    }
}
