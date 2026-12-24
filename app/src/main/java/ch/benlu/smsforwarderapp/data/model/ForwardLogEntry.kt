package ch.benlu.smsforwarderapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local forwarding history entry shown in the in-app Forwarding Log.
 *
 * Only the latest entries are kept (see MAX_LOG_ENTRIES in ForwardLogRepository) and the
 * message body is stored only as a short preview. Log data is never uploaded; network
 * access is used only by the ad SDK for banner ads.
 */
@Entity(tableName = "forward_log")
data class ForwardLogEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** When the app attempted the forwarding (millis since epoch) */
    val forwardedAt: Long = System.currentTimeMillis(),

    /** Original message timestamp (millis since epoch) */
    val messageTimestamp: Long = 0,

    val sender: String,

    /** Short preview of the forwarded message body (local display only) */
    val messagePreview: String,

    val ruleName: String,

    val recipients: List<String>,

    val source: MessageSource = MessageSource.SMS,

    val success: Boolean,

    val errorMessage: String? = null
)
