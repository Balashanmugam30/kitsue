# Local intelligence

The [knowledge release](../../packages/project-knowledge/knowledge.json) contains all K01 fields and the additional specifications, evidence references, candidate relationships, outcomes, tests and troubleshooting trees. CI compares the old entries field by field. A version 1 client can continue using catalog.json. Both engines read their local copy of the catalogue.

- **Android.** Notebook loads knowledge on its serial worker. Engine computes requirements and prices. Advisor ranks, matches and proposes. Experiments contains the bounded lab equations. WorkshopTools uses existing activity widgets. Neither inference nor AR has notebook write access.
- **Service.** Stateless advisory routes read the shared data at startup. Version 1 owner routes continue to guard the single-user SQLite file. No schema DDL changes. Compare and search never read that file.
- **Camera.** The activity invalidates pending CameraX requests and unbinds active use cases before launching a private activity. LensActivity owns Preview and ImageAnalysis on a worker with keep-only-latest and a 150 ms sampling interval. PlacementActivity owns the optional ARCore session, GL preview, marker database, and manual fallback. Each returns a reviewable observation or candidate, never a stored image. A placement observation is scoped to Build on an Uno-bearing revision.
- **Revisions.** A confirmed tally switch copies the old project with its labels and code into history, resets step count and the edited code, changes the plan identifier, appends the budget change and serialises one full notebook snapshot. Views derive BOM, lead set, pins, build stages, tests and template from that one identifier. A failed disk commit leaves an unsaved warning. History and the prior disk snapshot support review and recovery. Reversing a swap is a new revision.

The Pulse presentation shares the existing data contracts. [Integration details](K02-integration-contracts.md)
