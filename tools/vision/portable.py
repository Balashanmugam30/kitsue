"""Small, dependency-free reference for Android's experimental convolutional classifier."""

import json
import math
from pathlib import Path
from prepare import LABELS, ROOT, sha

REGISTRY = ROOT / "packages" / "vision"


def load(path, checksum):
    if not 0 < path.stat().st_size <= 320000:
        raise ValueError("Oversize network")
    raw = path.read_bytes()
    if sha(raw) != checksum:
        raise ValueError("Network digest")
    model = json.loads(raw)
    if (
        model["labels"] != LABELS
        or model["size"] != 24
        or model["version"] != "k02.2"
        or model["hidden"] != 192
        or model["experimental"] is not True
        or not 0.5 <= model["threshold"] <= 1
        or len(model["layers"]) != 4
    ):
        raise ValueError("Contract")
    for layer, size, n in zip(
        model["layers"], (9, 108, 216, 192), (12, 24, 48, 8), strict=True
    ):
        if (
            len(layer["weights"]) != size * n
            or len(layer["bias"]) != n
            or any(type(v) is not int or abs(v) > 127 for v in layer["weights"])
            or not 0 < layer["scale"] < 1
            or any(not math.isfinite(v) or abs(v) > 10 for v in layer["bias"])
        ):
            raise ValueError("Bad parameters")
    return model


def infer(model, pixels):
    if len(pixels) != 576 or any(type(p) is not int or not 0 <= p <= 255 for p in pixels):
        raise ValueError("Y-plane expected")
    vector = [p / 127.5 - 1 for p in pixels]
    side = 24
    for i, row in enumerate(model["layers"]):
        if i < 3:
            step = 2 if i < 2 else 1
            channels = len(vector) // (side * side)
            next_side = (side - 2) // step
            out = []
            for c, bias in enumerate(row["bias"]):
                start = c * 9 * channels
                for y in range(next_side):
                    for x in range(next_side):
                        best = 0.0
                        for dy in range(step):
                            for dx in range(step):
                                total = 0.0
                                j = start
                                for k in range(channels):
                                    pos = (k * side + y * step + dy) * side + x * step + dx
                                    for _line in range(3):
                                        for u in range(3):
                                            total += vector[pos + u] * row["weights"][j]
                                            j += 1
                                        pos += side
                                best = max(best, total * row["scale"] + bias)
                        out.append(best)
            vector, side = out, next_side
            continue
        n = len(vector)
        values = [
            b
            + row["scale"]
            * sum(v * row["weights"][j * n + k] for k, v in enumerate(vector))
            for j, b in enumerate(row["bias"])
        ]
        vector = [max(0, v) for v in values] if i == 0 else values
    ex = [math.exp(v - max(vector)) for v in vector]
    return [x / sum(ex) for x in ex]


def verify(folder=REGISTRY):
    manifest = json.loads((folder / "registry.json").read_text(encoding="utf-8"))
    model = load(folder / "lens.json", manifest["sha256"])
    parity = json.loads((folder / "parity.json").read_text(encoding="utf-8"))
    scores = infer(model, parity["pixels"])
    if (
        max(abs(a - b) for a, b in zip(scores, parity["scores"], strict=True)) > 1e-5
        or manifest["labels"] != model["labels"]
        or manifest["threshold"] != model["threshold"]
        or manifest["status"] != "experimental"
        or manifest["version"] != model["version"]
    ):
        raise ValueError("Parity or registry mismatch")
    return scores


if __name__ == "__main__":
    print(verify(Path(REGISTRY)))
