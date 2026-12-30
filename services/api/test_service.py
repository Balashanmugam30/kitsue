import main
import pytest
from engine import compatibility, discover, plans, quote
from fastapi.testclient import TestClient
from models import Request


@pytest.fixture
def client(tmp_path, monkeypatch):
    monkeypatch.setattr(main, "DB", tmp_path / "data.db")
    with TestClient(main.app) as c:
        c.headers["Authorization"] = "Bearer " + main.app.state.token
        yield c


def request(budget=0, **values):
    return Request.model_validate(
        {
            "preferences": {"budget": budget},
            "inventory": [
                {"model": k, "count": v, "confirmed": True} for k, v in values.items()
            ],
        }
    )


def test_partial_quantity():
    q = quote(plans["uno"], request(80000, uno=2, jumper=1, pc=1))
    assert q["saved"] == 65500 and q["known_due"] == 20500 and q["remaining"] == 59500
    assert (
        q["unknown"] == ["case"]
        and next(x for x in q["lines"] if x["model"] == "jumper")["need"] == 1
    )


def test_unknown_and_unconfirmed():
    r = request(90000, uno=1, button=1)
    r.inventory[0].confirmed = False
    r.inventory[1].condition = "broken"
    q = quote(plans["uno"], r)
    assert q["remaining"] is None and q["saved"] == 0 and q["known_due"] == 86000
    r.within_budget = True
    assert discover(r) == []


def test_ranking_changes():
    r = request(0, pc=1, uno=1)
    r.preferences.interests = ["Electronics"]
    assert discover(r)[0]["plan"].id != "uno"
    r.preferences.budget = 30000
    assert discover(r)[0]["plan"].id == "uno"
    r.within_budget = True
    assert "esp" not in [x["plan"].id for x in discover(r)]


@pytest.mark.parametrize(
    "a,b,owned,wifi,status",
    [
        ("uno", "uno", True, False, "exact owned"),
        ("esp", "esp", False, True, "compatible"),
        ("esp", "uno", True, False, "scope trade-off"),
        ("uno", "esp", False, False, "alternative requiring leads and cable"),
        ("esp", "uno", True, True, "incompatible"),
        ("esp", "mystery", False, True, "insufficient information"),
    ],
)
def test_compatibility(a, b, owned, wifi, status):
    assert compatibility(a, b, owned, wifi) == status


def test_authorization(client):
    client.headers.pop("Authorization")
    assert client.post("/v1/projects", json={"original": "x"}).status_code == 401
    assert client.get("/v1/catalog").status_code == 200
    assert (
        client.post("/v1/discover", json={"preferences": {"budget": -1}}).status_code
        == 422
    )
    assert client.post("/v1/discover", json={"query": "s" * 66000}).status_code == 413
    assert client.get("/v1/health", headers={"Host": "bad.invalid"}).status_code == 400


@pytest.mark.parametrize("origin", ["http://127.0.0.1:3000", "http://localhost:3000"])
def test_no_cross_origin_grant(client, origin):
    response = client.get("/v1/health", headers={"Origin": origin})
    assert response.status_code == 200
    assert "access-control-allow-origin" not in response.headers
    preflight = client.options(
        "/v2/recommend",
        headers={"Origin": origin, "Access-Control-Request-Method": "POST"},
    )
    assert "access-control-allow-origin" not in preflight.headers


def test_manual(client):
    s = client.post("/v1/projects", json={"original": "My unknown idea"}).json()
    assert "goal" in s["missing"] and s["plan"] is None
    path = "/v1/projects/" + s["id"]
    res = client.post(
        path + "/change",
        json={
            "goal": "Evaluate",
            "constraints": "A week",
            "revision": 1,
            "confirmed": True,
        },
    ).json()
    assert (
        res["idea"]["original"] == "My unknown idea"
        and res["idea"]["goal"] == "Evaluate"
    )
    assert (
        client.post(path + "/notes", json={"body": "   ", "revision": 2}).status_code
        == 422
    )


def test_propagation(client):
    p = client.post(
        "/v1/projects",
        json={"original": "Count", "template": "esp", "capabilities": ["wifi"]},
    ).json()
    url = "/v1/projects/" + p["id"]
    change = {"to": "uno", "revision": 1, "confirm": True}
    assert client.post(url + "/change", json=change).status_code == 409
    change["remove_wifi"] = True
    s = client.post(url + "/change", json=change).json()
    assert all(
        s["plan"][k] != p["plan"][k]
        for k in ("path", "bom", "target", "steps", "code", "caps", "risk", "level")
    )
    assert "WiFi" not in s["plan"]["code"] and s["revision"] == 2
    assert client.post(url + "/change", json=change).status_code == 409
    assert (
        client.post(
            url + "/notes", json={"body": "Test fixture", "revision": 2}
        ).status_code
        == 201
    )
    with TestClient(main.app) as again:
        result = again.get(
            url, headers={"Authorization": client.headers["Authorization"]}
        ).json()
        assert (
            result["notes"][0]["body"] == "Test fixture" and len(result["history"]) == 1
        )
        assert result["history"][0]["idea"]["capabilities"] == ["wifi"]


def test_refuse_production(monkeypatch):
    monkeypatch.setenv("KITSUE_MODE", "production")
    with pytest.raises(RuntimeError), TestClient(main.app):
        pass
