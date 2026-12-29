"""Single-owner local service. The public demo only uses stateless discovery."""

import json
import logging
import os
import sqlite3
import time
from contextlib import asynccontextmanager, contextmanager
from datetime import UTC, datetime
from pathlib import Path
from secrets import compare_digest, token_urlsafe
from uuid import uuid4

import advisor
from engine import catalog, compatibility, discover, plans, projection
from fastapi import Depends, FastAPI, HTTPException
from fastapi import Request as HTTPRequest
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from models import Idea, Note, Request, Revision, Swap
from starlette.middleware.trustedhost import TrustedHostMiddleware

DB = Path(os.getenv("KITSUE_DB", Path.home() / ".kitsue" / "local.db"))
log = logging.getLogger("uvicorn.error")


def now():
    return datetime.now(UTC).isoformat()


@contextmanager
def connection():
    db = sqlite3.connect(DB)
    db.execute("PRAGMA foreign_keys=ON")
    try:
        with db:
            yield db
    finally:
        db.close()


@asynccontextmanager
async def lifespan(app):
    if os.getenv("KITSUE_MODE", "local") != "local":
        raise RuntimeError("Only local mode is implemented")
    DB.parent.mkdir(parents=True, exist_ok=True)
    key = DB.with_suffix(".key")
    if not key.exists():
        with key.open("x") as stream:
            stream.write(token_urlsafe(32))
        key.chmod(0o600)
    app.state.token = key.read_text().strip()
    if len(app.state.token) < 32:
        raise RuntimeError("Invalid local key")
    with connection() as db:
        if db.execute("PRAGMA user_version").fetchone()[0] > 1:
            raise RuntimeError("Unsupported schema")
        db.executescript(Path(__file__).with_name("001_initial.sql").read_text())
    yield


app = FastAPI(title="Kitsue local", version="2.0.0", lifespan=lifespan)
app.add_middleware(
    TrustedHostMiddleware, allowed_hosts=["localhost", "127.0.0.1", "testserver"]
)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://127.0.0.1:3000", "http://localhost:3000"],
    allow_methods=["GET", "POST"],
    allow_headers=["Content-Type"],
)


@app.middleware("http")
async def diagnostics(req: HTTPRequest, call_next):
    start = time.monotonic()
    rid = str(uuid4())
    try:
        if req.method in ("POST", "PATCH", "PUT"):
            length = req.headers.get("content-length", "")
            if (
                not length.isdigit()
                or len(length) > 6
                or int(length) > 65536
                or "transfer-encoding" in req.headers
            ):
                return JSONResponse({"error": "Require body up to 64 KiB"}, 413)
        response = await call_next(req)
    except (sqlite3.Error, OSError, ValueError):
        response = JSONResponse({"error": "Service unavailable"}, 503)
    response.headers["X-Request-ID"] = rid
    response.headers["Cache-Control"] = "no-store"
    event = getattr(req.scope.get("endpoint"), "__name__", "request")
    log.info(
        json.dumps(
            {
                "at": now(),
                "level": "error" if response.status_code >= 400 else "info",
                "module": "api",
                "event": event,
                "id": rid,
                "status": response.status_code,
                "ms": round((time.monotonic() - start) * 1000, 2),
            }
        )
    )
    return response


@app.exception_handler(RequestValidationError)
async def invalid(req, exc):
    return JSONResponse({"error": "Invalid fields"}, 422)


bearer = Depends(HTTPBearer(auto_error=False))


def owner(
    auth: HTTPAuthorizationCredentials | None = bearer,
):
    if not auth or not compare_digest(auth.credentials, app.state.token):
        raise HTTPException(401, "Owner credential required")


private = [Depends(owner)]


@app.get("/v1/health")
def health():
    return {"mode": "local", "version": catalog.version}


@app.get("/v1/catalog")
def knowledge():
    return catalog


@app.post("/v1/discover")
def recommendations(request: Request):
    return discover(request)


