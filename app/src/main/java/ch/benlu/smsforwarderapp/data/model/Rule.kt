package ch.benlu.smsforwarderapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import ch.benlu.smsforwarderapp.data.Converters

/**
 * Represents a forwarding rule for SMS messages.
 * Rules define when and how to forward SMS messages to phone numbers.
 */
@Entity(tableName = "rules")
@TypeConverters(Converters::class)
data class Rule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** User-friendly name for this rule */
    val name: String,

    /** Whether this rule is active */
    val enabled: Boolean = true,

    /** How to forward messages - via SMS */
    val forwardingMode: ForwardingMode,

    /** List of phone numbers to forward messages to */
    val recipients: List<String>,

    /** If true, forward ALL incoming SMS without filtering (default behavior) */
    val filterAllMessages: Boolean = true,

    /** Optional: Filter by sender phone number (can be exact or pattern) */
    val filterBySender: String? = null,

    /** Optional: Filter by message content containing these keywords/phrases */
    val filterByContent: String? = null,

    /** Logic for combining filters (only applies if filterAllMessages = false) */
    val filterLogic: FilterLogic = FilterLogic.AND,

    /** Priority for rule evaluation (lower number = higher priority) */
    val priority: Int = 0,

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Defines how messages should be forwarded
 */
enum class ForwardingMode {
    /** Forward via SMS to other phone numbers */
    SMS

}

/**
 * Logic for combining multiple filter conditions
 */
enum class FilterLogic {
    /** All filter conditions must match */
    AND,

    /** At least one filter condition must match */
    OR
}
