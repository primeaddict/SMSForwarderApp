package ch.benlu.smsforwarderapp.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * Helper object for managing SMS permissions.
 */
object PermissionsHelper {

    /**
     * Required SMS permissions for the app to function.
     *
     * Incoming SMS content is delivered directly in the SMS_RECEIVED broadcast intent,
     * so READ_SMS is not needed.
     */
    val REQUIRED_SMS_PERMISSIONS = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.SEND_SMS
    )

    /**
     * Checks if all required SMS permissions are granted.
     */
    fun hasAllSmsPermissions(context: Context): Boolean {
        return REQUIRED_SMS_PERMISSIONS.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Gets list of permissions that are not yet granted.
     */
    fun getMissingPermissions(context: Context): List<String> {
        return REQUIRED_SMS_PERMISSIONS.filter { permission ->
            ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * User-friendly explanation for why we need SMS permissions.
     */
    const val PERMISSION_RATIONALE = "SMS Forwarder needs the following permissions to work:\n\n• RECEIVE_SMS: To receive incoming SMS messages\n• SEND_SMS: To forward messages via SMS\n\nYour messages are matched and forwarded according to your rules and are never sent to the developer. The app shows banner ads through Google AdMob, which may collect device and ad-interaction data as described in the privacy policy."
}
