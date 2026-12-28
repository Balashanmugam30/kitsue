# Verification · 28 December 2026

Windows workstation, loopback Next.js production build and FastAPI, dedicated Android 14 API 34 x86_64 emulator. All app screenshots use synthetic test projects or the virtual room. [Commands](../../docs/onboarding/RUN-KITSUE.md) · [Gallery](evidence/README.md)

| Check | Observed result |
|---|---|
| Shared contract | scripts/validate.py passed. 42 matching icon paths, 8 plans, 13 parts and 7 dataset metadata records. |
| API | Ruff and 13 pytest cases passed, including quantities, unknowns, compatibility, owner access, ranking and change propagation. A Starlette TestClient deprecation warning remains. |
| Website | ESLint, tsc --noEmit and Next production build passed. 12/12 Playwright cases passed in 40.5 s with the managed Chromium channel. Six cases each for desktop and touch mobile with reduced motion. |
| Browser coverage | [Three-engine observations](evidence/browsers.json). Chromium, Firefox and WebKit each tested at 320, 360, 390, 430, 768, 1024, 1280, 1440 and 1920 px. Zero detected horizontal overflow. Keyboard open and Escape returned focus. History returned to #kit then moved forward to Privacy. No page or console errors on those paths. |
| Browser interaction | Cold/warm, tab switch, fit checks, viewport changes, fast and slow wheel input in both directions, intro interruption, zoom, menu tap and Escape, filtering, empty result reset, draft editing, grouping, substitutions, API failure and retry, 404, accessibility and direct links. |
| Native | assembleDebug, testDebugUnitTest and lintDebug succeeded. 4 unit tests passed. AndroidJUnitRunner finished the expanded Espresso journey on Kitsue_K01. The journey passed again after the final resource changes. |
| Device continuity | Installed studio.kitsue 0.1.1 (2) over K01. Cold restart retained Uno, saved revisions and a dated fixture entry. Compared [Today](evidence/android-today.webp), [Projects](evidence/android-projects.webp) and [Journal](evidence/android-journal.webp). No studio.kitsue process crash entry in the sampled crash buffer. |
| Camera | Denial on the isolated installation, launch and stop with existing permission in the main package. Preview uses a virtual room. Camera permission was never added to the browser. |
| Access and performance | [Keyboard, display and axe](accessibility.md) · [Lighthouse and device comparison](performance.md) · [Dependency checks](security.md) |

## Functional checks

The browser fixture includes a computer and IDE. Known cost for the Uno tally was ₹210 with Uno owned, ₹860 without it and ₹724 after switching to ESP32 without an owned ESP32. The native fixture without a confirmed computer correctly shows “+ unpriced items”. The optional case stays separate. The known difference for a student with Uno was ₹514. The alternate plan uses IO18, Micro-B and different leads. The code retains integer paise.

Espresso populated a fresh test profile and inventory, created the Uno workspace, cancelled then confirmed a swap, checked the updated title and price, marked and undid a step, saved code, opened troubleshooting, returned to Build, added a journal entry, recreated the activity, opened Lens and revised a manual idea. Unit tests separately exercise ambiguity, quantities, preference budget and revision reset. The final camera and journal captures show state after process restart. The native app has no network permission. Only the browser cost check calls the API.

## Lint disposition

K01 had 26 Android warnings. K01-R finished with **0 errors and 19 warnings**. Six dependency or plugin notices plus one newer-version notice are outside the pinned build scope. Eleven unused resources are reserved glyphs, the Steel token, licence files and retained K01 imagery. The v26 folder warning is retained because removing the qualifier caused AAPT to reject adaptive icon linking. Fixed the unguarded API 27 style, comparisons on Android resource IDs and concatenated signal labels. No lint baseline or general suppression was introduced.

## Retests

The first desktop/mobile run exposed a zero-height heading, accessibility semantics, layout overflow and an Escape/history race. A later run overlapped other browser workloads and failed navigation timing. Production retesting in isolation passed. Firefox reported skipped snapshot transitions when the previous document was hidden. Entry motion now belongs to the new page. The added regression test then showed a direct fragment could resolve against zero-height streamed content. The final test checks the selected location before interacting with the project and exercises both history directions.

The [Linux run at 55258ab](https://github.com/Balashanmugam30/kitsue/actions/runs/52319609271) caught low contrast during entry on the reference page and a portal measurement before layout. Kept text opaque and checked for positive portal dimensions before testing growth and reversal. Both jobs passed at 8a6021f. The three-browser check was also repeated on that build.

[Known limits](known-limitations.md) · [Latest implementation workflow](https://github.com/Balashanmugam30/kitsue/actions/runs/52320088600)
