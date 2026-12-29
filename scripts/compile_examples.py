"""Compile only the five reviewed catalogue sketches with a local Arduino CLI."""

import json
import hashlib
import re
import subprocess
import sys
from pathlib import Path

root = Path(__file__).resolve().parents[1]
plans = json.loads((root / "packages/project-knowledge/knowledge.json").read_bytes())[
    "plans"
]
output = root / ".local/sketches"
results = {}
for plan in plans:
    name = plan["id"]
    if name not in {"uno", "heartbeat", "range", "esp", "wifi"}:
        continue
    board = "esp32:esp32:esp32" if name in ("esp", "wifi") else "arduino:avr:uno"
    folder = output / name
    folder.mkdir(exist_ok=True, parents=True)
    sketch = folder / (name + ".ino")
    sketch.write_bytes((plan["code"].rstrip() + "\n").encode())
    proc = subprocess.run(
        [
            sys.argv[1],
            "compile",
            "--jobs",
            "2",
            "--warnings",
            "all",
            "--fqbn",
            board,
            str(folder),
        ],
        capture_output=True,
        text=True,
        errors="replace",
    )
    log = proc.stdout + proc.stderr
    (folder.parent / (name + ".txt")).write_text(log, encoding="utf8")
    results[name] = dict(
        fqbn=board,
        exit=proc.returncode,
        sha256=hashlib.sha256(sketch.read_bytes()).hexdigest(),
        warnings=len(re.findall(r"warning:", log, re.I)),
        memory=[
            s
            for s in log.splitlines()
            if s.startswith(("Sketch uses", "Global variables use"))
        ],
    )
    print(name, results[name], flush=True)
    (output / "results.json").write_text(json.dumps(results, indent=2))
if len(results) != 5 or any(row["exit"] for row in results.values()):
    sys.exit(1)
