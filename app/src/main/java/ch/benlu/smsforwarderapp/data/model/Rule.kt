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

    /** Optional: Filter by sender phone number/name (comma-separated; semantics depend on filterBySenderMatchType) */
    val filterBySender: String? = null,

    /** Optional: Filter by message content keywords/phrases (comma-separated; semantics depend on filterByContentMatchType) */
    val filterByContent: String? = null,

    /** How filterBySender values are matched */
    val filterBySenderMatchType: SenderMatchType = SenderMatchType.CONTAINS,

    /** How filterByContent values are matched (case-insensitive by default) */
    val filterByContentMatchType: ContentMatchType = ContentMatchType.CONTAINS,

    /** Optional: Never forward messages containing any of these comma-separated keywords */
    val excludeContent: String? = null,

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

/**
 * How the sender filter value is matched against the message sender.
 * Values are comma-separated; matching is case-insensitive.
 */
enum class SenderMatchType {
    /** Sender contains the value (or its digits), e.g. "+919876543210" matches "+91 98765 43210" */
    CONTAINS,

    /** Sender equals the value, or the phone numbers match after normalizing digits */
    EXACT,

    /** Sender starts with the value (or its digits) */
    STARTS_WITH,

    /** Sender ends with the value (or its digits) */
    ENDS_WITH,

    /** Value is a regular expression; tested against the sender and its digits */
    REGEX
}

/**
 * How the content filter values are matched against the message body.
 * Values are comma-separated (or one regular expression for [REGEX]).
 * Matching is case-insensitive so "otp" matches "OTP".
 */
enum class ContentMatchType {
    /** Body contains the keyword or phrase anywhere */
    CONTAINS,

    /** Entire message equals the keyword/phrase (trimmed, whitespace normalized) */
    EXACT_MESSAGE,

    /** Keyword appears as a whole word, e.g. "OTP" in "Your OTP is 123456" */
    WHOLE_WORD,

    /** Message starts with the keyword or phrase */
    STARTS_WITH,

    /** Message ends with the keyword or phrase */
    ENDS_WITH,

    /** Value is a regular expression (case-insensitive) tested against the message body */
    REGEX
}
