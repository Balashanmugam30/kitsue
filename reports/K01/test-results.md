# Verification results

All commands and scenarios refer to the 28 December 2026 run. [Runbook](../../docs/onboarding/RUN-KITSUE.md) contains commands. Fixtures are synthetic.

| Scenario | Outcome | Evidence and limit |
|---|---|---|
| A · Start without an idea | Passed on AVD | Espresso saved onboarding, found Pocket tally, opened a workspace and inspected parts. [Blueprint](evidence/android-blueprint.png) |
| B · Original idea | Passed for manual and template previews | Espresso created and revised a manual plan, checked original retention. Browser exercised manual then rain template. [Tests](evidence/playwright.txt) |
| C · Ownership | Passed | [Inventory](evidence/android-inventory.png), [Parts](evidence/android-owned.png), [API projection](evidence/quote.json). Confirmed Uno removed from purchase. Unknown computer cost kept separate in the screenshot. |
| D · Smart Swap | Passed for two supported board patterns | [Comparison](evidence/android-compare.png). Espresso cancelled then confirmed. API asserted changed code, path, BOM, target, steps, risk, level, capabilities and stale revision rejection. |
| E · Budget | Passed with illustrative prices | Java and Python tested ranking reversal, partial quantities, missing prices and unconfirmed stock. Browser confirmed ₹210 → ₹860 → ₹724. |
| F · Persistence | Passed for tested flows | [Restart](evidence/android-restart.png), [restored journal](evidence/android-journal-restored.png), recreation in Espresso and reopened API. |
| G · Lens | Passed on virtual rear camera | [Permission and preview events](evidence/events.ndjson), [virtual scene](evidence/android-lens.png), [stopped](evidence/android-stopped.png). No physical or camera-less device test. |
| H · Access and responsiveness | Partial | [Mobile](evidence/mobile.png), [desktop](evidence/desktop.png), [rotation](evidence/android-landscape.png). Axe reported no violations on / and /reference across both projects. No TalkBack or physical phone audit. |
| I · Recovery | Passed for tested failures | Playwright intercepted API failure then retried live. [Background recovery](evidence/android-recovery.png). No destructive storage fault injection. |
| J · Documentation | Passed with QA data | [Journal](evidence/android-journal.png), [Showcase](evidence/android-showcase.png). No student measurement supplied. A labelled test observation was kept separate from proposed steps. |

13 pytest cases, 4 Java unit tests, 1 multi-step Espresso journey and 8 Playwright cases passed. FastAPI TestClient emitted a Starlette deprecation warning about httpx. Android lint 0 errors and 26 warnings. [Gradle](evidence/gradle.txt), [Java](evidence/java-tests.json), [lint categories](evidence/android-lint.json), [API](evidence/api.txt), [web build](evidence/web-build.txt), [CI](evidence/ci.json). No real bench build or sensor data was used.
