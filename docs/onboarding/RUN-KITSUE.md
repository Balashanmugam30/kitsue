# Run Kitsue Pulse on Windows

Use PowerShell from the repository root. Android runs without a server. The optional local API and its database are separate from the Android notebook.

## 1 · Check the Android tools

In Android Studio open SDK Manager. Install Android SDK Platform 36, Android SDK Build-Tools 36.0.0, Platform-Tools and Emulator. Use JDK 21 for Gradle. The following example uses the standard Windows SDK location. Adjust it to the location shown in Studio.

```powershell
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:Path="$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:Path"
java -version
adb version
emulator -list-avds
```

## 2 · Build and install the app

```powershell
.\apps\android\gradlew.bat -p apps/android assembleDebug
if ($LASTEXITCODE) { throw 'Build failed. Check the Gradle output.' }
$apk = 'apps/android/app/build/outputs/apk/debug/app-debug.apk'
Get-FileHash $apk -Algorithm SHA256
adb devices
```

A fresh build can have a different digest. For an existing installation, use the same signing key and update in place. Stop on a signature mismatch. Uninstalling deletes projects, inventory and journal data.

Start Kitsue_K01 in Device Manager if needed. The [Android guide](ANDROID-BEGINNER-GUIDE.md) also covers installation on an authorised phone. These commands target only the dedicated emulator.

```powershell
$s = Read-Host 'Dedicated emulator serial'
if ((adb -s $s emu avd name | Select-Object -First 1).Trim() -ne 'Kitsue_K01') { throw 'Check the selected emulator' }
adb -s $s install -r $apk
if ($LASTEXITCODE) { throw 'Update failed. Preserve the existing installation.' }
adb -s $s shell am start -W -n studio.kitsue/.MainActivity
```

Open Today or Explore. In a separate test notebook, confirm a working computer and Uno, then review Pocket tally counter. The illustrative fixture has ₹210 known due and ₹650 avoided. Review unknown costs, the changed cable, target and code before accepting any substitution.

## 3 · Optional local API

Install Python 3.13 for the API and engineering tests. To set up a new virtual environment and run the service, use a separate terminal at the repository root.

```powershell
python -m venv .venv
.\.venv\Scripts\python -m pip install -r services/api/requirements.txt
.\.venv\Scripts\python -m uvicorn main:app --app-dir services/api --host 127.0.0.1 --port 8000 --no-access-log
```

Open [health](http://127.0.0.1:8000/v1/health) and [interactive documentation](http://127.0.0.1:8000/docs) on this machine. Keep loopback binding. The database and private key live outside the repository. Never paste the key into source, chat or a public form. Use Ctrl+C in the service terminal to stop it.

## 4 · Verify changes

After installing the Python requirements above, run the following checks from the repository root. API tests use temporary storage and do not need a running server.

```powershell
python scripts/validate.py
python scripts/knowledge.py
python -m unittest discover -s scripts -p knowledge_test.py
python -m unittest discover -s tools/vision
python tools/vision/portable.py
.\.venv\Scripts\ruff check services/api scripts tools/vision
.\.venv\Scripts\python -m pytest services/api -q
.\apps\android\gradlew.bat -p apps/android assembleDebug testDebugUnitTest lintDebug
```

Run instrumentation only on an isolated test package with synthetic data. Rebuild without the isolated flag before updating a normal installation. See the [engineering report](../../report.md) and [troubleshooting](TROUBLESHOOTING.md).

[Private replay setup](../../reports/K03/training-results.md) · [Physical checklist](../../reports/K03/physical-validation-checklist.md) · [Firmware toolchain](../../reports/K03/code-compilation.md)
