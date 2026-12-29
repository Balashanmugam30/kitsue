# RGB training · 29 December 2026

Python 3.13, torch 2.16.0+cpu, NumPy 2.2.6, Pillow 13.0.0 and opencv-python 4.12.0.88. Two CPU threads. Host driver reports CUDA 13.0 capability. Torch CUDA availability was false. A bounded check of the official cu128 wheel index returned no matching distribution in this environment. No GPU driver change. See [PyTorch setup](https://pytorch.org/get-started/locally/), [documentation](https://docs.pytorch.org/) and [OpenCV](https://docs.opencv.org/).

Follow the [K02 isolated environment](../K02/training-results.md) install and [archive instructions](../K02/dataset-evaluation.md). From that environment run these commands from root.

```powershell
python tools/vision/prepare.py
python tools/vision/rgb_data.py
python tools/vision/rgb_train.py --smoke
python tools/vision/rgb_train.py
# Only after interruption
python tools/vision/rgb_train.py --resume
```

Three-epoch smoke run reduced training loss from 1.446 to 1.020. Full run used seed 20261229, AdamW, batch 96, learning rate 0.002 reduced at epochs 25 and 43, weight decay 0.005, dropout 0.25 and inverse square-root class weights. Twelve stale epochs would stop training. The 65-epoch cap was reached after 124.8 s. Best validation loss 0.6164 at epoch 59. Resumption uses only locally generated bounded weights-only checkpoints. Other software versions may differ.

[Training curves and sweep](training.json) · [Export and benchmark](metrics.json). Copy only the reviewed color.json from .local/vision/rgb/run into packages/vision after registry digest, Java pin and parity review. No automatic replacement. No raw training files in Git.
