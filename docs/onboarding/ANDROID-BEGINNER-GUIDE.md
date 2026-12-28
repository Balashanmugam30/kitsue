# Your first Android run with K01-R

On an existing installation, update with the same signing key and adb install -r. If the key differs, Android refuses the update. Uninstalling removes local projects, inventory and journal history. Preserve the existing install and restore the original debug keystore or use a separate emulator. Copying a portfolio only saves text.

1. Android Studio is the editor. Click Open and pick **apps/android**, which contains settings.gradle. Let Gradle sync. The wrapper downloads the pinned build tool if the system cache is empty. Choose JDK 21 in Settings → Build Tools → Gradle.
2. In Tools → Device Manager create a phone, choose a Pixel 6 and the Android 14 API 34 Google APIs x86_64 image. Call it Kitsue_K01 or select the existing one. The app compiles against API 36 and can run from API 26. Only API 34 was exercised here.
3. The existing verification emulator may be headless. To use Studio's visible emulator, first close just the dedicated test instance if you no longer need it. Never shut down another development device.

```powershell
adb devices
adb -s emulator-5562 emu avd name
# Only if this says Kitsue_K01 and you want to stop that instance
adb -s emulator-5562 emu kill
# In a separate terminal, when that AVD is stopped
emulator -avd Kitsue_K01 -port 5562 -no-snapshot -camera-back virtualscene
```

4. Wait for the home screen. Click the green Run triangle in Studio, or follow the build/install commands in [Run Kitsue](RUN-KITSUE.md). A debug APK is signed for local development. A release APK needs separately protected release signing and review. No release key or release download was created.
5. Lens asks only when you tap Start preview. Denial is a valid state. A virtual room or test scene is an emulator camera feed. Stop preview before leaving. No AR is running.

## Optional physical device

Use only your own authorised development phone. Under Settings → About phone, tap Build number seven times and authenticate. Under Developer options enable USB debugging. Connect a data cable and approve only the trusted computer fingerprint. Run `adb devices`, choose the physical serial, and substitute it for emulator-5562 in the runbook. Revoke access when finished. No physical phone was connected during K01.

## Localhost

The computer's localhost belongs to the computer. Each emulator and phone has its own. A browser inside the Android emulator can use [the host alias](https://developer.android.com/studio/run/emulator-networking) 10.0.2.2 for host loopback. The API also validates Host, so use `adb -s emulator-5562 reverse tcp:8000 tcp:8000` and the device browser's http://127.0.0.1:8000/v1/health for a development check. The same reverse command works with a trusted USB phone after replacing the serial. Undo with `adb -s emulator-5562 reverse --remove tcp:8000`. These are optional instructions, not a tested phone connection. Keep the service loopback-only. The Android application itself has no network permission.
