# Privacy Policy — SMS Forwarder App

**Last updated:** December 24, 2026

SMS Forwarder App is an Android application that forwards incoming SMS messages — and, optionally and off by default, messaging-app notifications from supported apps such as Google Messages — to phone numbers you configure. The app is free to use and shows banner ads provided by Google AdMob. This policy explains what data the app accesses and how it is handled.

## Summary

- **Your messages, rules, and forwarding log stay on your device.** The developer does not collect, receive, sell, or share your SMS content, notification content, forwarding rules, forwarding log, or recipient numbers.
- **Ads:** The app uses Google AdMob to show banner ads. AdMob may collect device identifiers (including the Advertising ID), approximate location derived from IP address, ad interactions, and diagnostic data to deliver and measure ads and prevent fraud. In regions where consent is required, the app asks for your choices through Google's User Messaging Platform (UMP) before ads are requested.
- **No accounts, no analytics, no crash reporting, no cloud sync.**

## Message Data and Forwarding

- The app's core function works with **SMS**. Messages sent through RCS, iMessage, WhatsApp, or other internet-based messaging services are not delivered to the app through Android's SMS APIs.
- Incoming SMS content is delivered to the app by Android in the `SMS_RECEIVED` broadcast and is used on your device solely to determine whether it matches a forwarding rule you created.
- Messages matching an enabled rule are forwarded as SMS through your mobile carrier's SMS service to the phone numbers you specified in the rule. Forwarded copies are always sent as SMS.
- **Optional notification-based forwarding (off by default):** If you explicitly enable "Forward messaging notifications (RCS)" in Settings and grant Notification access in Android system settings, the app reads notifications posted by supported messaging apps (`com.google.android.apps.messaging`, `com.samsung.android.messaging`, `com.android.messaging`, `com.android.mms`). This lets the app apply your rules to message content that arrives through a notification rather than an SMS broadcast (for example, RCS chats in Google Messages) and forward matching copies as SMS. Notifications from other apps are ignored. This feature is best-effort: it only sees what the messaging app chooses to show in its notification, and senders may appear as contact names instead of phone numbers.
- Rule configurations (names, recipient phone numbers, sender/content filters, exclusions, match types, and enabled state) are stored locally in a database on your device.
- A short deduplication fingerprint (sender digits, message length, and a numeric hash of the message text — not the text itself) is kept briefly on device so the same message is not forwarded twice through both the SMS and notification paths.
- If you enable notification access, the app also records a recent notification fingerprint (app package, sender, message length and hash, timestamp) for up to 24 hours to avoid re-forwarding the same notification.
- The app does not send message content, notification content, rule data, forwarding log entries, or recipient numbers to the developer or to any ad network.

## Advertising (Google AdMob)

The app displays banner ads on the main Rules screen and Forwarding Log screen using the Google Mobile Ads SDK (AdMob). Ads are not shown in Settings, in rule editing dialogs, or during message forwarding, and the forwarding logic does not use any ad data.

The Google Mobile Ads SDK may automatically collect and share the following data with Google for advertising, analytics, and fraud-prevention purposes, as described in Google's own privacy policies:

- **Device identifiers**, including the Android Advertising ID and app set ID, and IP address
- **Approximate location**, inferred from your IP address (not GPS)
- **Ad interactions**, such as ad impressions and clicks
- **Diagnostic and performance information** about the ad SDK

This data is transmitted over an encrypted connection to Google. The developer does not receive or store it. Google's handling of this data is governed by Google's Privacy Policy (https://policies.google.com/privacy) and How Google uses information from sites or apps that use its services (https://policies.google.com/technologies/partner-sites). You can reset or delete your Advertising ID and opt out of personalized ads in your device's Google settings.

**Consent:** In regions where consent is required (for example the EEA, UK, Switzerland, and US states with applicable privacy laws), the app uses Google's User Messaging Platform (UMP) to request and store your consent choices, and ads are requested only as permitted by those choices. Where UMP reports that privacy options are required, Settings shows an **Ad privacy settings** entry that lets you review or change your choices at any time.

## Forwarding Log Stored on Your Device

- The app keeps a local **Forwarding Log** (visible from the top bar on the Rules screen) so you can confirm which messages were forwarded. Each entry stores the message sender, a short message preview (up to 200 characters), the matched rule name, recipient phone numbers, the forwarding time, the source (SMS or notification), and whether the send attempt succeeded or failed.
- Only the latest **200** log entries are kept. Old entries are automatically removed, and you can clear the entire log at any time from the log screen.
- The forwarding log is stored only in the app's private on-device database. It is never uploaded or shared with the ad SDK, and it is removed when you clear the log, clear the app's storage, or uninstall the app.

## Permissions Explained

- **RECEIVE_SMS:** Receive incoming SMS messages, including their sender and content, for rule matching. (The app does not read your SMS inbox or message history, so it does not request `READ_SMS`.)
- **SEND_SMS:** Forward matching messages as SMS to the phone numbers you configure.
- **RECEIVE_BOOT_COMPLETED:** Restart the optional background monitoring service after device reboot.
- **FOREGROUND_SERVICE / FOREGROUND_SERVICE_SPECIAL_USE:** Keep the optional SMS monitoring service running reliably.
- **POST_NOTIFICATIONS:** Show the foreground service notification and forwarding status notifications (Android 13+).
- **REQUEST_IGNORE_BATTERY_OPTIMIZATIONS:** Allow you to exempt the app from battery optimization for reliable background forwarding.
- **INTERNET / ACCESS_NETWORK_STATE:** Used to request and display ads through Google AdMob. SMS forwarding and rule matching work offline and never send message data over the network.
- **AD_ID and related advertising-services permissions:** Used by the Google Mobile Ads SDK for ad delivery, frequency capping, measurement, and fraud prevention, subject to your consent choices and device settings.
- **Notification access (special access, granted in Android settings, not a runtime permission):** Optional and used only when you enable "Forward messaging notifications (RCS)". With your permission, the app reads the content of notifications from the supported messaging apps listed above for rule matching. The app never reads notifications from other apps. You can revoke notification access at any time in system settings, and the feature turns off automatically when access is revoked.

The SMS, notification, boot, foreground-service, and battery permissions are used solely for the stated forwarding functionality.

## Your Choices and Responsibilities

- Forwarding rules are entirely user-configured and can be disabled or deleted at any time.
- Optional notification-based forwarding is off by default and can be turned off at any time; notification access can be revoked in system settings.
- The local forwarding log can be cleared at any time.
- Where required, you can review or change your ad consent choices in the app's Settings (**Ad privacy settings**). You can also reset or delete your Advertising ID and manage ad personalization in your device's Google settings.
- You are responsible for ensuring you have the legal right to forward messages, respecting the privacy and confidentiality of message senders and recipients, and complying with applicable laws and regulations.
- To remove all locally stored data, clear the app's storage or uninstall the app.

## Changes to This Policy

We may update this policy from time to time. Changes will be posted on the public policy page with an updated "Last updated" date, and the in-app Terms of Use & Privacy Policy is updated with the app.

## Contact

For questions about this policy, please open an issue in this repository: https://github.com/primeaddict/SMSForwarderApp/issues.
