# Play Console → App content → Data safety

The app processes incoming SMS (and, when the user opts in, supported messaging-app notifications) on-device and forwards matching messages as SMS through the user's carrier to the phone numbers they configured. Forwarding is free and the app shows banner ads through the **Google Mobile Ads SDK (AdMob)**, which collects certain data for advertising, analytics, and fraud prevention. The app also uses Google's **User Messaging Platform (UMP)** for consent.

> The app was previously ad-free and collected no data. With AdMob integrated, the Data safety form **must** be updated as below; the old "No data collected" answers are no longer accurate.

## Top-level answers

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes** (through the Google Mobile Ads SDK; the developer does not receive this data) |
| Is all of the user data collected by your app encrypted in transit? | **Yes** — the Google Mobile Ads SDK transmits over HTTPS/TLS |
| Do you provide a way for users to request that their data is deleted? | **No developer-held accounts/data.** Users can reset or delete their Advertising ID in Android settings (Settings → Google → Ads) and change consent in the app (Settings → Ad privacy settings where required). Google handles ad data per its own policies. |
| Is data collected or shared for advertising or marketing? | **Yes** — by Google AdMob |
| Is data used for analytics? | **Yes** — by Google AdMob (ad measurement/analytics) |
| Is data used for fraud prevention, security, and compliance? | **Yes** — by Google AdMob |

## Data types to select

These mirror Google's AdMob Data safety guidance. Confirm the exact wording in Play Console against the current [AdMob Data safety guide](https://support.google.com/admob/answer/11150250) when you fill in the form.

| Data type | Collected | Shared | Required or optional | Purposes |
|---|---|---|---|---|
| **Location → Approximate location** | Yes | Yes | Optional (only when consent and settings permit) | Advertising or marketing; Analytics; Fraud prevention, security, and compliance |
| **App activity → Other actions** (ad impressions, clicks, and other ad interactions) | Yes | Yes | Optional | Advertising or marketing; Analytics; Fraud prevention, security, and compliance |
| **App info and performance → Diagnostics** (ad SDK performance/diagnostics) | Yes | Yes | Optional | Analytics; Advertising or marketing; Fraud prevention, security, and compliance |
| **Device or other IDs → Device or other IDs** (Advertising ID, app set ID) | Yes | Yes | Required | Advertising or marketing; Analytics; Fraud prevention, security, and compliance |

**Data types that are NOT collected:** Personal info, Financial info, Health and fitness, **Messages** (SMS/notification content is never sent to the developer or ad network), Photos and videos, Audio, Files and docs, Calendar, Contacts, Web browsing history, Installed apps, Precise location, Crash logs (beyond ad-SDK diagnostics above).

## Why these answers are correct

- **Ads:** Banner ads are shown on the Rules and Forwarding Log screens via `play-services-ads`. The SDK automatically collects device identifiers (Advertising ID, app set ID), IP address (used to infer approximate location and for ad delivery), ad interactions, and diagnostics, and shares them with Google. Users in regulated regions choose via Google's UMP consent form before ads load; where consent is denied, ads are requested in accordance with the consent signal (non-personalized where applicable).
- **Messages stay on-device:** Incoming SMS content is delivered in the `SMS_RECEIVED` broadcast and used locally only to evaluate user-defined rules. Forwarded copies are sent via `SmsManager` through the device's carrier to numbers the user entered — a user-directed SMS action, not collection or sharing with the developer or Google.
- **Optional notification-based forwarding** is off by default. If enabled with Notification access, notifications from supported messaging apps (Google Messages, Samsung Messages, AOSP Messaging/MMS) are read on-device for rule matching; notifications from other apps are ignored. No notification content is sent to the ad SDK.
- **Rules, forwarding log, and fingerprints:** Stored only in the app's private local storage (latest 200 log entries with a preview up to 200 characters; short-lived dedupe fingerprints with no message text). Never uploaded.
- **No accounts, app analytics, telemetry, or crash-reporting SDKs** are included beyond the Google Mobile Ads/ UMP SDKs. Dependencies are AndroidX/Compose, Room, Hilt/Dagger, WorkManager (fallback only), Timber (debug logging only), AndroidX WebKit, Google Mobile Ads (`play-services-ads`), and UMP (`user-messaging-platform`).
- **Manifest permissions added by the ad SDK:** `INTERNET`, `AD_ID`, `com.google.android.gms.permission.AD_ID`, `ACCESS_NETWORK_STATE`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, and `ACCESS_ADSERVICES_TOPICS` (merged by the SDK). Verify the exact list with `aapt2 dump badging` / `aapt2 dump permissions` before submitting. There is still **no `READ_SMS`**.
- **Notification access** is a special access granted in Android settings, not a runtime permission; it is not a Data safety data type.

## Other Data safety answers

| Question | Answer |
|---|---|
| Data processed ephemerally | Not applicable to ad data (Google may process it for ad delivery/measurement); message data is processed on-device only |
| Data shared with third parties | Yes — Google AdMob (as listed above) |
| Independent security review | No |
| Data safety section preview | "Data collected and shared: Device or other IDs, Approximate location, App activity, App info and performance" |

## Permissions declared separately (not Data safety)

- **Contains ads:** Yes (Google AdMob banner ads) — App content → Ads.
- SMS permissions declaration: `play-store/permissions-declarations.md` (§ SMS and Call Log permissions)
- Foreground service declaration: `play-store/permissions-declarations.md` (§ Foreground service)
- Battery optimization declaration: `play-store/permissions-declarations.md` (§ Battery optimization)
- Notification access (special access, no Play Console declaration required; disclosed in §4): `play-store/permissions-declarations.md`
- AdMob/UMP setup: `play-store/admob-setup.md`
