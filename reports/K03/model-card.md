# RGB-1 · experimental

[Active registry](../../packages/vision/active.json) · [Weights](../../packages/vision/color.json) · [Training rights](dataset-rights-manifest.json). Md Faiyaz Abdullah Sayeedi Faiyaz, Anas Mohammad Ishfaqul Muktadir Osmani, Taimur Rahman and Jannatul Ferdous Deepti, 2024. Cropped, regrouped, trained, quantized.

Manually frame one loose item in a square. The model suggests a family only. It cannot identify exact variants, count items, certify condition or verify wiring. Use manual entry when unsure. Low light, different backgrounds, multiple items and novel objects can lead to false matches. Zero independent phone trials.

32 x 32 RGB, centered upright square, nearest pixel at floor((2i+1)side/64), CHW /127.5 - 1. 3 valid 3x3 conv, 24/40/64, folded normalization, ReLU and 2x2 max pooling each, 256 to 8 softmax. Symmetric signed int8 weights with each layer's scale in the asset, float biases and accumulation, folded batch normalisation and temperature 1.0. Require four stable frames above the 0.91 cutoff. [Evaluation](model-evaluation.md) · [Android](mobile-inference.md). For a reviewed rollback restore K02's lens.json, 24×24 Y pipeline and pin together from the protected baseline and retest the old fixture. Never replace weights alone.
