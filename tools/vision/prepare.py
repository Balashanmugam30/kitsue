"""Audit the licensed ElectroCom61 V2 zip and save grouped samples outside Git."""

from __future__ import annotations

import argparse
import csv
import hashlib
import io
import json
import math
import re
import warnings
import zipfile
from collections import Counter
from pathlib import Path

SEED = 20261228
ROOT = Path(__file__).resolve().parents[2]
WORK = ROOT / ".local" / "vision"
LABELS = [
    "Breadboard",
    "Development board",
    "Gas sensor",
    "Keypad",
    "LCD display",
    "Motion sensor",
    "Sonar sensor",
    "Other",
]
MAP = dict(
    zip(
        (
            "Breadboard",
            "Arduino-Uno",
            "Gas-Sensor",
            "Keypad",
            "LCD-Display",
            "Motion-Sensor",
            "Sonar-Sensor",
        ),
        range(7),
        strict=True,
    )
)
MAP.update({name: 1 for name in ("Arduino-Mega", "Arduino-Nano", "ESP32", "ESP32-CAM")})
DISTRACTORS = {
    "train": {
        "Diode",
        "LED-Light",
        "Buzzer",
        "Heat-Sink",
        "IC-Chip",
        "Buck-Converter",
        "Relay-Module",
        "Pin-Header",
        "Inductor",
        "Motor-Driver",
        "Tact-Switch",
        "Fuse",
        "Resistor",
        "Capacitor-470mf",
    },
    "val": {
        "Zener-Diode",
        "Fuse-Base",
        "IR-Sensor",
        "Bluetooth-Module",
        "GSM-Module",
        "Water-Sensor",
        "IGBT",
        "Humidity-Sensor",
        "TCRT5000",
    },
    "test": {
        "OLED-Display",
        "RFID-Scanner",
        "Servo-Motor",
        "DC-Motor",
        "Trimmer-Potentiometer",
        "Push-Switch",
        "7-Segment-Display",
        "Rocker-Switch",
        "Soil-Moisture-Sensor",
        "Raindrops-Module",
        "MOSFET",
    },
}
SEGMENTS = tuple(DISTRACTORS)
SHA = "4126bd257c47f4933c7227eea47a29d0a3b6ab1028bec1050a72637f9910202f"


def sha(data):
    return hashlib.sha256(data).hexdigest()


def boxes(text, classes):
    rows = []
    for line in text.splitlines():
        k, sx, sy, sw, sh = line.split()
        x, y, w, h = map(float, (sx, sy, sw, sh))
        if (
            not k.isdecimal()
            or int(k) >= len(classes)
            or not all(math.isfinite(a) and 0 < a <= 1 for a in (x, y, w, h))
            or min(x - w / 2, y - h / 2) < -1e-6
            or max(x + w / 2, y + h / 2) > 1.000001
        ):
            raise ValueError("Invalid YOLO annotation")
        rows.append((classes[int(k)], x, y, w, h))
    if not 0 < len(rows) <= 64 or len(set(rows)) != len(rows):
        raise ValueError("Invalid annotation count or duplicate box")
    return rows


def decode(data, size=None):
    from PIL import Image
    import numpy as np

    if not 0 < len(data) <= 12_000_000:
        raise ValueError("Image size")
    with warnings.catch_warnings():
        warnings.simplefilter("error", Image.DecompressionBombWarning)
        with Image.open(io.BytesIO(data), formats=["JPEG", "PNG"]) as image:
            if (
                image.width * image.height > 16_000_000
                or min(image.size) < 24
                or (size and image.size != size)
                or getattr(image, "n_frames", 1) != 1
            ):
                raise ValueError("Unexpected dimensions")
            return np.array(image.convert("L"))


def square(gray, x, y, w, h):
    """Use a tight square around the human box. No GPS/EXIF metadata is preserved."""
    import numpy as np

    rows, cols = gray.shape
    side = min(rows, cols, round(1.08 * max(w * cols, h * rows)))
    if side < 24 or min(w * cols, h * rows) < 15:
        return None
    left = max(0, min(cols - side, round(x * cols - side / 2)))
    top = max(0, min(rows - side, round(y * rows - side / 2)))
    grid = ((np.arange(24) * 2 + 1) * side) // 48
    return gray[np.ix_(top + grid, left + grid)]


