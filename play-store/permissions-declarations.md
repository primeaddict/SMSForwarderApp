# Play Console App Content Declarations

Copy-ready answers for Play Console → **Policy → App content**. These match the permissions and behavior of version 1.0.0 (versionCode 1, targetSdk 36).

## 1. SMS and Call Log permissions declaration

**Permissions requested in manifest:** `RECEIVE_SMS`, `SEND_SMS` (`READ_SMS` is intentionally not requested).
**Use case to select in the declaration form:** **Device automation**

Rationale: the app lets users define their own rules/triggers (sender number and/or message content conditions) to automate the repetitive action of forwarding matching SMS messages to phone numbers they choose. Google Play lists "Device automation — apps that enable the user to automate repetitive actions across multiple areas of the OS, based on one or more conditions (triggers) set by the user" as an eligible exception use case with `RECEIVE_SMS` and `SEND_SMS`.

**Description to paste (≤ 500 characters suggested; trim if the field is shorter):**

```
SMS Forwarder App's core, user-facing functionality is rule-based SMS forwarding. Users create rules with their own triggers (sender number, message content, or forward-all) and recipient phone numbers. RECEIVE_SMS is used only to receive the SMS_RECEIVED broadcast and evaluate those rules; SEND_SMS is used only to forward matching messages to the user's configured numbers via the carrier. Message processing is entirely on-device; no message content or rules are sent to the developer or ad networks. INTERNET permission is used only for Google AdMob banner ads. No alternative API exists for forwarding SMS.
```

**Alternate longer explanation (if the form allows more text):**

```
Core functionality: The app automatically forwards incoming SMS messages to phone numbers the user configures, based on rules the user creates. Without RECEIVE_SMS and SEND_SMS the app cannot function.

Why each permission is necessary:
- RECEIVE_SMS: Receives incoming SMS content delivered by Android in the SMS_RECEIVED broadcast so the app can test it against the user's rules (sender, content, or all messages). The app does not request READ_SMS and never reads the SMS inbox or message history.
- SEND_SMS: Sends a forwarding SMS copy, via SmsManager and the user's mobile carrier, to the recipient phone number(s) the user entered.

User control and disclosure: Rules are created, edited, disabled, and deleted by the user. Before saving the first rule the app displays a permission rationale explaining that SMS permissions are required to receive and forward messages, then requests the runtime permissions. The in-app Terms & Privacy notice and the Play listing explain how forwarding works, including that copies are always sent as SMS and that optional notification-based RCS forwarding is off by default.

Privacy: The app has no servers, no accounts, and no analytics. Message content is processed locally only for rule matching and is never sent to the developer or ad networks. Rules and the latest 200 forwarding-log entries (sender, short preview, rule name, recipients, time, source, status) are stored only in the app's private local database; the log is user-visible and clearable at any time. Forwarding is a user-directed SMS action sent through the user's carrier to the user's chosen numbers. The app is free and shows Google AdMob banner ads (with Google UMP consent where required); Internet access and the Advertising ID are used only for ads, and ads are never shown in rule editing or during forwarding.

No alternative: There is no alternative API that can receive SMS broadcasts and send SMS messages for user-defined forwarding rules.
```

**Reviewer instructions (App access / notes):**

```
No login or account is required; all features are available on first launch after accepting the in-app terms. To test:
1. Accept the terms and privacy policy.
2. Grant SMS permissions (RECEIVE_SMS, SEND_SMS) and notification permission when prompted while creating a rule.
3. Tap +, enter a recipient phone number, leave "Forward all messages" on, and save.
4. Send a real SMS (not an RCS chat) to the device's SIM number, or use a second device / adb to send an SMS. In Google Messages, RCS chats are not SMS; long-press the send button and choose "Send as SMS".
5. The message is forwarded via the carrier immediately when the SMS broadcast arrives, and a "SMS Forwarded" notification is posted. The in-app Forwarding Log (history icon in the top bar on the Rules screen) shows the entry with sender, rule, recipients, source (SMS or RCS/notification), and Sent/Failed status.
6. Optional filter check: edit the rule, turn off "Forward all messages", enter a content filter such as "otp" and choose a match type (Contains, Exact message, Whole word, Starts with, Ends with, or Regex). Send an SMS containing "Your OTP is 123456" — matching is case-insensitive, so "otp" matches "OTP". An optional "Never forward if contains" field excludes messages containing listed words.
7. Optional notification-based RCS forwarding (off by default): in Settings, enable "Forward messaging notifications (RCS)" and grant Notification access in Android system settings. Notifications from supported messaging apps (Google Messages, Samsung Messages, AOSP Messaging/MMS) are then read and matching messages are forwarded as SMS. This is best-effort and ignores all other apps' notifications.
```

**Policy note:** SMS forwarding is reviewed under the SMS/Call Log policy exception list. If the declaration is rejected, options are: (a) resubmit with additional detail under Device automation, (b) implement the planned `ROLE_SMS` default-SMS-handler mode and declare as Default SMS handler, or (c) distribute the signed APK directly via GitHub Releases. Do not add `READ_SMS` back; it is not needed.

## 2. Foreground Service permissions declaration

**Permission in manifest:** `FOREGROUND_SERVICE_SPECIAL_USE`; service type `specialUse`; subtype property `SMS monitoring and forwarding`.

**App content → Foreground service permissions → Special use:** select the app(s) using `specialUse` and paste:

