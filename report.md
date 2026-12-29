# KITSUE K02 — CONDITIONAL PASS

29 December 2026 · [Android and website gallery](reports/K02/evidence/README.md) · [Engineering records](reports/K02/README.md) · [Start on Windows](docs/onboarding/RUN-KITSUE.md)

## 1. Executive verdict

The local notebook, API and production demo run. The shared rules and tested revision flow work. The classifier misses most known objects. Physical recognition, real marker tracking and bench validation are outstanding. Android frame pacing regressed. These gaps prevent full acceptance.

## 2. Implementation scope

Extend K01-R in place. Keep the five native destinations, visual system and website sections. Add offline recommendations, supported idea matching, bounded hardware alternatives, seven labs, diagnostics, revision evidence, a single-item vision experiment, optional reference tracking and a local browser planner. [Checkpoint ledger](reports/K02/checkpoints.md).

## 3. Protected baseline

[075c56e9dc65348f731d993d856b3191bd59af61](https://github.com/Balashanmugam30/kitsue/commit/075c56e9dc65348f731d993d856b3191bd59af61) on k01-r/visual-experience. [Baseline audit](reports/K02/baseline-audit.md) · [Previous report](https://github.com/Balashanmugam30/kitsue/blob/075c56e9dc65348f731d993d856b3191bd59af61/report.md). Visual approval remains withheld.

## 4. Final branch and implementation commit

[k02/intelligence-engineering](https://github.com/Balashanmugam30/kitsue/tree/k02/intelligence-engineering) · [32e75a519a0f124486375f7a5211d3691cb8bdd7](https://github.com/Balashanmugam30/kitsue/commit/32e75a519a0f124486375f7a5211d3691cb8bdd7) is the final tested implementation. The [report history](https://github.com/Balashanmugam30/kitsue/commits/k02/intelligence-engineering/report.md) identifies the subsequent documentation and evidence delivery. No merge or deployment.

## 5. Tools and skills

[Tool matrix](reports/K02/tool-capability-matrix.md) links CLI, test, browser, Android, profiling, camera, accessibility and dependency evidence. Independent owner review remains pending.

## 6. Architecture

Java Views remains primary. One versioned knowledge release feeds Java and Python. Android keeps local notebook schema 2, loads on a worker and refreshes ranked results after inventory or preference changes. The browser optionally calls stateless /v2 routes. The existing SQLite owner contract is unchanged. The app contains the model and never sends camera frames to the API. [Architecture](docs/architecture/intelligence-architecture.md) · [API, storage and evidence](docs/architecture/K02-integration-contracts.md).

## 7. Feature status

| Capability | Status | Evidence boundary |
|---|---|---|
| Recommendations, quantities and budget | Implemented and verified | Shared fixtures and deterministic rules |
| Idea Studio, search and offline retrieval | Implemented, limited verification | Finite local patterns, missing facts and manual revisions |
| Smart Swap | Implemented and verified | Uno R3 and ESP32 tally pair only |
| Build workspace and code | Implemented, limited verification | Revision flow, Python exercises and AVR compile |
| Interactive lab | Implemented and verified | Seven bounded ideal models |
| Troubleshooting | Implemented, limited verification | Twelve trees and UI inspection, no physical repair study |
| Journal and Showcase | Implemented and verified | Saved notes, simulation and earlier revision evidence |
| Single-item Lens and ARCore tracking | Experimental | Grouped crops, virtual scene and unavailable-service fallback |
| Visible checks | Implemented, limited verification | Ten rule cases, manual placement recording |
| Website | Demonstration only | Browser planner, local calculator and illustrative Lens |
| Phone and component validation | Blocked | No authorised bench or device session |
| Product completion and visual redesign | Deferred | K03 and K04 require review and approval |

## 8. Data provenance

[Knowledge review](reports/K02/data-quality.md) documents 73 structurally validated identities, 30 plans, 25 relationships, 71 source references, 12 priced entries and zero bench certifications. [ElectroCom61 v2](https://doi.org/10.17632/6scy6h8sjz.2) supplied 2,121 images and 12,937 boxes under CC BY 4.0. [Attribution, split and limitations](reports/K02/dataset-evaluation.md). No owner photos.

## 9. Training

The dense baseline abstained. The CPU convolutional model used 3,550 train and 707 validation crops. Best loss 1.271 at epoch 23, stop at 37. Frozen cutoff 0.85. Export uses int8 weights with floating activations, 48,635 bytes. A [second environment](reports/K02/training-results.md) reproduced the records but yielded different weights and lower precision. The reviewed [registered artefact](packages/vision/registry.json) remains bundled.

## 10. Evaluation

[640 test crops](reports/K02/model-evaluation.md), 336 known and 304 unknown. Accepted 31, correct 29, false accepts 2, missed known 307. Precision 93.55%, recall 8.63%, F1 15.80%. Four of seven families had any true positives at this cutoff. Manually boxed inputs cannot demonstrate full-frame detection.

## 11. Android inference

[Optional instrumentation](reports/K02/mobile-inference.md) reproduced the counts. Java forward median/p95 was 0.343/0.521 ms on prepared inputs. Virtual camera inference was 0.865/3.040 ms, 1.815/4.703 ms including sampling. One load took 213 ms and first frame 7.21 seconds. No phone measurement.

## 12. AR and verification

The optional ARCore path uses a 120 mm printed target, tracked pose and distinct frames. [Manual fallback and rule checks](reports/K02/ar-validation.md) passed on their respective fixtures. Tracking on a supported phone remains unverified. Only the print can be automatically verified. Human placement reports cannot establish electrical correctness.

## 13. Recommendation evaluation

Five [predefined profiles](reports/K02/recommendation-evaluation.md) returned expected top choices in both engines. No live student evaluation. Time, budget, missing prerequisites, skill gaps and confirmed inventory affect results.

## 14. Smart Swap

[Compatibility checks](reports/K02/compatibility-validation.md) include ₹210 versus ₹724 with a working Uno and computer. Known difference ₹514. Required Wi-Fi blocks an equivalent downgrade. The confirmed alternative updates code, leads, pins, build instructions, tests and history. Unknown prices stay explicit. All stored amounts use paise.

## 15. Simulation

Logic and adder truth tables, ideal divider, PWM mean, scaled ADC, LED current and invalid input passed their [checks](reports/K02/test-results.md). Recorded simulations remain separate from observations.

## 16. Functional results

44 API tests, 3 knowledge tests, 3 ML smoke tests, portable reference and Ruff passed. 25 Python templates parsed, 19 added demos exercised. Tally, range and heartbeat compiled for Uno, no flashing. [Commands and results](reports/K02/test-results.md).

## 17. Website results

Lint, typecheck, production build and 14 Playwright cases passed. [Chromium, Firefox and WebKit](reports/K02/evidence/browsers.json) returned no page errors or horizontal overflow across ten widths from 320 to 1,920 px. The final [DevTools trace](reports/K02/evidence/devtools-final.txt) reported 712 ms LCP, zero CLS and no console warnings, issues or errors.

## 18. Android results

19 unit tests passed. Lint reported 0 errors and 18 warnings. [Espresso](apps/android/app/src/androidTest/java/studio/kitsue/JourneyTest.java) exercised setup, inventory, cost, placement, simulation, substitution, notes and revisions. A separate app process restart on the AVD restored the notebook. The normal install retained the existing tally revision, ₹210 plus unpriced items and ₹650 saved.

## 19. Performance comparison

[Matched scenarios and variation](reports/K02/performance.md). K01-R versus K02 Lighthouse mobile 100 → 92, desktop 98 → 99. Mobile total blocking time 53 → 333 ms. Android cold start 790 → 1,444 ms, frame p95 97 → 150 ms, PSS 94,526 → 91,455 KiB. Late Android values are three-run medians against one baseline. Host load varied.

## 20. Security and accessibility

[Security](reports/K02/security.md) covers runtime checks, training-tool advisories and private data. Production npm, listed API and checked Maven dependencies returned no known matches. [Axe](reports/K02/accessibility.md) reported zero violations in tested states. Lighthouse accessibility 100/100. Physical TalkBack and large-text review remain open.

## 21. Defects

[Register](reports/K02/defect-register.md) includes out-of-scope placement records, binary transfer truncation, fallback artwork, unnamed fields, web and native latency, classifier misses and research dependencies.

## 22. Corrections

Guard both placement entry and saving, preserve mission and revision, verify the exact binary fixture, reuse existing board assets, name controls, prioritise the main image, prepare initial ranking on the worker and check cache invalidation. Retain manual review on low-confidence results.

## 23. Retest

[CI](https://github.com/Balashanmugam30/kitsue/actions/runs/52444629452), local build, tests, separate Android journey, holdout, performance runs and [screens](reports/K02/evidence/README.md) support the results. Website targets passed on retest. Android speed and reliable recognition remain unresolved.

## 24. Remaining blockers

[Limits](reports/K02/known-limitations.md) include unsupported substitutions, illustrative pricing, unknown operating conditions, ESP32 compilation, device effects, live positive recognition, tracking accuracy and physical operation.

## 25. Physical requirements

[Checklist](reports/K02/physical-validation-checklist.md) covers phone installation, marker printing, minimum parts, independent checks, consent and a grouped field pilot. No physical phone used or purchases made.

## 26. Startup

Follow [Windows startup](docs/onboarding/RUN-KITSUE.md), [Android Studio](docs/onboarding/ANDROID-BEGINNER-GUIDE.md) and [troubleshooting](docs/onboarding/TROUBLESHOOTING.md). Local [website](http://127.0.0.1:3000/), [API docs](http://127.0.0.1:8000/docs) and [health](http://127.0.0.1:8000/v1/health). Open apps/android in Studio. Android runs independently.

## 27. APK and runtime evidence

Standard studio.kitsue debug 0.2.0 (3), min 26, target 36, 6,871,006 bytes. Local SHA-256 `6F8ED4A9DA058AD272C398E229C51D277F683B87C4B691CD5E9A371DE5FCE2BC`. Build signatures and hashes may differ on another machine. [Today](reports/K02/evidence/android-today.webp) on visible Kitsue_K01 API 34, emulator-5562. The installed APK digest matched the local file. The model needs no separate installation.

```powershell
.\apps\android\gradlew.bat -p apps/android assembleDebug
adb -s emulator-5562 install -r .\apps\android\app\build\outputs\apk\debug\app-debug.apk
adb -s emulator-5562 shell am start -W -n studio.kitsue/.MainActivity
```

## 28. GitHub and CI

[Contracts and web](https://github.com/Balashanmugam30/kitsue/actions/runs/52444629452/job/162235802877) and [native](https://github.com/Balashanmugam30/kitsue/actions/runs/52444629452/job/162235803195) succeeded on 32e75a5. Job logs checked. [Workflow](.github/workflows/check.yml) excludes documentation and reports from push triggers. The final evidence commit is checked separately against the remote branch.

## 29. K03

[Remaining work](docs/roadmap/K03-REMAINING.md) is recorded only. Await Vesper's independent review and the owner's approval.

## 30. K04

[Final visual redesign and post-redesign verification](docs/roadmap/K04-FINAL-VISUAL-REDESIGN.md) remain deferred. No visual approval is assumed.
