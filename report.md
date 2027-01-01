# Kitsue Spark Studio · K04-C visual correction

2 January 2027 · [Android comparison](reports/K04/Spark/correction/README.md) · [Offline viewer](reports/K04/Spark/correction/index.html) · [Frame coverage](reports/K04/Spark/coverage.md) · [Checkpoint](reports/K04/Spark/STATE.md)

**Awaiting owner review.** The owner rejected the pilot at `0ce0aaddc23b3f09d3398dfce258735189c05dd1`. Stitch defines the inventory, workflows and required content. The eight pilot screens have their own compositions. No source regeneration, broader rollout, production authentication, deployment or K05 work.

## Changes

- The native layouts now include a continuous launch scene, a character-led welcome, the current task on Today, an illustrated Explore list, a Workshop progress dial, an interactive comparison, a technical drawing surface and a dedicated Lens framing view. The next step stays visible. Step lists and explanations open on demand.
- Pip retains the same character and launcher. New gestures respond to board choices, camera denial, saves and completion. Animation pauses when hidden. Reduced motion skips the launch transition.
- A small reusable gradient bitmap supplies the background. The launch view hides the page below it and hands over directly. Small Pip poses share a half-size body. Welcome uses full resolution. Thumbnails decode at sampled sizes on the existing worker. Its image cache has a 6 MiB budget. Spotlight loads on expansion, and the dock updates only the changed selections.
- No edits to the 96-frame manifest, project knowledge, local storage format, recognition model, ownership checks, cost arithmetic or the printed AR target.

## Verification

