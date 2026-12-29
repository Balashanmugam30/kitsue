"""K02 offline contracts. Scores are ordering weights, never probabilities."""

import json
import re
from typing import Literal

from engine import ROOT, quote
from models import Name, Preferences, Request, Record, Text
from pydantic import Field

DATA = json.loads((ROOT / "packages/project-knowledge/knowledge.json").read_bytes())
PARTS = DATA["parts"]
PLANS = {p["id"]: p for p in DATA["plans"]}
BANDS = ("ready", "purchase", "learn", "unknown", "blocked")


class Profile(Preferences):
    technology: Text = ""
    completed: list[Name] = Field(default_factory=list, max_length=64)
    less: list[Name] = Field(default_factory=list, max_length=64)
    internet: bool | None = None
    interests: list[Name] = Field(default_factory=list, max_length=20)
    skills: list[Name] = Field(default_factory=list, max_length=30)


class Advice(Request):
    preferences: Profile = Profile()
    category: Literal["all", "plans", "parts", "diagnostics", "sources"] = "all"


class Alternative(Advice):
    project: Name
    candidate: Name
    retain_wifi: bool = True


class Description(Record):
    idea: Text
    output: Text = ""
    equipment: Text = ""


class Observation(Record):
    task: Name
    visible: bool
    marker: Text
    frames: int = Field(ge=0, le=1000000)
    confirmed: bool = False


def decision(obs: Observation):
    if obs.task not in {"marker", "placement"}:
        return "unsupported"
    if not obs.visible or not obs.marker:
        return "insufficient_visibility"
    if not 5 <= obs.frames <= 10000:
        return "uncertain"
    if obs.marker != "tray-v1":
        return "mismatch"
    return "verified" if obs.task == "marker" else "manual_required"


def terms(p):
    return " ".join(
        (
            p["title"],
            p["goal"],
            p["domain"],
            p["skill"],
            p["mode"],
            p["kind"],
            *p["tags"],
            *p["bom"],
        )
    ).lower()


def estimate(p, request):
    return quote(p, request, PARTS)


def rank(request: Advice):
    a = request.preferences
    rows = []
    for key, p in PLANS.items():
        hay = terms(p)
        if request.query.lower() not in hay:
            continue
        q = estimate(p, request)
        if request.within_budget and (q["remaining"] is None or q["remaining"] < 0):
            continue
        lines = [r for r in q["lines"] if not r["optional"]]
        count = sum(r["owned"] for r in lines)
        missing = sum(r["need"] for r in lines)
        blockers = []
        if q["known_due"] > a.budget:
            blockers.append("budget")
        if p["hours"] > a.hours:
            blockers.append("time")
        if p["team"] > a.team:
            blockers.append("team")
        if p["internet"] and a.internet is False:
            blockers.append("internet")
        known_skill = p["skill"].lower() in {s.lower() for s in a.skills}
        if blockers:
            band = "blocked"
        elif q["remaining"] is None or (p["internet"] and a.internet is None):
            band = "unknown"
        elif not known_skill and p["level"] > a.experience:
            band = "learn"
        else:
            band = "purchase" if missing else "ready"
        score = {
            "interest": 24 if any(i.lower() in hay for i in a.interests) else 0,
            "reuse": min(24, count * 4),
            "controller": 6
            if any(r["model"] == p["controller"] and r["owned"] for r in lines)
            else 0,
            "readiness": max(0, 8 - missing),
            "difficulty": 8 - 3 * abs(p["level"] - a.level),
            "skill": 6 if known_skill else 0,
            "learning": 10 if a.objective and a.objective.lower() in hay else 0,
            "technology": 10 if a.technology and a.technology.lower() in hay else 0,
            "format": 5 if a.mode == p["mode"] else 0,
            "stage": 3 if a.stage == p["stage"] else 0,
            "budget": 0 if q["remaining"] is None else (8 if q["remaining"] >= 0 else -8),
            "repeat": -28 if key in a.completed or key in a.less else 0,
        }
        rows.append(
            dict(
                id=key,
                title=p["title"],
                band=band,
                blockers=blockers,
                weights=score,
                score=sum(score.values()),
                quote=q,
                learn=p["prerequisites"],
                domain=p["domain"],
                steps=p["steps"],
                tests=p["tests"],
                path=p["path"],
                risk=p["risk"],
                source=DATA["sources"][p["source"]],
            )
        )
    rows.sort(
        key=lambda r: (max(1, BANDS.index(r["band"])), -r["score"], r["quote"]["known_due"])
    )
    # Diversify ties without allowing a less feasible candidate to outrank a feasible one.
    if len(rows) > 2 and rows[0]["domain"] == rows[1]["domain"]:
        for i, r in enumerate(rows[2:], 2):
            if (
                r["band"] == rows[1]["band"]
                and r["domain"] != rows[0]["domain"]
                and r["score"] >= rows[1]["score"] - 3
            ):
                rows.insert(1, rows.pop(i))
                break
    return rows