@app.get("/v1/compare")
def compare(required: str, candidate: str, owned: bool = False, retain_wifi: bool = False):
    return {"status": compatibility(required, candidate, owned, retain_wifi)}


def read(db, key):
    row = db.execute("SELECT state FROM projects WHERE id=?", (key,)).fetchone()
    if row is None:
        raise HTTPException(404, "No project")
    return json.loads(row[0])


def check(state, revision):
    if state["revision"] != revision:
        raise HTTPException(409, "Reload project")


@app.post("/v1/projects", dependencies=private, status_code=201)
def create(idea: Idea):
    if idea.template and idea.template not in plans:
        raise HTTPException(422, "Unknown template")
    if idea.template == "uno" and "wifi" in idea.capabilities:
        raise HTTPException(409, "Wi-Fi unavailable")
    key = str(uuid4())
    state = {
        "id": key,
        "revision": 1,
        "idea": idea.model_dump(),
        "history": [],
        "created_at": now(),
    }
    with connection() as db:
        db.execute(
            "INSERT INTO projects VALUES(?,?,?,?)", (key, 1, json.dumps(state), now())
        )
    return projection(state)


@app.get("/v1/projects/{key}", dependencies=private)
def project(key: str):
    with connection() as db:
        state = read(db, key)
        db.row_factory = sqlite3.Row
        notes = [
            dict(n)
            for n in db.execute(
                "SELECT * FROM notes WHERE project_id=? ORDER BY created_at", (key,)
            )
        ]
    return dict(**projection(state), notes=notes)


@app.post("/v1/projects/{key}/change", dependencies=private)
def change(key: str, command: Swap | Revision):
    with connection() as db:
        db.execute("BEGIN IMMEDIATE")
        state = read(db, key)
        check(state, command.revision)
        idea = state["idea"]
        state["history"].append(
            {"at": now(), "revision": state["revision"], "idea": idea.copy()}
        )
        if isinstance(command, Swap):
            if not command.confirm or {idea["template"], command.to} != {"uno", "esp"}:
                raise HTTPException(409, "Confirm a supported swap")
            if command.to == "uno" and not command.remove_wifi:
                raise HTTPException(409, "Confirm Wi-Fi removal")
            idea["template"] = command.to
            idea["capabilities"] = [c for c in idea["capabilities"] if c != "wifi"] + (
                ["wifi"] if command.to == "esp" else []
            )
        else:
            if not command.confirmed:
                raise HTTPException(409, "Confirm revision")
            idea.update(goal=command.goal, constraints=command.constraints)
        state["revision"] += 1
        db.execute(
            "UPDATE projects SET revision=?,state=?,updated_at=? WHERE id=?",
            (state["revision"], json.dumps(state), now(), key),
        )
    return projection(state)


@app.post("/v1/projects/{key}/notes", dependencies=private, status_code=201)
def record(key: str, note: Note):
    uid = str(uuid4())
    with connection() as db:
        db.execute("BEGIN IMMEDIATE")
        check(read(db, key), note.revision)
        db.execute(
            "INSERT INTO notes VALUES(?,?,?,?,?,?)",
            (uid, key, note.revision, note.body, note.kind, now()),
        )
    return {"id": uid}


# Explicitly stateless. No evidence or user profiles are stored by these routes.
@app.post("/v2/recommend")
def advise(request: advisor.Advice):
    return advisor.rank(request)


@app.post("/v2/alternative")
def alternative(request: advisor.Alternative):
    return advisor.compare(request)


@app.post("/v2/search")
def retrieve(request: advisor.Advice):
    return advisor.search(request)


@app.post("/v2/plan")
def plan(request: advisor.Description):
    return advisor.studio(request)


@app.post("/v2/check")
def evaluate(request: advisor.Observation):
    return {
        "rule": "tray-v1",
        "result": advisor.decision(request),
        "source": "submitted facts",
    }
