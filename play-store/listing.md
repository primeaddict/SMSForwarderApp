# Google Play Store Listing — SMS Forwarder App

Copy-paste text for Play Console → **Grow → Store presence → Main store listing**.

## App details

| Field | Value |
|---|---|
| App name (max 30 chars) | `SMS Forwarder App` |
| Short description (max 80 chars) | `Auto-forward SMS to your phone numbers with custom rules.` |
| App category | Tools |
| Contains ads | **Yes** (banner ads via Google AdMob) |
| Tags (optional) | SMS, Forwarding, Automation, Utilities |
| Contact email | *(use your Play Console developer email)* |
| Privacy policy URL | `https://primeaddict.github.io/SMSForwarderApp/privacy.html` |
| Website (optional) | `https://primeaddict.github.io/SMSForwarderApp/` |

## Short description (57 chars)

```
Auto-forward SMS to your phone numbers with custom rules.
```

## Full description (max 4000 chars)

```
SMS Forwarder App automatically forwards incoming SMS messages to phone numbers you choose, based on rules you create. Keep a copy of important SMS on a second phone, a family member's number, or a dedicated device. Options are off by default, and all processing stays on your device.

FEATURES
• Forward every incoming SMS, or only messages that match filters:
  – Sender phone number or contact name
  – Content keywords or phrases (case-insensitive — "otp" matches "OTP")
  – Match modes: contains, exact match, whole word, starts with, ends with, or regex
  – "Never forward if contains" exclusions (for example promo or unsubscribe)
  – Sender and content combined with AND / OR logic
• Send each forwarding copy to one or more phone numbers (copies are sent as SMS).
• Choose which message triggers forwarding: SMS broadcasts by default, or additionally notifications from supported messaging apps.
• Forwarding Log: see which messages were forwarded, the matched rule, recipients, source, and send status. Stored only on this device (latest 200 entries) and clearable anytime.
• Optional background service ("Keep app running") with a persistent notification for reliable forwarding when the app is closed.
• Optional battery optimization exemption, with an in-app reminder banner if it is off.
• Messages are processed immediately when the SMS broadcast arrives, so forwarding does not wait for the phone to wake up.
• Restarts automatically after device reboot when the background service is enabled.
• Forwarding status notifications so you can confirm a message was forwarded.

HOW FORWARDING WORKS
• Forwarded copies are always sent as SMS through your mobile carrier to the phone numbers you configure.
• Android does not deliver RCS chats, iMessage, WhatsApp, or other internet-based messages to third-party apps through its SMS APIs. SMS is the reliable path.
• Optional notification-based RCS forwarding (off by default): if you enable "Forward messaging notifications (RCS)" in Settings and grant Notification access in Android settings, the app reads message notifications posted by supported messaging apps (Google Messages, Samsung Messages, AOSP Messaging) and applies your rules to them, forwarding matching copies as SMS. Notifications from other apps are ignored. This feature is best-effort: it only sees what the messaging app shows in its notification, and senders may appear as contact names instead of phone numbers. It turns off automatically if notification access is revoked.

PRIVACY AND SECURITY
• Your messages stay private: SMS content, notification content, rules, forwarding log, and recipient numbers are never sent to the developer or ad networks. Forwarding works offline.
• No accounts, sign-up, app analytics, telemetry, or cloud sync.
• Rules and the forwarding log are stored only in the app's private on-device database.
• Incoming messages are processed locally to check your rules. Matching messages are forwarded through your mobile carrier's SMS service to the phone numbers you configured.
• Free with banner ads: banner ads from Google AdMob appear at the bottom of the Rules and Forwarding Log screens only — never in Settings, rule editing, or during forwarding. Google AdMob may collect device identifiers (including the Advertising ID), approximate location derived from IP address, ad interactions, and diagnostics to deliver and measure ads, as described in the privacy policy. Where required, Google's consent form (UMP) asks for your choices before ads load, and Settings → Ad privacy settings lets you change them.

PERMISSIONS AND DISCLOSURE
• RECEIVE_SMS: Receive incoming SMS broadcasts so the app can check them against your rules. The app does not read your SMS inbox or message history.
• SEND_SMS: Send forwarding copies as SMS to the phone numbers you configure.
• POST_NOTIFICATIONS: Show the background service notification and forwarding status notifications.
• RECEIVE_BOOT_COMPLETED: Restart the optional background service after reboot.
• FOREGROUND_SERVICE_SPECIAL_USE: Run the optional "Keep app running" SMS monitoring service.
• REQUEST_IGNORE_BATTERY_OPTIMIZATIONS: Requested only when you choose to allow unrestricted background usage in Settings.
• Notification access (special access): Optional, requested only when you enable notification-based RCS forwarding, to read notifications from supported messaging apps.
• INTERNET / AD_ID: Used only to load banner ads through Google AdMob; SMS forwarding does not use the network.
The app shows an in-app explanation before requesting SMS permissions. It does not access contacts, GPS location, camera, microphone, or call logs. SMS permissions are used only to forward messages according to rules you create.

GETTING STARTED
1. Install and open the app, then accept the terms and privacy policy.
2. Tap + to create a rule. Enter a recipient phone number and choose whether to forward all messages or apply sender/content filters.
3. Grant SMS and notification permissions when prompted.
4. Optionally enable "Keep app running" and Battery Optimization exemption in Settings for reliable background forwarding.
5. Send yourself a real SMS (not an RCS chat) to confirm forwarding works. A "SMS Forwarded" notification appears after a successful forward, and the Forwarding Log shows the entry.

IMPORTANT NOTES
• SMS forwarding depends on your carrier, device, and Android power management. Delivery is not guaranteed.
• Do not rely on this app for critical, emergency, medical, legal, or financial communications. See the in-app Terms of Use for details.
• You are responsible for using SMS forwarding lawfully and respecting the privacy of message senders and recipients.

OPEN SOURCE
SMS Forwarder App is open source under the MIT License. Source code and issue tracker: https://github.com/primeaddict/SMSForwarderApp
Privacy policy: https://primeaddict.github.io/SMSForwarderApp/privacy.html
```

