# Measurements · 29 December 2026

## Web

Production Next.js, loopback port 3000, Lighthouse 13.9.1, simulated throttling and headless Chrome with extensions disabled. Same CLI profiles as [K01-R](../K01-R/performance.md). The AVD was paused during isolated Lighthouse sampling and resumed afterwards. [Final extract](evidence/lighthouse.json).

| Profile | Performance | A11y / practices / SEO | LCP | CLS | TBT | Main thread | Bytes |
|---|---:|---|---:|---:|---:|---:|---:|
| K01-R mobile | 100 | 100 / 100 / 100 | 764 ms | .0032 | 53 ms | 1,199 ms | 769,674 |
| K02 mobile | 92 | 100 / 100 / 100 | 817 ms | .0048 | 333 ms | 2,041 ms | 772,136 |
| K01-R desktop | 98 | 100 / 100 / 100 | 826 ms | .0016 | 117 ms | 565 ms | 883,159 |
| K02 desktop | 99 | 100 / 100 / 100 | 917 ms | .0016 | 3 ms | 455 ms | 885,621 |

Transfer grew by 2,462 bytes per profile. One [loaded run](evidence/lighthouse-loaded.json) scored 56/67. Before the image-priority change the isolated runs scored [58/100](evidence/lighthouse-1.json), [90/98](evidence/lighthouse-2.json) and [89/98](evidence/lighthouse-3.json). The last mobile run had 3.45 s LCP. A sync decode hint for the main image and lower priority for six decorative images preserve the intro. The retest met the 90/95 and .1 CLS targets on both profiles. Mobile blocking time and main-thread work remain higher. Machine load and run variance prevent attributing the difference solely to scheduling. [Before](evidence/devtools.txt) and [after](evidence/devtools-final.txt) unthrottled traces measured 502 and 712 ms LCP, both CLS 0. No field INP measurement.

Cold/warm Playwright navigation samples were 444/118 ms and 684,754/6,791 transferred bytes on desktop, 289/181 ms and 720,392/7,091 on mobile. Cache effects, browser versions and viewports differ from Lighthouse.

## Native

API 34 x86_64 Kitsue_K01, 1080 × 2400, host GPU, debug builds, same saved tally project. Force-stop, reset gfxinfo, launch with am start -W, wait two seconds, visit Explore → Lens → Projects → You → Today → Explore → Projects → Lens → Today at 1.35 s intervals, Home, wait one second, start again and collect gfxinfo and meminfo. Times below use TotalTime. Start measures the activity, not completion of every asynchronous operation. [Camera timing](mobile-inference.md).

| Sample | Cold / hot ms | Janky frames | p50 / p95 ms | PSS KiB |
|---|---:|---:|---:|---:|
| K01-R matched route | 790 / 144 | 28 / 247 | 23 / 97 | 94,526 |
| Early K02 | 900 / 110 | 28 / 260 | 27 / 101 | 92,194 |
| Before cache under load | 2,014 / 188 | 63 / 163 | 42 / 250 | 91,050 |
| Before cache, separate run | 1,127 / 229 | 45 / 218 | 34 / 150 | 91,609 |
| Delivered 1 | 1,576 / 227 | 68 / 190 | 40 / 150 | 101,196 |
| Delivered 2 | 1,444 / 188 | 53 / 210 | 34 / 150 | 91,455 |
| Delivered 3 | 1,303 / 232 | 69 / 195 | 42 / 150 | 89,589 |

Median delivered cold start 1,444 ms, foreground 227 ms, p95 150 ms and PSS 91,455 KiB. The regression is unresolved. Late samples shared a Windows host with other local work. The single baseline is insufficient for a causal claim. No physical GPU timing can be inferred from emulator counters. The implementation limits Explore to six results per batch, prepares initial recommendations on the notebook worker and reuses one snapshot until profile or kit content changes. The new invalidation test passes. These changes did not establish a frame-time win. Profile inflation, bitmap upload and draw work under stable load on a phone before accepting performance. No sustained FPS, leak-free, thermal or battery claim.
