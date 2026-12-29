# K03 checkpoint ledger · 29 December 2026

| Checkpoint | Observed result | Evidence |
|---|---|---|
| C01 | Protected K02, mapped systems and retained earlier evidence | [Baseline](baseline-audit.md) · [Register](defect-register.md) |
| C02 | Checked previous-copy recovery, inventory constraints and revision scope | [Integrity](data-integrity.md) |
| C03 | Reused one licensed source, no independent test set | [Data](dataset-engineering.md) · [Protocol](evaluation-protocol.md) |
| C04 | Trained RGB challenger, promotion withheld | [Training](training-results.md) · [Metrics](model-evaluation.md) |
| C05 | Offline Java parity, refusal and retry, real hand-off pending | [Lens](lens-integration.md) · [Mobile](mobile-inference.md) |
| C06 | Stale tracking and project checks, fallback verified, physical trials blocked | [AR](ar-validation.md) · [Matrix](spatial-task-matrix.md) |
| C07 | Knowledge checks and firmware compiles passed, bench blocked | [Knowledge](knowledge-validation.md) · [Builds](code-compilation.md) |
| C08 | Workshop fixture passed after troubleshooting correction | [Journey](student-workflow-validation.md) |
| C09 | Cold and pacing medians improved, thresholds missed | [Android](android-performance.md) |
| C10 | API and browser regressions passed, lab speed targets missed | [API](api-validation.md) · [Web](web-performance.md) · [Access](accessibility.md) |
| C11 | Local and hosted checks passed, research advisory remains | [Security](security.md) · [Tests](test-results.md) |
| C12 | Debug upgrade and local services verified. Internal inspection only | [Delivery](FINAL-REPORT.md) · [Gallery](evidence/README.md) |

## Tools actually exercised

| Available path and invocation | Use and outcome |
|---|---|
| PowerShell, Git status, log, grep, diff and gh run view | Source mapping, baseline and [CI checks](test-results.md). Targeted source reading sufficed. |
| Gradle wrapper, Android lint, ADB am, uiautomator dump, screenrecord, gfxinfo and meminfo | Build, inspect and time the Java app. [Frame data](evidence/android.json). No physical profiler session. |
| CameraX and Android profiling guidance, Espresso and JUnit | Lifecycle review, device journeys and controlled trace comparison. The emulator returned service unavailable. |
| Python, torch CPU, OpenCV, NumPy and Pillow | [Crop replay, smoke and training](training-results.md). CUDA training unavailable. |
| Arduino CLI compile and pinned board packages | [Compile summaries](evidence/firmware.json). No board access. |
| Playwright guidance and CLI, axe, Chrome DevTools MCP trace and console, Lighthouse CLI | [Browser checks](web-performance.md). Desktop and mobile production demo. |
| Security review guidance, Ruff, npm audit, pip-audit, OSV and validate.py | [Scoped findings](security.md). |
| Official documentation, local Notion project context, FFmpeg and ffprobe | Review sources, retain project decisions, compress and inspect the [recordings](evidence/README.md). |