## Graphics checklist

| Asset | Requirement | File |
|---|---|---|
| App icon | 512 × 512 px, 32-bit PNG | `app/src/main/ic_launcher-playstore.png` (copy at `play-store/assets/icon-512.png`) |
| Feature graphic | 1024 × 500 px, JPEG or 24-bit PNG, no alpha | `play-store/assets/feature-graphic-1024x500.png` |
| Phone screenshots | 2–8 images, 16:9 or 9:16, 320–3840 px per side | See `play-store/screenshots/README.md` and `play-store/capture-screenshots.ps1` |

Suggested screenshots (use demo phone numbers such as `+15551234567`, never real OTPs or personal messages):

1. Rules list with one enabled demo rule, the reliability banner, and the "SMS Forwarded" notification visible.
2. Add Rule dialog showing recipient fields, forwarding mode, sender/content filter match options, and exclusions.
3. Forwarding Log showing a demo "Sent" entry (with a sample message such as `Your verification code is 123456`).
4. Settings screen showing Background Service, Battery Optimization, and the optional Messaging App Notifications (RCS) section.
5. Permission rationale dialog or Terms & Privacy screen.

## Store listing quality notes

- Core functionality (rule-based SMS forwarding) is stated in the first sentence of the full description, as required by the SMS permission policy.
- Forwarded copies are always SMS; notification-based RCS forwarding is described accurately as optional, off by default, best-effort, and requiring Notification access.
- Do not use words like "guaranteed", "secure OTP forwarding", "spy", or "read someone's messages" in the listing or screenshots.
- Keep the privacy policy URL live before submitting the app for review.
- The app is free and contains banner ads; the privacy policy, Data Safety form, and "Contains ads" declaration in Play Console must all reflect Google AdMob as described in `play-store/admob-setup.md`.
