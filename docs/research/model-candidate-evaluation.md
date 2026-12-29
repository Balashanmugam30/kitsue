# Intelligence candidates · desk review, 28 December 2026

> K02 update · [Model selection](../../reports/K02/model-selection.md) · [Mobile registry and licence](../../packages/vision/registry.json) · [Evaluation](../../reports/K02/model-evaluation.md). The material below records the earlier assessment.

| Candidate | Reason to evaluate | Constraints and decision |
|---|---|---|
| [Qwen2.5 1.5B Instruct](https://huggingface.co/Qwen/Qwen2.5-1.5B-Instruct) | Draft requirements from a local prompt. Model card lists Apache 2.0. | Compare a reproducibly quantised 4-bit copy with a full precision reference. Verify the exact checkpoint, notices, context memory, hallucinations and refusal to bypass rules. No weights downloaded. |
| [MiniLM L6 v2](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2) | Apache 2.0 model card. Retrieve short, cited catalogue chunks. | Compare with lexical ranking on held-out student questions. Measure recall, unsupported matches and language gaps before adding vector storage. |
| [EfficientDet-Lite0 example](https://ai.google.dev/edge/mediapipe/solutions/vision/object_detector) | Compact detector baseline. | Inspect exact backbone and checkpoint rights separately. No inferred permission from documentation. Needs close-up labels and unknown-board negatives. |
| [PyTorch](https://pytorch.org/) and [OpenCV](https://opencv.org/license/) | Candidate training/export and geometry stacks. | Check release notices including third-party codecs. Use calibrated marker reprojection as a separate signal. No desktop-only dependencies in the app. |
| [LiteRT](https://ai.google.dev/edge/litert) and [ONNX Runtime Mobile](https://onnxruntime.ai/docs/tutorials/mobile/) | Android CPU-first candidates. | Evaluate INT8 and float parity, binary size, supported operators, p95 inference, thermal drift and recovery on real phones. Choose one after measurement. |

K01 used no model, hosted API, paid training, external camera stream or performance benchmark for inference. RTX memory alone is insufficient justification for a training configuration.
