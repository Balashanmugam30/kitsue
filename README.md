# Kitsue

**Your ideas. Made real.**

Kitsue helps students choose, plan and document an engineering build. K03 includes a Java Android workshop, a Next.js product demo and a loopback FastAPI service. Start with [Run Kitsue](docs/onboarding/RUN-KITSUE.md), [Android for beginners](docs/onboarding/ANDROID-BEGINNER-GUIDE.md) and the [engineering report](report.md).

[Inspect the Android screens](reports/K03/evidence/) · [Design system](docs/design/design-system.md) · [Regression checks](reports/K03/test-results.md)

## Quick start from the repository root (PowerShell)

```powershell
python -m venv .venv
.\.venv\Scripts\python -m pip install -r services/api/requirements.txt
.\.venv\Scripts\python -m uvicorn main:app --app-dir services/api --host 127.0.0.1 --port 8000 --no-access-log
# In another terminal
npm --prefix apps/web ci --ignore-scripts
npm --prefix apps/web run build
npm --prefix apps/web start
# Build the Android debug APK with JDK 21 and SDK 36
.\apps\android\gradlew.bat -p apps/android assembleDebug
```

The [website](http://127.0.0.1:3000) works independently. Its optional local cost check connects to the [API](http://127.0.0.1:8000/docs). The Android notebook is local to the app. There is no automatic sync. Camera preview is available on supported devices with permission. Lens lab is an experimental, manually framed classifier. Placement guide has an optional ARCore reference tracker and manual fallback. Read the [K03 acceptance limits](reports/K03/release-readiness.md) before trying either.

## K03 inspection

Android 0.3.0 keeps a previous validated notebook generation. A portfolio export cannot restore a notebook. Lens uses the experimental RGB model and can mistake unknown objects for supported parts. Confirm the exact part, count and condition manually. [Changes](CHANGELOG.md) · [Model results](reports/K03/model-evaluation.md) · [Physical checks still required](reports/K03/physical-validation-checklist.md)

## Contributing

Use approved topic branches and small reviewable commits. No force pushes or automatic deployments. Keep [knowledge](packages/project-knowledge/knowledge.json) consistent across clients. Follow [AGENTS.md](AGENTS.md), [architecture](docs/architecture/system-architecture.md), [design](docs/design/design-system.md) and [asset credits](docs/design/asset-manifest.md). Do not publish private evidence or secrets. The repository does not grant a blanket licence to third-party assets.

Run `python scripts/validate.py`, the API tests, Android Gradle checks, web lint, typecheck, build and Playwright as described in the runbook. Inspect the affected screens, verify claims and record evidence. [CI](.github/workflows/check.yml) builds and tests code changes. Device tests run separately on an isolated emulator.