```
SMS Forwarder App uses a specialUse foreground service only when the user explicitly enables the optional "Keep app running" switch in Settings. The service's purpose is to keep the user's SMS forwarding rules responsive in the background and to display a persistent "SMS forwarding active" status notification so the user knows forwarding is running and can stop it at any time. The service does not access the camera, microphone, location, or any other foreground service type; the service itself performs no network activity (the app's INTERNET permission is used only for banner ads displayed in the foreground UI). None of the standard foreground service types apply to ongoing SMS monitoring, so specialUse is required on Android 14+.
```

**Declaration checklist:**
- The service is started only from `SettingsViewModel.setBackgroundServiceEnabled(true)` when the user toggles "Keep app running".
- `SmsMonitoringService` calls `startForeground()` immediately with a persistent notification on channel `sms_monitoring_channel`.
- Toggling the switch off calls `stopService()`; Android 13+ permission `POST_NOTIFICATIONS` is checked before starting.
- The foreground service itself uses no network, location, camera, microphone, or media; the app's `INTERNET` permission is used only for AdMob banner ads in the UI.

## 3. Battery optimization exemption declaration

**Permission in manifest:** `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`.
**Requested via:** `Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (system dialog, user must confirm) only after the user taps the **Battery Optimization** row in the app's Settings screen.

**Explanation to paste:**

```
The app's core function is to forward incoming SMS messages promptly according to user-defined rules. This permission is requested only when the user taps the "Battery Optimization" item in the app's in-app Settings screen, or taps "Open Settings" on the in-app reliability banner, which opens the system confirmation dialog (ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS). The user may decline and still use the app. The exemption is needed because Android's Doze and app-standby battery optimizations can delay or suppress background processing of incoming messages and forwards, causing forwarding to arrive late — the core functionality the user installed the app for. (Matching SMS messages are now processed immediately in the SMS_RECEIVED broadcast receiver, which is allowed during Doze; the exemption and optional "Keep app running" service further reduce delays caused by device-specific battery management.) The in-app Settings screen explains that "Restricted" battery status may affect background forwarding and the permission is not used for any other purpose. If this declaration is not approved, the fallback is to remove the permission from the manifest and deep-link to the general system battery optimization settings list instead.
```

## 4. Notification access (special access — disclosure only)

**API:** `NotificationListenerService` with `BIND_NOTIFICATION_LISTENER_SERVICE` permission on the service; the app never requests notification access automatically. User grants it in Android system settings (Settings → Notifications → Device & app notifications / Notification access).

**Behavior:**
- Off by default. No notifications are read until the user enables "Forward messaging notifications (RCS)" in the app's Settings and grants Notification access in system settings.
- When enabled and granted, the listener only processes notifications whose package is one of: `com.google.android.apps.messaging` (Google Messages), `com.samsung.android.messaging`, `com.android.messaging`, `com.android.mms`. All other notifications are ignored.
- Notification content is used only on-device for rule matching and is forwarded as SMS. It is never sent to the developer or shared with the ad SDK.
- Notification fingerprints (package, sender digits, length and hash of text, timestamp) are stored locally up to 24 hours to avoid duplicate forwards; message text is not stored in the fingerprint.
- If notification access is revoked in system settings, the app automatically turns the feature off the next time it resumes/checks access.
- Reviewer steps to verify: Settings → enable "Forward messaging notifications (RCS)" → the app opens system Notification access settings → allow SMS Forwarder App → return to the app (toggle shows on / "Allowed"). Send a message from a supported messaging app (e.g., an RCS message in Google Messages on a device where the sender is not delivered as an SMS broadcast) and confirm the forwarding SMS is sent and appears in the Forwarding Log with source "RCS / notification". Disable the toggle to stop all notification reading.

**Privacy policy and listing disclosure:** Covered in `PRIVACY.md`, `docs/privacy.html`, `play-store/listing.md`, `play-store/data-safety.md`, and the in-app Settings note and disclaimer.

## 5. Other App content answers (v1.0.0)

| Section | Answer |
|---|---|
| Privacy policy | `https://primeaddict.github.io/SMSForwarderApp/privacy.html` |
| App access | All functionality is available without login or special access. Include the reviewer instructions above. |
| Ads | **Yes** — banner ads via Google AdMob on the Rules and Forwarding Log screens; Google UMP consent form where required; Settings → Ad privacy settings to change choices |
| Content rating questionnaire | Category: Utility / Productivity (Tools). No violence, sexuality, profanity, drugs, gambling, weapons, or simulated gambling. No user-generated content or social features. No user location sharing. IARC rating expected: Everyone / PEGI 3 / USK 0. |
| Target audience and content | Age 18 and over (recommended: the app can forward sensitive messages and is intended for adult personal/device-automation use; not designed for children). Not enrolled in Families. |
| Government apps | No |
| Financial features | None (no financial products, lending, banking, payments, or financial info access) |
| Health | No health features or health apps |
| News app | No |
| Data safety | Data collected and shared by Google AdMob (device/other IDs, approximate location, app activity, diagnostics); no message content collected (see `data-safety.md`) |
| Photo and video permissions / location permissions | Not applicable (not requested) |
| VPN service | Not applicable |
| Developer verification / payments | Complete as prompted by Play Console |

## 6. Content rating questionnaire quick answers

- Violence (realistic/fantasy/sexual/blood): No
- Sexuality / nudity: No
- Profanity: No
- Controlled substances (drugs, alcohol, tobacco): No
- Gambling (real or simulated): No
- Miscellaneous (e.g., crude humor, discrimination, guns): No
- User-to-user communication / sharing of location / user-generated content / social features: No (the app sends SMS only to phone numbers the user enters; there is no social feed or public communication)
- Digital purchases: No
- Is the app a utility/tool? Yes (rating category: Utility)
