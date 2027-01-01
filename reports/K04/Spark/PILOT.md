# Spark Studio · Android pilot

**CONDITIONAL_PASS · PENDING_OWNER_REVIEW** · 1 January 2027

[Native screens and recordings](pilot/README.md) · [Reference mapping](coverage.md) · [Machine-readable manifest](coverage.json) · [Execution state](STATE.md)

## Checkpoints

- **K04-A** · Discovery completed. The starting branch was `k04/pulse-final-experience` at [cd8b1e2](https://github.com/Balashanmugam30/kitsue/commit/cd8b1e2286d1f7e30873a22c8b24f50944503e2c). Pulse 0.4.0 (5) superseded the old K03 report. The baseline was built, launched and measured. Existing untracked Pulse evidence was left alone.
- **K04-B** · Pip and the Spark material and type studies are ready for review. The owner confirmed the ordered S01–S96 source selection.
- **K04-C** · Eight native pilot compositions cover S01, S02, S07, S09, S19, S34, S39 and S67. On 1 January the owner also asked for a consistent theme on all existing pages, including unmatched screens, and new illustrations. All Java Views routes now inherit Spark White. Dialogs, spinners, labs, camera controls, setup, approvals, projects, journal and recovery use the same palette and fonts.
- **K04-D through G** · Pending approval for individual layouts and workflow expansion, full integration, device and accessibility acceptance and release verification. Shared styling does not establish functional parity with 96 states. No merge or deployment. K05 accounts and synchronization have not started.

### Source of truth

The [Stitch project](https://stitch.google.com/projects/8017214804385644314) returned 118 screen instances, 118 HTML files and Spark White via authenticated read-only MCP. S01–S08 use the Final variants. S09–S96 each have one numbered source. All 96 IDs match the canvas. The 16 older versions and six unnumbered studies are excluded. The final connector check also returned 118 instances. No source frame was modified.

The service omitted original screenshots and per-frame creation times. Local previews use rendered HTML with resolved fonts and embedded art. Direct pixel verification against the missing exports remains unavailable. The HTML, original assets, rendered previews and selected ZIP remain private. The manifest separates eight pilot states, five associated views, three model gaps and 80 states awaiting detailed work.

## Inspect the running app

Open the Kitsue_K01 emulator. Today resumes an existing project. Choose Explore to browse, Workshop → Resume project → Smart Swap to compare, or Lens to try the camera. The [walkthrough](pilot/walkthrough.mp4) shows guest onboarding without clearing a saved notebook. Android runs independently of the optional FastAPI service.

Debug 0.4.1 (6) · Android 14 API 34 · `studio.kitsue` · 8,447,721 bytes

```powershell
.\apps\android\gradlew.bat -p apps/android assembleDebug
adb devices
adb -s emulator-5562 install -r .\apps\android\app\build\outputs\apk\debug\app-debug.apk
adb -s emulator-5562 shell am start -W -n studio.kitsue/.MainActivity
Get-FileHash .\apps\android\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256
```

Delivered APK SHA-256 is `84EEF53AA6A4DC9B3ACB0C5C118ABC2CE3CC21EA251E980FBDAC000C47733974`. Rebuilding or signing on another machine may change it. On an Android 8+ phone, enable USB debugging, connect via USB and approve the computer. Substitute the phone serial shown by `adb devices` in both commands. If an existing signature or higher version prevents installation, use a compatible build. Preserve the installed app and its data.

## Visual review

1. **Character and icon.** [Candidate 02](../../../assets/brand/spark/candidates.webp) keeps its two lagoon contacts and expressive eyes at small sizes. Relay’s visor limited facial detail. Scout read as an animal. [Expressions and gestures](../../../assets/brand/spark/expressions.webp) · [Light lockup](../../../assets/brand/spark/lockup-light.png) · [Dark lockup](../../../assets/brand/spark/lockup-dark.png). The adaptive icon uses a separate head composition on cream with a themed silhouette and legacy fallback. The circular launcher was verified on Android. Other shapes were simulated at 24–72 px.
2. **Hierarchy.** Welcome gives the greeting the most room. Today prioritizes the current instruction. The comparison aligns alternatives. Guided Build keeps the next action close to the instruction and acknowledges a successful local save. The dock reserves its height and hides for the input method. Lens removes the illustration when the camera starts.
3. **Correction after review.** Removed the route-specific dark default and pink styling. All pages receive Spark surfaces, including screens with no direct design frame. Project art now covers 30 catalogue entries with 17 original illustrations. The source image for the 120 mm AR marker remains unchanged because it must match the printed target. The measurement label now uses dark lagoon on mist. The editor uses technical type and a light field. Spinners have a visible disclosure mark.
4. **Typography.** A native [Plus Jakarta Sans trial](pilot/screen-jakarta.webp) and [Geist](pilot/screen-today.webp) informed the decision. The trial predates the art replacement. Geist keeps numeric and heading details clear on compact Today. An optimization that flattened weights was rejected after inspection. Weight settings now apply directly to each view. Geist uses 42 sp display, 31–34 sp titles and 18–21 sp sections at 705. Body and support use 14–16 sp at 470, actions 14–16 sp at 655, and dock labels 12 sp at 510 or 700. IBM Plex Mono handles technical labels, revision data and code. Rupee displays preserve paise as the underlying unit.
5. **Color and motion.** Paper #FCFDFB, ink #182522, mist #E6F5F0 and tangerine #FF7838 follow Spark White. Deeper #12666A improves small technical text. Upper-left light, contact shadows, a raised tangerine lip, translucent dock and opaque fallback convey depth. Pip uses articulated body, eyes, limbs and mouth, 17 named states, irregular blinking, bounded gestures and hidden-window cleanup. Only pilot events are mapped so far. Navigation moves the dock indicator and translates content without fading a full scroll surface.

## Provenance and architecture

[Character renderer](../../../assets/brand/spark/render.py) uses NumPy and Pillow. [Component renderer](../../../assets/brand/spark/components.cjs) builds original vector geometry and uses local Chromium to export bounded transparent WebP files. No web runtime or downloaded Stitch screens ship as UI. Existing assets retain their [credits](../../../docs/design/asset-manifest.md). [Geist](https://github.com/vercel/geist-font) is bundled with its [OFL](../../../apps/android/app/src/main/res/raw/geist_license.txt) alongside the existing technical font.

MainActivity hosts the Java Views router. Spark and Studio compose screens. OrbitDock and Workbench provide shared navigation, illustration caching and lighting. Notebook owns snapshots and preferences. Engine and Experiments retain the versioned knowledge. InspectionActivity coordinates camera permission for LensActivity and PlacementActivity. CameraX and ARCore dependencies remain unchanged. Java 17, min SDK 26, compile and target 36, AGP 9.0.1. No new Android runtime dependency.

| Status | Tools |
| --- | --- |
| Used | Stitch MCP, local Playwright and Chrome for HTML and mask references, Product Design audit, Impeccable, anti-slop, Unslop, typography, accessibility and Android intent and permission guidance |
| Used | Git and GitHub CLI, Actions, Gradle, lint, ADB, Espresso, UI Automator, screenrecord, FFmpeg, gfxinfo, meminfo and repository validation |
| Available, unnecessary here | Figma, Inspo, Context7, Graphify, Ponytail and image generation |
| Reviewed, unused | [Stitch skills](https://github.com/google-labs-code/stitch-skills), [Rive](https://rive.app/docs/runtimes/android/android) and [Lottie](https://github.com/airbnb/lottie-android). Native layers fit the authored assets |
| No result available | Original Stitch screen bitmaps, physical bench and AR testing, Macrobenchmark, Android Studio profiler, a new full dependency advisory scan and independent security audit. Web metrics were excluded from native performance claims |

## Security and accessibility

Reviewed against [OWASP MASVS](https://mas.owasp.org/MASVS/), [Android permission handling](https://developer.android.com/training/permissions/requesting) and [intent guidance](https://developer.android.com/privacy-and-security/risks/intent-redirection). MainActivity is exported for launch. Inspection activities remain explicit and private. AndroidX adds a DUMP-protected profile receiver. Camera is optional. No new exported provider, permission, network client, export path or backup setting. The analyzer closes images in finally, checks generation and stops on pause. Only an emulator’s synthetic room appears in evidence. No customer camera frames were collected. Repository validation and exact credential searches covered staged changes and every unpacked APK entry. Signing, dependency freshness, audience review and independent security acceptance remain open.

Selected text contrasts from solid colors were 15.52:1 for ink on paper, 6.90:1 for supporting text, 6.57:1 for lagoon, 5.99:1 for ink on the deep end of the orange control and 9.16:1 for the active dock. Tested portrait, temporary 880×1760 compact size, 130% system text, rotation and keyboard. Restored system settings. Portrait and landscape support scrolling. Landscape leaves less room below the stage. Reviewed 48 dp controls, headings, selection, accessible names, save announcements and reduced motion. Full TalkBack order, switch access, keyboard traversal, three-button navigation and every transparency combination still require acceptance.

## Verification

- **PASS** · Gradle assembleDebug, testDebugUnitTest and lintDebug. 29 JVM tests passed. Lint reported 0 errors and 71 warnings. These include 53 unused resources, two touch accessibility warnings, dependency notices, a legacy launcher shape, custom-view tooling constructors and localization. Pulse's touch listener returns false and the carousel has previous and next buttons. Manual assistive technology testing remains open.
- **PASS** · PilotTest in 22.086 seconds. Guest entry, first-use heading, navigation, comparison, step save and undo, Lens and recreation. The test also verifies all project asset keys and the unmatched page fallback. The knowledge validator counted 30 plans and 73 components.
- **PASS** · JourneyTest in 59.025 seconds. Onboarding, confirmed kit ownership, project creation, cost savings, manual placement, simulated output, cancel and confirm swap, build, code, troubleshooting, journal recovery after recreation and revision cancellation.
- **PASS after retest** · Three GalleryTest cases in 48.415 seconds. The first run tried to scroll before the idea form settled. Capturing its initial state before scrolling fixed the test. Recovery cancel and confirm, empty search, validation, 18 destinations and seven lab selections were exercised on a disposable notebook. Lab captures do not establish physical accuracy.
- **PASS on emulator** · Deny, retry, grant, uncertain result in a synthetic room, stop and manual selection. **BLOCKED on physical hardware** · unseen parts, real ARCore tracking, bench tests and sustained physical-device performance. No electrical safety determination or automatic addition to inventory.
- **PASS** · Tracked-file validation, knowledge validation and credential comparison against 618 APK entries. [App CI](https://github.com/Balashanmugam30/kitsue/actions/runs/53106125832) and [test CI](https://github.com/Balashanmugam30/kitsue/actions/runs/53106424141) both passed the API/contracts and native jobs.

Use `-PisolatedTest` to build the test-only application `studio.kitsue.qa.r` and its test APK. Use the AndroidJUnitRunner with `-e gallery yes`. Start PilotTest with a fresh isolated notebook. JourneyTest starts with a separate fresh isolated notebook, then GalleryTest runs against that populated fixture. Only the isolated test package was reset. The normal application was updated with `install -r` and retained its notebook. Installed base APK and local artifact digests matched. The final foreground check returned `studio.kitsue/.MainActivity`.

## Performance

Same named Android 14 emulator, debug builds, 1080×2400. Each sample used a process cold start and six equivalent destination switches with 1.25 s between taps. Measurements use Activity Manager TotalTime, gfxinfo frame timing and app meminfo after navigation. Baseline and final runs were in different emulator sessions. Results vary with host load and graphics translation.

| Median of three | Pulse 0.4.0 | Spark 0.4.1 |
| --- | ---: | ---: |
| Cold start | 1,697 ms | 826 ms |
| Frame p50 | 32 ms | 29 ms |
| Frame p95 | 150 ms | 117 ms |
| Janky frames | 17.93% | 18.75% |
| Total PSS | 64,052 KiB | 147,620 KiB |

The final cold runs were 839, 826 and 820 ms. A hot foreground return took 136 ms. A later idle sample showed 98,806 KiB PSS and one activity. Memory remained above baseline. Bounded gestures, removal of the page-wide opacity layer, and limiting background animation reduced unnecessary redraws. Earlier intermediate builds varied dramatically. A loaded emulator recorded median 1,909 ms cold and 90.48% jank. After a fresh boot that intermediate build showed 2,520 ms cold and 28.07% jank. Different boot states and asset revisions limit causal conclusions. Frame pacing and memory remain unresolved. Recheck with a controlled hardware benchmark and repeated-navigation allocation profiling before release.
