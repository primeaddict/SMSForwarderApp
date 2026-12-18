# Play Console App Content Declarations

Copy-ready answers for Play Console → **Policy → App content**. These match the permissions and behavior of version 1.0.0 (versionCode 1, targetSdk 36).

## 1. SMS and Call Log permissions declaration

**Permissions requested in manifest:** `RECEIVE_SMS`, `SEND_SMS` (`READ_SMS` is intentionally not requested).
**Use case to select in the declaration form:** **Device automation**

Rationale: the app lets users define their own rules/triggers (sender number and/or message content conditions) to automate the repetitive action of forwarding matching SMS messages to phone numbers they choose. Google Play lists "Device automation — apps that enable the user to automate repetitive actions across multiple areas of the OS, based on one or more conditions (triggers) set by the user" as an eligible exception use case with `RECEIVE_SMS` and `SEND_SMS`.

**Description to paste (≤ 500 characters suggested; trim if the field is shorter):**

```
SMS Forwarder App's core, user-facing functionality is rule-based SMS forwarding. Users create rules with their own triggers (sender number, message content, or forward-all) and recipient phone numbers. RECEIVE_SMS is used only to receive the SMS_RECEIVED broadcast and evaluate those rules; SEND_SMS is used only to forward matching messages to the user's configured numbers via the carrier. All processing is on-device, with no INTERNET permission, no servers, and no sharing. No alternative API exists for forwarding SMS.
```

**Alternate longer explanation (if the form allows more text):**

```
Core functionality: The app automatically forwards incoming SMS messages to phone numbers the user configures, based on rules the user creates. Without RECEIVE_SMS and SEND_SMS the app cannot function.

Why each permission is necessary:
- RECEIVE_SMS: Receives incoming SMS content delivered by Android in the SMS_RECEIVED broadcast so the app can test it against the user's rules (sender, content, or all messages). The app does not request READ_SMS and never reads the SMS inbox or message history.
- SEND_SMS: Sends a forwarding SMS copy, via SmsManager and the user's mobile carrier, to the recipient phone number(s) the user entered.

User control and disclosure: Rules are created, edited, disabled, and deleted by the user. Before saving the first rule the app displays a permission rationale explaining that SMS permissions are required to receive and forward messages, then requests the runtime permissions. The in-app Terms & Privacy notice and the Play listing prominently state that the app forwards SMS only.

Privacy: The app has no INTERNET permission, no servers, no accounts, no analytics, and no ads. SMS content is processed locally only for rule matching and is not stored or shared. Forwarding is a user-directed SMS action sent through the user's carrier to the user's chosen numbers.

No alternative: There is no alternative API that can receive SMS broadcasts and send SMS messages for user-defined forwarding rules.
```

**Reviewer instructions (App access / notes):**

```
No login or account is required; all features are available on first launch after accepting the in-app terms. To test:
1. Accept the terms and privacy policy.
2. Grant SMS permissions (RECEIVE_SMS, SEND_SMS) and notification permission when prompted while creating a rule.
3. Tap +, enter a recipient phone number, leave "Forward all messages" on, and save.
4. Send a real SMS (not an RCS chat) to the device's SIM number, or use a second device / adb to send an SMS. In Google Messages, RCS chats are not SMS; long-press the send button and choose "Send as SMS".
5. The message is forwarded via the carrier and a "SMS Forwarded" notification is posted. A forwarding/status log is available in logcat (debug builds) and in the notification shade.
```

**Policy note:** SMS forwarding is reviewed under the SMS/Call Log policy exception list. If the declaration is rejected, options are: (a) resubmit with additional detail under Device automation, (b) implement the planned `ROLE_SMS` default-SMS-handler mode and declare as Default SMS handler, or (c) distribute the signed APK directly via GitHub Releases. Do not add `READ_SMS` back; it is not needed.

## 2. Foreground Service permissions declaration

**Permission in manifest:** `FOREGROUND_SERVICE_SPECIAL_USE`; service type `specialUse`; subtype property `SMS monitoring and forwarding`.

**App content → Foreground service permissions → Special use:** select the app(s) using `specialUse` and paste:

```
SMS Forwarder App uses a specialUse foreground service only when the user explicitly enables the optional "Keep app running" switch in Settings. The service's purpose is to keep the user's SMS forwarding rules responsive in the background and to display a persistent "SMS forwarding active" status notification so the user knows forwarding is running and can stop it at any time. The service does not access the camera, microphone, location, or any other foreground service type; it performs no network activity (the app has no INTERNET permission). None of the standard foreground service types apply to ongoing SMS monitoring, so specialUse is required on Android 14+.
```

**Declaration checklist:**
- The service is started only from `SettingsViewModel.setBackgroundServiceEnabled(true)` when the user toggles "Keep app running".
- `SmsMonitoringService` calls `startForeground()` immediately with a persistent notification on channel `sms_monitoring_channel`.
- Toggling the switch off calls `stopService()`; Android 13+ permission `POST_NOTIFICATIONS` is checked before starting.
- No network, location, camera, microphone, or media usage.

## 3. Battery optimization exemption declaration

**Permission in manifest:** `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`.
**Requested via:** `Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (system dialog, user must confirm) only after the user taps the **Battery Optimization** row in the app's Settings screen.

**Explanation to paste:**

```
The app's core function is to forward incoming SMS messages promptly according to user-defined rules. This permission is requested only when the user taps the "Battery Optimization" item in the app's in-app Settings screen, which opens the system confirmation dialog (ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS). The user may decline and still use the app. The exemption is needed because Android's Doze and app-standby battery optimizations can delay or suppress background processing of incoming SMS broadcasts, causing forwarding to fail or arrive late — the core functionality the user installed the app for. The in-app Settings screen explains that "Restricted" battery status may affect background forwarding and the permission is not used for any other purpose. If this declaration is not approved, the fallback is to remove the permission from the manifest and deep-link to the general system battery optimization settings list instead.
```

## 4. Other App content answers (v1.0.0)

| Section | Answer |
|---|---|
| Privacy policy | `https://primeaddict.github.io/SMSForwarderApp/privacy.html` |
| App access | All functionality is available without login or special access. Include the reviewer instructions above. |
| Ads | No ads |
| Content rating questionnaire | Category: Utility / Productivity (Tools). No violence, sexuality, profanity, drugs, gambling, weapons, or simulated gambling. No user-generated content or social features. No user location sharing. IARC rating expected: Everyone / PEGI 3 / USK 0. |
| Target audience and content | Age 18 and over (recommended: the app can forward sensitive messages and is intended for adult personal/device-automation use; not designed for children). Not enrolled in Families. |
| Government apps | No |
| Financial features | None (no financial products, lending, banking, payments, or financial info access) |
| Health | No health features or health apps |
| News app | No |
| Data safety | No data collected, no data shared (see `data-safety.md`) |
| Photo and video permissions / location permissions | Not applicable (not requested) |
| VPN service | Not applicable |
| Developer verification / payments | Complete as prompted by Play Console |

## 5. Content rating questionnaire quick answers

- Violence (realistic/fantasy/sexual/blood): No
- Sexuality / nudity: No
- Profanity: No
- Controlled substances (drugs, alcohol, tobacco): No
- Gambling (real or simulated): No
- Miscellaneous (e.g., crude humor, discrimination, guns): No
- User-to-user communication / sharing of location / user-generated content / social features: No (the app sends SMS only to phone numbers the user enters; there is no social feed or public communication)
- Digital purchases: No
- Is the app a utility/tool? Yes (rating category: Utility)
