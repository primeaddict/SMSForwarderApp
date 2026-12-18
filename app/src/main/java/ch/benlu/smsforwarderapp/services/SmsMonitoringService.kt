package ch.benlu.smsforwarderapp.services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import ch.benlu.smsforwarderapp.MainActivity
import ch.benlu.smsforwarderapp.R
import timber.log.Timber

/**
 * Optional foreground service for maximum SMS monitoring reliability.
 *
 * When enabled, this service ensures the app stays running in the background with high priority,
 * making SMS reception and forwarding extremely reliable even under aggressive battery optimization.
 *
 * Trade-off: Requires a persistent notification to be shown to the user.
 *
 * This service is OPTIONAL and should only be started if the user explicitly enables
 * "High Reliability Mode" in settings.
 */
class SmsMonitoringService : Service() {

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "sms_monitoring_channel"
        private const val NOTIFICATION_CHANNEL_NAME = "SMS Monitoring"
        private const val NOTIFICATION_ID = 1

        fun startService(context: Context) {
            val intent = Intent(context, SmsMonitoringService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, SmsMonitoringService::class.java)
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        Timber.d("SMS Monitoring Service created")
        createNotificationChannel()

        // Must always call startForeground() after startForegroundService(),
        // otherwise the system throws ForegroundServiceDidNotStartInTimeException.
        startForeground(NOTIFICATION_ID, createNotification())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                Timber.w("POST_NOTIFICATIONS permission not granted, stopping service")
                stopSelf()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("SMS Monitoring Service started")
        // Service just needs to stay running - actual SMS reception is handled by SmsReceiver
        return START_STICKY // Restart service if killed by system
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null // Not a bound service
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("SMS Monitoring Service destroyed")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW // Low importance = no sound/vibration
            ).apply {
                description = "Keeps SMS forwarding active in the background"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        // Intent to open the app when notification is tapped
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_monitoring_title))
            .setContentText(getString(R.string.notification_monitoring_text))
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Use app icon
            .setContentIntent(pendingIntent)
            .setOngoing(true) // User cannot dismiss
            .setPriority(NotificationCompat.PRIORITY_LOW) // Low priority = less intrusive
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }
}
