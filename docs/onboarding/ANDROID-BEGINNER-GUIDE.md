# Your first Android run with K03

On an existing installation, update with the same signing key and adb install -r. If the key differs, Android refuses the update. Uninstalling removes local projects, inventory and journal history. Preserve the existing install and restore the original debug keystore or use a separate emulator. Copying a portfolio only saves text.

1. Android Studio is the editor. Click Open and pick **apps/android**, which contains settings.gradle. Let Gradle sync. The wrapper downloads the pinned build tool if the system cache is empty. Choose JDK 21 in Settings → Build Tools → Gradle.
2. In Tools → Device Manager create a phone, choose a Pixel 6 and the Android 14 API 34 Google APIs x86_64 image. Call it Kitsue_K01 or select the existing one. The app compiles against API 36 and can run from API 26. Only API 34 was exercised here.
3. Reuse the visible Kitsue_K01 emulator if it is already running. Otherwise check Device Manager and start that AVD. The shell alternative follows.

```powershell
adb devices
$s = Read-Host 'Serial of the running test emulator'
adb -s $s emu avd name
# In a separate terminal, when that AVD is stopped
emulator -avd Kitsue_K01 -port 5562 -no-snapshot -camera-back virtualscene
```

4. Wait for the home screen. Click the green Run triangle in Studio, or follow the build/install commands in [Run Kitsue](RUN-KITSUE.md). A debug APK is signed for local development. A release APK needs separately protected release signing and review. No release key or release download was created.
5. Choose Explore → Workshop search or select a project. In a workspace try Interactive lab and Project tools → Journal or Showcase. In Lens → Lens lab tap Start analysis to request the camera. The model is bundled. Centre one item. If it abstains, use manual entry. Check the exact model and condition before confirming. A virtual room is only an emulator test.
6. For the disconnected placement exercise, open the Uno tally → Continue build → Placement guide. Follow the manual path if Google Play Services for AR is unavailable. A tracked print cannot verify wiring. [Full protocol](../../reports/K03/physical-validation-checklist.md).

## Optional physical device

Use only your own authorised development phone. Under Settings → About phone, tap Build number seven times and authenticate. Under Developer options enable USB debugging. Connect a data cable and approve only the trusted computer fingerprint. Run `adb devices`, choose the physical serial, and keep phone procedures separate from the emulator-only runbook. Revoke access when finished. No phone was used for K03 testing.

## Localhost

The computer's localhost belongs to the computer. Each emulator and phone has its own. A browser inside the Android emulator can use [the host alias](https://developer.android.com/studio/run/emulator-networking) 10.0.2.2 for host loopback. The API also validates Host, so use `adb -s $s reverse tcp:8000 tcp:8000` and the device browser's http://127.0.0.1:8000/v1/health for a development check. The same reverse command works with a trusted USB phone after replacing the serial. Undo with `adb -s $s reverse --remove tcp:8000`. These optional instructions have not been tested on a phone. Keep the service loopback-only. The Android application itself has no network permission.
