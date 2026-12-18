package ch.benlu.smsforwarderapp.ui.screens.settings

import android.app.Application
import android.os.PowerManager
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

    private fun checkBatteryOptimizationIgnored(): Boolean {
        val powerManager = application.getSystemService(PowerManager::class.java)
        return powerManager.isIgnoringBatteryOptimizations(application.packageName)
    }
}
