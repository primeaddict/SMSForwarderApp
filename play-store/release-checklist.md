# Play Store Release Checklist — SMS Forwarder App v1.0.0

Build: `versionCode 1`, `versionName 1.0.0`, `applicationId ch.benlu.smsforwarderapp`, `minSdk 24`, `targetSdk 36`.

## 0. Release artifacts

| Artifact | Path |
|---|---|
| Signed AAB for Play Console | `app/build/outputs/bundle/release/app-release.aab` |
| Signed APK for direct testing | `app/build/outputs/apk/release/app-release.apk` |
| Upload key certificate SHA-256 | `7A:49:FA:39:B3:A2:C3:F7:A4:6E:AF:6F:B0:44:D1:6D:70:F3:43:EC:C2:F8:75:0B:76:2B:A4:E3:98:16:93:C3` |

Rebuild with JDK 17 + Android SDK 36:

```powershell
$env:JAVA_HOME = '<path to JDK 17>'
$env:ANDROID_HOME = '<path to Android SDK>'
./gradlew.bat :app:bundleRelease :app:assembleRelease --console=plain
```

Signing is loaded from the git-ignored `keystore.properties` in the project root (or the `SMSFORWARDER_*` environment variables listed in `README.md`). **Keep the keystore file and its passwords backed up outside this repository.** Losing the upload key means you cannot update the app under the same Play listing without a Play App Signing key reset.

> Note: if your drive holding the default temp directory is low on space, run Gradle with `TEMP`/`TMP` and `-Djava.io.tmpdir` pointed to a drive with free space (for example `T:\openCode\tmp`) so `packageReleaseBundle` can write its temp files.

Before each upload, verify:

```powershell
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
aapt2 dump badging app/build/outputs/apk/release/app-release.apk | Select-String "package:|uses-permission|targetSdk"
```

Expected permissions: `RECEIVE_SMS`, `SEND_SMS`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `INTERNET`, `AD_ID`, `com.google.android.gms.permission.AD_ID`, `ACCESS_NETWORK_STATE`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `WAKE_LOCK`, and the auto-generated `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. There must be **no `READ_SMS`**. `INTERNET` and the ad-ID permissions are used only by Google AdMob for banner ads. The manifest declares `<uses-feature android:name="android.hardware.telephony" android:required="true" />` because SMS forwarding requires telephony hardware.

**AdMob before release:** add real IDs to the git-ignored `admob.properties` (or `ADMOB_APP_ID`/`ADMOB_BANNER_UNIT_ID` env vars) and rebuild; otherwise the release falls back to Google's test ads and earns no revenue. Publish UMP GDPR/US-states messages in AdMob and host `app-ads.txt` at the developer website root — full steps in `play-store/admob-setup.md`.

## 1. Public web pages (privacy policy URL)

The `docs/` folder contains the static policy site:

- `docs/index.html` → `https://primeaddict.github.io/SMSForwarderApp/`
- `docs/privacy.html` → `https://primeaddict.github.io/SMSForwarderApp/privacy.html`

Enable GitHub Pages for the repository: **Settings → Pages → Build and deployment → Source: Deploy from a branch → Branch: `main`, folder `/docs`**, or via API:

```bash
gh api --method POST repos/primeaddict/SMSForwarderApp/pages -f "source[branch]=main" -f "source[path]=/docs"
```

Confirm `https://primeaddict.github.io/SMSForwarderApp/privacy.html` returns HTTP 200 before submitting the app.

## 2. Create the app in Play Console

1. Play Console → **All apps → Create app**.
   - App name: `SMS Forwarder App`
   - Default language: English (United States)
   - App or game: App
   - Free or paid: Free
2. Accept the developer program policies and US export laws declaration.
3. When prompted for **Play App Signing**, accept it. The keystore generated for this project is the **upload key**; Google manages the app signing key. Keep the upload key safe for future releases.

## 3. App content declarations (Policy → App content)

Use the exact text in `play-store/permissions-declarations.md` and `play-store/data-safety.md`.

- [ ] **Privacy policy:** `https://primeaddict.github.io/SMSForwarderApp/privacy.html`
- [ ] **App access:** all functionality available without login; paste reviewer instructions from `permissions-declarations.md` §1.
- [ ] **Ads:** **Yes** — the app contains banner ads (Google AdMob). Complete the AdMob setup in `admob-setup.md` first.
- [ ] **Content rating:** complete IARC questionnaire (answers in `permissions-declarations.md` §6).
- [ ] **Target audience and content:** 18 and over; not enrolled in Families.
- [ ] **Data safety:** "Yes" to data collection/sharing by Google AdMob (device/other IDs, approximate location, app activity, diagnostics); no message content collected (details in `data-safety.md`).
- [ ] **SMS and Call Log permissions declaration:** select **Device automation**, paste the declaration text. Submit before or with the release; without it the release is blocked/rejected.
- [ ] **Foreground service permissions:** Special use (`FOREGROUND_SERVICE_SPECIAL_USE`) declaration; paste text from §2.
- [ ] **Battery optimization declaration:** paste text from §3.
- [ ] **Notification access (special access):** no Play Console form; verify disclosure text in §4 is included in the privacy policy and listing (it is).
- [ ] **Government apps:** No.
- [ ] **Financial features:** None.
- [ ] **Health:** No.
- [ ] **News:** No.

