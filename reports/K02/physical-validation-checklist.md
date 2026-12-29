# Independent validation still required

**Blocked pending owner-authorised hardware access.** No ownership, AR support or component condition has been assumed. The Windows host and the virtual device were available. Check existing supplies before obtaining anything. No purchases are required for software review.

## Phone and test environment

- [ ] Use an authorised API 26+ Android phone and data cable. For AR also check the [supported list](https://developers.google.com/ar/devices) and Google Play Services for AR. Record model, OS, service version, RAM, lighting and camera resolution privately. Keep serials and raw images out of reports.
- [ ] Use a dedicated test profile with no personal records. Enable USB debugging and trust only the intended PC. Stop at a signing mismatch. Never uninstall to work around it. From repository root run the following in PowerShell.

```powershell
.\apps\android\gradlew.bat -p apps/android assembleDebug
adb devices -l
$phone = Read-Host 'Authorised phone serial'
adb -s $phone install -r .\apps\android\app\build\outputs\apk\debug\app-debug.apk
adb -s $phone shell am start -W -n studio.kitsue/.MainActivity
adb -s $phone shell dumpsys gfxinfo studio.kitsue reset
# Perform the scripted journey, then collect aggregate measurements only.
adb -s $phone shell dumpsys gfxinfo studio.kitsue
adb -s $phone shell dumpsys meminfo studio.kitsue
```

- [ ] Check onboarding, large text, TalkBack, keyboard, reduced motion and effects, airplane mode, rotation during edits, Home, lock, process recreation and offline restart. Check the same project revision and evidence afterwards.
- [ ] Deny, grant once, revoke and retry Lens. Verify release on Home and explicit restart. Exercise back-to-back preview, analysis and placement. Compare cold and warm starts and ten-minute runs for latency, memory, temperature, power and UI responsiveness. Disable USB debugging and revoke authorisation afterwards.

## Minimal bench

- [ ] For the tally, identify an exact Arduino Uno R3, compatible USB cable and computer, known momentary switch, breadboard and two matching jumpers. For swap comparison identify the specified ESP32 variant, its cable and leads. HC-SR04 is only for the separate supported range plan. Verify the exact revision and all ratings against the sources in [knowledge review](data-quality.md).
- [ ] With components disconnected, have a qualified person independently review wiring, levels, current limits and polarity. Never treat a Kitsue observation as clearance to energise. Compile against each exact core before any separately authorised bench run. Record observed button count, bounce, serial events, sensor timeouts and expected versus actual results. Confirm swaps revise code, leads and instructions. No live mains or battery experiments.
- [ ] Print [tray-v1](../../apps/android/app/src/main/res/drawable-nodpi/tray.webp) at 120 mm width, preserving aspect. Measure the print. Try the flat, matte target from multiple distances and angles, bright and dim lighting, partial occlusion, a different print and no print. Test at least ten acquisition/loss cycles per condition. Record lock time, visible drift against a ruler, stability, reacquisition and false decisions. Verify stale overlays disappear and manual checks remain manual.

## Fresh model evaluation

- [ ] Test one loose item per view from each of the seven [families](model-evaluation.md). Manually note actual identity, suggestion or abstention, confidence if available and correction. Confirm exactly one item only after checking markings and condition. A rejected candidate must leave the kit unchanged. Test multiple objects, unrecognised parts and empty scenes. Never capture or export live app camera frames.
- [ ] A separate, voluntary dataset would require explicit consent, rights and a retention and deletion agreement first. Suggested minimum pilot of 80 independently photographed stills per family, 80 unsupported parts and 40 empty controls. For each family use at least four physical instances, five separate sessions and varied backgrounds, rotation, scale, lighting, glare and partial occlusion. Keep held-out instances, scenes and sessions separate from development. Remove location metadata, faces, names, addresses and serials. Retain privately. No automatic uploads.
- [ ] For an authorised offline import only, supply one flat JPG or PNG per annotated item and annotations.csv with header `file,consent,session,instance,scene,class,x,y,width,height`. Use yes, anonymous grouping IDs, zero-based registry label indices and normalized YOLO centre coordinates and extents. Limit 1,500 records, 12 MB and 16 MP per file. Keep empty controls separate without invented boxes. Review duplicate groups and class balance after `python tools/vision/prepare.py --local PATH_TO_PRIVATE_FOLDER`. No automatic training or promotion.
- [ ] Freeze thresholds in advance. Record total trials, per-class confusion, top-1, abstentions, unknown false accepts, misses, precision, recall, F1 and latency percentiles separately by condition. Track manual confirmations independently of detections. Compare against [development metrics](model-evaluation.md). Escalate false confident suggestions and never silently change the confidence threshold.
