package ch.benlu.smsforwarderapp.data.preferences

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages application-wide preferences
 */
@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * Check if the user has accepted the disclaimer
     */
    fun hasAcceptedDisclaimer(): Boolean {
        return prefs.getBoolean(KEY_DISCLAIMER_ACCEPTED, false)
    }

    /**
     * Mark the disclaimer as accepted
     */
    fun setDisclaimerAccepted(accepted: Boolean) {
        prefs.edit().putBoolean(KEY_DISCLAIMER_ACCEPTED, accepted).apply()
    }

    /**
     * Get the timestamp when disclaimer was first accepted
     */
    fun getDisclaimerAcceptedTimestamp(): Long {
        return prefs.getLong(KEY_DISCLAIMER_TIMESTAMP, 0L)
    }

    /**
     * Set the timestamp when disclaimer was accepted
     */
    fun setDisclaimerAcceptedTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_DISCLAIMER_TIMESTAMP, timestamp).apply()
    }

    fun isBackgroundServiceEnabled(): Boolean {
        return prefs.getBoolean(KEY_BACKGROUND_SERVICE_ENABLED, false)
    }

    fun setBackgroundServiceEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BACKGROUND_SERVICE_ENABLED, enabled).apply()
    }

    /**
     * Whether the optional notification-listener based forwarding of RCS / messaging app
     * notifications is enabled. Off by default.
     */
    fun isRcsNotificationForwardingEnabled(): Boolean {
        return prefs.getBoolean(KEY_RCS_NOTIFICATION_FORWARDING_ENABLED, false)
    }

    fun setRcsNotificationForwardingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_RCS_NOTIFICATION_FORWARDING_ENABLED, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "sms_forwarder_prefs"
        private const val KEY_DISCLAIMER_ACCEPTED = "disclaimer_accepted"
        private const val KEY_DISCLAIMER_TIMESTAMP = "disclaimer_timestamp"
        private const val KEY_BACKGROUND_SERVICE_ENABLED = "background_service_enabled"
        private const val KEY_RCS_NOTIFICATION_FORWARDING_ENABLED = "rcs_notification_forwarding_enabled"
    }
}