## 4. Main store listing (Grow → Store presence)

Copy from `play-store/listing.md`:

- [ ] App name, short description, full description.
- [ ] App icon: `play-store/assets/icon-512.png` (512×512).
- [ ] Feature graphic: `play-store/assets/feature-graphic-1024x500.png` (1024×500, no alpha).
- [ ] Phone screenshots: capture 4 with `play-store/capture-screenshots.ps1` (see `play-store/screenshots/README.md`). Use demo numbers only and avoid showing real OTPs or personal messages.
- [ ] Category: **Tools**.
- [ ] Contact email: your Play Console developer email.
- [ ] Privacy policy URL and optional website URL from `listing.md`.

## 5. Internal testing on a real device

1. **Release → Testing → Internal testing → Create new release**.
2. Upload `app/build/outputs/bundle/release/app-release.aab` and add release notes (e.g., "Initial release: rule-based SMS forwarding with case-insensitive filters, local forwarding log, instant SMS processing, optional notification-based RCS forwarding, optional background service, battery optimization exemption.").
3. Add your Google account as an internal tester and save/roll out.
4. On the test phone, uninstall the debug build first — it is signed with the Android debug key and cannot be updated by the Play-signed release:
   ```powershell
   adb uninstall ch.benlu.smsforwarderapp
   ```
5. Open the internal test opt-in link, install from Google Play, accept the disclaimer, grant SMS + notification permissions, create a rule forwarding to a second phone, and send a **real SMS** (not RCS) to the phone. Confirm:
   - The forwarded SMS arrives on the second phone within a few seconds even with the screen off / phone idle.
   - `SMS Forwarded` notification appears.
   - The recipient phone receives the forwarded SMS.
   - The Forwarding Log (history icon in the top bar) shows the entry with sender, rule, recipients, "Sent", and "SMS".
   - Case-insensitive filter test: rule with Filter by Content `otp` (Contains) forwards "Your OTP is 123456"; with "Never forward if contains" `promo`, a promotional message is not forwarded.
   - Toggle "Keep app running" and confirm the persistent monitoring notification appears.
   - Tap "Battery Optimization" and confirm the system exemption dialog appears and status changes to "Unrestricted" after allowing.
   - Reboot the phone and confirm the monitoring notification returns if "Keep app running" was on.
   - Optional RCS test: in Settings enable "Forward messaging notifications (RCS)", grant Notification access, send an RCS message from a supported messaging app, and confirm the forward arrives and the log source shows "RCS / notification". Disable the toggle afterward if not desired.
6. Ads checks:
   - With test IDs (debug build or release without `admob.properties`), confirm a test banner appears at the bottom of the Rules and Forwarding Log screens, above the navigation bar; the FAB stays above the banner; no banner appears in Settings, Add/Edit Rule, permission dialogs, or during forwarding.
   - With real IDs, confirm the banner loads on a physical device, the EEA/UK/CH consent form appears (use UMP debug geography or an EEA test network), and **Settings → Ad privacy settings** appears when UMP reports privacy options are required and reopens the form.
   - Never tap real ads on your own device; use test ads during development.
7. Optionally verify logs (release builds do not log message content; debug/`adb logcat` checks are for debug builds only). Do not record real OTP content in store listings or public bug reports.

## 6. Production release

1. Once internal testing is verified, go to **Production → Create new release** (or promote the internal release).
2. Confirm the AAB, versionCode 1, release name `1.0.0`, and release notes.
3. Select countries/regions.
4. Complete any remaining Play Console setup tasks (developer email verification, payments profile is not needed for a free app).
5. **Send for review** and roll out. First review with SMS permissions can take several days.

## 7. After publishing

- Tag the released commit: `git tag v1.0.0 && git push origin v1.0.0`.
- Watch Play Console for policy emails about the SMS or battery declarations; respond with the texts in `permissions-declarations.md` if the reviewer asks for clarification.
- Monitor GitHub issues for reports; ask users whether the test sender used RCS vs SMS.
- For each update: bump `versionCode` (must strictly increase) and `versionName` in `app/build.gradle.kts`, rebuild the signed AAB, and repeat sections 0, 3 (if permissions/behavior changed), 5, and 6.

## 8. Fallback if the SMS declaration is rejected

Play's SMS/Call Log policy exceptions are reviewed case by case. If the Device automation declaration is not approved:

1. Reply/appeal with a short video showing the user creating a rule with sender/content triggers and the forwarded SMS arriving (links to unlisted video are accepted in most declaration forms).
2. Or implement the planned default-SMS-handler (`ROLE_SMS`) mode and re-declare as **Default SMS handler** (this is the clearly permitted category, but requires the app to become the device's default SMS app).
3. As a last resort, distribute the signed release APK directly via GitHub Releases; keep the app listing as a draft until resolved.
