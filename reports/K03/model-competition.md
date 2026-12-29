# Model comparison

| Candidate | Precision | Recall | F1 | Unknown accepts | Bytes | Android p95 |
|---|---:|---:|---:|---:|---:|---:|
| [K02 grayscale](../K02/model-evaluation.md) | 93.55% | 8.63% | 15.80% | 2/304 | 48,635 | 0.521 ms |
| [K03 RGB](mobile-inference.md) | 89.08% | 63.10% | 73.87% | 20/304 | 112,094 | 7.971 ms |

A single challenger increased correct acceptances from 29 to 212 and covered all families. It also increased false positives from 2 to 26. Use only as a voluntary experimental aid with explicit confirmation. Keep K02 weights and reader available for rollback. Neither reaches promotion quality.

[PyTorch vision](https://docs.pytorch.org/vision/stable/models.html) offers pretrained backbones. No external pretrained weights were imported given separate terms, extra runtime operations and the limited evaluation set. [LiteRT](https://ai.google.dev/edge/litert) remains a deployment option for future detectors. The bounded Java convolution path is directly testable using the existing dependencies. No evidence here that a new runtime would improve this workload. No SSD or detector training, localisation, NMS or accelerator benchmark. A detector needs separately evaluated box outputs, negatives and cluttered scenes. The guided crop remains explicit.
