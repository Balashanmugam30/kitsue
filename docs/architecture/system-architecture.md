# System architecture

> K02 update · [Local intelligence and offline operation](intelligence-architecture.md) · [Integration](K02-integration-contracts.md). The material below records the earlier assessment.

```mermaid
flowchart LR
 C[Versioned JSON] --> J[Java Engine]
 C --> F[FastAPI validation and rules]
 C --> W[Next.js preview]
 J --- N[Android Notebook ViewModel]
 N --- P[Private preferences]
 N --- V[Activity and Views]
 V --- X[CameraX preview]
 W -->|Opt-in demo inputs| F
 F --- S[SQLite project and evidence tables]
```

Android is the primary experience. MainActivity builds native Views and handles back, rotation, system bars and permission results. Notebook loads assets and serialises commits on a single worker. Route and form state survive recreation through ViewModel and saved instance state. Persistent user state is a small, versioned private JSON snapshot. Room would add a second schema and migrations for this small document. Revisit before storing large histories, indexed evidence or concurrent edits. No photos are written into preferences.

The web introduction is prerendered and hydrated. Discovery and manual drafts run in the tab. The comparison can POST only fixture model IDs, quantities and a catalogue title to a fixed loopback origin. Android has no Internet permission or backend dependency. There is no implied cross-device account.

FastAPI uses SQLite for a single local owner. SQLite keeps the first setup reproducible without Docker. A production multi-user service would need an identity provider, per-owner SQL isolation, managed secrets, migration testing and PostgreSQL. Production mode is intentionally refused.

## Dependencies

Use the Gradle 9.1.0 wrapper, pinned checksum and AGP 9.0.1 with JDK 21, Java 17 source, min API 26 and target/compile 36. AndroidX Activity, ViewModel and CameraX provide lifecycle and preview support. Next 16, React 19, TypeScript and local Manrope use the npm lockfile. Python 3.13 uses the resolved requirements from requirements.in. Avoid a new dependency for styling or state. See [API](api-contracts.md), [data model](data-model.md), [AR](ar-foundation.md) and [intelligence boundaries](intelligence-boundaries.md).

Graphify's local code pass found MainActivity, Notebook, Engine and quote/rank/workspace relationships. Check resource mapping manually. SQL parsing was unavailable and Groovy extraction was partial.
