# Reproducible training and export

[Data](dataset-evaluation.md) · [Decision](model-selection.md) · [Frozen metrics](metrics.json) · [Mobile registry](../../packages/vision/registry.json)

Windows, Python 3.13.6, PyTorch 2.9.1+cpu, NumPy 2.2.6, OpenCV 4.12.0.88 and Pillow 11.3.0. The NVIDIA RTX 3050 Laptop reports 6,144 MiB and driver 581.86. The installed PyTorch build is CPU-only. Two CPU threads sufficed for this experiment. No driver changes, global installs or API environment changes. No mixed precision training.

## Re-run with reviewed tools from the repository root

The original versions above identify the experiment. See [dependency review](security.md) before installing. The commands below use the newer comparison environment. To reproduce the shipped predictions exactly, use the committed weights, portable verifier and [Android holdout](mobile-inference.md).

```powershell
python -m venv .local/vision-env
$py = ".\.local\vision-env\Scripts\python.exe"
& $py -m pip install --only-binary=:all: torch==2.16.0 numpy==2.2.6 opencv-python==4.12.0.88 Pillow==13.0.0
& $py tools/vision/prepare.py
& $py tools/vision/train.py --smoke
& $py tools/vision/train.py
# Only to continue an interrupted run
& $py tools/vision/train.py --resume
python tools/vision/portable.py
```

The full run exports to .local/vision/cnn. After rights and quality review, --register writes lens.json, registry.json and parity.json to packages/vision. A different digest requires an explicit LensModel trust-pin review and Android parity retest. Checkpoints contain numeric arrays with pickle disabled and have bounded input size. Never load untrusted checkpoints.

The three-epoch convolutional smoke run reduced training loss from 1.891 to 1.436 and validation loss from 1.902 to 1.679. Full training used batch 96, seeded CPU AdamW at 0.002 with weight decay 0.01, class weighting, light smoothing, small translations and intensity changes. Early stopping after fourteen stale epochs stopped at 37. Best validation loss 1.271 at epoch 23. A temperature of 1.25 and cutoff of 0.85 were selected on validation. The rule maximised F1 among thresholds with precision at least 0.90, 20 accepted samples and unknown acceptance at most 5%. The former dense classifier had no qualifying cutoff.

Weights are symmetric signed int8 per layer, scaled by the maximum absolute weight. Activations, accumulation and bias remain floating point. The FP16 experiment rounded weights and biases and used float computation. No activation calibration or held-out fitting. The committed JSON is 48,635 bytes. The APK embeds it under a fixed SHA-256 and loads no downloaded models.

## Independent environment repeat · 29 December

A second, isolated run with the versions in the commands above recovered the same grouped data digest e710189ed7d56b92e76f50628388d22b8231a75433fafe99f9d37eb416216a42. Best loss 1.265 at epoch 36, early stop at 50. Temperature 1.25, threshold 0.90. On the development holdout the exported model returned 28 TP, 7 FP, 308 FN, 80.00% precision, 8.33% recall and 15.09% F1. [Comparison metrics](repeat-metrics.json). The weights differed (8354458e81fd15980c4aebea42dc213b2c9d14c2fae8c6831cbff9cef7abaabf). The new run is a reproducibility sensitivity check only. No change to the registered model or Android trust pin. The repeated use of these crops precludes treating them as an independent field test.
