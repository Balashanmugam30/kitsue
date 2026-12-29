# Run Kitsue K03 on Windows

Use PowerShell from the cloned Kitsue folder. The website, service and app are independent. The website is a browser demonstration. The backend is an HTTP process. Android runs an installed APK inside a virtual or real phone.

## 1 · Check tools

```powershell
git status -sb
node --version
npm --version
python --version
java -version
adb version
emulator -list-avds
```

Tested with Node 22.20, npm 10.9, Python 3.13, Microsoft OpenJDK 21, Android Studio and SDK platform 36. In Studio open More Actions → SDK Manager. Check Android SDK Platform 36, Android SDK Build-Tools 36.0.0, Platform-Tools and Emulator. Set Gradle JDK to 21. Use the location Studio displays as ANDROID_HOME. For this installation the following changes affect only the current terminal.

```powershell
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:Path="$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:Path"
Start-Process -FilePath "$env:LOCALAPPDATA\Programs\Android Studio\bin\studio64.exe" -ArgumentList ('"'+(Resolve-Path apps/android).Path+'"')
```

The Studio launch is an optional GUI alternative. This mission built from the command line.

## 2 · Start the service

```powershell
python -m venv .venv
.\.venv\Scripts\python -m pip install -r services/api/requirements.txt
.\.venv\Scripts\python -m uvicorn main:app --app-dir services/api --host 127.0.0.1 --port 8000 --no-access-log
```

An existing uv-managed environment can use `uv pip install -r services/api/requirements.txt` instead. Leave this terminal open. Visit [health](http://127.0.0.1:8000/v1/health) and [interactive documentation](http://127.0.0.1:8000/docs). The service creates a local database and private key outside the repository. Never paste the key into source, chat or a public form.

## 3 · Start the site in a second terminal

```powershell
npm --prefix apps/web ci --ignore-scripts
npm --prefix apps/web run build
npm --prefix apps/web start
```

Visit [Kitsue](http://127.0.0.1:3000/). Select My Kit, then Check with local API. Try demo opens the separate browser inspection example. The initial total is ₹210 in illustrative prices. Open the planner in Explore to rank 30 projects through /v2. Try the range kit, then review the source and test instructions. Use demo inputs. The web demo clears drafts on refresh. For development use `npm --prefix apps/web run dev` after stopping the production server with Ctrl+C. Never run two processes on the same port.

## 4 · Compile and install the native app

```powershell
.\apps\android\gradlew.bat -p apps/android assembleDebug
adb devices
```

If a virtual phone is already running, reuse its serial from adb devices. Otherwise start it as described in the [Android guide](ANDROID-BEGINNER-GUIDE.md). Use the serial shown for the dedicated Kitsue_K01 AVD. Confirm its name before installing.

```powershell
$s = Read-Host 'Dedicated emulator serial'
if ((adb -s $s emu avd name | Select-Object -First 1).Trim() -ne 'Kitsue_K01') { throw 'Check the selected emulator' }
adb -s $s install -r apps/android/app/build/outputs/apk/debug/app-debug.apk
adb -s $s shell am start -W -n studio.kitsue/.MainActivity
adb -s $s logcat -s Kitsue:I
```

Use Ctrl+C to exit logcat. Rebuild and reinstall with the same commands after editing Java, resources or catalogue data. No app server is needed. Start in Today, register the working computer and Uno in My Kit, then choose Pocket tally counter. Confirm ₹210 known due and ₹650 avoided. A missing computer leaves a price unknown. Test the swap and review the changed cable, pin and code.

## 5 · Verify changes

Run the web tests with both services running. Local tests use installed Chrome. CI installs Playwright Chromium.

```powershell
python scripts/validate.py
python scripts/knowledge.py
python -m unittest discover -s scripts -p knowledge_test.py
python -m unittest discover -s tools/vision
python tools/vision/portable.py
.\.venv\Scripts\ruff check services/api scripts tools/vision
.\.venv\Scripts\python -m pytest services/api -q
npm --prefix apps/web run lint
npm --prefix apps/web run typecheck
npm --prefix apps/web test
npm --prefix apps/web audit --omit=dev
.\apps\android\gradlew.bat -p apps/android assembleDebug testDebugUnitTest lintDebug
# Use the dedicated serial and isolated test APK commands linked below.
```

Rebuild without the isolated flag for normal use. The debug output is `apps/android/app/build/outputs/apk/debug/app-debug.apk`. Use `Get-FileHash apps/android/app/build/outputs/apk/debug/app-debug.apk -Algorithm SHA256` to compare the delivered binary with the engineering report. A new local build can have a different hash. See [troubleshooting](TROUBLESHOOTING.md).

[Isolated emulator tests](../../reports/K03/test-results.md) · [Physical validation](../../reports/K03/physical-validation-checklist.md) · [Local ML setup](../../reports/K03/training-results.md). The APK already includes the model. No Python training environment is needed to run Android.
