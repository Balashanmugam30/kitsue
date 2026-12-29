"""CI checks the actual mobile model without installing torch."""

import json
import hashlib
import unittest

from portable import REGISTRY
from prepare import LABELS


class RgbContract(unittest.TestCase):
    def test_asset(self):
        spec = json.loads((REGISTRY / "active.json").read_bytes())
        raw = (REGISTRY / "color.json").read_bytes()
        self.assertEqual(len(raw), spec["bytes"])
        self.assertEqual(hashlib.sha256(raw).hexdigest(), spec["sha256"])
        data = json.loads(raw)
        self.assertEqual(data["labels"], LABELS)
        self.assertEqual(spec["labels"], LABELS)
        self.assertTrue(spec["experimental"])
        self.assertEqual(spec["version"], data["version"])
        self.assertEqual(spec["threshold"], data["threshold"])
        for layer, (width, outputs) in zip(
            data["layers"], [(27, 24), (216, 40), (360, 64), (256, 8)], strict=True
        ):
            self.assertEqual(len(layer["weights"]), width * outputs)
            self.assertEqual(len(layer["bias"]), outputs)
            self.assertTrue(
                all(type(w) is int and -127 <= w <= 127 for w in layer["weights"])
            )
            self.assertTrue(0 < layer["scale"] < 10)
