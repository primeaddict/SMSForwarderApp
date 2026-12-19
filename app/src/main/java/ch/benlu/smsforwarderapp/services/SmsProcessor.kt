package ch.benlu.smsforwarderapp.services

import android.content.Context
import ch.benlu.smsforwarderapp.R
import ch.benlu.smsforwarderapp.data.model.ForwardLogEntry
import ch.benlu.smsforwarderapp.data.model.MessageSource
import ch.benlu.smsforwarderapp.data.model.Rule
import ch.benlu.smsforwarderapp.data.model.RuleMatcher
import ch.benlu.smsforwarderapp.data.repository.ForwardLogRepository
import ch.benlu.smsforwarderapp.data.repository.RuleRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Processes incoming SMS messages (and optional notification-derived messages) and
 * evaluates them against active forwarding rules.
 * Forward copies are always sent as SMS.
 */
@Singleton
class SmsProcessor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ruleRepository: RuleRepository,
    private val forwardLogRepository: ForwardLogRepository,
    private val smsForwarderService: SmsForwarderService,
    private val notificationHelper: ForwardingNotificationHelper
) {

    // SimpleDateFormat is not thread-safe, so create one per format call.
    private fun formatTime(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))

    /**
     * Process an incoming message.
     * Evaluates the message against all enabled rules and forwards if it matches.
     */
    suspend fun processSms(
        sender: String,
        body: String,
        timestamp: Long,
        source: MessageSource = MessageSource.SMS
    ) {
        Timber.d("Processing $source message")

        // Get all enabled rules
        val rules = ruleRepository.getEnabledRules().first()

        if (rules.isEmpty()) {
            Timber.d("No active rules, skipping")
            return
        }

        // Evaluate each rule
        rules.forEach { rule ->
            if (evaluateRule(rule, sender, body)) {
                Timber.d("Rule '${rule.name}' matched, forwarding...")
                forwardMessage(rule, sender, body, timestamp, source)
            }
        }
    }

    /**
     * Evaluates if a message matches a rule's criteria (case-insensitive matching,
     * configurable sender/content match types, optional content exclusions).
     */
    private fun evaluateRule(rule: Rule, sender: String, body: String): Boolean =
        RuleMatcher.matches(rule, sender, body)

    /**
     * Forwards the message according to the rule's forwarding mode.
     * Only SMS mode is supported now.
     */
    private suspend fun forwardMessage(
        rule: Rule,
        sender: String,
        body: String,
        timestamp: Long,
        source: MessageSource
    ) {
        val message = buildForwardMessage(sender, body, timestamp)
        val errors = mutableListOf<String>()

        // Only SMS mode is supported
        rule.recipients.forEach { recipient ->
            val result = smsForwarderService.sendSms(
                to = recipient,
                message = message
            )
            if (result is SmsForwarderService.SendResult.Error) {
                errors.add(result.message)
            }
        }

        recordForwardLog(rule, sender, body, timestamp, source, errors)

        val modeName = context.getString(R.string.mode_sms)

        if (errors.isEmpty()) {
            notificationHelper.notifySuccess(
                sender = sender,
                ruleName = rule.name,
                recipientCount = rule.recipients.size,
                mode = modeName
            )
        } else {
            notificationHelper.notifyError(
                sender = sender,
                ruleName = rule.name,
                errorMessage = errors.joinToString("; ")
            )
        }
    }

    /**
     * Saves a bounded local history entry for each forwarding attempt. This runs after
     * the SMS send calls, so it does not delay forwarding.
     */
    private suspend fun recordForwardLog(
        rule: Rule,
        sender: String,
        body: String,
        timestamp: Long,
        source: MessageSource,
        errors: List<String>
    ) {
        try {
            forwardLogRepository.add(
                ForwardLogEntry(
                    messageTimestamp = timestamp,
                    sender = sender,
                    messagePreview = buildMessagePreview(body),
                    ruleName = rule.name,
                    recipients = rule.recipients,
                    source = source,
                    success = errors.isEmpty(),
                    errorMessage = errors.takeIf { it.isNotEmpty() }?.joinToString("; ")
                )
            )
        } catch (e: Exception) {
            // Logging must never break forwarding.
            Timber.e(e, "Failed to record forwarding history entry")
        }
    }

    private fun buildMessagePreview(body: String): String {
        val normalized = body.trim().replace(Regex("\\s+"), " ")
        return if (normalized.length <= MAX_LOG_PREVIEW_CHARS) {
            normalized
        } else {
            normalized.take(MAX_LOG_PREVIEW_CHARS - 1) + "…"
        }
    }

    /**
     * Builds the forwarded message with original sender info.
     */
    private fun buildForwardMessage(sender: String, body: String, timestamp: Long): String {
        val appName = context.getString(R.string.app_name)
        return buildString {
            appendLine(context.getString(R.string.forward_message_header))
            appendLine(context.getString(R.string.forward_message_from, sender))
            appendLine(context.getString(R.string.forward_message_time, formatTime(timestamp)))
            appendLine()
            appendLine(body)
            appendLine()
            appendLine("---")
            appendLine(context.getString(R.string.forward_message_footer, appName))
        }
    }

    companion object {
        private const val MAX_LOG_PREVIEW_CHARS = 200
    }
}
