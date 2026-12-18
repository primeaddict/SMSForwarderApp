<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="100" alt="App Icon" />
</p>

<h1 align="center">SMS Forwarder App</h1>

<p align="center">
  An Android application that automatically forwards SMS messages to phone numbers based on configurable rules.
</p>

## Features

### Rule-Based SMS Forwarding
- Create custom forwarding rules with flexible conditions:
  - **Forward all**: Forward every incoming SMS
  - **Sender-based**: Forward messages from specific phone numbers
  - **Content-based**: Forward messages containing specific keywords or phrases
  - **Combined conditions**: AND/OR logic for sender and content filters
- Forward to one or more phone numbers
- Enable/disable rules individually with a toggle

### Background Reliability
- Optional foreground service to keep forwarding active even when the app is closed
- Automatic restart on device boot
- Battery optimization exemption request for unrestricted background usage

### Privacy & Security
- All data stored locally on device
- No `INTERNET` permission — the app cannot access the network
- No analytics, telemetry, cloud sync, or third-party services
- SMS messages are only forwarded to phone numbers you configure, using your mobile carrier's SMS service

## Requirements

- Android 7.0 (API 24) or higher
- SMS permissions (`RECEIVE_SMS`, `SEND_SMS`)
- Notification permission (Android 13+, for foreground service and forwarding status)
- Optional: battery optimization exemption for reliable background operation

## Setup

1. Install the app and accept the disclaimer
2. Grant SMS permissions when prompted
3. Create forwarding rules with the **+** button
4. Optionally enable **Keep app running** and battery optimization exemption in **Settings** for maximum reliability

## SMS Only (No RCS, iMessage, or WhatsApp)

This app forwards **SMS only**. Android does not deliver RCS chats, iMessage, WhatsApp, or other internet-based messages as SMS, so no third-party app can receive or forward them.

If test messages are not being forwarded:

- **Google Messages:** RCS chat is on by default. Long-press the send button and choose **Send as SMS**, or turn off RCS chats in Google Messages settings (your carrier must support SMS fallback).
- **iPhone senders:** Ask them to turn off iMessage or send the message as SMS/text (green bubble).
- **Verify the app state:** Check that SMS permissions are granted, at least one rule is enabled, and **Keep app running** plus battery optimization exemption are on in Settings.
- **Check forwarding confirmations:** Successful forwards post a "SMS Forwarded" notification, which is a quick way to confirm the rule matched. Standard carrier SMS delivery can still take a few seconds.

## Android 17 Readiness & Roadmap

With the introduction of **Android 17**, Google has implemented stricter security measures for SMS-OTPs (One-Time Passwords). To prevent hijacking, programmatic access to messages identified as OTPs may be delayed by up to **three hours** for standard background listener apps.

### Current Compatibility
* **Android 16 and below:** Fully functional with real-time SMS forwarding.
* **Android 17+:** Programmatic access to SMS messages identified as OTPs may be delayed for apps using standard `RECEIVE_SMS` permissions.

### The Strategy
To ensure this project remains a viable bridge for legacy 2FA systems, I am planning a transition to the **`ROLE_SMS` (Default SMS App)** handler.

#### Planned Implementation:
By elevating the app to the default SMS handler, it receives the `SMS_DELIVER` broadcast immediately, bypassing OS-imposed delays.

```kotlin
// Future update: Requesting the Default SMS Role to bypass OTP delays
val roleManager = getSystemService(RoleManager::class.java)
if (roleManager.isRoleAvailable(RoleManager.ROLE_SMS)) {
    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
    startActivityForResult(intent, REQUEST_CODE_SMS_ROLE)
}
```

#### What this means for users:
1. **Real-time access:** The app regains immediate access to all SMS content on Android 17+.
2. **Dedicated Device Recommended:** Since Android only allows one default SMS app, this configuration is ideal for **dedicated gateway devices** (e.g., a phone staying in the office).
3. **SMS handling required:** As the default SMS app, it must also handle displaying and storing SMS messages. This scope increase is part of the planned implementation.
4. **Transparency:** Unlike proprietary apps, you can audit exactly how your SMS data is handled, stored, and forwarded.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3
- **Architecture**: MVVM
- **DI**: Dagger Hilt
- **Database**: Room
- **Background**: WorkManager + Foreground Service
- **Logging**: Timber (debug builds only)

## Building from Source

Requirements: JDK 17 and the Android SDK (compile SDK 36).

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Release Builds

Release builds are signed with your own keystore, configured either through a `keystore.properties` file in the project root (not committed) or environment variables:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

Environment variable equivalents: `SMSFORWARDER_STORE_FILE`, `SMSFORWARDER_STORE_PASSWORD`, `SMSFORWARDER_KEY_ALIAS`, `SMSFORWARDER_KEY_PASSWORD`.

```bash
./gradlew bundleRelease   # Play Store AAB -> app/build/outputs/bundle/release/app-release.aab
./gradlew assembleRelease # Signed APK for direct install/testing
```

Without a signing configuration, release outputs are left unsigned. Never commit your keystore or `keystore.properties`.

Play Store listing text, Data Safety answers, and permission declarations are prepared in [`play-store/`](play-store/).

## Privacy

See [PRIVACY.md](PRIVACY.md) for the full privacy policy. The in-app terms and privacy notice is bundled at `app/src/main/assets/disclaimer.html`.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