def dhash(gray):
    import cv2
    import numpy as np

    t = cv2.resize(gray, (9, 8), interpolation=cv2.INTER_AREA)
    return int.from_bytes(np.packbits(t[:, 1:] > t[:, :-1]).tobytes(), "big")


class Groups:
    """Union exact provenance matches and near-duplicate frames before partitioning."""

    def __init__(self):
        self.parent = {}
        self.tokens = {}
        self.bands = {}
        self.near = 0

    def root(self, i):
        self.parent.setdefault(i, i)
        while i != self.parent[i]:
            self.parent[i] = self.parent[self.parent[i]]
            i = self.parent[i]
        return i

    def join(self, a, b):
        a, b = self.root(a), self.root(b)
        self.parent[max(a, b)] = min(a, b)

    def link(self, i, token):
        self.join(i, self.tokens.setdefault(token, i))

    def perceptual(self, i, kind, digest):
        # Distance <=3 means at least one of four disjoint 16-bit bands is equal.
        for shift in range(0, 64, 16):
            band = self.bands.setdefault((kind, shift, (digest >> shift) & 65535), [])
            for old, j in band:
                if self.root(j) != self.root(i) and (old ^ digest).bit_count() <= 3:
                    self.near += 1
                    self.join(i, j)
            band.append((digest, i))

    def partition(self, records, personal):
        """Balance foreground frequencies without seeing any image predictions."""
        import numpy as np

        roots = sorted({self.root(r[0]) for r in records})
        pos = {k: i for i, k in enumerate(roots)}
        hist = np.zeros((len(roots), 8))
        for key, name, *_ in records:
            label = LABELS.index(name) if personal else MAP.get(name, 7)
            hist[pos[self.root(key)], label] += 1
        target = np.array([0.66, 0.17, 0.17])[:, None] * hist.sum(axis=0)
        rng = np.random.default_rng(SEED)
        best = float("inf")
        assignment = {}
        for _ in range(2500):
            chosen = rng.choice(3, len(roots), p=[0.66, 0.17, 0.17])
            bins = np.array([hist[chosen == i].sum(axis=0) for i in range(3)])
            mismatch = float(np.sum(((bins - target) / np.maximum(1, target)) ** 2))
            if mismatch < best:
                best = mismatch
                assignment = {
                    root: SEGMENTS[i] for root, i in zip(roots, chosen, strict=True)
                }
        return assignment


