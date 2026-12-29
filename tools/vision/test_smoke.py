import unittest
from prepare import Groups, boxes
from portable import infer, load, verify, REGISTRY


class Contract(unittest.TestCase):
    def test_reference(self):
        self.assertAlmostEqual(sum(verify()), 1)
        with self.assertRaises(ValueError):
            load(REGISTRY / "lens.json", "incorrect")
        with self.assertRaises(ValueError):
            infer({}, [-2] * 576)

    def test_near_and_groups(self):
        g = Groups()
        g.link("a", "session")
        g.link("b", "session")
        g.perceptual("a", "scene", 0)
        g.perceptual("c", "scene", 7)
        self.assertEqual(g.root("b"), g.root("c"))

    def test_labels(self):
        self.assertEqual(len(boxes("0 .5 .5 .1 .1", ["part"])), 1)
        for row in (
            "1 .5 .5 .1 .1",
            "0 nan .5 .1 .1",
            "0 .9 .9 .5 .5",
            "0 .5 .5 .5 .5\\n0 .5 .5 .5 .5",
        ):
            with self.assertRaises(ValueError):
                boxes(row, ["part"])
