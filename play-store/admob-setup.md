# AdMob Setup Guide — SMS Forwarder App

The app is integrated with **Google AdMob** (banner ads only) and Google's **User Messaging Platform (UMP)** for consent. Until real IDs are configured, the app uses Google's official test App ID and test banner unit, so it shows **test ads and earns no revenue**. This guide covers what to do once your AdMob account is ready.

## 1. Create the AdMob app and banner unit

1. Sign in at https://admob.google.com with the same Google account you use for Play Console (recommended so AdMob can link to the Play app).
2. **Apps → Add app → Android**:
   - If the app is already published on Google Play (or is in testing under the same account), choose **Yes, it is listed on Google Play** and pick **SMS Forwarder App**.
   - If it is not listed yet, choose **No** and enter package name `ch.benlu.smsforwarderapp`.
3. Open the app → **Ad units → Add ad unit → Banner**:
   - Name: e.g. `Rules / Log bottom banner`
   - Leave advanced settings at defaults (anchored adaptive banners are requested automatically by the app).
   - Create and copy the **banner ad unit ID** (format `ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY`).
4. Copy the **App ID** from **App settings** (format `ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY`).

> Do **not** create interstitials, rewarded ads, or native ads yet — the app only loads anchors/adaptive banners.

## 2. Configure the IDs locally (never commit them)

Create a git-ignored `admob.properties` file in the project root:

```properties
appId=ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY
bannerUnitId=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
```

Or set environment variables `ADMOB_APP_ID` and `ADMOB_BANNER_UNIT_ID`.

- **Debug builds always use test ads** (test App ID + test banner unit) even if real IDs are configured.
- **Release builds use real ads only when both values are present.** If either is missing, the release build falls back to test IDs.
- Rebuild the signed AAB/APK after adding the file:
  ```powershell
  ./gradlew.bat :app:bundleRelease :app:assembleRelease --console=plain
  ```

## 3. Configure UMP messages in AdMob

In AdMob → **Privacy & messaging**:

1. **GDPR** (EEA, UK, Switzerland):
   - Create a GDPR message (or use the auto-generated "IAB TCF" message) and select the app.
   - Add your privacy policy URL: `https://primeaddict.github.io/SMSForwarderApp/privacy.html`
   - Under consent options, keep **"Do not serve personalized ads"** / consent-mode options as appropriate for your business, and publish the message. The app calls `requestConsentInfoUpdate` + `loadAndShowConsentFormIfRequired` on every launch, so no code changes are needed.
2. **US states** (if targeting US users with applicable state privacy laws):
   - Create a US States Privacy message for the app and publish it. The same UMP flow in the app displays it where required and exposes **Settings → Ad privacy settings** so users can change their choices.
3. Make sure the message is **published** (draft messages are not served).

Notes:
- In the EEA/UK/CH, the app does not request ads until UMP reports `canRequestAds == true`.
- `Settings → Ad privacy settings` only appears when UMP reports that privacy options are required (`privacyOptionsRequirementStatus == REQUIRED`).

## 4. Test ads vs. real ads

- **Development/testing:** debug builds always use Google's test IDs. Never tap real ads on your own production builds — that is invalid traffic and can get the AdMob account suspended.
- **Testing consent flow:** use AdMob's UMP test tools (test device ID + debug geography for EEA) or publish an internal-testing release and verify the consent form appears for an EEA test account.
- **Real-ad smoke test:** install the release build, open the Rules and Forwarding Log screens, confirm the banner loads at the bottom above the navigation bar, and confirm **no ads** appear in Settings, Add/Edit Rule dialog, permission dialogs, or during forwarding.
- AdMob can take a few hours to start serving real ads on a new app/unit.

## 5. app-ads.txt (recommended before production)

AdMob uses `app-ads.txt` to list authorized sellers and protect your inventory. Once you have your AdMob publisher ID (`pub-XXXXXXXXXXXXXXXX`):

1. Create the file with this single line (the `f08c47fec0942fa0` tag is Google's certification authority ID):
   ```
   google.com, pub-XXXXXXXXXXXXXXXX, DIRECT, f08c47fec0942fa0
   ```
2. Host it at the **root domain** of the developer website listed on your Play Store listing. The current store website is `https://primeaddict.github.io/SMSForwarderApp/` (a project page on `primeaddict.github.io`), so the root host is `https://primeaddict.github.io/app-ads.txt`. Project pages cannot write to the domain root; choose one:
   - Create a GitHub repository named `primeaddict.github.io` with `app-ads.txt` at its root (and set the Play **Website** field to `https://primeaddict.github.io/`), or
   - Use a custom domain for the site and host `app-ads.txt` at its root.
3. Make sure the Play Store listing's **Website** field matches the domain where `app-ads.txt` is hosted, and the file returns HTTP 200.
4. See `play-store/app-ads.txt.example` for the template.

## 6. Play Console steps required because of ads

- **App content → Ads:** select **Yes, my app contains ads**.
- **App content → Data safety:** update the form using `play-store/data-safety.md`. The old "No data collected" answers are no longer valid because the AdMob SDK collects device identifiers (Advertising ID/app set ID), approximate location, ad interactions, and diagnostics and shares them with Google.
- **Store listing → Full description:** use the updated text in `play-store/listing.md` (it discloses banner ads, AdMob data, and the consent choice).
- **Privacy policy URL:** `https://primeaddict.github.io/SMSForwarderApp/privacy.html` (updated to describe AdMob and UMP).
- **Content rating questionnaire:** answer "Yes" to the ads question if asked; otherwise the existing answers in `play-store/permissions-declarations.md` §6 remain valid for a utility app with banner ads.
- **SMS/foreground-service/battery declarations:** use the updated texts in `play-store/permissions-declarations.md` (they mention that INTERNET/AD_ID are used only for ads and that message content is never shared with the ad SDK).

## 7. Policy and implementation guardrails already in place

- Banner only, anchored at the bottom of the **Rules** and **Forwarding Log** screens via the Scaffold `bottomBar` (the FAB and snackbars sit above it).
- No ads in Settings, rule editor, permission dialogs, disclaimer, or during forwarding; the forwarding pipeline has no dependency on the ad SDK or consent state.
- Ads are requested only after UMP `canRequestAds()` is true; the Mobile Ads SDK is initialized only after consent allows ad requests.
- Ad views are paused when the app is backgrounded and destroyed when the screen leaves composition.
- The banner is a standard AdMob banner; no custom click handling, overlays, or nudges.

## 8. Revenue expectations

Banner-only ads typically generate modest revenue (driven by active users, impressions per session, fill rate, and region eCPM). There is no guaranteed income; review AdMob's reporting and payment threshold (currently paid monthly once the balance meets the threshold) once real ads are live.
