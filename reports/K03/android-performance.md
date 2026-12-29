# Android recovery · 29 December 2026

[Five runs per version and frame traces](evidence/android.json) · [Earlier figures](../K02/performance.md) · [Host](baseline-audit.md)

Kitsue_K01, API 34 Google APIs x86_64, host graphics, 1080×2400 portrait, normal motion, local debug package, same stored revision. The emulator and local services were restarted between batches. Each repetition force-stopped only the app, reset gfxinfo, started MainActivity with am start -W, waited two seconds and tapped Explore, Lens, Projects, You, Today, Explore, Projects, Lens, Today at 1.35 s intervals. After Home and a one-second wait the same activity resumed. Read framework histograms and meminfo after one further second. Launch time is Activity Manager TotalTime. It excludes time to complete deferred content.

| Metric, median [min–max] | K02 | K03 |
|---|---:|---:|
| Cold ms | 1,660 [1,308–2,566] | 1,173 [957–1,370] |
| Hot ms | 256 [211–302] | 207 [162–225] |
| Frame p50 ms | 42 [42–48] | 31 [30–34] |
| Frame p95 ms | 200 [150–250] | 150 [133–150] |
| Janky frames % | 37.84 [33.33–44.38] | 14.23 [11.24–19.51] |
| Rendered frames | 185 [169–192] | 253 [246–258] |
| PSS KiB | 89,955 [89,047–99,811] | 91,873 [91,707–92,384] |
| Java heap KiB | 7,884 [7,536–8,960] | 7,608 [7,592–7,616] |
| Initial host CPU % | 40 [39–57] | 48 [0–56] |
| Initial free host memory KiB | 2,684,292 [2,656,988–2,711,912] | 3,899,752 [3,456,468–4,027,972] |

With five observations, nearest-rank p95 across runs is the upper endpoint. The framework frame p95 row uses the per-run histograms. Historical K01-R 790/97 ms and K02 1,444/150 ms cold/frame p95 have different host conditions. K03 misses the 1,000 ms cold, 32 ms frame and 10% jank goals. No sustained freeze in the scripted navigation. PSS median rose 1,918 KiB. These short runs restart the process and cannot rule out long-session leaks.

[Workbench](../../apps/android/app/src/main/java/studio/kitsue/Workbench.java) decodes art on a worker with a 12-entry cache, prepares textures and checks the screen generation before applying them. The dock and approved artwork remain. Median slow UI counts fell from 54 to 26, slow bitmap uploads from 2 to 0 and slow draw submissions from 70 to 33. Host load and more free RAM affect the comparison. No isolated causal estimate.

In a separate two-pass dock trace we reset stats at each visit and kept flag-zero rows with positive frame times below 5 s. The JSON keys 0–4 map to Today through You. Each has two visits. First Lens peak fell from 1,054.8 to 203.8 ms and Projects from 894.1 to 88.8 ms. First Explore worsened from 586.2 to 738.6 ms, including up to 562.5 ms between intended vsync and input. First Today rose from 250.4 to 370.6 ms. Scheduling delays and view traversal require further profiling. Some K02 traces overlapped training. Do not extrapolate a sustained frame rate or physical performance.
