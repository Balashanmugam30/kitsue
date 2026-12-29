"""Emit the grouped development comparison for the isolated Java test only."""

import hashlib
import json
import sys
import numpy as np
from portable import REGISTRY
from rgb_data import OUT


def payload():
    spec = json.loads((REGISTRY / "active.json").read_bytes())
    with np.load(OUT / "rgb.npz", allow_pickle=False) as data:
        if str(data["digest"]) != spec["split"]:
            raise ValueError("Unexpected split")
        x, y, split = data["x"], data["y"], data["split"]
        ledger = [
            [
                str(i),
                str(g),
                str(s),
                int(label),
                hashlib.sha256(pixels.tobytes()).hexdigest(),
            ]
            for i, g, s, label, pixels in zip(
                data["ids"], data["group"], split, y, x, strict=True
            )
        ]
        if hashlib.sha256(json.dumps(sorted(ledger)).encode()).hexdigest() != spec["split"]:
            raise ValueError("Unexpected samples")
        idx = split == "test"
        raw = b"".join(
            bytes([int(label)]) + image.transpose(2, 0, 1).tobytes()
            for label, image in zip(y[idx], x[idx], strict=True)
        )
        if len(raw) != 640 * 3073:
            raise ValueError("Unexpected size")
        return raw


if __name__ == "__main__":
    sys.stdout.buffer.write(payload())
