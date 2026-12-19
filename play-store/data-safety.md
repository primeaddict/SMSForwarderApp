# Play Console → App content → Data safety

The app has **no `INTERNET` permission**, no servers, no accounts, no analytics, and no ads. It processes incoming SMS on-device to match user-created rules and forwards matching messages as SMS through the user's carrier to phone numbers the user configured.

## Data collection and sharing

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | N/A (no data collected or transmitted to the developer) |
| Do you provide a way for users to request that their data is deleted? | N/A (no developer-held data; users can delete all local data by clearing app storage or uninstalling) |

Because the answer is **No**, no data types are selected in the Data types table.

## Why "No" is the correct answer

- Play defines "collection" as transmitting data off the device to the developer or a third party. The app has no `INTERNET` permission.
- Incoming SMS content is delivered to the app in the `SMS_RECEIVED` broadcast and used locally only to evaluate user-defined rules. Incoming SMS is processed immediately in the receiver (no message data leaves the device).
- Optional notification-based forwarding is off by default. If the user enables it and grants Notification access, the app reads notifications posted by supported messaging apps (Google Messages, Samsung Messages, AOSP Messaging/MMS) and applies the same local rule evaluation. Notifications from other apps are ignored.
- When a rule matches, the app calls `SmsManager` to send an SMS through the device's carrier to the phone numbers the user entered. Forwarding copies are always sent as SMS. This is a user-directed SMS action, analogous to sending a text message, not collection or sharing with the developer or third parties.
- Forwarding rules (names, recipient numbers, filters, match types, exclusions, enabled state) are stored in a local Room database and are never uploaded.
- The Forwarding Log stores the latest 200 entries locally (sender, short message preview up to 200 characters, rule name, recipients, timestamp, source, success/error). It is user-visible in the app, clearable at any time, and never uploaded.
- Short-lived deduplication fingerprints (sender digits, message length, numeric hash of text — not the text) are stored locally to prevent duplicate forwards. Notification fingerprints are kept up to 24 hours. They are never uploaded.
- No advertising, analytics, crash-reporting, or attribution SDKs are included. Dependencies are AndroidX/Compose, Room, Hilt/Dagger, WorkManager (used only as a fallback), Timber (debug logging only), and AndroidX WebKit for displaying the bundled disclaimer.
- The merged manifest includes `ACCESS_NETWORK_STATE` and `WAKE_LOCK` from AndroidX WorkManager, but **no `INTERNET`** permission; the app cannot open network connections.
- Notification access is a special access granted in Android system settings (not a runtime permission). It is not a "data type" in Data safety; its use is disclosed in the privacy policy, store listing, and in-app settings/privacy text.

## Other Data safety answers

| Question | Answer |
|---|---|
| App functionality / Analytics / Advertising / Personalization / Account management purposes | None (no collection) |
| Data processed ephemerally | Not applicable (no data collected) |
| Data shared with third parties | No |
| Independent security review | No |
| Data safety section preview | "No data collected" / "No data shared" |

## Permissions declared separately (not Data safety)

- SMS permissions declaration: `play-store/permissions-declarations.md` (§ SMS and Call Log permissions)
- Foreground service declaration: `play-store/permissions-declarations.md` (§ Foreground service)
- Battery optimization declaration: `play-store/permissions-declarations.md` (§ Battery optimization)
- Notification access (special access, no Play Console declaration required; disclosed in §4): `play-store/permissions-declarations.md`
