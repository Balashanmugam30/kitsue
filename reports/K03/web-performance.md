# Browser performance · 29 December 2026

[All twelve Lighthouse extracts](evidence/lighthouse.json) · [DevTools trace summary](evidence/devtools.txt) · [Browser matrix](evidence/browsers.json)

Next.js production build on loopback, Lighthouse 13.9.1, headless Chrome, extensions off, default simulated mobile and desktop preset. The API was running and the AVD paused during measurements. Three sequential pairs per code version. The emulator and local services were restarted between batches. All samples retained. These are lab measurements. Host CPU at pair start was 54%, 38%, 2% before and 51%, 57%, 50% after. CPU snapshots do not capture the full run. No field data.

| Profile | Performance | LCP ms | CLS | TBT ms | Main thread ms | Bytes |
|---|---|---|---|---|---|---:|
| K02 mobile | 98 / 69 / 99 | 763 / 763 / 759 | .0032 / .0032 / .0032 | 172 / 3504 / 116 | 1496 / 4737 / 1351 | 772136 |
| K03 mobile | 66 / 86 / 68 | 3240 / 768 / 3301 | .0011 / .0032 / .0011 | 1585 / 555 / 1193 | 3822 / 2678 / 3439 | 772008 |
| K02 desktop | 65 / 66 / 100 | 215 / 213 / 211 | .0016 / .0074 / .0050 | 1850 / 1672 / 69 | 2276 / 2093 / 455 | 885621 |
| K03 desktop | 93 / 91 / 92 | 279 / 281 / 273 | .0050 / .0050 / .0050 | 209 / 238 / 215 | 934 / 998 / 933 | 885493 |

Median performance changed from **98 to 68 mobile** and **66 to 92 desktop**. Median TBT changed from **172 to 1,193 ms** and **1,672 to 215 ms**. All six final runs missed performance 95 and TBT ≤200 ms. Two of three final mobile LCPs exceeded 2.5 s. CLS stayed below .1 and accessibility, best practices and SEO each scored 100 in all runs. [Historical K01-R and K02](../K02/performance.md) mobile TBT was 53 then 333 ms in individual samples. The repeated series shows substantial variance.

The planner now delays mounting the closed form until first opening and retains edited inputs after closing. A callback ref handles early native activation before hydration. Transfer dropped only 128 bytes. Final mobile run three spent 879 ms on script evaluation, 789 ms on layout and 1,576 ms in other work. Lighthouse estimated 52,523 unused script bytes on that load. The evidence cannot assign the regression to a single component. An unthrottled DevTools reload measured LCP 382 ms and CLS 0 with no warnings, errors or issues. These are different measurement conditions. Further isolation of main-thread cost and idle-host comparison are outstanding.

Reproduce from apps/web with the local production services up. Use the same command with --preset=desktop in place of --form-factor=mobile.

```powershell
.\node_modules\.bin\lighthouse.cmd http://127.0.0.1:3000/ --form-factor=mobile '--chrome-flags=--headless=new --disable-extensions --no-first-run' --output=json --output-path=../../.local/lab-mobile.json
```
