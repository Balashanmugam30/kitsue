import json
import main
import pytest
from fastapi.testclient import TestClient
from advisor import (
    Advice,
    Alternative,
    Description,
    Observation,
    PLANS,
    ROOT,
    compare,
    decision,
    estimate,
    rank,
    search,
    studio,
)
from models import Inventory

base = ROOT / "packages/project-knowledge"
gold = json.loads((base / "golden.json").read_bytes())


def kit(owned):
    return [Inventory(model=m, count=c, confirmed=True) for m, c in owned.items()]


@pytest.mark.parametrize("interest,owned,first,due", gold["profiles"])
def test_profile(interest, owned, first, due):
    a = Advice(
        inventory=kit(owned),
        preferences={"interests": [interest] if interest else [], "budget": 30000},
    )
    row = rank(a)[0]
    assert row["id"] == first and row["quote"]["known_due"] == due
    assert row["band"] == ("purchase" if "pc" in owned else "unknown")


@pytest.mark.parametrize("key,owned,due,saved,unknown", gold["quotes"])
def test_cost(key, owned, due, saved, unknown):
    q = estimate(PLANS[key], Advice(inventory=kit(owned)))
    assert q["known_due"] == due and q["saved"] == saved
    assert (q["remaining"] is None) == unknown
    assert q["known_total"] == due + saved


@pytest.mark.parametrize("project,candidate,wifi,result", gold["swaps"])
def test_boards(project, candidate, wifi, result):
    assert (
        compare(Alternative(project=project, candidate=candidate, retain_wifi=wifi))[
            "status"
        ]
        == result
    )


@pytest.mark.parametrize("sample", json.loads((base / "visual.json").read_bytes()))
def test_visibility(sample):
    assert (
        decision(Observation(**{k: v for k, v in sample.items() if k != "result"}))
        == sample["result"]
    )


def test_ownership_and_cost():
    req = Alternative(
        project="esp",
        candidate="uno",
        retain_wifi=False,
        inventory=kit({"uno": 1, "pc": 1}),
    )
    assert compare(req)["difference"] == -51400
    req.inventory[0].condition = "broken"
    assert compare(req)["difference"] == 13600
    req.inventory = []
    assert compare(req)["difference"] is None


def test_limits_and_feedback():
    a = Advice(inventory=kit({"pc": 1}), preferences={"hours": 1, "budget": 0})
    assert next(r for r in rank(a) if r["id"] == "uno")["band"] == "blocked"
    a.within_budget = True
    assert all(r["quote"]["remaining"] >= 0 for r in rank(a))
    a = Advice(
        inventory=kit({"pc": 1, "python": 1}), preferences={"interests": ["histogram"]}
    )
    assert rank(a)[0]["band"] == "ready"
    a.preferences.less = ["histogram"]
    assert rank(a)[0]["id"] != "histogram"


def test_ideas_and_search():
    for query in ["uno wifi", "offline wi-fi", "mains switch", "an unknown xyzqq"]:
        assert not studio(Description(idea=query))["patterns"]
    assert (
        studio(Description(idea="ultrasonic range finder"))["patterns"][0]["id"] == "range"
    )
    assert search(Advice(query="HC-SR04", category="parts"))[0]["id"] == "ultrasonic"
    assert search(Advice(query="ultrasanic", category="parts"))
    assert not search(Advice(query="VOID_UNSUPPORTED"))


def test_v2_and_migration(tmp_path, monkeypatch):
    monkeypatch.setattr(main, "DB", tmp_path / "data.db")
    with TestClient(main.app) as c:
        assert (
            c.post("/v2/recommend", json={"inventory": [{"count": 0}]}).status_code == 422
        )
        assert (
            c.post("/v2/recommend", json={"preferences": {"hours": False}}).status_code
            == 422
        )
        assert c.post("/v2/check", json={"image": "data"}).status_code == 422
        assert c.post("/v2/plan", json={"idea": "x" * 65536}).status_code == 413
        assert c.post("/v2/search", json={"query": "Uno R3"}).status_code == 200
        assert (
            c.post("/v2/alternative", json={"project": "wifi", "candidate": "uno"}).json()[
                "status"
            ]
            == "incompatible"
        )
        headers = {"Authorization": "Bearer " + main.app.state.token}
        r = gold["revision"]
        item = c.post(
            "/v1/projects",
            json={"original": "Example", "template": r["before"]},
            headers=headers,
        ).json()
        url = "/v1/projects/" + item["id"]
        command = {"revision": 1, "to": r["after"], "confirm": True, "remove_wifi": True}
        result = c.post(url + "/change", json=command, headers=headers).json()
        assert (
            result["revision"] == r["rev"]
            and result["history"][0]["revision"] == r["prior"]
        )
        assert (
            r["required"] in result["plan"]["bom"]
            and r["removed"] not in result["plan"]["bom"]
        )
        assert (
            r["pin"] in result["plan"]["path"]
            and r["exclude"] not in result["plan"]["code"]
        )
    with TestClient(main.app) as reopened:
        assert reopened.get(url).status_code == 401
        assert (
            reopened.get(url, headers=headers).json()["history"][0]["idea"]["template"]
            == r["before"]
        )


@pytest.mark.parametrize("count", [0, -1, 1000, True, 1.5, "1"])
def test_reject_stock_and_duplicates(count):
    item = {"model": "uno", "confirmed": True, "count": count}
    with pytest.raises(ValueError):
        Advice(inventory=[item])
    item["count"] = 1
    with pytest.raises(ValueError):
        Advice(inventory=[item, dict(item, condition="broken")])


@pytest.mark.parametrize("requirement", ["230 V", "high-voltage", "mains"])
def test_output_constraints(requirement):
    plan = studio(Description(idea="tally counter", output=requirement))
    assert plan["patterns"] == [] and plan["unsupported"]


def test_wifi_clarification():
    assert studio(Description(idea="Wi Fi tally", equipment="Uno"))["clarification"]
