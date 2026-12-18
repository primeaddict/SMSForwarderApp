package ch.benlu.smsforwarderapp.services

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ch.benlu.smsforwarderapp.MainActivity
import ch.benlu.smsforwarderapp.R
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Helper for showing notifications about SMS forwarding results (success/failure).
 */
@Singleton
class ForwardingNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_ID = "sms_forwarding_status"
        private const val CHANNEL_NAME = "Forwarding Status"
        private const val CHANNEL_DESCRIPTION = "Notifications about SMS forwarding results"

        // Use a counter to generate unique notification IDs (starting above the monitoring service ID)
        private val notificationIdCounter = AtomicInteger(100)
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
            }
            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Shows a notification for a successful forwarding.
     */
    fun notifySuccess(sender: String, ruleName: String, recipientCount: Int, mode: String) {
        val title = context.getString(R.string.notification_forward_success_title)
        val text = context.getString(
            R.string.notification_forward_success_text,
            sender,
            recipientCount,
            mode,
            ruleName
        )

        showNotification(
            title = title,
            text = text,
            priority = NotificationCompat.PRIORITY_LOW
        )
    }

    /**
     * Shows a notification for a failed forwarding.
     */
    fun notifyError(sender: String, ruleName: String, errorMessage: String) {
        val title = context.getString(R.string.notification_forward_error_title)
        val text = context.getString(
            R.string.notification_forward_error_text,
            sender,
            ruleName,
            errorMessage
        )

        showNotification(
            title = title,
            text = text,
            priority = NotificationCompat.PRIORITY_HIGH
        )
    }

    private fun showNotification(title: String, text: String, priority: Int) {
        // Check notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                Timber.w("POST_NOTIFICATIONS permission not granted, skipping notification")
                return
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(priority)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            notificationIdCounter.getAndIncrement(),
            notification
        )
    }
}
