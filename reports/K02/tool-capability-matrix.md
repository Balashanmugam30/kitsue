# Tools and scope

| Capability | Use and evidence |
|---|---|
| Git, GitHub CLI, Actions | Baseline and remote refs, source diff, [two job logs](test-results.md). No merge or deployment. |
| Repository mapping and research | Targeted source searches, existing architectural notes, manufacturer links and [dataset release](dataset-evaluation.md). Direct source inspection was authoritative. |
| Android CLI, camera and profiling guidance | Serial-specific ADB, Android SDK 36, Gradle, CameraX, permission denial, emulator rotation, gfxinfo, meminfo and [actual recordings](evidence/README.md). No Studio profiler trace or physical phone result. |
| Web testing and accessibility guidance | Playwright tests and additional browser scripts, Chrome DevTools MCP trace and issues, axe-core and Lighthouse 13.9.1. [Results](accessibility.md). |
| Security and dependency restraint | Native Java evaluator, fixed-size model, OSV coordinate checks, npm audit, pip-audit, Android lint and tracked-file scan. [Review](security.md). |
| Vision | Python, PyTorch CPU, Pillow, NumPy and OpenCV, two small model families and version repeat. [Reproduction](training-results.md). No GPU training, remote inference or third-party code execution service. |
| Spatial | Google ARCore SDK and arcoreimg score. [Unavailable-service and manual paths](ar-validation.md). |
| Firmware and media | Arduino CLI AVR compile only. FFmpeg and FFprobe for public screen evidence. No new decorative assets. |
| Independent acceptance | Automated comparisons plus manual review. No claim that Vesper or the owner approved the result. |

Specialist guidance informed testing and engineering choices. Only tools with observable outputs receive verification credit.
