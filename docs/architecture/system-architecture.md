# Kitsue Pulse architecture

```mermaid
flowchart LR
 C[Versioned JSON] --> J[Java Engine]
 C --> F[FastAPI validation and rules]
 J --- N[Notebook ViewModel]
 N --- P[Private preferences and recovery copy]
 N --- V[Android Views]
 V --- X[CameraX and offline model]
 V --- A[Optional ARCore guidance]
 F --- S[Owner SQLite database]
```

Android builds native Java Views. MainActivity handles the workspace, back navigation, route changes and activity results. Notebook loads assets and serialises writes on a worker. The validated current and previous snapshots live in separate private preference files. Manually selected images are referenced by URI. [Data integrity](../../reports/K03/data-integrity.md) describes the recovery limits.

Lens and placement operate in separate internal activities. Students review suggestions and confirm changes explicitly. Camera frames are transient. The marker identifies the reference print alone. [Intelligence](intelligence-architecture.md) · [Shared contracts](K02-integration-contracts.md).

## Independent local service

The Android workshop has no backend dependency or automatic account sync. FastAPI exposes the same [versioned knowledge](../../packages/project-knowledge/knowledge.json) and maintains a separate SQLite store for one local owner. Production mode is refused. Run on loopback only. See [API](api-contracts.md) and [data model](data-model.md).

## Dependencies

Use the Gradle wrapper with its pinned checksum, JDK 21, Java 17 source, minimum API 26 and target/compile API 36. [Android dependencies](../../apps/android/app/build.gradle) include AndroidX Activity, ViewModel, CameraX and ARCore. The Python 3.13 service uses [pinned requirements](../../services/api/requirements.txt). [Verification](../../.github/workflows/check.yml) covers the native app plus the service and shared assets.
