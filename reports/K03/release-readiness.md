# Release decision · internal inspection only

**Conditional pass.** [Changes](../../CHANGELOG.md) · [Runbook](../../docs/onboarding/RUN-KITSUE.md) · [Checks](test-results.md) · [Open risks](defect-register.md).

| Field | Verified local artifact |
|---|---|
| Application | studio.kitsue, version 0.3.0, versionCode 4, min 26, target 36 |
| Artifact | apps/android/app/build/outputs/apk/debug/app-debug.apk |
| Bytes | 6,935,873 |
| SHA-256 | `d2a417e5ab39d7b7a8e84b363b11e4cae71a8c8fbf46e35b48893ec10c0860f0` |
| Verification | API 34 Kitsue_K01, standard debug launch, installed base and file digests equal, revision 1 still visible |

Increment versionCode for each distributed update. Record human-readable version and compatibility in the changelog. Keep the application ID and signing identity stable. A local rebuild can differ in bytes or signing key. Retain knowledge version 2 and private schema 2. Before changing contracts, version them, add migration fixtures and verify both engines. Model changes require a new asset ID, attribution, digest pin, split ledger, parity and threshold review.

- [x] Build the normal APK after isolated tests, check digest, install with adb install -r on the dedicated emulator, open Today and recheck workspace continuity.
- [x] Run local and [hosted](https://github.com/Balashanmugam30/kitsue/actions/runs/52514986353) checks and record misses. No APK, unredacted logs or signing files in Git.
- [ ] Resolve [model](model-evaluation.md), [native](android-performance.md) and [browser](web-performance.md) gaps. Perform the [physical checklist](physical-validation-checklist.md), review dependency and distribution terms and obtain separate release approval.

If installation reports a mismatched signature, stop and recover the original signing identity. Never uninstall to work around it. For a software rollback, first test against a separate synthetic profile. Build a signing-compatible forward update with a higher versionCode and the reviewed prior implementation plus a compatible notebook reader. Validate history, current and previous copies and migrations before updating primary data. Do not force a downgrade. The local recovery option only restores the last validated generation after confirmation. For model rollback revert reader, preprocessing, asset and pin together as in the [model card](model-card.md).

The APK is a local debug build. No release keystore, signed production distribution, public hosting, merge or K04 approval.
