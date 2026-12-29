"""Extract only the reviewed firmware into a fresh private build directory."""

import hashlib
import json
import tempfile
from pathlib import Path

root = Path(__file__).resolve().parents[1]
plans = json.loads((root / "packages/project-knowledge/knowledge.json").read_bytes())[
    "plans"
]
reviewed = {
    "uno": "32579c38b31072d1caa0369ea256fd2a91ba57e7096f2f53b93b9239609cb909",
    "esp": "70fd26d993459e864f851355f250226f557610bf9b7f3c6406c6fcbef76c39af",
    "range": "758e42dcaa0d4ba6db21c93ec6fb1e06940259d80d27119a8463a24b9786393b",
    "wifi": "4b3f609bcf5bb848d6a1a4ca8c65ce16e942fb7054b557293936fa6a73b65ae3",
    "heartbeat": "25f1ac5e28402574390d6031b59fe02cf45ca68c3dcc7cad7d34e58de7ee12a3"
}
sources = {}
for plan in plans:
    name = plan["id"]
    if name not in reviewed:
        continue
    source = (plan["code"].rstrip() + "\n").encode()
    if name in sources or hashlib.sha256(source).hexdigest() != reviewed[name]:
        raise ValueError(f"Firmware review required for {name}")
    sources[name] = source
if sources.keys() != reviewed.keys():
    raise ValueError("Incomplete firmware set")

private = root / ".local"
private.mkdir(exist_ok=True)
output = Path(tempfile.mkdtemp(prefix="sketch-set-", dir=private))
for name, source in sources.items():
    folder = output / name
    folder.mkdir()
    (folder / (name + ".ino")).write_bytes(source)
print(output)
