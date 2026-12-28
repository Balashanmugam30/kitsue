# K01-R checkpoints

## R0 · Foundation

Local and remote k01/foundation resolve to a79ff4bc9bc8e7b0062f647f191fd3fc13d09110. Created k01-r/visual-experience from a clean tree. [Prior site](../K01/evidence/desktop.png) · [Prior workspace](../K01/evidence/android-workspace.png) · [Prior runtime](../K01/evidence/runtime-final.txt).

Replace web presentation, graphic assets, native Activity presentation, theme and launcher resources. Preserve studio.kitsue, Notebook v1 and Engine projections, exact-model catalogue, permission callbacks, CameraX lifecycle, local API and SQLite contracts. Reuse full K01 tests, adapting visible selectors for redesigned paths. K01 had 26 lint warnings, 44/144 janky frames and mobile LCP of 2.62 s.

## R1 · Art direction

Compared Assembly Path, Intelligent Junction and From Parts to Whole at small size and in one ink. Chose the last for its closed silhouette, open slots and central pin. Paired Sora and Inter. Exported 42 path-matched native and web glyphs. [Artwork and rights](../../docs/design/asset-manifest.md)

## R2 · Optical trials

Compared the [filtered tray](evidence/web-glass.png) to a [flat control](evidence/web-flat.png) and [quiet mode](evidence/web-quiet.png). Verified the [isolated API 34 capsule](evidence/android-optics.webp) and [final reduced preference](evidence/android-reduced.webp). The software graphics prototype ran poorly. Switched only the dedicated AVD to host graphics, then measured the original and redesigned app in the same environment.

## R3 · Public site

Captured opening, mid, expansion and arrival in both aspect ratios before checking the rest of the experience. Corrected mobile action wrapping, residual edge media and footer bleed. Recovered the shared catalogue import by setting the development bundler root to the repository.

## R4 · Primary native routes

Installed the prototype in a test package. Verified onboarding, Today, the optical Lens environment, Projects and You on the emulator before completing the secondary flows. Confirmed Explore and all dock destinations in the navigation recording. Early captures caught stale screens during a slow run. Recaptured the relevant views.

## R5 · Secondary workspaces

Kept the K01 Engine, Notebook, API and catalogue unchanged. Added visual groups, revision-aware next steps, a circuit drawing, standalone code and troubleshooting routes and expandable sections. Updated the existing installation with adb install -r. Restored the normal application ID after the isolated Espresso build.

## R6 · Integration

Compared app frame counts and memory, checked permissions and camera start/stop and tested font scale, navigation modes, rotation and process restart. Both the UI and the timing of evidence collection were checked. The first local browser suite was interrupted under load. Repeated against production in isolation. A direct-link regression test located an early fragment resolution issue. [Results](test-results.md)

## R7 · Review

Code revisions 18e02ce, 61d1f4e, 55258ab and 8a6021f are on the correction branch. [Runtime gallery](evidence/README.md) · [Report](../../report.md) · [CI](https://github.com/Balashanmugam30/kitsue/actions/runs/52320088600). No merge or deployment.
