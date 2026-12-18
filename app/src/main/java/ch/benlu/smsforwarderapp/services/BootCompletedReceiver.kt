package ch.benlu.smsforwarderapp.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ch.benlu.smsforwarderapp.data.preferences.AppPreferences
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

/**
 * Receives BOOT_COMPLETED broadcast to restart the foreground monitoring service
 * if the user had it enabled before the device was rebooted.
 */
@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject
    lateinit var appPreferences: AppPreferences

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        Timber.d("Device boot completed - checking background service preference")

        if (appPreferences.isBackgroundServiceEnabled()) {
            Timber.d("Background service was enabled - restarting SmsMonitoringService")
            SmsMonitoringService.startService(context)
        }
    }
}
