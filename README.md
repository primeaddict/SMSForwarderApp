<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="100" alt="App Icon" />
</p>

<h1 align="center">SMS Forwarder App</h1>

<p align="center">
  An Android application that automatically forwards SMS messages to phone numbers based on configurable rules.
</p>

## Features

### Rule-Based Forwarding
- Create custom forwarding rules with flexible, case-insensitive conditions:
  - **Forward all**: Forward every incoming message
  - **Sender-based**: Filter by sender phone number or contact name (contains, exact, starts with, ends with, or regex)
  - **Content-based**: Filter by message keywords or phrases (contains, exact message, whole word, starts with, ends with, or regex) — `otp` matches `OTP`, `Otp`, and `Your OTP is 123456`
  - **Never forward if contains**: Optional comma-separated exclusion keywords
  - **Combined conditions**: AND/OR logic for sender and content filters
- Forward to one or more phone numbers (forwarded copies are always sent as SMS)
- Enable/disable rules individually with a toggle
- **Forwarding Log**: See recently forwarded messages with sender, rule, recipients, source (SMS or notification), and send status. Stored only on-device (latest 200 entries) and clearable anytime.

### Optional Notification-Based RCS Forwarding (Off by Default)
- Optional, off-by-default support for messages that arrive only as notifications (for example RCS chats in Google Messages), using Android's Notification access
- Only reads notifications from supported messaging apps (Google Messages, Samsung Messages, AOSP Messaging/MMS); other apps' notifications are ignored
- Requires you to grant Notification access in system settings; turns off automatically if access is revoked
- Best-effort: it only sees what the messaging app shows in its notification, senders may appear as contact names, and grouped/long notifications are deduplicated

### Background Reliability
- Messages are processed immediately when the SMS broadcast arrives (no WorkManager scheduling delay while idle)
- Optional foreground service to keep forwarding active even when the app is closed
- Automatic restart on device boot
- Battery optimization exemption request for unrestricted background usage
- In-app banner on the Rules screen if battery optimization is on or the background service is off

### Free with Banner Ads
- The app is free and shows banner ads from **Google AdMob** at the bottom of the Rules and Forwarding Log screens only
- No ads in Settings, rule editing dialogs, or during forwarding — forwarding itself works offline and never shares message data with the ad SDK
- Google's **User Messaging Platform (UMP)** collects and updates consent where required (EEA, UK, Switzerland, applicable US states); when required, **Settings → Ad privacy settings** lets users reopen the consent form
- Real AdMob IDs are configured outside git (`admob.properties`); without them, Google's official test IDs are used

### Privacy & Security
- All message-related data (rules, forwarding log, deduplication fingerprints) is stored locally on device and never sent to the developer or ad networks
- No accounts, analytics, telemetry, cloud sync, or crash reporting
- `INTERNET` permission is used only to load banner ads; no message, notification, rule, or log data is sent over the network
- Messages are only forwarded to phone numbers you configure, using your mobile carrier's SMS service

## Requirements

- Android 7.0 (API 24) or higher
- SMS permissions (`RECEIVE_SMS`, `SEND_SMS`)
- Notification permission (Android 13+, for foreground service and forwarding status)
- Optional: battery optimization exemption for reliable background operation
- Optional: Notification access (special access in system settings) for notification-based RCS forwarding
- Internet access for banner ads (SMS forwarding still works without a network connection)

## Setup

1. Install the app and accept the disclaimer
2. Grant SMS permissions when prompted
3. Create forwarding rules with the **+** button
4. Optionally enable **Keep app running** and battery optimization exemption in **Settings** for maximum reliability
5. Optionally enable **Forward messaging notifications (RCS)** in **Settings** and grant Notification access if you want notifications from supported messaging apps forwarded

## SMS and RCS Notes

This app forwards messages by sending them as **SMS**. Android does not deliver RCS chats, iMessage, WhatsApp, or other internet-based messages to third-party apps through SMS APIs.

If test messages are not being forwarded:

- **Google Messages:** RCS chat is on by default. Long-press the send button and choose **Send as SMS**, or turn off RCS chats in Google Messages settings (your carrier must support SMS fallback). Alternatively, enable the optional **Forward messaging notifications (RCS)** toggle in the app's Settings and grant Notification access — the app will then read message notifications from supported messaging apps (best-effort).
- **iPhone senders:** Ask them to turn off iMessage or send the message as SMS/text (green bubble).
- **Verify the app state:** Check that SMS permissions are granted, at least one rule is enabled, and follow the reliability banner on the Rules screen (battery optimization exemption and **Keep app running**).
- **Check forwarding confirmations:** Successful forwards post a "SMS Forwarded" notification and appear in the in-app **Forwarding Log** (history icon in the top bar). Standard carrier SMS delivery can still take a few seconds.
- **Delayed forwarding when the phone is idle:** The app now processes incoming SMS immediately in the `SMS_RECEIVED` broadcast (SMS broadcasts are allowed during Doze), so forwarding should not wait until the phone becomes active. If your device's manufacturer still delays background work, allow unrestricted battery usage and enable **Keep app running** when prompted by the banner.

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
- **Ads & consent**: Google Mobile Ads (AdMob) banners + User Messaging Platform (UMP)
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

### AdMob Configuration

The app integrates Google AdMob banner ads with UMP consent. By default (and always in debug builds) it uses Google's official **test** App ID and banner unit ID, which serve test ads and generate no revenue. For a production release, create an AdMob account, add the app, create a banner ad unit, then add a git-ignored `admob.properties` file in the project root:

```properties
appId=ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY
bannerUnitId=ca-app-pub-XXXXXXXXXXXXXXXX/ZZZZZZZZZZ
```

Environment variable equivalents: `ADMOB_APP_ID`, `ADMOB_BANNER_UNIT_ID`. If either value is missing, both fall back to test IDs so a release is never half-configured. See [`play-store/admob-setup.md`](play-store/admob-setup.md) for the full AdMob/Play Console checklist (UMP messages, `app-ads.txt`, Data Safety and "contains ads" declarations). Never commit real ad unit IDs if you prefer to keep them private — `admob.properties` is already in `.gitignore`.

> Dependency note: `play-services-ads` is pinned to `23.6.0` because the 24.x/25.x releases are compiled with Kotlin metadata newer than this project's Kotlin `2.0.21` compiler can read. Upgrade Kotlin, KSP, and the Compose compiler plugin together before bumping the Ads SDK.

Play Store listing text, Data Safety answers, and permission declarations are prepared in [`play-store/`](play-store/).

## Privacy

See [PRIVACY.md](PRIVACY.md) for the full privacy policy. The in-app terms and privacy notice is bundled at `app/src/main/assets/disclaimer.html`.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
