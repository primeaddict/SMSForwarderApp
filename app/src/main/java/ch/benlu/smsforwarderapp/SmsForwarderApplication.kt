package ch.benlu.smsforwarderapp

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import ch.benlu.smsforwarderapp.data.preferences.AppPreferences
import ch.benlu.smsforwarderapp.services.SmsMonitoringService
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class SmsForwarderApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var appPreferences: AppPreferences

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging (debug builds only)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.d("Timber initialized - Debug mode")
        }

        // Restart foreground service if it was enabled by the user
        if (appPreferences.isBackgroundServiceEnabled()) {
            Timber.d("Background service enabled - starting SmsMonitoringService")
            SmsMonitoringService.startService(this)
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}