def compare(a: Alternative):
    p = PLANS.get(a.project)
    if not p or a.candidate not in PARTS or not p.get("controller"):
        return {"status": "unknown", "reason": "No reviewed controller mapping."}
    original = p["controller"]
    candidate = a.candidate
    if candidate == original:
        return {"status": "direct", "reason": "Same exact target.", "quote": estimate(p, a)}
    if a.project == "esp" and candidate == "uno" and a.retain_wifi:
        return {
            "status": "incompatible",
            "reason": "Uno R3 lacks native Wi-Fi. Keep ESP32 or explicitly remove the scan.",
        }
    if {a.project, candidate} == {"uno", "esp"}:
        alt = PLANS[candidate]
        old, new = estimate(p, a), estimate(alt, a)
        complete = old["remaining"] is not None and new["remaining"] is not None
        return {
            "status": "changes",
            "reason": alt["path"] + " · " + alt["target"],
            "requires_confirmation": True,
            "wireless": candidate == "esp",
            "quote": new,
            "current": old,
            "difference": new["known_due"] - old["known_due"] if complete else None,
            "plan": alt,
        }
    for r in DATA["relations"]:
        if (r["scope"], r["from"], r["to"]) == (a.project, original, candidate):
            return {
                "status": r["outcome"],
                "reason": r["reason"],
                "source": DATA["sources"][r["source"]],
            }
    if "wifi" in p["caps"] and candidate == "uno":
        return {"status": "incompatible", "reason": "This task requires native Wi-Fi."}
    if original in ("uno", "esp") and candidate in ("uno", "esp"):
        return {
            "status": "partial",
            "reason": "GPIO overlap alone does not establish power, logic, firmware or fit.",
        }
    return {
        "status": "unknown",
        "reason": "No qualified alternative build for this combination.",
    }


def matches(text, query):
    t, q = text.lower(), query.lower()
    if not q or q in t:
        return 2 if q == t else 1
    if (
        len(q) >= 5
        and q.isalpha()
        and any(
            len(w) == len(q) and sum(a != b for a, b in zip(w, q, strict=True)) == 1
            for w in re.findall("[a-z]+", t)
        )
    ):
        return 0
    return -1


def search(request: Advice):
    rows = []

    def add(kind, key, title, text, source):
        if request.category not in {"all", kind}:
            return
        score = max(matches(v, request.query) for v in (key, title, text))
        if score >= 0:
            rows.append(
                dict(
                    id=key,
                    kind=kind,
                    label=title,
                    score=score,
                    source=DATA["sources"].get(source),
                )
            )

    for key, p in PARTS.items():
        add(
            "parts",
            key,
            p["name"],
            " ".join([p["spec"], p["family"], *p["aliases"]]),
            p["refs"][0],
        )
    for key, p in PLANS.items():
        add("plans", key, p["title"], terms(p) + " " + " ".join(p["steps"]), p["source"])
    for d in DATA["diagnostics"]:
        add("diagnostics", d["id"], d["symptom"], d["question"], d["source"])
    for key, url in DATA["sources"].items():
        add("sources", key, url, url, key)
    return sorted(rows, key=lambda r: -r["score"])[:40]


def studio(brief: Description):
    query = " ".join((brief.idea, brief.equipment, brief.output)).lower()
    query = re.sub(r"wi[ -]?fi", "wifi", query)
    query = re.sub(r"high[ -]?voltage|(?:220|230)\s*(?:volts?|v)\b", "mains", query)
    words = set(re.findall("[a-z0-9]{3,}", query)) - {
        "the",
        "make",
        "with",
        "and",
        "build",
        "for",
        "from",
        "want",
        "project",
        "using",
    }
    unsupported = sorted(
        words
        & {"mains", "230v", "drone", "medical", "weapon", "high-voltage", "220v", "battery"}
    )
    conflict = (
        "wifi" in words and ("uno" in words or "offline" in words)
    ) or "without wifi" in query
    missing = [k for k in ("output", "equipment") if not getattr(brief, k)]
    candidates = []
    for key, p in PLANS.items():
        overlap = words.intersection(
            re.findall("[a-z0-9]{3,}", terms(p).replace("wi-fi", "wifi"))
        )
        if not overlap or unsupported or conflict:
            continue
        candidates.append((len(overlap), key))
    candidates.sort(key=lambda x: -x[0])
    return dict(
        patterns=[PLANS[k] for _, k in candidates[:3]],
        missing=missing,
        clarification="Clarify whether native Wi-Fi is essential and which board variant is available."
        if conflict
        else "",
        unsupported=unsupported,
        unmatched=sorted(
            words
            - set(re.findall("[a-z0-9]{3,}", " ".join(terms(p) for p in PLANS.values())))
        ),
        assumption="Keyword retrieval only. Confirm the exact target, available tools and test conditions.",
    )
