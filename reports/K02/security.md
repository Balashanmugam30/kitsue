# Security, privacy and reuse review · 29 December 2026

## Boundaries examined

- Android retains app-private preferences. A schema newer than the reader fails closed. The owner must deliberately save confirmations or copy a portfolio. Clipboard export is visible outside the app. Review content first. No cloud sync or camera upload. Camera activities are internal, permission is requested on demand, frame buffers are released and stale callbacks are ignored. AR uses a separate Google service on supported devices. [Service disclosure](https://developers.google.com/ar/develop/privacy-requirements).
- The optional browser planner sends demo fields to loopback only on request. The API bounds inputs and keeps read-only recommendations separate from owner-protected SQLite operations. Local origin and host checks are part of the boundary. Use the existing loopback deployment. No public server, multi-tenant access or pen-test claim.
- No API or UI path executes student code. The reviewed exercises were compiled or run separately. No hosted model, secret in the APK, third-party training service or automatic inference of ownership. The Android model reader checks a fixed digest and shape. Changing the model requires review, a new pin and parity verification.
- The preparer checks a pinned archive before decoding, limits files, checks image formats, dimensions, duplicates and labels, requires explicit consent and grouped IDs for private data and uses numeric checkpoints without pickle. Never load arbitrary archives. A CSV flag alone cannot establish consent or rights. [Training-data terms](dataset-evaluation.md) · [Knowledge sources](data-quality.md) · [Artwork](../../docs/design/asset-manifest.md).
- Public screenshots use synthetic notebooks, example costs and a virtual room. Raw logs, environment paths, credentials, device dumps, notebooks, crops and training archives stay outside Git. Evidence media are screen recordings. No user phone, camera roll or user camera frame was used.

## Dependency checks

| Surface | Evidence | Scope |
|---|---|---|
| API | pip-audit on pinned requirements with --disable-pip --no-deps returned no known findings | Listed packages only. Starlette TestClient warned about future httpx support. |
| Android | 54 resolved [Maven coordinates](android-dependencies.txt) checked against [OSV](https://osv.dev/) without matches | Resolved set only. Lint has 18 warnings. The optional [ARCore library](https://developers.google.com/ar/develop/java/enable-arcore) adds runtime size and Google service terms. |
| Website | npm audit --omit=dev clean locally and in CI | Production tree only. No new model runtime in the browser. |
| Offline research | OSV querybatch returned 5 advisory IDs on torch 2.9.1 and 97 on Pillow 11.3.0, possibly overlapping aliases. NumPy 2.2.6 and opencv-python 4.12.0.88 returned zero. | These tools are absent from the APK, service requirements and web runtime. The original build environment is historical. |

Repeat training in a fresh virtual environment used torch 2.16.0 (zero matches) and Pillow 13.0.0 (one match). [GHSA-rr9w-vmjp-9cg9](https://github.com/advisories/GHSA-rr9w-vmjp-9cg9) concerns ImageMath arithmetic, which the bounded JPEG/PNG conversion does not call. Recheck advisories before new intake and keep research tools isolated. The service and application environments were left intact. Only package coordinates were sent for vulnerability checks. This review cannot exclude unknown vulnerabilities, transitives outside the checks or malformed inputs beyond the tests.
