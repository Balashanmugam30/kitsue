# Model selection

| Approach | Assessment |
|---|---|
| Compact dense classifier | No external weights or runtime. The initial 576 → 96 → 8 model did not reach the acceptance policy on validation. Kept as a [negative baseline](baseline-mlp.json). |
| Three-convolution classifier | Selected for the experimental single-item lab. Spatial filters improve discrimination on the same small crops. Fits the CPU worker and a short, bounded Java implementation. No fetched weights, JNI model runtime or network requirement. |
| [EfficientDet-Lite and SSD MobileNet](https://ai.google.dev/edge/litert/libraries/task_library/object_detector) | Better match for automatic localisation. The Java task runtime and postprocessing are larger. Generic pretrained labels do not establish the required vocabulary. No checkpoint licence or device performance accepted here. |
| [Ultralytics family](https://www.ultralytics.com/license) | The listed AGPL and enterprise terms need a product decision. No licence purchase, checkpoint or runtime incorporated. |
| LiteRT | Worth evaluating for detection and acceleration once independent captures justify a detector. K02 uses a fixed operator subset and verifies scores directly. No LiteRT, accelerator or NMS claim. |

The crop comparison used no external teacher or student behaviour. Both candidates were evaluated on the same holdout, so the reported test is a development comparison. A fresh independent device test is still required.
