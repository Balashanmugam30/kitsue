# Held-out evaluation

**Experimental.** At threshold 0.85 the exported model accepted 31 of 640 crops. Two unsupported items received a known label. The 609 abstentions include 307 missed supported crops. No exact variant claims.

| Sample | TP | FP | FN | Precision | Recall | F1 |
|---|---:|---:|---:|---:|---:|---:|
| Validation | 40 | 4 | 360 | 90.91% | 10.00% | 18.02% |
| Test · FP32, rounded FP16 and int8 weights | 29 | 2 | 307 | 93.55% | 8.63% | 15.80% |

Unthresholded top-1 on known test crops was 58.93% for FP32 and FP16 and 58.63% for int8. Ten-bin calibration error across all test crops was 0.0496 for int8. Unknown false positives were 2/304. Python scalar reference median/p95 was 39.44/72.03 ms over twenty timed samples after warmup. This is a parity reference. Mobile uses separate Java operators.

| Family | Known test crops | Correct above cutoff |
|---|---:|---:|
| Breadboard | 31 | 5 |
| Development board | 146 | 10 |
| Gas sensor | 45 | 0 |
| Keypad | 28 | 8 |
| LCD display | 35 | 0 |
| Motion sensor | 24 | 6 |
| Sonar sensor | 27 | 0 |

[Complete results](metrics.json) include split metrics, confusion matrices (actual rows, predicted columns, Other last), confidence sweep, per-family values and anonymised false-positive and missed examples. A returned zero precision with no predictions denotes undefined precision in the JSON convention. [Model metadata](../../packages/vision/registry.json). Detection mAP50 and mAP50–95 do not apply. There is no detection box output and no evidence for reliable real-world recognition.
