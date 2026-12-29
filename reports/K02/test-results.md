# Verification · 29 December 2026

[Implementation 32e75a5](https://github.com/Balashanmugam30/kitsue/commit/32e75a519a0f124486375f7a5211d3691cb8bdd7) · [Hosted workflow](https://github.com/Balashanmugam30/kitsue/actions/runs/52444629452) · [Web and API log](https://github.com/Balashanmugam30/kitsue/actions/runs/52444629452/job/162235802877) · [Native log](https://github.com/Balashanmugam30/kitsue/actions/runs/52444629452/job/162235803195)

| Surface | Result and evidence |
|---|---|
| Catalogue | 3 validator tests passed. [Counts](data-quality.json). Legacy scan continues to check 8/13 separately. |
| Model tools | 3 smoke tests passed, portable verification returned eight scores and the [export](../../packages/vision/registry.json) passed Android parity checks. [Full training](training-results.md) is separate from CI. |
| FastAPI | 44 pytest passes including existing service contracts, persistence, ownership, limits, ranking, compatibility, retrieval, unknowns and shared decisions. One TestClient deprecation. Ruff clean. |
| Android | assembleDebug, testDebugUnitTest, lintDebug succeeded. EngineTest 4, InspectionTest 7, WorkshopTest 8. No errors or skipped unit tests. Lint warnings comprise 10 unused resources, 7 version suggestions and one obsolete SDK condition. |
| Instrumentation | Isolated API 34 journey passed in the final 42.247 s suite. The runner reports two tests, one conditional holdout guarded by an assumption. The actual [640-input test](mobile-inference.md) was separately supplied and passed in 0.469 s. No double counting. |
| Web | Production build, ESLint and typecheck succeeded. All 14 desktop/mobile Playwright tests passed locally in 49.0 s. [Three engines](evidence/browsers.json) returned no page errors or width overflow. [Accessibility](accessibility.md) · [Performance](performance.md). |
| Hosted | Logs checked for the same code. 44 API passes, npm audit clean, 14 Playwright passes in 19.1 s, native Gradle build and lint successful. No AR, hardware or training jobs implied. |

## Local commands

Follow [Run Kitsue](../../docs/onboarding/RUN-KITSUE.md) for the production build, API, checks and standard install. The isolated journey assumes a fresh test profile. Use a dedicated AVD. Do not reset a personal notebook. The Gradle isolated flag shares the output path, so rebuild the normal package afterwards.

```powershell
$s = 'emulator-5562'
if ((adb -s $s emu avd name | Select-Object -First 1).Trim() -ne 'Kitsue_K01') { throw 'Wrong AVD' }
.\apps\android\gradlew.bat -p apps/android testDebugUnitTest -PisolatedTest assembleDebug assembleDebugAndroidTest
adb -s $s install -r apps/android/app/build/outputs/apk/debug/app-debug.apk
adb -s $s install -r apps/android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s $s shell am instrument -w studio.kitsue.qa.r.test/androidx.test.runner.AndroidJUnitRunner
# Optional public-crop comparison here
.\apps\android\gradlew.bat -p apps/android assembleDebug testDebugUnitTest lintDebug
adb -s $s install -r apps/android/app/build/outputs/apk/debug/app-debug.apk
adb -s $s shell am start -W -n studio.kitsue/.MainActivity
```

## Student path

[JourneyTest](../../apps/android/app/src/androidTest/java/studio/kitsue/JourneyTest.java) sets up a computer and Uno, checks the tally cost and savings, records a manual placement check and logic simulation, confirms the board switch, checks ESP32 Build and the missing placement action, reopens a step, adds a note, exercises recreation and revises a manual idea. A separate process restart reopened the persisted QA projects, Journal and Showcase. The production package retained the pre-existing tally revision across signing-compatible upgrades. Camera denial, grant, uncertainty, background release, AR fallback, troubleshooting screens and landscape My Kit were observed separately. [Captured evidence](evidence/README.md).

Still open are live positive recognition → confirmed inventory, successful tracked placement, real-world diagnostics, full device-specific effects, screen-reader checks and a single uninterrupted physical journey. The tests do not establish destructive recovery or exhaustive fault coverage.

## Learning models and code

All two-bit truth tables, all eight full-adder inputs, an invalid zero denominator and representative numeric results passed. The ideal examples produced a 1,650 mV divider output, 1,250 mV PWM mean, 3,300 mV at full-scale ADC and 10 mA in the simplified LED example. No load, transients, component tolerances, thermal model or measurement. Recorded outputs keep a simulation label.

The validator parsed 25 Python templates. Nineteen added examples ran locally against their expected output. With Arduino CLI 1.6.1 and arduino:avr 1.8.8, `arduino-cli compile --fqbn arduino:avr:uno SKETCH_DIRECTORY` compiled the Uno tally, ultrasonic range notebook and heartbeat sketches to 2,160, 2,390 and 924 program bytes respectively. No flashing. ESP32 compilation and real serial tests remain open.
