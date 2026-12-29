# Lens on Android

**Experimental.** [Model results](model-evaluation.md) · [Java evaluator](../../apps/android/app/src/main/java/studio/kitsue/LensModel.java) · [Instrumentation](../../apps/android/app/src/androidTest/java/studio/kitsue/MobileModelTest.java)

The APK bundles the versioned 48,635-byte model. No download, server or GPU delegate is needed. The Java implementation checks the trusted digest and dimensions, expands signed weights, computes the fixed CNN with float activations and compares against the 0.85 decision threshold. One manually centred, tightly framed item only. A suggested family requires manual identification and confirmation in My Kit. No automatic count, markings, condition or ownership. A wrong label must be dismissed or corrected manually.

## Actual measurements

| Path on API 34 x86_64 | Samples | Median | p95 |
|---|---:|---:|---:|
| Held-out inputs, Java forward pass | 640 | 0.343 ms | 0.521 ms |
| Virtual camera, inference | 40 | 0.865 ms | 3.040 ms |
| Virtual camera, sampling and inference | 40 | 1.815 ms | 4.703 ms |

The optional device test read 369,280 bytes and reproduced the frozen Python counts. Of 336 known crops, 197 were top-1 correct. Accepted predictions comprised 29 correct and 2 false accepts on unknowns. This exercises the actual Java model with prepared arrays. The ordinary suite skips this comparison without the private fixture.

Virtual scene load took 213 ms and the first analysed frame arrived after 7,211 ms in that session. The latter includes camera start and scheduling. The lab remained uncertain on the scene. ImageAnalysis keeps only the latest image, samples no faster than every 150 ms, runs off the UI thread and closes buffers. Backgrounding stopped the preview. Denial exposed retry and return. No physical capture, battery, sustained FPS or thermal claim. Screen evidence shows a generated emulator room only.

## Reproduce the optional test

Prepare the [public split](training-results.md) first. Use PowerShell 7.4+ for binary redirection, a dedicated test AVD and the isolated APK pair from [test results](test-results.md). Direct shell piping through adb can truncate the stream. Use only the generated public crops. Remove the temporary copy after testing.

```powershell
$s = "emulator-5562"
if ((adb -s $s emu avd name | Select-Object -First 1).Trim() -ne 'Kitsue_K01') { throw 'Wrong AVD' }
python tools/vision/mobile.py > .local/vision/eval.bin
if ((Get-Item .local/vision/eval.bin).Length -ne 369280) { throw 'Unexpected holdout' }
adb -s $s shell run-as studio.kitsue.qa.r mkdir -p files
try {
  adb -s $s push .local/vision/eval.bin /data/local/tmp/kitsue-k02-eval.bin
  adb -s $s shell "cat /data/local/tmp/kitsue-k02-eval.bin | run-as studio.kitsue.qa.r dd of=files/k02-eval.bin"
  adb -s $s shell am instrument -w -e class studio.kitsue.MobileModelTest studio.kitsue.qa.r.test/androidx.test.runner.AndroidJUnitRunner
  adb -s $s logcat -d -s KitsueLens:I | Select-Object -Last 4
} finally {
  adb -s $s shell rm -f /data/local/tmp/kitsue-k02-eval.bin
  adb -s $s shell run-as studio.kitsue.qa.r rm -f files/k02-eval.bin
}
```

A positive live camera-to-inventory hand-off is still unverified. The low recall and missing independent test devices prevent reliable recognition claims.
