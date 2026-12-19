package ch.benlu.smsforwarderapp.ui.screens.settings

import android.app.Application
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.ViewModel
import ch.benlu.smsforwarderapp.data.preferences.AppPreferences
import ch.benlu.smsforwarderapp.services.SmsMonitoringService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val application: Application,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _isBackgroundServiceEnabled = MutableStateFlow(appPreferences.isBackgroundServiceEnabled())
    val isBackgroundServiceEnabled: StateFlow<Boolean> = _isBackgroundServiceEnabled

    private val _isBatteryOptimizationIgnored = MutableStateFlow(checkBatteryOptimizationIgnored())
    val isBatteryOptimizationIgnored: StateFlow<Boolean> = _isBatteryOptimizationIgnored

    private val _isNotificationAccessGranted = MutableStateFlow(checkNotificationAccessGranted())
    val isNotificationAccessGranted: StateFlow<Boolean> = _isNotificationAccessGranted

    private val _isRcsNotificationForwardingEnabled = MutableStateFlow(
        appPreferences.isRcsNotificationForwardingEnabled() && checkNotificationAccessGranted()
    )
    val isRcsNotificationForwardingEnabled: StateFlow<Boolean> = _isRcsNotificationForwardingEnabled

    // Set when the user turns the toggle on before notification access is granted. If
    // access is granted while the system settings screen was open, we enable it on return.
    private var pendingEnableRcsForwarding = false

    init {
        // If notification access was revoked while the app was closed, keep the saved
        // preference consistent with the actual access state.
        if (appPreferences.isRcsNotificationForwardingEnabled() && !checkNotificationAccessGranted()) {
            appPreferences.setRcsNotificationForwardingEnabled(false)
        }
    }

    fun setBackgroundServiceEnabled(enabled: Boolean) {
        Timber.d("Background service enabled: $enabled")
        appPreferences.setBackgroundServiceEnabled(enabled)
        _isBackgroundServiceEnabled.value = enabled
        if (enabled) {
            SmsMonitoringService.startService(application)
        } else {
            SmsMonitoringService.stopService(application)
        }
    }

    fun refreshBatteryOptimizationStatus() {
        _isBatteryOptimizationIgnored.value = checkBatteryOptimizationIgnored()
    }

    /**
     * Enables or disables optional forwarding of supported messaging-app notifications.
     *
     * Returns true when the preference was changed. Returns false when notification access
     * is not granted yet; the caller should open the system Notification access screen.
     */
    fun setRcsNotificationForwardingEnabled(enabled: Boolean): Boolean {
        if (enabled) {
            if (!checkNotificationAccessGranted()) {
                pendingEnableRcsForwarding = true
                _isNotificationAccessGranted.value = false
                return false
            }
            pendingEnableRcsForwarding = false
            appPreferences.setRcsNotificationForwardingEnabled(true)
            _isRcsNotificationForwardingEnabled.value = true
            return true
        }

        pendingEnableRcsForwarding = false
        appPreferences.setRcsNotificationForwardingEnabled(false)
        _isRcsNotificationForwardingEnabled.value = false
        return true
    }

    fun refreshNotificationAccessStatus() {
        val granted = checkNotificationAccessGranted()
        _isNotificationAccessGranted.value = granted

        if (granted) {
            if (pendingEnableRcsForwarding) {
                pendingEnableRcsForwarding = false
                appPreferences.setRcsNotificationForwardingEnabled(true)
                _isRcsNotificationForwardingEnabled.value = true
            } else {
                _isRcsNotificationForwardingEnabled.value =
                    appPreferences.isRcsNotificationForwardingEnabled()
            }
        } else {
            if (appPreferences.isRcsNotificationForwardingEnabled()) {
                appPreferences.setRcsNotificationForwardingEnabled(false)
            }
            _isRcsNotificationForwardingEnabled.value = false
        }
    }

    private fun checkNotificationAccessGranted(): Boolean {
        return NotificationManagerCompat.getEnabledListenerPackages(application)
            .contains(application.packageName)
    }

    private fun checkBatteryOptimizationIgnored(): Boolean {
        val powerManager = application.getSystemService(PowerManager::class.java)
        return powerManager.isIgnoringBatteryOptimizations(application.packageName)
    }
}
