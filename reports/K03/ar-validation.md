# Optional AR and manual guidance

[Activity](../../apps/android/app/src/main/java/studio/kitsue/PlacementActivity.java) · [Renderer](../../apps/android/app/src/main/java/studio/kitsue/MarkerRenderer.java) · [Rules](../../apps/android/app/src/main/java/studio/kitsue/VisualRule.java) · [Print asset](../../apps/android/app/src/main/res/drawable-nodpi/tray.webp)

The guide remains usable without services or permission. AR requires explicit activation. The availability, service setup, permission and session paths have fallback messages. The session registers tray-v1 at 0.120 m. Rotation updates the display geometry. Rendering requires a tracked camera, full tracking of the expected image and a tracked anchor. The pose is relative to the reference. Lost tracking discards the anchor and stable count. Duplicate timestamps cannot renew it. The frame guard rejects zero, regressions and repeats aged 300 ms. The activity expires the observation at 400 ms. Pause releases the view and session. A launch is scoped to the same project UUID and revision when its result returns.

| Check | Evidence and disposition |
|---|---|
| Service unavailable and manual route | [API 34 recording](evidence/android-fallback.mp4) and [manual observation in journey](evidence/android-workflow.mp4) |
| Stale frame and foreign result | [Tracking tests](../../apps/android/app/src/test/java/studio/kitsue/TrackingTest.java) and [inspection rules](../../apps/android/app/src/test/java/studio/kitsue/InspectionTest.java) |
| Installation, decline, permission in AR, session failure and cleanup | Source review. The emulator stopped at service unavailable. Lens permission is tested separately. |
| Live interruption, rotation, marker loss and reacquisition, physical pose, drift, negatives and timing | Blocked, zero physical sessions. No AR overlay footage or measurement claimed. |

The [Augmented Images guide](https://developers.google.com/ar/develop/java/augmented-images/guide), [supported device list](https://developers.google.com/ar/devices) and [service disclosure](https://developers.google.com/ar/develop/privacy-requirements) inform the integration. [Task boundaries](spatial-task-matrix.md) and [trial protocol](physical-validation-checklist.md).
