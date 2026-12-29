import unittest
from knowledge import read, unique, validate


class DataQuality(unittest.TestCase):
    def test_regression(self):
        self.assertGreaterEqual(validate(read())["plans"], 30)

    def test_duplicates(self):
        with self.assertRaises(ValueError):
            unique([("x", 1), ("x", 2)])

    def test_reject(self):
        for key, value in [
            ("price", -1),
            ("price", True),
            ("supplyMv", [9000, 5000]),
            ("logicMv", 8000),
            ("logicV", 5),
            ("requires", ["missing"]),
            ("refs", ["oops"]),
        ]:
            with self.subTest(key=key):
                d = read()
                d["parts"]["ultrasonic"][key] = value
                with self.assertRaises(ValueError):
                    validate(d)
        for section, field, invalid in [
            ("relations", "to", "unknown board"),
            ("plans", "bom", {"phantom": 2}),
            ("plans", "id", "renamed"),
            ("diagnostics", "source", "unknown"),
        ]:
            d = read()
            d[section][0][field] = invalid
            with self.assertRaises(ValueError):
                validate(d)
