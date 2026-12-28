# K01-R security review

No added application packages, cookies, analytics SDKs, remote fonts, native camera permissions or API endpoints. Removed the Manrope npm dependency. Sora and Inter are static OFL font assets. No reference library was linked. The browser uses the existing loopback discovery endpoint with an explicit sample inventory only. Private drafts stay in component memory. CameraX binds only after permission and user intent. The shader reads bundled scene pixels. The document picker retains user-selected references. No external upload path was added.

| Check | Result and limits |
|---|---|
| npm audit --omit=dev | 0 reported production advisories. Development dependencies outside this check. |
| pip-audit --disable-pip --no-deps -r services/api/requirements.txt | No known findings for explicitly listed dependencies. Does not discover unlisted transitives. |
| Android | Resolved debugRuntimeClasspath through a local Gradle init task. Sent 53 public Maven coordinates and versions to the OSV batch API. Received 53 results and zero reported matches. See [inventory](evidence/android-dependencies.txt). Excludes build plugins, SDK, Gradle distribution and vulnerabilities absent from the database. |
| Permissions and data | Inspected manifest and API boundary. Camera is optional. No microphone permission or broad storage access. Verified denial and stop with emulator. No physical phone or private media was used. |

This is a development review. No production signing or security certification. Keep the local API bound to loopback. Never expose its port to make a browser demo available on another device.
