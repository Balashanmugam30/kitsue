# Kitsue · K01 engineering report

28 December 2026 · Phase 1 of 3 · Prepared for independent review

## 1. Executive verdict

**CONDITIONAL PASS.** The local foundation is usable. The Android application, public-site source and local API are implemented and have run together with the shared knowledge catalogue. A student can choose or describe a project, check ownership and cost, revise a supported hardware plan, track work and preserve real observations. Independent hardware validation, wider accessibility testing and physical-device performance remain open. K02 has not begun.

## 2. Repository

- [Balashanmugam30/kitsue](https://github.com/Balashanmugam30/kitsue) is public. Its first branch and current default is `k01/foundation`. No other repository was used for delivery.
- [Application revision 5476e9d26663c72587971afe651bf05bd7b8c2ac](https://github.com/Balashanmugam30/kitsue/commit/5476e9d26663c72587971afe651bf05bd7b8c2ac) was pushed and checked with git ls-remote. [Hosted checks passed](https://github.com/Balashanmugam30/kitsue/actions/runs/52241607567).
- [Review baseline 622c5749d01ae8b575509b8a7dcd79338390a5be](https://github.com/Balashanmugam30/kitsue/commit/622c5749d01ae8b575509b8a7dcd79338390a5be) adds setup, research and candidate validation. Remote ref verified. [CI for this baseline](https://github.com/Balashanmugam30/kitsue/actions/runs/52242751662) is recorded in [the evidence](reports/K01/evidence/ci-baseline.json).
- The report and public-safe evidence are a subsequent documentation-only commit. Use `git rev-parse HEAD` and `git ls-remote origin refs/heads/k01/foundation` for that delivery SHA. The workflow excludes Markdown and reports-only pushes. No deployment, release signing or force push.

## 3. Environment

Windows 11 build 26300, i5-13450HX, approximately 23.7 GiB usable RAM, RTX 3050 6 GiB, driver 581.86. Git 2.50.1, gh 2.86, Node 22.20, npm 10.9.3, Python 3.13.6, JDK 21, AGP 9.0.1, Gradle 9.1.0, SDK 36. [Audit](reports/K01/environment-audit.md).

## 4. Skills and tools

Graphify mapped source relationships locally. SQL grammar and a Groovy parse were incomplete. Ponytail informed dependency restraint. Context7 supplied implementation guidance. Impeccable, Unslop, 21st.dev, Inspo, Android testing and permissions guidance informed the implementation. Chrome DevTools, Playwright, Lighthouse, axe, Gradle, Espresso, ADB and GitHub were exercised. Figma identity worked without a supplied file. Docker engine was unavailable. [Detailed matrix](reports/K01/tool-capability-matrix.md).

## 5. Architecture

Android uses Java Views, AndroidX Activity and ViewModel, a private versioned document and CameraX. The backend uses FastAPI, Pydantic and a local SQLite migration with owner-only project endpoints. Next.js serves a demonstration. Shared data is packaged at build time. There is no silent Android upload or sync. The browser sends only an explicit sample-cost check to loopback. [System design](docs/architecture/system-architecture.md) · [Data model](docs/architecture/data-model.md) · [API](docs/architecture/api-contracts.md).

## 6. Feature matrix

| Capability | Status | Verified scope |
|---|---|---|
| Launch and onboarding | Partial | Original mark, brief transitions, skip and profile collection. Native launch is simpler than the web assembly. |
| Today | Implemented | [Next step, progress, recommendations and readiness](reports/K01/evidence/android-today.png) |
| Explore | Implemented | [Search, format, level, stage, budget, hours, solo and ranking](reports/K01/evidence/android-explore.png). Limited inventory of subjects. |
| Idea Studio | Implemented | Two entry paths, user-selected patterns and editable manual plans with original text. No unrestricted interpretation. |
| Blueprint | Implemented | [Architecture path, prerequisites, risks and sequential steps](reports/K01/evidence/android-blueprint.png) |
| My Kit | Implemented | [Exact confirmed models, quantities, working status and notes](reports/K01/evidence/android-inventory.png). No camera identification. |
| Parts and Budget Guardian | Implemented | [Owned, missing, optional, known costs, savings and unknowns](reports/K01/evidence/android-owned.png) |
| Smart Swap | Implemented for one pair | [Trade-offs, cost and dependent changes](reports/K01/evidence/android-compare.png). User confirmation before scope change. |
| Workspace | Implemented | [Persistent project, milestones, history and revision reset](reports/K01/evidence/android-workspace.png) |
| Build | Implemented for curated patterns | Checkable steps, undo and test guidance. Physical execution unverified. |
| Code Studio | Partial | Save and edit starter snippets. No compilation or simulator execution inside app. |
| Troubleshoot | Partial | Pattern-specific risk and retest path. No comprehensive fault tree. |
| Lens | Implemented for K01 | [CameraX virtual camera](reports/K01/evidence/android-lens.png), denial and stop. Recognition, tracking and verification deferred. |
| Lab and Sandbox | Partial | Filter for Experiment and open the interactive one-bit half-adder. No 3D viewer or broader practical lab. |
| Journal | Implemented | [Dated notes and test tags](reports/K01/evidence/android-journal-restored.png). Local photo references implemented, external provider retention unverified. |
| Showcase | Partial | [Revision-linked observations and copyable text](reports/K01/evidence/android-showcase.png). No hosted portfolio or deck export. |
| You | Implemented | Profile, kit, preferences, reduced motion, app settings and local history. |
| Public website | Implemented | [Rendered hero](reports/K01/evidence/desktop.png), [ideas](reports/K01/evidence/ideas.png), [comparison](reports/K01/evidence/kit.png) and [journey](reports/K01/evidence/journey.png). No public hosting. |
| Intelligence and spatial guidance | Deferred to K02 | Contracts, rights assessment and safe default states only. |

## 7. Design verification

36 custom path pairs, three-piece mark, local Manrope, limited frosted controls and opaque technical surfaces. Reviewed responsive screenshots and corrected an intercepting decorative layer, overly thin native text, status contrast and misleading board photography. The site uses a labelled exploded concept render and four credited photos. Repeated computing photography remains noticeable. [Review](reports/K01/design-review.md) · [Sources](docs/design/reference-manifest.md) · [Icons](reports/K01/evidence/icons.png).

## 8. Android verification

Built and installed `apps/android/app/build/outputs/apk/debug/app-debug.apk` (debug signing only). [SHA-256](reports/K01/evidence/apk.sha256). Gradle assembled the APK, passed four Java tests, ran lint with zero errors and 26 warnings, and passed an isolated Espresso journey on Kitsue_K01, Android 14 API 34. Rotation, background return, process restart, camera denial, preview and stop were exercised. No physical phone was connected. Logcat's crash buffer had no Kitsue match. Cold start measured 983 ms, hot return 105 ms. 44 of 144 sampled frames were janky. [Runtime](reports/K01/evidence/runtime-final.txt) · [Tests](reports/K01/test-results.md).

## 9. Web verification

Production build, ESLint, TypeScript and all eight Playwright runs passed. Covered /, fragment navigation and /reference. Axe reported zero violations in the tested route states. [Mobile](reports/K01/evidence/mobile.png) and [desktop](reports/K01/evidence/desktop.png) plus intermediate resize checks. [DevTools](reports/K01/evidence/devtools.txt) showed no console warnings or errors and 18 successful requests. JS transferred 156,856 B across Lighthouse script requests.

| Lighthouse | Performance | Accessibility | Best practices | SEO | LCP | CLS | TBT |
|---|---|---|---|---|---|---|---|
| Mobile | 95 | 100 | 100 | 100 | 2.62 s | 0 | 164 ms |
| Desktop | 100 | 100 | 100 | 100 | 0.71 s | 0.0012 | 0 ms |

These are local lab samples. [Performance detail](reports/K01/performance.md). Field responsiveness and a manual screen-reader audit remain unmeasured.

## 10. Backend and business logic

13 pytest cases passed. Coverage includes startup and reopen, strict validation, owner isolation, host and request-size rejection, manual revision, stale writes, swap dependencies, quantities, uncertainty and ranking. The [live sample](reports/K01/evidence/quote.json) confirmed an owned Uno and computer reduce ₹860 known total to ₹210 due. The optional case is unpriced. An unowned computer without a quote leaves remaining budget unknown. Amounts are illustrative integer paise. The web retry test recovered from an intercepted network failure.

## 11. Research

Eight plans covering seven topics, one academic experiment, thirteen purchasing identities and two closely related hardware walkthroughs. No fully bench-validated guides. Seven publisher-level dataset records, no downloads or training. Four CC BY listings await provenance review and three candidates were rejected for commercial product use pending permission. Open Images and COCO remain broad leads. No authenticated college content. [Academic](docs/research/academic-source-manifest.md) · [Projects](docs/research/project-source-manifest.md) · [Components](docs/research/component-source-manifest.md) · [Datasets](docs/research/dataset-manifest.md) · [Assets](docs/research/asset-provenance.md).

## 12. Security

Local-only owner boundary, parameterised storage, size and host checks, restricted Android permissions, redacted diagnostics and no analytics. No known advisories from production npm or the pinned Python audit. Android dependency scanning remains incomplete. [Security review](reports/K01/security.md).

## 13. Defects

| ID / severity | Reproduction and cause | Fix and retest | Status |
|---|---|---|---|
| K01-01 high | Bootstrap wrapper while distribution URL times out | Used verified local distribution, pinned SHA and validated hosted build | Fixed |
| K01-02 high | Compile/lint with ambiguous imports, unsupported path helper and API 27 navigation attribute | Qualified methods, portable reads and compatible insets. [Gradle](reports/K01/evidence/gradle.txt) | Fixed |
| K01-03 high | Build web with unavailable font subpath and raw root link | Use package index and Next Link. Build, lint and CI passed | Fixed |
| K01-04 high | Tap either entry action on a narrow phone. Grid captured pointer | Disabled pointer handling on decoration. [Eight tests](reports/K01/evidence/playwright.txt) | Fixed |
| K01-05 medium | Cold mobile visit loaded full rover, LCP 4.5 s | Responsive source, high priority and reduced thumbnails. LCP 2.62 s | Improved, monitor |
| K01-06 medium | Navigate and rotate software emulator. Large animated surface | Reduced area to heading, frame misses fell from 35.86% to 30.56%. Device profiling still needed | Open |
| K01-07 high | First hosted native job could not resolve sdkmanager | Check installed platform and use SDK-relative executable. Both jobs passed | Fixed |
| K01-08 medium | Initial native view had thin text, low status contrast and Uno artwork on ESP32 | Set variable font weights, system icon appearance and neutral code image. Reviewed rendered AVD | Fixed |

## 14. Startup

From repository root, after [setup](docs/onboarding/RUN-KITSUE.md), use separate PowerShell terminals.

```powershell
.\.venv\Scripts\python -m uvicorn main:app --app-dir services/api --host 127.0.0.1 --port 8000 --no-access-log
npm --prefix apps/web start
.\apps\android\gradlew.bat -p apps/android assembleDebug
```

[Website](http://127.0.0.1:3000) · [API docs](http://127.0.0.1:8000/docs) · [First Android run and USB instructions](docs/onboarding/ANDROID-BEGINNER-GUIDE.md) · [Troubleshooting](docs/onboarding/TROUBLESHOOTING.md).

## 15. Remaining K02 work

Only after acceptance, evaluate licensed retrieval and detection models, consented data, mobile deployment, uncertainty calibration, ARCore availability, tracking recovery, independent verification and device performance. [Model review](docs/research/model-candidate-evaluation.md) · [AR boundary](docs/architecture/ar-foundation.md).

## 16. Owner actions

Submit the branch and evidence to independent review. Access to an authorised physical Android phone and exact low-voltage hardware will be needed for external validation. No purchase, hosted credentials, signing key or deployment is required to run K01.

## 17. Final acceptance

**CONDITIONAL PASS for foundation review.** [Scenario record](reports/K01/test-results.md) · [Conditions](reports/K01/known-limitations.md) · [Checkpoints](reports/K01/checkpoints.md). No release readiness or intelligent assembly verification is claimed.
