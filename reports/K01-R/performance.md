# Runtime measurements · 28 December 2026

## Web

Lighthouse 13.9.1 ran against the local Next.js production build on port 3000 with simulated throttling, headless Chrome and extensions disabled. One mobile and one desktop run on the product build at 61d1f4e. The subsequent secondary route animation change does not affect the measured home page. [Metric extract](evidence/lighthouse.json) · [Separate DevTools trace](evidence/devtools.txt)

| Lab | Performance | Accessibility | Best practices | SEO | FCP | LCP | CLS | TBT | Main thread | Transfer |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Mobile | 100 | 100 | 100 | 100 | 764 ms | 764 ms | 0.0032 | 53 ms | 1,199 ms | 769,674 B |
| Desktop | 98 | 100 | 100 | 100 | 212 ms | 826 ms | 0.0016 | 117 ms | 565 ms | 883,159 B |

K01 measured mobile 95 and desktop 100 with 500,412 and 718,785 bytes respectively. The new image set increased transfer by 269,262 and 164,374 bytes. Desktop performance fell two points, still above 95. Mobile LCP improved from 2,621 ms. These single runs do not establish causation. A fresh DevTools navigation at 1× CPU and unthrottled network measured 476 ms LCP and 0.00 CLS. No warning or error console entries on that navigation. No field or real-user INP claim.

Use the following from apps/web while the production server runs.

```powershell
npx lighthouse http://127.0.0.1:3000/ --form-factor=mobile --chrome-flags="--headless=new --disable-extensions --no-first-run" --output=json --output-path=../../.local/mobile.json
npx lighthouse http://127.0.0.1:3000/ --preset=desktop --chrome-flags="--headless=new --disable-extensions --no-first-run" --output=json --output-path=../../.local/desktop.json
```

## Android

Kitsue_K01 API 34 x86_64, 1080 × 2400. Host graphics used the Android Emulator OpenGL ES translator on the NVIDIA RTX 3050. The existing installed K01 build and K01-R were sampled with the same saved Uno project. Cold start with am start -W -S, open workspace, Smart Swap, landscape, portrait, Home, then foreground with am start -W. Record dumpsys gfxinfo and meminfo after return. The counts cover the sequence, including startup, two rotations and automated input. No 60 Hz claim.

| Sample | Cold | Foreground wait | Janky | Legacy | p50 | p95 | PSS |
|---|---:|---:|---:|---:|---:|---:|---:|
| [K01 host GPU](evidence/perf-foundation.txt) | 1,401 ms | 35 ms¹ | 26/147 (17.69%) | 47.62% | 18 ms | 81 ms | 75,488 KiB |
| [K01-R host GPU](evidence/perf-redesign.txt) | 770 ms | 223 ms | 27/215 (12.56%) | 61.86% | 23 ms | 125 ms | 101,481 KiB |

¹ The old am sample reported UNKNOWN launch state. Only the new foreground sample explicitly reported HOT, with TotalTime 219 ms. The later signing-compatible reinstall started in 1,003 ms.

More frames were presented. The standard jank proportion dropped by 5.13 percentage points while absolute janky frames increased by one. Median and p95 rose by 5 and 44 ms. PSS rose by 25,993 KiB. The higher legacy ratio and tail latency are outstanding costs. Monitor decoded textures, layout work and draw cost on a physical device.

The [original K01 software run](../K01/evidence/runtime-final.txt) reported 44/144. The isolated optical prototype had 68/74 janky frames on software graphics during a heavily loaded session and 7/155 with host GPU. These prototype runs have different workloads and cannot establish an app-level speedup. The software emulator also showed a System UI timeout. Changing the renderer and separating the heavier checks allowed verification to continue. A bounded image cache, matching strip shader, cancellable short animations, reduced effects and no per-frame captures limit the work. There is no physical profiler trace.
