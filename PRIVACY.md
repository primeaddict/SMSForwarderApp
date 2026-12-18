# Privacy Policy — SMS Forwarder App

**Last updated:** December 18, 2026

SMS Forwarder App is an Android application that forwards incoming SMS messages to phone numbers you configure. This policy explains what data the app accesses and how it is handled.

## Data We Collect

**We do not collect, transmit, sell, or share any personal data.** The app has no `INTERNET` permission and cannot send data off your device. There are no analytics, advertising SDKs, telemetry, crash reporting services, or cloud sync features.

## How SMS Data Is Used

- The app only works with SMS. Messages sent through RCS, iMessage, WhatsApp, or other internet-based messaging services are not SMS and are never seen by the app.
- Incoming SMS content is delivered to the app by Android in the `SMS_RECEIVED` broadcast and is used on your device solely to determine whether it matches a forwarding rule you created.
- Messages matching an enabled rule are forwarded as SMS through your mobile carrier's SMS service to the phone numbers you specified in the rule.
- Rule configurations (names, recipient phone numbers, sender/content filters, and enabled state) are stored locally in a database on your device.
- The app does not upload SMS content or rule data to any server.

## Permissions Explained

- **RECEIVE_SMS:** Receive incoming SMS messages, including their sender and content, for rule matching. (The app does not read your SMS inbox or message history, so it does not request `READ_SMS`.)
- **SEND_SMS:** Forward matching SMS messages to the phone numbers you configure.
- **RECEIVE_BOOT_COMPLETED:** Restart the optional background monitoring service after device reboot.
- **FOREGROUND_SERVICE / FOREGROUND_SERVICE_SPECIAL_USE:** Keep the optional SMS monitoring service running reliably.
- **POST_NOTIFICATIONS:** Show the foreground service notification and forwarding status notifications (Android 13+).
- **REQUEST_IGNORE_BATTERY_OPTIMIZATIONS:** Allow you to exempt the app from battery optimization for reliable background forwarding.

These permissions are used solely for the stated SMS forwarding functionality.

## Your Choices and Responsibilities

- Forwarding rules are entirely user-configured and can be disabled or deleted at any time.
- You are responsible for ensuring you have the legal right to forward SMS messages, respecting the privacy and confidentiality of message senders and recipients, and complying with applicable laws and regulations.
- To remove all locally stored data, clear the app's storage or uninstall the app.

## Contact

For questions about this policy, please open an issue in this repository.
