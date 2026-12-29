# Loopback service validation

[FastAPI entry](../../services/api/main.py) · [Models](../../services/api/models.py) · [Advisor](../../services/api/advisor.py) · [Test record](test-results.md)

The local FastAPI service declares API version 2.0.0. The production-built demo and local API were served on 127.0.0.1 ports 3000 and 8000. [Docs](http://127.0.0.1:8000/docs) and [health](http://127.0.0.1:8000/v1/health) returned HTTP 200. The browser explicitly posts demo inputs to v2/recommend, alternative and plan. Requests to those endpoints do not write the private Android notebook or the v1 database. The test interrupted matching and then retried against the running API.

54 pytest cases passed on Python 3.13, with one TestClient/httpx deprecation warning. Tests cover owner boundaries, non-local mode refusal, persistence and migration, feedback and payload limits, input types, inventory, partial quantities, confirmed state, unpriced parts, constrained ideas, ranking, manual planning, compatibility and propagation. The K02 suite had 44 cases. Duplicate inventory identifiers now fail request validation. Send one row with the confirmed quantity per model. Valid v1 and v2 contract shapes are retained. No production authentication, public hosting or multi-user support.

Use [the runbook](../../docs/onboarding/RUN-KITSUE.md). Keep database and local credentials outside version control. No live personal records were needed for the tests.
