"""Replay the pinned grouping on the licensed source, replacing only the input transform."""

import hashlib
import io
import json
from collections import Counter
from zipfile import ZipFile

from prepare import Groups, MAP, SHA, WORK, supervised

OUT = WORK / "rgb"
SIDE = 32
SOURCE = "e710189ed7d56b92e76f50628388d22b8231a75433fafe99f9d37eb416216a42"


def build():
    from PIL import Image
    import numpy as np

    archive = WORK / "electrocom61.zip"
    with archive.open("rb") as src:
        if hashlib.file_digest(src, "sha256").hexdigest() != SHA:
            raise ValueError("Archive integrity")
    path = WORK / "public" / "data.npz"
    with ZipFile(path) as z:
        if len(z.infolist()) != 6 or sum(t.file_size for t in z.infolist()) > 100_000_000:
            raise ValueError("Split size")
    with np.load(path, allow_pickle=False) as data:
        if str(data["version"]) != SOURCE:
            raise ValueError("Unexpected release")
        ids, y, splits, groups = (data[k] for k in ["ids", "y", "split", "group"])
    index = {key: i for i, key in enumerate(ids)}
    if len(index) != 4897 or len(ids) != len(index):
        raise ValueError("Sample count")
    assignments = {}
    for g, split in zip(groups, splits, strict=True):
        if assignments.setdefault(g, split) != split:
            raise ValueError("Split leak")
    pixels = np.empty((len(index), SIDE, SIDE, 3), dtype="uint8")
    counts = Counter()
    manifest = []
    for key, raw, labels in supervised(archive, Groups()):
        counts["scenes"] += 1
        counts["multi"] += len(labels) > 1
        with Image.open(io.BytesIO(raw), formats=["PNG", "JPEG"]) as image:
            if image.size != (640, 640):
                raise ValueError("Dimensions")
            rgb = np.asarray(image.convert("RGB"))
        for j, (name, x, y0, w, h) in enumerate(labels):
            sample = f"{key}-{j}"
            if sample not in index:
                continue
            i = index[sample]
            if y[i] != MAP.get(name, 7):
                raise ValueError("Label mismatch")
            side = min(640, round(1.08 * 640 * max(w, h)))
            left = max(0, min(640 - side, round(x * 640 - side / 2)))
            top = max(0, min(640 - side, round(y0 * 640 - side / 2)))
            grid = ((np.arange(SIDE) * 2 + 1) * side) // (2 * SIDE)
            crop = rgb[np.ix_(top + grid, left + grid)]
            pixels[i] = crop
            counts["under32"] += min(w, h) * 640 < 32
            counts["meanUnder48"] += float(crop.mean()) < 48
            counts["brightQuarter"] += float((crop.min(axis=2) > 245).mean()) > 0.25
            manifest.append(
                [
                    sample,
                    str(groups[i]),
                    str(splits[i]),
                    int(y[i]),
                    hashlib.sha256(crop.tobytes()).hexdigest(),
                ]
            )
    if len(manifest) != len(index) or len({m[-1] for m in manifest}) != len(index):
        raise ValueError("Missing or identical RGB samples")
    OUT.mkdir(parents=True, exist_ok=True)
    digest = hashlib.sha256(json.dumps(sorted(manifest)).encode()).hexdigest()
    (OUT / "split.json").write_text(json.dumps(sorted(manifest)))
    print(
        json.dumps(
            dict(
                counts=counts,
                digest=digest,
                groups=len(assignments),
                splits=Counter(splits),
            )
        )
    )
    np.savez(
        OUT / "rgb.npz", x=pixels, y=y, ids=ids, group=groups, split=splits, digest=digest
    )


if __name__ == "__main__":
    build()
