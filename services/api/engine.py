from pathlib import Path

from models import Catalog, Request

ROOT = Path(__file__).resolve().parents[2]
catalog = Catalog.model_validate_json(
    (ROOT / "packages/project-knowledge/catalog.json").read_bytes()
)
plans = {p.id: p for p in catalog.plans}


def quote(plan, request: Request, parts=None):
    stock = {}
    for item in request.inventory:
        if item.confirmed and item.condition == "working":
            stock[item.model] = stock.get(item.model, 0) + item.count
    lines = []
    cost = saved = optional = 0
    bom, optional_items = (
        (plan.bom, plan.optional) if parts is None else (plan["bom"], plan["optional"])
    )
    for model, qty in (bom | optional_items).items():
        price = catalog.parts[model].price if parts is None else parts[model]["price"]
        have = min(qty, stock.get(model, 0))
        extra = model in optional_items
        due = qty - have
        lines.append(
            {
                "model": model,
                "owned": have,
                "need": due,
                "optional": extra,
                "price": price,
                "status": "unknown" if price is None else "illustrative",
            }
        )
        if price is None:
            continue
        if extra:
            optional += price * due
        else:
            cost += price * due
            saved += price * have
    unknown = [r["model"] for r in lines if r["price"] is None and r["need"]]
    uncertain = any(m in bom for m in unknown)
    return {
        "lines": lines,
        "known_total": cost + saved,
        "known_due": cost,
        "saved": saved,
        "optional_known": optional,
        "unknown": unknown,
        "remaining": None if uncertain else request.preferences.budget - cost,
        "currency": "INR",
    }


def discover(request: Request):
    pref = request.preferences
    rows = []
    for p in plans.values():
        hay = f"{p.title} {p.domain} {p.skill} {p.kind} {p.goal} {p.mode}".casefold()
        if request.query.casefold() not in hay:
            continue
        q = quote(p, request)
        money = q["remaining"]
        if request.within_budget and (money is None or money < 0):
            continue
        reasons = {
            "interest": 18 if any(i.casefold() in hay for i in pref.interests) else 0,
            "complexity": 8 - 4 * abs(pref.level - p.level),
            "experience": 4 if p.level <= pref.experience else -4,
            "time": 6 if pref.hours >= p.hours else -8,
            "team": 4 if p.team <= pref.team else -6,
            "stage": 4 if p.stage == pref.stage else 0,
            "skills": 7 if p.skill in pref.skills else 0,
            "format": 6 if pref.mode == p.mode else 0,
            "objective": 6 if pref.objective and pref.objective.casefold() in hay else 0,
            "owned": sum(3 for r in q["lines"] if r["owned"] and not r["optional"]),
            "budget": -18 if q["known_due"] > pref.budget else (0 if money is None else 12),
        }
        rows.append(
            {"plan": p, "quote": q, "reasons": reasons, "score": sum(reasons.values())}
        )
    return sorted(rows, key=lambda r: -r["score"])


def compatibility(required: str, candidate: str, owned: bool, retain_wifi: bool):
    if required not in ("esp", "uno") or candidate not in catalog.parts:
        return "insufficient information"
    if candidate not in ("esp", "uno"):
        return "incompatible"
    if candidate == "uno" and retain_wifi:
        return "incompatible"
    if required == candidate:
        return "exact owned" if owned else "compatible"
    if candidate == "uno":
        return "scope trade-off"
    return "alternative requiring leads and cable"


def projection(state):
    p = plans.get(state["idea"]["template"])
    if not p:
        return dict(
            **state,
            plan=None,
            limitation="Manual planning only. No verified build pattern.",
            missing=[
                key
                for key in ["goal", "output", "equipment", "constraints"]
                if not state["idea"][key]
            ],
        )
    return dict(
        **state, plan=p, limitation="Template only. Review custom constraints manually."
    )
