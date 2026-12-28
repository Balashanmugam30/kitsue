# Performance observations

[Lighthouse lab summaries](evidence/lighthouse.json) for the production server. A single measured run per mode after a media change. Local browser profiles and concurrent workloads affect timing. No field INP data.

| Mode | Performance / accessibility / best practices / SEO | FCP | LCP | CLS | TBT | Transfer |
|---|---|---|---|---|---|---|
| Mobile | 95 / 100 / 100 / 100 | 820 ms | 2,621 ms | 0 | 164 ms | 500,412 B |
| Desktop | 100 / 100 / 100 / 100 | 240 ms | 711 ms | 0.0012 | 0 ms | 718,785 B |

The first mobile run measured 82 performance and 4.5 s LCP. A 76,442 B mobile rover, elevated fetch priority and smaller discovery photos brought mobile LCP near the 2.5 s target. Desktop initially scored 99. Mobile has room to improve. The final [unthrottled DevTools trace](evidence/devtools.txt) recorded LCP 262 ms, CLS 0.00 and no warning/error console entries. Main-thread totals from Lighthouse were 1,423 ms mobile and 361 ms desktop. See JSON for transferred script sizes. Playwright recorded cold and warm resources, wheel deltas in both directions, browser tab recovery, sizes from 320 to 1440, landscape and reduced motion. No video or WebGL pipeline. Desktop emulation cannot establish phone thermal behaviour.

| API 34 emulator sample | Cold start | Janky frames | P50 / P95 | PSS |
|---|---|---|---|---|
| [First](evidence/runtime.txt) | 943 ms | 52/145 (35.86%) | 34 / 200 ms | 83,372 KiB |
| [Final](evidence/runtime-final.txt) | 983 ms | 44/144 (30.56%) | 32 / 150 ms | 83,959 KiB |

The route covered Today → Workspace → Smart Swap → rotation → task recovery. Final hot return was 105 ms. Cold startup was under the internal 2 s goal. Frame pacing missed the 16.7 ms target. The second sample follows removal of full-page alpha animation. This is not a controlled benchmark. The emulator uses software graphics. Measure main-thread layout, bitmap decode and long lists with a physical trace before release. No Kitsue entry appeared in the crash buffer during the sampled session.
