# Kitsue K01-R · Engineering review

28 December 2026 · [Inspect Android and browser evidence](reports/K01-R/evidence/README.md) · [Run locally](docs/onboarding/RUN-KITSUE.md)

## 1. Executive verdict

**CONDITIONAL PASS.** The redesigned Java app upgrades the existing installation, the browser demo serves all eight sections and the API contract is unchanged. Ready for Vesper's independent review. Owner visual approval, physical-device and bench verification remain open.

## 2. Repository and revisions

[Balashanmugam30/kitsue · k01-r/visual-experience](https://github.com/Balashanmugam30/kitsue/tree/k01-r/visual-experience) branches from [a79ff4b](https://github.com/Balashanmugam30/kitsue/commit/a79ff4bc9bc8e7b0062f647f191fd3fc13d09110). The [identity and Android work](https://github.com/Balashanmugam30/kitsue/commit/18e02ce88b40e6540a439a8c604f0cde0edb86e6) precedes the [website](https://github.com/Balashanmugam30/kitsue/commit/61d1f4effb98189c5a614a67280390dadcf8a1a5), [deep link fix](https://github.com/Balashanmugam30/kitsue/commit/55258abf5209ee97fd23eed9332b23c4aadde5af) and [contrast and scroll regression fix](https://github.com/Balashanmugam30/kitsue/commit/8a6021fbf67166ddead48bc391932422b52c850c). The report and evidence follow the tested implementation.

## 3. Baseline comparison

| Surface | K01 | K01-R |
|---|---|---|
| Website | [Rover beside the headline](reports/K01/evidence/desktop.png) | [Centred type and studio portal](reports/K01-R/evidence/desktop-portal.webp) |
| Native | [Text-heavy workspace](reports/K01/evidence/android-workspace.png) | [Project image, next step and tucked-away tools](reports/K01-R/evidence/android-workspace.webp) |
| Identity | Cube and purple gradient | Interlocking shells, centre pin and Porcelain & Ember |
| Android lint | 26 warnings | 19 warnings, no errors |
| Data | K01 notebook, integer paise, local API | Unchanged Engine, Notebook, catalogue and API source verified by diff |

## 4. Skills and tools

Impeccable, Unslop and the anti-slop guidance informed the reading order, removal of repeated labels and progressive disclosure. Logo-design informed the three-way silhouette and monochrome comparison. Motion-engineering and scroll-storytelling informed the reversible mask, interrupted entrance and reduced-motion path. Android profiling and permissions guidance informed frame sampling, the isolated package and camera checks. Playwright and accessibility guidance informed the keyboard, resize, touch and axe cases.

Graphify and source inspection established the protected data boundary. GitHub provided the Namma benchmark and workflow results. Inspo, 21st, shadcn and Motion were reference inputs. Context7 and Android documentation informed the optical tiers. ImageGen supplied explicitly illustrative editorial imagery. FFmpeg and Sharp prepared assets and evidence. Gradle, ADB, Espresso, DevTools and Lighthouse measured builds and rendered behaviour. No Figma handoff or imported component library is claimed.

## 5. Identity decision

From Parts to Whole won the small-size comparison. Opposed shells and a pin retain the gap and assembly gesture in one ink. [Three explorations](assets/brand/directions.svg) · [Usage and similarity limits](docs/design/brand-identity.md) · [Horizontal lockup](assets/brand/lockup-primary.svg). No trademark clearance is claimed.

## 6. Design system

Porcelain, optical white, ink, steel, silver and restrained Ember carry both products. Small white action text uses a darker interaction colour. Sora and Inter ship locally. The favicon, Android adaptive and themed launcher, splash and animated assembly share the mark. [Tokens](docs/design/design-system.md) · [42 paired glyphs](docs/design/icon-system.md) · [Asset rights](docs/design/asset-manifest.md)

## 7. Reference adaptation

Namma informed lighting and the measured brand landing. Telescope informed split typography and zoom. The expansion, scattered gallery, component morph, pixel reveal, depth and Solaris studies informed the remaining transitions and optical material. [Reference-by-reference decisions and access limits](docs/design/reference-adaptation.md) distinguish inspected previews from demos that presented browser challenges.

## 8. Website sections

| Section | Rendered implementation |
|---|---|
| W01 | [Opening](reports/K01-R/evidence/desktop-portal.webp) → [midpoint](reports/K01-R/evidence/desktop-mid.webp) → [full media](reports/K01-R/evidence/desktop-expanded.webp) → [gallery entrance](reports/K01-R/evidence/desktop-arrival.webp). The same arm illustration remains mounted. |
| W02 | [Finite gallery](reports/K01-R/evidence/desktop-ideas.webp), catalogue filters and thumbnail-to-dialog expansion. |
| W03 | [Idea Studio](reports/K01-R/evidence/desktop-studio.webp) with selectable planning nodes and an editable tab-local draft. |
| W04 | [Regrouped kit](reports/K01-R/evidence/phone-grouped.webp) and [board comparison](reports/K01-R/evidence/desktop-esp.webp). |
| W05 | [Simulated viewport](reports/K01-R/evidence/phone-lens.webp), clearly labelled as a concept. |
| W06 | [Six selectable stages](reports/K01-R/evidence/desktop-journey.webp) tied to one tally build. |
| W07 | [Expandable component inspection](reports/K01-R/evidence/desktop-interactive.webp) linked to the [API check](reports/K01-R/evidence/desktop-retry.webp) in My Kit. |
| W08 | [Brand close and footer](reports/K01-R/evidence/desktop-footer.webp), documentation, privacy and demo links. |

## 9. Android workspaces

All 16 workspaces are reachable. Today, Explore, Lens, Projects and You anchor navigation. Idea Studio and Blueprint feed projects. My Kit, Parts and Smart Swap govern the bill of materials. Workspace leads to Build, Code Studio, Troubleshoot, the half-adder lab, Journal and Showcase. The lab appears on the One-bit adder plan. [Route map](docs/design/android-scene-map.md) · [Every major screen](reports/K01-R/evidence/README.md#android)

## 10. Optical glass

[Architecture and source evaluation](docs/design/liquid-glass-architecture.md). Chromium uses two displacement fields. Firefox and WebKit selected the reflective blur fallback. Android 33+ supports AGSL scene sampling. API 31–32 uses a RenderEffect approximation and API 26–30 a tint and highlight. API 34 rendered the [dock](reports/K01-R/evidence/android-dock.png). The sampled strip comes from the current scene texture. It contains no camera or private screen capture. [Reduced effects](reports/K01-R/evidence/android-reduced.webp) are selectable separately from motion.

## 11. Motion and navigation

The browser intro is session-aware, interruptible and bypassed for fragments or reduced motion. Native scroll controls the portal in either direction. Project dialogs support Escape, history and touch dismissal. The Orbit Dock tracks the selected tab with a short stretching oval. Scene planes recede and enter under a light layer. On stop the animations settle. [Motion rules](docs/design/motion-system.md)

## 12. Functional regression

[Results](reports/K01-R/test-results.md) cover 13 API tests, 4 Android unit tests, the connected Espresso journey and 12 Playwright tests. The Uno estimate falls from ₹860 to ₹210 when owned. ESP32 changes it to ₹724 for the illustrated scenario. Missing prices remain unknown. Confirmed revisions preserve labelled history. The tested camera starts and stops on request.

## 13. Website performance

[Lighthouse](reports/K01-R/evidence/lighthouse.json) scored 100 mobile and 98 desktop performance. Both recorded 100 accessibility, best practices and SEO. LCP was 0.76 s and 0.83 s, CLS 0.0032 and 0.0016. Desktop transferred more bytes than K01. [Trace](reports/K01-R/evidence/devtools.txt) · [Conditions and comparison](reports/K01-R/performance.md)

## 14. Android performance

On the same host GPU the standard jank proportion fell from 26/147 to 27/215. Median frame time rose from 18 to 23 ms and p95 from 81 to 125 ms. PSS rose from 75,488 to 101,481 KiB. The measured redesign cold start took 770 ms. [Performance report](reports/K01-R/performance.md) separates the original software-rendered baseline, optical prototype and application comparison. Physical smoothness remains open.

## 15. Accessibility

[Access checks](reports/K01-R/accessibility.md) cover both display sizes, keyboard return, TalkBack-oriented labels, larger type, landscape, motion, glass and system navigation variants. Axe found no violations on the tested home and reference routes in the final suite. Full conformance remains unverified.

## 16. Security and dependencies

[Review and scope](reports/K01-R/security.md). Production npm audit and the explicit Python requirement audit reported no known findings. OSV returned no matching advisories for 53 resolved Android runtime coordinates. No broad storage access, added telemetry, external API binding or new runtime dependency. Debug credentials, APK, local database and signing material are excluded from Git.

## 17. Defects discovered

| ID | Severity | How to reproduce | Cause |
|---|---|---|---|
| W1 | High | Inspect the opening heading bounds and run axe on the early build. | Positioned children left the heading with no height. Some controls used invalid ARIA combinations. |
| W2 | Medium | At 320 px inspect the component tray, then scroll through the last panel. | Minimum widths and the sticky media boundary exceeded the space available. |
| W3 | High | Open the site directly at /#kit during streamed loading. | Native fragment resolution ran before the target had meaningful dimensions. |
| W4 | Medium | Open a project, dismiss with Escape on mobile, then use Back. | Dialog dismissal and history processing competed for focus. |
| W5 | Medium | In Firefox open Privacy and navigate back and forward. | The old document could be hidden before a transition snapshot was possible. |
| W6 | High | Run axe on /reference at the start of the route transition. | The page faded through a low-contrast state. |
| W7 | Medium | Run the desktop scroll test on a cold GitHub runner. | The previous test assumed a bounding box existed immediately and sampled after a fixed delay. |
| A1 | Medium | Lint the native resources and controls against the minimum SDK. | A style used a newer platform attribute, IDs were compared as ordinary values and signal labels were assembled in code. |
| A2 | High | Follow the adaptive icon lint suggestion and build the merged resources. | AAPT rejected the icon after its API 26 resource qualifier was removed. |
| A3 | Medium | Exercise the animated dock with software graphics under load. | Emulator rendering stalled, including System UI. The contribution of host load versus app work is unresolved. |

## 18. Corrections and retests

| ID | Change | Retest | Status |
|---|---|---|---|
| W1 | Restored heading layout and appropriate control semantics. | [Heading visibility and axe](apps/web/tests/product.spec.ts) on phone and desktop. | Fixed |
| W2 | Let actions wrap, constrain the tray and clip outgoing media. | [Nine widths per engine](reports/K01-R/evidence/browsers.json) and [footer](reports/K01-R/evidence/phone-footer.webp). | Fixed |
| W3 | Resolve the requested location when content is ready, skip intro on deep links. | Direct visit selects My Kit before interacting in both Playwright projects. | Fixed |
| W4 | Coordinate history with dismissal and return focus to the triggering card. | Escape, touch, history and [three-engine focus checks](reports/K01-R/evidence/browsers.json). | Fixed |
| W5 | Move entry motion to the incoming route. | Firefox returned to My Kit and forward to Privacy without page errors. | Fixed |
| W6 | Keep text opaque throughout entry. | The [corrected CI run](https://github.com/Balashanmugam30/kitsue/actions/runs/52320088600) passed the original contrast check. | Fixed |
| W7 | Wait for visible dimensions and poll for expansion and reversal. | Desktop assertion passed locally and on the Linux runner. | Fixed |
| A1 | Guard newer styling, use resource-aware checks and localisable signal labels. | [Build, lint and Espresso](reports/K01-R/test-results.md). | Fixed |
| A2 | Restore mipmap-anydpi-v26. | Debug linking and install succeeded. | Build fixed, lint advisory retained |
| A3 | Use host graphics for both builds and isolate measurements. Keep reduced effects available. | [Timing and memory](reports/K01-R/performance.md). | Host run completed. Physical performance remains open. |

## 19. Remaining limitations

[Full list](reports/K01-R/known-limitations.md). The API 34 emulator cannot settle physical camera, battery, thermal, lower-tier graphics or performance questions. Frame-time and memory regressions need device measurements. Android lint retains 19 warnings. Manual TalkBack, switch navigation, electrical bench checks and owner visual review remain open. A few earlier captures show previous action icons. The browser Lens is illustrative and the Android Lens is a manual preview.

## 20. Runtime screenshots and recordings

[Open the Android and website gallery](reports/K01-R/evidence/README.md) for the workspaces, both viewport sizes, permission states, error recovery, optical comparisons and reduced effects. The QA projects and emulator room are synthetic.

[Android launch](reports/K01-R/evidence/android-launch.mp4) · [Orbit Dock and scene changes](reports/K01-R/evidence/android-navigation.mp4) · [Project navigation](reports/K01-R/evidence/android-project.mp4) · [Website tour](reports/K01-R/evidence/web-tour.mp4)

## 21. Startup and APK

From the repository root in PowerShell, use separate terminals for the two services. [First-time setup](docs/onboarding/RUN-KITSUE.md) includes dependencies. If the services are already running, open [the site](http://127.0.0.1:3000/) and [API documentation](http://127.0.0.1:8000/docs) directly.

```powershell
.\.venv\Scripts\python -m uvicorn main:app --app-dir services/api --host 127.0.0.1 --port 8000 --no-access-log
```

```powershell
npm --prefix apps/web run build
npm --prefix apps/web start
```

In Android Studio open `apps/android`. Use Device Manager to start Kitsue_K01, or run the emulator command in its own terminal. Wait for the phone to finish starting. Use the actual serial shown by adb devices.

```powershell
emulator -avd Kitsue_K01 -port 5562 -no-snapshot -gpu host -camera-back virtualscene
```

```powershell
.\apps\android\gradlew.bat -p apps/android assembleDebug
adb devices
adb -s emulator-5562 install -r .\apps\android\app\build\outputs\apk\debug\app-debug.apk
adb -s emulator-5562 shell am start -W -n studio.kitsue/.MainActivity
```

For USB use a data cable, enable USB debugging on your own handset, accept the computer prompt and replace `emulator-5562` with the authorised serial. Disable debugging when finished. An update needs a compatible signing key. Uninstalling can erase the notebook. If signatures differ, keep the original installation and use its key or a separate emulator. [Android setup and USB steps](docs/onboarding/ANDROID-BEGINNER-GUIDE.md) · [Troubleshooting](docs/onboarding/TROUBLESHOOTING.md)

Local debug APK for `studio.kitsue` 0.1.1 (2) at `apps/android/app/build/outputs/apk/debug/app-debug.apk`. Size 5,915,517 bytes. SHA-256 `654F28E7B1D0CCFA31F34D659122A691F64F3809C26E22BE5849A77BE82E3CA7`. A rebuild may change the digest. This binary stays local.

## 22. GitHub and CI verification

[Initial web and native checks](https://github.com/Balashanmugam30/kitsue/actions/runs/52276449842) passed. The [next run](https://github.com/Balashanmugam30/kitsue/actions/runs/52319609271) exposed W6 and W7. [Both jobs passed](https://github.com/Balashanmugam30/kitsue/actions/runs/52320088600) on 8a6021fbf67166ddead48bc391932422b52c850c, verified on the remote correction branch. Connected Android testing ran locally. The [workflow](.github/workflows/check.yml) ignores evidence-only pushes. Use [branch history](https://github.com/Balashanmugam30/kitsue/commits/k01-r/visual-experience/) for the subsequent report commit and [Actions](https://github.com/Balashanmugam30/kitsue/actions/workflows/check.yml?query=branch%3Ak01-r%2Fvisual-experience) for manual runs. [Checkpoints](reports/K01-R/checkpoints.md)

## 23. Final acceptance status

**CONDITIONAL PASS · Ready for Vesper’s independent review.** The implemented scope covers the new identity, eight web sections, native workspaces, optical tiers, Orbit Dock, persistence, budget and Smart Swap, camera preview, accessibility controls and runtime evidence. Physical testing and visual approval remain outstanding. The correction is isolated on its branch. No merge, deployment, release or K02 work.
