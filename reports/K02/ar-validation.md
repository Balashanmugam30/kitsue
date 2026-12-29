# Spatial guidance and visible checks

**Experimental.** [Placement activity](../../apps/android/app/src/main/java/studio/kitsue/PlacementActivity.java) · [Decision rule](../../apps/android/app/src/main/java/studio/kitsue/VisualRule.java) · [Fallback](evidence/android-ar.webp) · [Saved observations](evidence/android-verification.webp)

The optional [ARCore Augmented Images](https://developers.google.com/ar/develop/java/augmented-images/guide) path checks availability, install state and permission. It uses the camera texture, a session and a single [reference image](../../apps/android/app/src/main/res/drawable-nodpi/tray.webp) at 120 mm printed width. The overlay is tied to the tracked reference and its pose. Interrupted tracking invalidates the streak. Session resources are released when leaving. The manual instructions remain accessible without AR services. The [Google disclosure requirements](https://developers.google.com/ar/develop/privacy-requirements) apply when activating AR.

The SDK image scorer returned **100** on a PNG conversion of that reference with `arcoreimg eval-img --input_image_path=tray.png`. This measures feature suitability. The API 34 emulator reported AR unavailable. No tracking, pose stability, scale, placement or relocalisation measurement exists on real hardware. No simulated tracking is presented as physical proof.

## What the rule can decide

At least five successive observations of tray-v1 can verify the visible printed reference alone. A different supplied identity is a mismatch. The live database contains one target, so absence of a match generally means no evidence. Missing visibility, short streaks and unsupported tasks cannot pass. Placement always needs a human. Checking the manual box without tracking keeps the result insufficient_visibility. The student reviews the record. It never advances a step or certifies hardware.

The ten [shared cases](../../packages/project-knowledge/visual.json) ran in both languages. Two positives and one mismatch were decisive and correct, with zero false accepts and zero false rejects among those three. Seven abstentions or non-applicable outcomes give 30% decisive coverage. These are synthetic rule inputs. Real scene error rates are unmeasured.

A saved placement report requires an explicit launch from Build with an Uno and its matching bill. The device journey records a manual check on revision 1, swaps boards and confirms the guide is absent from the ESP32 build. The project ID, revision, rule, source, timestamp, confirmation and nullable confidence remain separate. No wiring, hole, polarity, voltage, current, continuity or safe-to-power decision is supported. [Bench protocol](physical-validation-checklist.md)
