CREATE TABLE IF NOT EXISTS projects (
    id TEXT PRIMARY KEY, revision INTEGER NOT NULL CHECK(revision > 0),
    state TEXT NOT NULL CHECK(json_valid(state)), updated_at TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS notes (
    id TEXT PRIMARY KEY, project_id TEXT NOT NULL REFERENCES projects(id),
    revision INTEGER NOT NULL, body TEXT NOT NULL, kind TEXT NOT NULL, created_at TEXT NOT NULL
);
PRAGMA user_version=1;
