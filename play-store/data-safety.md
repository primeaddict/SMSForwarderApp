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
- Incoming SMS content is delivered to the app in the `SMS_RECEIVED` broadcast and used locally only to evaluate user-defined rules.
- When a rule matches, the app calls `SmsManager` to send an SMS through the device's carrier to the phone numbers the user entered. This is a user-directed SMS action, analogous to sending a text message, not collection or sharing with the developer or third parties.
- Forwarding rules (names, recipient numbers, filters, enabled state) are stored in a local Room database and are never uploaded. The developer has no server and cannot access them.
- No advertising, analytics, crash-reporting, or attribution SDKs are included. Dependencies are AndroidX/Compose, Room, Hilt/Dagger, WorkManager, Timber (debug logging only), and AndroidX WebKit for displaying the bundled disclaimer.
- The merged manifest includes `ACCESS_NETWORK_STATE` and `WAKE_LOCK` from AndroidX WorkManager, but **no `INTERNET`** permission; the app cannot open network connections.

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
