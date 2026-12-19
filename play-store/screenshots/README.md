# Phone Screenshots for Play Store

Play requires **2–8 phone screenshots**, 16:9 or 9:16, each side between 320 px and 3840 px. Capture them on a real device from the release or debug build; the screens must reflect the actual app UI.

## Recommended set (5 screenshots)

1. **Rules list** with one enabled demo rule, e.g. `Forward all to +15551234567 (SMS)` (and the reliability banner if battery optimization is off).
2. **Add Rule dialog** showing recipient field(s), SMS mode, and the filter section with Forward all off, sender/content match options, and the exclusion field.
3. **Forwarding Log** showing a demo "Sent" entry (sample message such as `Your verification code is 123456`) with source SMS and recipient `+15551234567`.
4. **Settings** screen showing Background Service, Battery Optimization, the optional Messaging App Notifications (RCS) section, and About.
5. **Permission rationale** dialog or **Terms & Privacy** screen.

## Rules for safe screenshots

- Use only demo/fake numbers such as `+15551234567`; never show your real phone number, real contacts, or the contents of real SMS/OTP messages.
- Do not include the debug logging notice or personal notifications.
- If you want to show the "SMS Forwarded" notification, create it with a test message such as `Test message 123` sent from a demo number.

## How to capture

1. Connect the phone over USB with USB debugging enabled (`adb devices` should list it).
2. On the phone: uninstall any old debug build if you want the release look, install the build you are shipping, complete setup with a demo rule.
3. Run from the repo root:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\play-store\capture-screenshots.ps1 -AdbPath "<path-to-adb.exe>"
   ```

4. Navigate to each screen when prompted and press **Enter** in the terminal; the script pulls the PNG into `play-store/screenshots/` and removes the temporary file from the phone.
5. Check that each PNG is at least 1080 px on the long edge and contains no personal data, then upload them to Play Console → Store listing → Phone screenshots.

The script uses `screencap` + `adb pull` so the PNG is not corrupted by PowerShell binary redirection.
