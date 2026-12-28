"""Check tracked files and cross-platform contracts. Never echo matching values."""

import json
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def read(path):
    return json.loads((ROOT / path).read_text(encoding="utf-8"))


def check():
    files = (
        subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT).decode().split("\0")
    )
    signatures = re.compile(
        rb"(?:gh[pousr]_[0-9a-zA-Z]{30,}|github_pat_[0-9A-Za-z_]{60,}|AKIA[A-Z0-9]{16}|-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----|sk-[A-Za-z0-9_-]{35,})"
    )
    for f in filter(None, files):
        path = ROOT / f
        if path.name in (".env", "local.properties") or path.suffix in (
            ".key",
            ".jks",
            ".db",
            ".keystore",
            ".apk",
        ):
            raise ValueError("Prohibited file " + f)
        if signatures.search(path.read_bytes()):
            raise ValueError("Review potential secret in " + f)
    records = read("docs/research/dataset-manifest.json")["records"]
    required = (
        "name publisher url count classes annotation licence training redistribution "
        "commercial download relevance limitations overlap_and_leakage preprocessing verdict"
    ).split()
    assert records and len({r["url"] for r in records}) == len(records)
    for record in records:
        assert record["url"].startswith("https://") and all(
            record.get(key) for key in required
        )
    print(f"Metadata fields present on {len(records)} unique dataset candidates.")
    icons = read("assets/icons/paths.json")
    for name, d in icons.items():
        resource = ROOT / f"apps/android/app/src/main/res/drawable/ic_{name}.xml"
        assert f'android:pathData="{d}"' in resource.read_text(), name
    catalog = read("packages/project-knowledge/catalog.json")
    for p in catalog["plans"]:
        for parent in ("apps/web/public", "apps/android/app/src/main/res/drawable-nodpi"):
            assert (ROOT / parent / (p["image"] + ".webp")).is_file()
    print(
        f"Tracked-file scan OK. {len(icons)} paired icons, {len(catalog['plans'])} plans, {len(catalog['parts'])} components."
    )


if __name__ == "__main__":
    check()
