package ch.benlu.smsforwarderapp.services

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for forwarding SMS messages to other phone numbers.
 */
@Singleton
class SmsForwarderService @Inject constructor(
    @ApplicationContext private val context: Context
) {

    sealed class SendResult {
        object Success : SendResult()
        data class Error(val message: String) : SendResult()
    }

    /**
     * Sends an SMS message to the specified phone number.
     * If message is longer than 160 characters, it will be split into multiple parts.
     */
    suspend fun sendSms(
        to: String,
        message: String
    ): SendResult {
        try {
            Timber.d("Sending SMS to $to")

            @Suppress("DEPRECATION")
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                SmsManager.getDefault()
            }

            // Check if message needs to be split into multiple parts
            if (message.length > 160) {
                val parts = smsManager.divideMessage(message)
                Timber.d("Message split into ${parts.size} parts")
                smsManager.sendMultipartTextMessage(
                    to,
                    null,
                    parts,
                    null,
                    null
                )
            } else {
                smsManager.sendTextMessage(
                    to,
                    null,
                    message,
                    null,
                    null
                )
            }

            Timber.d("SMS sent successfully to $to")
            return SendResult.Success

        } catch (e: Exception) {
            Timber.e(e, "Failed to send SMS")
            val errorMessage = when {
                e.message?.contains("invalid", ignoreCase = true) == true ->
                    "Invalid phone number: $to"
                e.message?.contains("network", ignoreCase = true) == true ->
                    "Network error. Check your connection."
                else -> "Failed to send SMS: ${e.message}"
            }
            return SendResult.Error(errorMessage)
        }
    }
}
