"""Copy only grouped public crops into the QA sandbox. Run after QA install."""

import json
import sys

import numpy as np

from prepare import WORK
from portable import REGISTRY


def send():
    with np.load(WORK / "public" / "data.npz", allow_pickle=False) as raw:
        manifest = json.loads((REGISTRY / "registry.json").read_bytes())
        if str(raw["version"]) != manifest["recordsSha256"]:
            raise ValueError("Release mismatch")
        idx = raw["split"] == "test"
        payload = b"".join(
            bytes([int(y)]) + x.tobytes()
            for x, y in zip(raw["X"][idx], raw["y"][idx], strict=True)
        )
    if len(payload) != 640 * 577:
        raise ValueError("Size mismatch")
    sys.stdout.buffer.write(payload)


if __name__ == "__main__":
    send()