[Android commit 934ce20](https://github.com/Balashanmugam30/kitsue/commit/934ce20ceb77dced3e8d01ad0587490365f76189) is on `k04/pulse-final-experience`. [GitHub Actions](https://github.com/Balashanmugam30/kitsue/actions/runs/53190021694) passed both native and contracts-and-api. The follow-up evidence commit changes documentation and reports only. The workflow excludes those paths.

The standard debug APK is `apps/android/app/build/outputs/apk/debug/app-debug.apk`, version 0.4.1 (6), 8,464,105 bytes, SHA-256 `A217E5A92A821E87F1EE9AFC4412E9430C07D0D9E2EFFFFD528AA259B2E9DCBA`. The standard package was updated in place with `adb -s emulator-5562 install -r`. Its installed digest matched. Only the isolated QA package was reset.

Ran `.\apps\android\gradlew.bat -p apps/android assembleDebug testDebugUnitTest lintDebug` and the isolated `-PisolatedTest assembleDebug assembleDebugAndroidTest` build. Instrumentation ran with gallery mode on Kitsue_K01. 29 JVM tests and five Android tests passed. JourneyTest now waits for the welcome control to become visible during launch. Android lint reported 0 errors and 73 warnings, up from 71. The custom view constructor and hardcoded UI strings are among the warnings. The tracked-file validator, staged whitespace checks and credential scan passed. The scan included 618 unpacked APK entries.

## Performance and access

Medians of six runs per APK over two emulator boots. Each boot used the same sample project, API 34, 1080 × 2400 at 420 dpi and normal motion. Each run includes a cold launch and six taps. Screen recording was off.

| Metric | 0ce0aad | Revised |
| --- | ---: | ---: |
| Cold launch | 1,280.5 ms | 1,238.5 ms |
| Frame p50 | 30 ms | 30.5 ms |
| Frame p95 | 150 ms | 200 ms |
| Janky frames | 12.97% | 19.59% |
| PSS | 105,545.5 KiB | 90,858.5 KiB |

Median PSS fell by 13.9% across all runs. The combined cold-start median hides a small slowdown within each boot. The revised app drew fewer frames on both boots, which changes the denominator of the jank rate. The higher p95 also shows longer delays. The recordings and gfxinfo totals do not isolate the cause. The full-screen fade is gone, but launch and navigation still include artwork upload and layout work. Frame pacing needs further profiling. Owner acceptance of this tradeoff is pending.

Playwright opened the local evidence viewer at 390 and 1280 pixels. All 33 images and four recordings loaded, and the Today link worked. The gallery includes the emulator expression sheet, launcher asset, camera permission flow and screen size checks. Physical hardware, camera accuracy, AR and assistive technology checks remain open.

The earlier K04 report recorded 826 ms cold, 29 ms frame p50, 117 ms p95, 18.75% janky frames and 147,620 KiB PSS on the normal package. The new comparisons use the isolated package so both builds can be measured with the same notebook. A host interruption and a System UI dialog invalidated early captures. Those recordings were discarded. The two complete measurement batches are retained.

[Measurements and limitations](reports/K04/Spark/correction/README.md#performance) · [Expression sheet](reports/K04/Spark/correction/screen-expressions.webp) · [Motion](reports/K04/Spark/correction/README.md#pip-and-motion)

---

# Kitsue Spark Studio · K04-C · Conditional pass

1 January 2027 · [Pilot and verification](reports/K04/Spark/PILOT.md) · [Native gallery and recordings](reports/K04/Spark/pilot/README.md) · [Frame coverage](reports/K04/Spark/coverage.md) · [Execution state](reports/K04/Spark/STATE.md)

The owner confirmed the 96 design references and added a shared theme requirement for pages without a dedicated design. Eight pilot views are ready for review. All existing routes inherit Spark White and use matching artwork. The 30 project keys resolve to original Spark illustrations. The exact printed tracking reference is preserved.

Version 0.4.1 (6) was installed and verified on Kitsue_K01. 29 JVM and five emulator tests passed. Both [app](https://github.com/Balashanmugam30/kitsue/actions/runs/53106125832) and [instrumentation](https://github.com/Balashanmugam30/kitsue/actions/runs/53106424141) commits passed CI. Memory and frame pacing need work. Physical camera, AR, bench and assistive-technology acceptance are pending. Broader design implementation awaits visual approval.

---

# Kitsue K03 · Conditional pass

29 December 2026 · [Evidence gallery](reports/K03/evidence/README.md) · [Regression results](reports/K03/test-results.md) · [Release decision](reports/K03/release-readiness.md) · [Phone and bench checklist](reports/K03/physical-validation-checklist.md)

## 1. Executive verdict

**Conditional pass for internal inspection.** The upgraded notebook, student journey and local planner work in the tested environments. Recognition, physical validation and performance gates remain open. No production release.

## 2. Implementation scope

K03 covers data recovery, project history, stock validation, offline candidate classification, marker freshness, board-specific compilation, portfolio exports, planner interaction, performance work and regression evidence. The Java Views app remains primary. Today, Explore, Lens, Projects and You retain Porcelain & Ember.

## 3. Protected baseline

The [baseline audit](reports/K03/baseline-audit.md) confirmed the expected clean [K02 delivery](https://github.com/Balashanmugam30/kitsue/commit/9eeac18d81a0fa2a5747e38d681a04fd8d9b8201), its [earlier report](https://github.com/Balashanmugam30/kitsue/blob/9eeac18d81a0fa2a5747e38d681a04fd8d9b8201/report.md) and tested implementation 32e75a5. Prior branches are preserved.

## 4. Branch and commits

[Balashanmugam30/kitsue](https://github.com/Balashanmugam30/kitsue) · [k03/reliability-and-completion](https://github.com/Balashanmugam30/kitsue/tree/k03/reliability-and-completion) · [Tested implementation c74cc468a3a47ab1405fc2553c970c317bcff434](https://github.com/Balashanmugam30/kitsue/commit/c74cc468a3a47ab1405fc2553c970c317bcff434). The subsequent delivery commit contains this report, documentation and evidence only. [Delivery history](https://github.com/Balashanmugam30/kitsue/commits/k03/reliability-and-completion/).

## 5. Tools and skills

The [tool record](reports/K03/checkpoints.md) links commands and outputs from Git, Android profiling, CameraX review, Python training, Arduino CLI, security checks, Playwright, axe, Chrome DevTools and Lighthouse. Training used CPU. No physical device session.

## 6. K02 correction register

[Defects D01–D15](reports/K03/defect-register.md) distinguish corrections, mitigations, missed targets and blocked checks. The new failure cases included unsupported symptom handling and keyboard activation during page startup.

## 7. Checkpoints

[Results for C01 through C12](reports/K03/checkpoints.md) include evidence for each step. A completed software check does not count as physical validation.

## 8. Architecture

Android retains its private schema and adds a previous-generation store and asynchronous art decode. Java and Python share knowledge v2. A digest-pinned Java RGB reader runs offline. Next.js is a demonstration using stateless FastAPI recommendations. Nothing synchronises the notebook.

## 9. Dataset rights

[ElectroCom61 v2](reports/K03/dataset-rights-manifest.json) was reused under CC BY 4.0 with credit and documented changes. The [review](reports/K03/dataset-engineering.md) records 2,121 scenes, 12,937 annotations and the rejected alternatives. No new private data or independent phone corpus.

## 10. Split integrity

[Grouped evaluation](reports/K03/evaluation-protocol.md) kept 139 groups separate across 3,550 training, 707 validation and 640 historical evaluation crops. Repeated physical components cannot be ruled out. The reused test set is a development benchmark.

## 11. Competition

[Two measured candidates](reports/K03/model-competition.md) include the K02 grayscale baseline and one RGB challenger. The latter improved coverage and increased false acceptance and compute. No transfer weights or detector were adopted.

## 12. Training

[Reproduction](reports/K03/training-results.md) and [training records](reports/K03/training.json) include the smoke test, seed, CPU configuration and validation sweep. The full run took 124.8 s for 65 epochs. Best validation loss was 0.6164 at epoch 59.

## 13. Selection

Use [rgb-1](reports/K03/model-card.md) as an opt-in experimental aid with a 0.91 cutoff, four stable frames and manual confirmation. No promotion. Retain K02 rollback assets. Size rose from 48,635 to 112,094 bytes.

## 14. Precision, recall and F1

[Evaluation](reports/K03/model-evaluation.md) counts 212 true positives, 26 false positives and 124 false negatives. Precision moved from 93.55% to 89.08%, recall from 8.63% to 63.10%, F1 from 15.80% to 73.87%. All three final values miss the 90%, 80% and 84% targets.

## 15. Per-class results

All seven families have true positives. Gas 12/45 and sonar 12/27 miss the 60% recall threshold. [Supports, intervals and per-family scores](reports/K03/model-evaluation.md) · [Confusion matrices](reports/K03/metrics.json).

## 16. Unknown rejection

[Experimental comparison](reports/K03/model-competition.md) shows 20/304 unknowns accepted (6.58%) versus 2/304 (0.66%) in K02. The limit was 2%. Six further false positives were wrong known families.

## 17. Detection

No localisation, AP, mAP or object count results. This is single-object classification on manually framed crops. No crowded-scene accuracy claim.

## 18. Export and parity

[Android replay](reports/K03/mobile-inference.md) reproduced exported aggregate counts including 294/336 known top-1. Final prepared-input median/p95 rose from 0.343/0.521 ms to 5.443/7.971 ms. The experimental Java reader uses signed int8 weights and floating-point calculations.

## 19. Lens

[CameraX](reports/K03/lens-integration.md) uses a square shared viewport, frame expiry, rotation-aware sampling and bounded analysis. The [40-sample virtual run](reports/K03/mobile-inference.md) measured 41.786 ms inference p95 and 63.290 ms sampling plus inference p95. Phone end-to-end latency and a positive real camera hand-off remain unverified.

## 20. ARCore

[Implementation review](reports/K03/ar-validation.md) covers the 120 mm printed reference, duplicate frame handling and scope of recorded results. [Task boundaries](reports/K03/spatial-task-matrix.md) keep placement manual. The print cannot establish connectivity or safety.

## 21. Physical AR

The [emulator recording](reports/K03/evidence/android-fallback.mp4) shows service unavailable and working manual instructions. No supported phone trials. Acquisition, registration, tracking, false marker decisions and scale remain unmeasured.

## 22. Engineering knowledge

[Structural validation](reports/K03/knowledge-validation.md) covers 73 parts, 30 plans, 25 directed relationships and 12 troubleshooting flows. Only 12 entries have illustrative prices. Unknown costs remain explicit.

## 23. Uno and ESP32 compilation

[All five builds](reports/K03/code-compilation.md) exited zero with no compiler warnings, three Uno and two ESP32. Core versions are AVR 1.8.8 and Arduino-ESP32 3.3.13. No board was flashed.

## 24. Smart Swap

[Tally fixture](reports/K03/compatibility-validation.md) changes known due from ₹210 to ₹724 after confirmation. Review covers Wi-Fi constraints, changed parts, D2 versus IO18, cable, code and revision reset. Cancellation leaves the existing plan available.

## 25. Student workflow

[Workflow map](reports/K03/student-workflow-validation.md) covers discovery, manual ideas, seven ideal labs, troubleshooting and revision-aware Showcase. [Recording](reports/K03/evidence/android-workflow.mp4) shows the actual test journey. Reports distinguish observations from simulations and self-reported completion.

## 26. Storage integrity

[Recovery](reports/K03/data-integrity.md) validates snapshots and preserves the previous generation in a separate private store. Synthetic tests cover invalid data and interrupted writes. Recovery requires review. A portfolio cannot restore the notebook.

## 27. Android performance

[Five runs per build](reports/K03/android-performance.md) on API 34 showed median cold 1,660 → 1,173 ms, hot 256 → 207 ms, frame p95 200 → 150 ms and jank 37.84% → 14.23%. Cold, frame and jank targets remain unmet. First Explore and Today peaks increased.

## 28. Website performance

[Three Lighthouse pairs per build](reports/K03/web-performance.md) showed median mobile performance 98 → 68 and desktop 66 → 92. Mobile TBT 172 → 1,193 ms and desktop 1,672 → 215 ms. Final mobile LCP exceeded 2.5 s twice. Host load differed materially. No field results.

## 29. Backend

[54 API tests](reports/K03/api-validation.md) passed including ownership, persistence, incompatible ideas and duplicate input handling. The service is restricted to local mode. Existing valid contract shapes are retained.

## 30. Accessibility

[Automated checks](reports/K03/accessibility.md) covered keyboard, accessible names, 200% root text, mobile reduced motion and axe assertions. All six final Lighthouse runs scored 100 for accessibility, best practices and SEO. Emulator font scale 1.6× was inspected. Physical TalkBack remains pending.

## 31. Security and privacy

[Security checks](reports/K03/security.md) found no matches in scoped runtime dependency checks. One isolated Pillow advisory remains. [Privacy review](reports/K03/privacy-review.md) covers explicit camera permission, private notebook copies, clipboard exposure and optional services.

## 32. Full regression

[Integrated results](reports/K03/test-results.md) include 29 JVM tests, one Espresso journey, one Android model replay, 54 API, three knowledge, four vision and 18 browser tests. Lint has 0 Android errors and 18 warnings. [Browser evidence](reports/K03/evidence/browsers.json) spans Chromium, Firefox and WebKit.

## 33. Physical device

No authorised physical phone session. [Checklist](reports/K03/physical-validation-checklist.md) includes signature protection, persistence, camera, sustained timing, battery, thermal and accessibility checks.

## 34. Electronics

[Bench validation](reports/K03/physical-bench-validation.md) is blocked. Zero observed builds. Compilation and simulations cannot establish hardware performance or safe operation.

## 35. Remaining defects

Highest risks are false acceptance, misses on gas and sonar, slow first interactions, mobile web blocking, imperfect recovery coverage, and real-device behaviour. [Open items](reports/K03/defect-register.md).

## 36. Blockers

Independent licensed data, approved phone access, physical AR support and a supervised hardware setup are unavailable. No physical trial was substituted with a synthetic pass.

## 37. Release boundaries

[Internal inspection build](reports/K03/release-readiness.md) only. No production signing, distribution, merge or deployment. Follow the documented version and rollback policy.

## 38. Android artifact

studio.kitsue 0.3.0 (4), debug, 6,935,873 bytes. [Installed checksum verification](reports/K03/release-readiness.md) matches apps/android/app/build/outputs/apk/debug/app-debug.apk.

SHA-256 `d2a417e5ab39d7b7a8e84b363b11e4cae71a8c8fbf46e35b48893ec10c0860f0`

## 39. Local services

[Website](http://127.0.0.1:3000/) · [API documentation](http://127.0.0.1:8000/docs) · [Health](http://127.0.0.1:8000/v1/health). All returned HTTP 200 on the owner machine. Restart instructions are in the [runbook](docs/onboarding/RUN-KITSUE.md).

## 40. GitHub delivery

[Actions run 52514986353](https://github.com/Balashanmugam30/kitsue/actions/runs/52514986353) passed native and contracts-and-web on the implementation in section 4. The workflow excludes report and Markdown-only pushes. The delivery commit is identified by the branch tip and owner handoff.

## 41. Owner inspection

Open the visible Kitsue_K01 emulator on Today. Check that the tally project is still at revision 1. Explore the workspace without saving changes, or [watch the isolated fixture](reports/K03/evidence/README.md). On the website open Find a project for my kit and compare plans. The [APK guide](docs/onboarding/ANDROID-BEGINNER-GUIDE.md) explains installation and data protection.

## 42. K04 status

K04 final visual redesign has not started. The existing Android and website design remains intentionally preserved. Await Vesper's independent engineering review and the owner's approval before beginning K04.
