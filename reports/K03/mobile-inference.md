# Android inference measurements

Standard RGB asset SHA-256 `65082ce948734ecc074b9f9902ff6f6e5af9d89b2a472aa504d21ec619c7f7bb`. [Registry](../../packages/vision/active.json) · [Android test](../../apps/android/app/src/androidTest/java/studio/kitsue/MobileModelTest.java) · [K02 control](../K02/mobile-inference.md). Debug Java CPU, API 34 x86_64 AVD on the [Windows host](baseline-audit.md). Each prepared run used all 640 frozen crops, outside the live camera loop.

| Timed work | n | Median ms | p95 ms |
|---|---:|---:|---:|
| K02 24×24 Y forward | 640 | 0.343 | 0.521 |
| K03 32×32 RGB first replay | 640 | 5.706 | 8.152 |
| K03 final replay | 640 | 5.443 | 7.971 |
| Final virtual camera preprocessing | 40 | 4.783 | 20.530 |
| Virtual camera network computation | 40 | 7.796 | 41.786 |
| Sample plus forward pass | 40 | 13.391 | 63.290 |

Both Android runs returned 294/336 top-1, 212 true accepts, 26 false accepts, 20/304 unsupported accepts. These match the [export aggregates](model-evaluation.md). No claim of bitwise equality. Private test input was transferred only to the isolated app. No crops are included.

For context, one [K02 virtual session](../K02/mobile-inference.md) recorded 213 ms to load, 7,211 ms to first frame and 3.040 ms inference p95 for 40 samples. The host loads differ. K03 has a higher model cost. One cold K03 virtual camera session measured 1,495 ms model load and 7,923 ms to first frame from start. This session overlapped local builds and screen recording. The last three rows omit display, callback latency, capture queues and the stability window. Their p95 values cannot establish phone inference ≤50 ms or end-to-end ≤100 ms. No phone timing, battery or thermal result.
