# Compatibility acceptance

[Cost scenarios and limits](recommendation-evaluation.md) · [Shared expectations](../../packages/project-knowledge/golden.json) · [Rule and migration tests](../../apps/android/app/src/test/java/studio/kitsue/WorkshopTest.java) · [Device journey](../../apps/android/app/src/androidTest/java/studio/kitsue/JourneyTest.java)

| Change | Expected and exercised outcome | Limit |
|---|---|---|
| Functioning Uno with computer versus Wi-Fi tally | ₹210 versus ₹724, a ₹514 known difference | Example prices only |
| Preserve required native Wi-Fi | No equivalent downgrade to Uno | Explicitly dropping scan changes the project |
| Confirm Uno → ESP32 | Revision increases, code, parts, leads, pins, steps and tests use the new plan. Old notes keep their revision. | No physical execution |
| Incomplete ownership or quantities | Cap savings at requirements. Broken or unconfirmed stock cannot satisfy them. Missing prices stay unknown. | No inference of stock from a camera |
| Direct 5 V echo to ESP32 | Rejected | No automatic level shifting |
| Manual revision | Prior goal retained and new goal visible | History is local |

The shared cases compare deterministic decisions. Notebook migration, persistence and dialog behaviour are Android-specific. A check for a different revision cannot verify a new controller. A shared relationship is not necessarily an executable substitute. Only the tally pair has full plan propagation.
