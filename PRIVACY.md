# Privacy Policy — SMS Forwarder App

**Last updated:** December 18, 2026

SMS Forwarder App is an Android application that forwards incoming SMS messages — and, optionally and off by default, messaging-app notifications from supported apps such as Google Messages — to phone numbers you configure. This policy explains what data the app accesses and how it is handled.

## Data We Collect

**We do not collect, transmit, sell, or share any personal data.** The app has no `INTERNET` permission and cannot send data off your device. There are no analytics, advertising SDKs, telemetry, crash reporting services, or cloud sync features.

## How Message Data Is Used

- The app's core function works with **SMS**. Messages sent through RCS, iMessage, WhatsApp, or other internet-based messaging services are not delivered to the app through Android's SMS APIs.
- Incoming SMS content is delivered to the app by Android in the `SMS_RECEIVED` broadcast and is used on your device solely to determine whether it matches a forwarding rule you created.
- Messages matching an enabled rule are forwarded as SMS through your mobile carrier's SMS service to the phone numbers you specified in the rule. Forwarded copies are always sent as SMS.
- **Optional notification-based forwarding (off by default):** If you explicitly enable "Forward messaging notifications (RCS)" in Settings and grant Notification access in Android system settings, the app reads notifications posted by supported messaging apps (`com.google.android.apps.messaging`, `com.samsung.android.messaging`, `com.android.messaging`, `com.android.mms`). This lets the app apply your rules to message content that arrives through a notification rather than an SMS broadcast (for example, RCS chats in Google Messages) and forward matching copies as SMS. Notifications from other apps are ignored. This feature is best-effort: it only sees what the messaging app chooses to show in its notification, and senders may appear as contact names instead of phone numbers.
- Rule configurations (names, recipient phone numbers, sender/content filters, exclusions, match types, and enabled state) are stored locally in a database on your device.
- A short deduplication fingerprint (sender digits, message length, and a numeric hash of the message text — not the text itself) is kept briefly on device so the same message is not forwarded twice through both the SMS and notification paths.
- If you enable notification access, the app also records a recent notification fingerprint (app package, sender, message length and hash, timestamp) for up to 24 hours to avoid re-forwarding the same notification.
- The app does not upload message content, notification content, or rule data to any server.

## Forwarding Log Stored on Your Device

- The app keeps a local **Forwarding Log** (visible from the top bar on the Rules screen) so you can confirm which messages were forwarded. Each entry stores the message sender, a short message preview (up to 200 characters), the matched rule name, recipient phone numbers, the forwarding time, the source (SMS or notification), and whether the send attempt succeeded or failed.
- Only the latest **200** log entries are kept. Old entries are automatically removed, and you can clear the entire log at any time from the log screen.
- The forwarding log is stored only in the app's private on-device database. It is never uploaded, and it is removed when you clear the log, clear the app's storage, or uninstall the app.

## Permissions Explained

- **RECEIVE_SMS:** Receive incoming SMS messages, including their sender and content, for rule matching. (The app does not read your SMS inbox or message history, so it does not request `READ_SMS`.)
- **SEND_SMS:** Forward matching messages as SMS to the phone numbers you configure.
- **RECEIVE_BOOT_COMPLETED:** Restart the optional background monitoring service after device reboot.
- **FOREGROUND_SERVICE / FOREGROUND_SERVICE_SPECIAL_USE:** Keep the optional SMS monitoring service running reliably.
- **POST_NOTIFICATIONS:** Show the foreground service notification and forwarding status notifications (Android 13+).
- **REQUEST_IGNORE_BATTERY_OPTIMIZATIONS:** Allow you to exempt the app from battery optimization for reliable background forwarding.
- **Notification access (special access, granted in Android settings, not a runtime permission):** Optional and used only when you enable "Forward messaging notifications (RCS)". With your permission, the app reads the content of notifications from the supported messaging apps listed above for rule matching. The app never reads notifications from other apps. You can revoke notification access at any time in system settings, and the feature turns off automatically when access is revoked.

These permissions are used solely for the stated forwarding functionality.

## Your Choices and Responsibilities

- Forwarding rules are entirely user-configured and can be disabled or deleted at any time.
- Optional notification-based forwarding is off by default and can be turned off at any time; notification access can be revoked in system settings.
- The local forwarding log can be cleared at any time.
- You are responsible for ensuring you have the legal right to forward messages, respecting the privacy and confidentiality of message senders and recipients, and complying with applicable laws and regulations.
- To remove all locally stored data, clear the app's storage or uninstall the app.

## Contact

For questions about this policy, please open an issue in this repository.
