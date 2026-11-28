# Message Guardian – WhatsApp Lab

A small Android proof-of-concept that locally records WhatsApp and WhatsApp Business notification events.

## Build
Requires JDK 17, Android SDK Platform 35, Build Tools 35.0.0, and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions builds the debug APK on pushes to `main` and manual workflow runs. Download it from the run's Artifacts section.

## Install and test
1. Install the debug APK on an Android phone.
2. Open Message Guardian.
3. Tap **تفعيل صلاحية الوصول للإشعارات**.
4. Enable notification access for Message Guardian.
5. Send a test WhatsApp message from another device/account.
6. Open the app and tap **تحديث**.

## Important limitations
- Captures notification content only when Android/WhatsApp exposes it in a notification and only after access is granted.
- Android notification removal is not proof that a WhatsApp message was deleted.
- This app cannot retrieve messages that never generated an accessible notification.
- It cannot identify viewers hidden by WhatsApp privacy settings or access WhatsApp's private viewer database.
- It does not automate WhatsApp, access private APIs, or transmit captured data to a server.
- Captured notification text can contain private information. Keep the APK on your own device and clear the local log when finished.
