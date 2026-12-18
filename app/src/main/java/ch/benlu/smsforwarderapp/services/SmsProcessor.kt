package ch.benlu.smsforwarderapp.services

import android.content.Context
import ch.benlu.smsforwarderapp.R
import ch.benlu.smsforwarderapp.data.model.FilterLogic
import ch.benlu.smsforwarderapp.data.model.ForwardingMode
import ch.benlu.smsforwarderapp.data.model.Rule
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
 * Processes incoming SMS messages and evaluates them against active forwarding rules.
 * Only SMS forwarding is supported after simplification.
 */
@Singleton
class SmsProcessor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ruleRepository: RuleRepository,
    private val smsForwarderService: SmsForwarderService,
    private val notificationHelper: ForwardingNotificationHelper
) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    /**
     * Process an incoming SMS message.
     * Evaluates the message against all enabled rules and forwards if matches.
     */
    suspend fun processSms(sender: String, body: String, timestamp: Long) {
        Timber.d("Processing SMS from $sender")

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
                forwardMessage(rule, sender, body, timestamp)
            }
        }
    }

    /**
     * Evaluates if an SMS matches a rule's criteria.
     */
    private fun evaluateRule(rule: Rule, sender: String, body: String): Boolean {
        // If filterAllMessages is true, always match
        if (rule.filterAllMessages) {
            return true
        }

        val senderMatches = rule.filterBySender?.let { pattern ->
            matchesSender(sender, pattern)
        } ?: true  // If no sender filter, consider it a match

        val contentMatches = rule.filterByContent?.let { keywords ->
            matchesContent(body, keywords)
        } ?: true  // If no content filter, consider it a match

        // Apply filter logic
        return when (rule.filterLogic) {
            FilterLogic.AND -> senderMatches && contentMatches
            FilterLogic.OR -> senderMatches || contentMatches
        }
    }

    /**
     * Checks if sender matches the pattern.
     * Supports exact match or contains logic.
     */
    private fun matchesSender(sender: String, pattern: String): Boolean {
        return sender.contains(pattern, ignoreCase = true) ||
                sender.replace(Regex("[^0-9+]"), "") == pattern.replace(Regex("[^0-9+]"), "")
    }

    /**
     * Checks if message body contains any of the keywords.
     * Keywords are separated by commas.
     */
    private fun matchesContent(body: String, keywords: String): Boolean {
        val keywordList = keywords.split(",").map { it.trim() }.filter { it.isNotBlank() }
        return keywordList.any { keyword ->
            body.contains(keyword, ignoreCase = true)
        }
    }

    /**
     * Forwards the message according to the rule's forwarding mode.
     * Only SMS mode is supported now.
     */
    private suspend fun forwardMessage(
        rule: Rule,
        sender: String,
        body: String,
        timestamp: Long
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
     * Builds the forwarded message with original sender info.
     */
    private fun buildForwardMessage(sender: String, body: String, timestamp: Long): String {
        val appName = context.getString(R.string.app_name)
        return buildString {
            appendLine(context.getString(R.string.forward_message_header))
            appendLine(context.getString(R.string.forward_message_from, sender))
            appendLine(context.getString(R.string.forward_message_time, dateFormat.format(Date(timestamp))))
            appendLine()
            appendLine(body)
            appendLine()
            appendLine("---")
            appendLine(context.getString(R.string.forward_message_footer, appName))
        }
    }
}
