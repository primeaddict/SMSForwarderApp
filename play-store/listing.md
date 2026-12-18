# Google Play Store Listing — SMS Forwarder App

Copy-paste text for Play Console → **Grow → Store presence → Main store listing**.

## App details

| Field | Value |
|---|---|
| App name (max 30 chars) | `SMS Forwarder App` |
| Short description (max 80 chars) | `Auto-forward SMS to your phone numbers with custom rules.` |
| App category | Tools |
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
SMS Forwarder App automatically forwards incoming SMS messages to phone numbers you choose, based on rules you create. Keep a copy of important SMS on a second phone, a family member's number, or a dedicated device.

SMS ONLY — PLEASE READ
This app forwards SMS only. Messages sent through RCS chat (the default in Google Messages), iMessage, WhatsApp, or other internet-based messaging services are not SMS and cannot be received or forwarded by this app. If messages are not forwarding, switch the conversation to SMS (in Google Messages, long-press the send button and choose "Send as SMS") and make sure the sender is sending a real SMS.

FEATURES
• Forward every incoming SMS, or only messages that match filters:
  – Sender phone number
  – Content keywords or phrases
  – Sender and content together (AND / OR logic)
• Send each forwarding copy to one or more phone numbers.
• Enable, disable, edit, or delete rules at any time.
• Optional background service ("Keep app running") with a persistent notification for reliable forwarding when the app is closed.
• Optional battery optimization exemption for reliable background operation.
• Restarts automatically after device reboot when the background service is enabled.
• Forwarding status notifications so you can confirm a message was forwarded.

PRIVACY AND SECURITY
• No INTERNET permission: the app cannot send your data or messages to any server.
• No accounts, sign-up, analytics, ads, telemetry, or third-party services.
• Rules are stored only on your device.
• Incoming SMS is processed locally to check your rules. Matching messages are forwarded through your mobile carrier's SMS service to the phone numbers you configured.

PERMISSIONS AND DISCLOSURE
• RECEIVE_SMS: Receive incoming SMS broadcasts so the app can check them against your rules. The app does not read your SMS inbox or message history.
• SEND_SMS: Send forwarding copies as SMS to the phone numbers you configure.
• POST_NOTIFICATIONS: Show the background service notification and forwarding status notifications.
• RECEIVE_BOOT_COMPLETED: Restart the optional background service after reboot.
• FOREGROUND_SERVICE_SPECIAL_USE: Run the optional "Keep app running" SMS monitoring service.
• REQUEST_IGNORE_BATTERY_OPTIMIZATIONS: Requested only when you choose to allow unrestricted background usage in Settings.
The app shows an in-app explanation before requesting SMS permissions. It does not access contacts, location, camera, microphone, call logs, or the internet. SMS permissions are used only to forward SMS according to rules you create.

GETTING STARTED
1. Install and open the app, then accept the terms and privacy policy.
2. Tap + to create a rule. Enter a recipient phone number and choose whether to forward all messages or apply sender/content filters.
3. Grant SMS and notification permissions when prompted.
4. Optionally enable "Keep app running" and Battery Optimization exemption in Settings for reliable background forwarding.
5. Send yourself a real SMS (not an RCS chat) to confirm forwarding works. A "SMS Forwarded" notification appears after a successful forward.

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

1. Rules list with one enabled demo rule and the "SMS Forwarded" notification visible.
2. Add Rule dialog showing recipient fields, forwarding mode, and filters.
3. Settings screen showing Background Service and Battery Optimization options.
4. Permission rationale dialog or Terms & Privacy screen.

## Store listing quality notes

- Core functionality (rule-based SMS forwarding) is stated in the first sentence of the full description, as required by the SMS permission policy.
- Do not use words like "guaranteed", "secure OTP forwarding", "spy", or "read someone's messages" in the listing or screenshots.
- Keep the privacy policy URL live before submitting the app for review.