def burst(name):
    # Paired phones share the same clock windows. Sequential filenames lack time.
    stamp = re.sub(r"\D", "", name)
    if len(stamp) in (14, 16) and stamp.startswith("2024"):
        return stamp[:10] + str(int(stamp[10:12]) // 3)
    if len(stamp) == 4:
        return "index-" + str(int(stamp) // 20)
    raise ValueError("Undated scene")


def supervised(path, groups):
    with zipfile.ZipFile(path) as z:
        files = z.namelist()
        if (
            len(files) != 4246
            or len(set(files)) != len(files)
            or any(t.file_size > 2_000_000 or t.flag_bits & 1 for t in z.infolist())
        ):
            raise ValueError("Unexpected release")
        config = z.read(next(p for p in files if p.endswith("/data.yaml"))).decode()
        if "license: CC BY 4.0" not in config:
            raise ValueError("Review licence before acquiring a new release")
        names = re.findall(
            r"'([\w-]+)'",
            next(line for line in config.splitlines() if line.startswith("names:")),
        )
        if len(set(names)) != 61 or not set(MAP) <= set(names):
            raise ValueError("Changed label map")
        for image in sorted(p for p in files if p.endswith(".jpg")):
            txt = image.replace("/images/", "/labels/")[:-4] + ".txt"
            labels = boxes(z.read(txt).decode(), names)
            name = image.split("/")[-1].split(".rf.")[0].rsplit("_", 1)[0]
            key = sha(image.encode())[:16]
            groups.link(key, ("burst", burst(name)))
            groups.link(key, ("source", name))
            yield key, z.read(image), labels


def local(folder, groups):
    """Anonymous local intake. No transmission. Source IDs must identify capture sessions."""
    with (folder / "annotations.csv").open(encoding="utf-8-sig", newline="") as f:
        for i, r in enumerate(csv.DictReader(f)):
            if i >= 1500 or r["consent"] != "yes":
                raise ValueError("Consent or collection limit")
            name = r["file"]
            if not re.fullmatch(r"[a-zA-Z0-9_-]{1,80}\.(?:jpg|png)", name):
                raise ValueError("Expected a flat image filename")
            path = (folder / name).resolve()
            if path.parent != folder.resolve() or path.stat().st_size > 12_000_000:
                raise ValueError("Unexpected local file")
            key = sha(name.encode())[:16]
            for field in ("session", "instance", "scene"):
                if not re.fullmatch(r"[\w-]{1,48}", r[field]):
                    raise ValueError("Missing grouping identifier")
                groups.link(key, (field, r[field]))
            yield (
                key,
                path.read_bytes(),
                boxes(
                    " ".join(r[x] for x in ["class", "x", "y", "width", "height"]), LABELS
                ),
            )


def prepare(path, personal=False):
    import cv2
    import numpy as np

    cv2.setNumThreads(1)
    groups = Groups()
    if not personal:
        with path.open("rb") as src:
            if hashlib.file_digest(src, "sha256").hexdigest() != SHA:
                raise ValueError(
                    "Release digest changed. Review archive and licence before use."
                )
    source = local(path, groups) if personal else supervised(path, groups)
    records = []
    fingerprints = {}
    ledger = []
    dist = Counter()
    counts = Counter()
    for key, data, labels in source:
        counts["images"] += 1
        dist.update(row[0] for row in labels)
        image = decode(data, None if personal else (640, 640))
        digest = sha(data)
        ledger.append([key, digest, sha(str(labels).encode())])
        if digest in fingerprints:
            groups.join(key, fingerprints[digest])
            counts["exact"] += 1
            continue
        fingerprints[digest] = key
        groups.perceptual(key, "full", dhash(image))
        for j, (name, *coords) in enumerate(labels):
            if (
                not personal
                and name not in MAP
                and not any(name in s for s in DISTRACTORS.values())
            ):
                continue
            crop = square(image, *coords)
            if crop is None:
                counts["small"] += 1
                continue
            groups.perceptual(key, "crop", dhash(crop))
            records.append((key, name, crop, j))
    assignment = groups.partition(records, personal)
    samples = []
    bysplit = {s: Counter() for s in SEGMENTS}
    for key, name, crop, j in records:
        s = assignment[groups.root(key)]
        if not personal and name not in MAP and name not in DISTRACTORS[s]:
            continue
        label = LABELS.index(name) if personal else MAP.get(name, 7)
        bysplit[s][LABELS[label]] += 1
        samples.append((crop, label, s, key + "-" + str(j), groups.root(key)))
    if not samples:
        raise ValueError("No valid samples")
    version = sha(json.dumps(sorted(ledger)).encode())
    report = dict(
        counts=counts,
        boxes=dist,
        splits=bysplit,
        version=version,
        seed=SEED,
        groups=len({r[4] for r in samples}),
        near_links=groups.near,
        input="local" if personal else "ElectroCom61 v2",
    )
    print(json.dumps(report, indent=2))
    out = WORK / ("local" if personal else "public")
    out.mkdir(exist_ok=True, parents=True)
    (out / "quality.json").write_text(json.dumps(report, indent=2), encoding="utf-8")
    (out / "hashes.json").write_text(json.dumps(ledger), encoding="utf-8")
    if any(len(c) != 8 for c in bysplit.values()):
        raise ValueError("Insufficient group diversity. Inspect quality.json")
    X, y, split, ids, group = map(np.array, zip(*samples, strict=True))
    np.savez(out / "data.npz", X=X, y=y, split=split, ids=ids, group=group, version=version)


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument(
        "--local", type=Path, help="Private consented image directory with annotations.csv"
    )
    args = p.parse_args()
    prepare(args.local or WORK / "electrocom61.zip", bool(args.local))
