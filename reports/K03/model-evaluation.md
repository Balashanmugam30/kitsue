# Development evaluation

![Recall by family and loss](evidence/model.svg)

At 0.91, validation accepted 219 with 96.35% precision, 52.75% recall and 6/307 unknown accepts. The unchanged cutoff on 640 historical crops produced **212 TP, 26 FP and 124 FN**. 294/336 known crops were top-1 correct before rejection. 402 abstentions including Other. Of 26 errors, 20 were unsupported and six were known-family confusions.

| Export | Precision | Recall | F1 | Unknown accepts |
|---|---:|---:|---:|---:|
| float32 | 89.17% | 63.69% | 74.31% | 20/304 |
| float16 | 89.17% | 63.69% | 74.31% | 20/304 |
| int8 | 89.08% | 63.10% | 73.87% | 20/304 |

Approximate 95% Wilson intervals assuming independent crops are 84.47%–92.44% for precision, 57.81%–68.08% for recall and 4.30%–9.94% for unknown acceptance. Shared groups reduce independence. Intervals are descriptive only.

| Family | TP / support | Precision | Recall | F1 |
|---|---:|---:|---:|---:|
| Breadboard | 22/31 | 100.00% | 70.97% | 83.02% |
| Development board | 94/146 | 81.74% | 64.38% | 72.03% |
| Gas sensor | 12/45 | 85.71% | 26.67% | 40.68% |
| Keypad | 27/28 | 100.00% | 96.43% | 98.18% |
| LCD display | 26/35 | 96.30% | 74.29% | 83.87% |
| Motion sensor | 19/24 | 90.48% | 79.17% | 84.44% |
| Sonar sensor | 12/27 | 100.00% | 44.44% | 61.54% |

Gas and sonar fall below 60% recall. Precision, recall, F1 and unknown acceptance all miss promotion. [Confusion matrices, calibration and example failures](metrics.json) use actual rows, predicted columns and Other last. Detection AP and mAP are inapplicable.
