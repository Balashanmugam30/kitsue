"""Offline integrity checks for both consumers. Null measurements are deliberate."""

import ast
import json
from datetime import date
from pathlib import Path
from urllib.parse import urlsplit

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "packages/project-knowledge"


def unique(items):
    result = {}
    for key, value in items:
        if key in result:
            raise ValueError("duplicate key: " + key)
        result[key] = value
    return result


def read(name="knowledge"):
    return json.loads((BASE / (name + ".json")).read_bytes(), object_pairs_hook=unique)


def require(condition, message):
    if not condition:
        raise ValueError(message)


def validate(data):
    old = read("catalog")
    sources, parts, plans = data["sources"], data["parts"], data["plans"]
    require(data["version"] == 2 and data["currency"] == "INR", "Version or price unit")
    for source, url in sources.items():
        link = urlsplit(url)
        require(link.scheme == "https" and link.hostname and not link.username, source)
    index = {p["id"]: p for p in plans}
    require(len(index) == len(plans), "Duplicate plan")
    for baseline, current in [
        (old["parts"], parts),
        ({p["id"]: p for p in old["plans"]}, index),
    ]:
        for key, value in baseline.items():
            require(
                key in current and all(current[key][k] == v for k, v in value.items()), key
            )
    names = set()
    for key, p in parts.items():
        require(p["name"].casefold() not in names, key)
        names.add(p["name"].casefold())
        require(p["refs"] and set(p["refs"]) <= sources.keys(), key)
        require(p["model"] and p["family"] and p["spec"] and p["status"], key)
        require(set(p["requires"]) <= parts.keys() and key not in p["requires"], key)
        require(not p.keys() & {"voltage", "supplyV", "logicV", "currentA"}, key)
        supply = p["supplyMv"]
        if supply is not None:
            require(
                len(supply) == 2
                and all(type(x) is int for x in supply)
                and 0 < supply[0] <= supply[1] <= 24000,
                key,
            )
        logic = p["logicMv"]
        require(
            logic is None
            or (
                type(logic) is int
                and 0 < logic <= 5500
                and (not supply or logic <= supply[1])
            ),
            key,
        )
        require(
            p["currentMa"] is None
            or type(p["currentMa"]) is int
            and 0 < p["currentMa"] <= 10000,
            key,
        )
        price = p["price"]
        if price is not None:
            require(type(price) is int and 0 <= price <= 100000000, key)
            obs = p["observation"]
            require(
                obs["currency"] == "INR"
                and obs["source"] in sources
                and date.fromisoformat(obs["date"]),
                key,
            )
        else:
            require(p["observation"] is None, key)
    total = 0
    for key, p in index.items():
        require(p["source"] in sources and set(p["refs"]) <= sources.keys(), key)
        require(
            all(
                p[f]
                for f in "goal title domain skill outcomes hours prerequisites steps tests risk status bom target".split()
            ),
            key,
        )
        require(
            set(p["alternatives"]) <= index.keys()
            and not set(p["bom"]) & p["optional"].keys(),
            key,
        )
        amounts = p["bom"] | p["optional"]
        require(
            all(
                k in parts and type(count) is int and 1 <= count <= 999
                for k, count in amounts.items()
            ),
            key,
        )
        require(
            sum((parts[k]["price"] or 0) * count for k, count in amounts.items())
            < 2**31 - 1,
            key,
        )
        require(all(set(parts[k]["requires"]) <= p["bom"].keys() for k in p["bom"]), key)
        if p["controller"]:
            require(
                p["controller"] in p["bom"]
                and set(p["caps"]) <= set(parts[p["controller"]]["caps"]),
                key,
            )
        if p["target"].startswith("Python"):
            ast.parse(p["code"])
            total += 1
    seen = set()
    for r in data["relations"]:
        pair = (r["from"], r["to"], r["scope"])
        require(
            pair not in seen and r["from"] != r["to"] and set(pair[:2]) <= parts.keys(),
            pair,
        )
        require(
            r["reason"]
            and r["source"] in sources
            and r["outcome"] in {"changes", "incompatible", "partial", "unknown", "direct"},
            pair,
        )
        require(
            r["scope"] in index
            or r["scope"] in {"display", "humidity", "headers", "framing"},
            pair,
        )
        seen.add(pair)
    symptoms = data["diagnostics"]
    require(len({t["id"] for t in symptoms}) == len(symptoms), "Duplicate workflow")
    for t in symptoms:
        require(
            t["source"] in sources
            and t["symptom"]
            and t["question"]
            and t["yes"]
            and t["no"],
            t["id"],
        )
    return dict(
        components=len(parts),
        plans=len(plans),
        domains=len({p["domain"] for p in plans}),
        relationships=len(seen),
        diagnostics=len(symptoms),
        references=len(sources),
        python_templates=total,
        priced=sum(p["price"] is not None for p in parts.values()),
        bench_verified=0,
    )


if __name__ == "__main__":
    print(json.dumps(validate(read()), indent=2))
