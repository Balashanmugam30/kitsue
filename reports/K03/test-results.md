# Integrated regression · 29 December 2026

[Implementation c74cc46](https://github.com/Balashanmugam30/kitsue/commit/c74cc468a3a47ab1405fc2553c970c317bcff434) · [Both GitHub jobs passed](https://github.com/Balashanmugam30/kitsue/actions/runs/52514986353) · [Workflow](../../.github/workflows/check.yml) · [Commands](../../docs/onboarding/RUN-KITSUE.md)

| Scope | Result and evidence |
|---|---|
| Repository | Tracked-file check, 42 paired icon contracts and legacy 8-plan/13-part resource checks. [Full v2 knowledge](knowledge-validation.md) validated separately. |
| Python | 3 knowledge tests, 4 vision tests, portable forward pass and Ruff passed. [54 API tests](api-validation.md) passed with one TestClient deprecation warning. |
| Learning | [Smoke and full training](training-results.md) and [two Android replays](mobile-inference.md). Only the legacy portable check and Python tests run on CI. |
| Android debug | Local Gradle 9.1.0, AGP 9.0.1, SDK 36. XML totals 29 passed, zero skipped, failed or errored. Color 3, Engine 4, Inspection 7, Snapshots 3, Tracking 2, Workflow 2, Workshop 8. Debug assembly and lint passed in both environments. Local lint 0 errors and 18 warnings, comprising 10 unused resources, 7 dependency or plugin updates and 1 obsolete SDK check. |
| Android device | Two separate instrumented invocations on the isolated API 34 AVD. JourneyTest passed in 70.868 s. MobileModelTest passed with 640 inputs in 4.928 s. Standard package rebuilt afterwards, updated in place and launched. [Gallery](evidence/README.md) |
| Web | ESLint, TypeScript and production webpack build passed. No separate web unit script. Playwright passed 18/18 locally and on CI across desktop and mobile, nine per profile. Axe assertions in three scenarios per profile. [Three-engine checks](evidence/browsers.json) returned no errors or overflows at ten widths. [Lab performance failed targets](web-performance.md). |
| Security and hardware | [Audits and caveats](security.md), [5/5 compile successes](code-compilation.md). Physical testing blocked. |

## Reproduction on an isolated virtual device

Use an empty synthetic QA profile on Kitsue_K01. Select the emulator serial in $s as in the runbook. The journey expects onboarding and writes only to studio.kitsue.qa.r. Keep the normal package intact. The optional model test requires the private reviewed RGB corpus and otherwise skips.

```powershell
.\apps\android\gradlew.bat -p apps/android -PisolatedTest assembleDebug assembleDebugAndroidTest
adb -s $s install -r apps/android/app/build/outputs/apk/debug/app-debug.apk
adb -s $s install -r apps/android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s $s shell am instrument -w -e class studio.kitsue.JourneyTest studio.kitsue.qa.r.test/androidx.test.runner.AndroidJUnitRunner
.\apps\android\gradlew.bat -p apps/android assembleDebug testDebugUnitTest lintDebug
```

## Corrections during verification

The journey exposed ambiguous window focus and an out-of-bounds catalogue lookup in Troubleshoot. Explicit dialog matching and a bounded loop fixed both. [Initial CI](https://github.com/Balashanmugam30/kitsue/actions/runs/52492273833) flagged an untrusted executable argument. The helper now checks the compiler and source hashes. [Second run](https://github.com/Balashanmugam30/kitsue/actions/runs/52513014185) timed out opening the planner. The implementation now reads an already-open disclosure at hydration. [Third run](https://github.com/Balashanmugam30/kitsue/actions/runs/52513997516) exposed focus timing around fragment navigation and pre-layout interaction. Separate hash navigation from keyboard focus, wait for a visible target and verify the open state and rendered controls. All prior checks remain enabled.

No physical hardware pass, continuous camera interruption run, real tracking session, physical TalkBack pass, installation of AR services, electrical measurement or independent phone dataset.
