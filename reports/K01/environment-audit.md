# Environment audit · 28 December 2026

Preflight used Get-CimInstance, Get-PSDrive, Get-Command, nvidia-smi, Git/gh, adb, emulator, SDK directories and tool inventories. Values here are redacted summaries. No machine name, serial, credentials or personal home path is required.

| Surface | Observed |
|---|---|
| Host | Windows 11 Home Single Language build 10.0.26300, Core i5-13450HX, 25,463,480,320 addressable bytes (~23.7 GiB). C drive initially 127,406,391,296 bytes free. |
| GPU | NVIDIA RTX 3050 laptop, 6,144 MiB, driver 581.86, CUDA compatibility 13.0 from nvidia-smi. Training toolkit not established or needed. |
| Source control | Git 2.50.1.windows.1, gh 2.86.0, keyring login, admin access. Empty local folder and public Balashanmugam30/kitsue remote, no refs. Global AGENTS.md read. Directory writable. No pre-existing project files. |
| Java and Studio | Microsoft OpenJDK 21.0.12.1, javac present. Studio AI-262.9437.185.2621.16467767 in local Programs. Studio GUI not launched. |
| Android | SDK platforms 35, 36. Build Tools 35.0.0, 36.0.0. SDK Manager, avdmanager, emulator 37.2.12, adb 1.0.41 / 37.0.1. WHPX usable. Google APIs x86_64 API 34. Existing AVD left alone. Created Kitsue_K01 and verified boot on port 5562. No USB phone. |
| Gradle | No global binary on PATH. Existing 8.12 and 9.1.0 caches. Wrapper generated from 9.1.0 after URL test timeout. Checked ZIP and wrapper JAR against [published hashes](https://gradle.org/release-checksums/). Distribution checksum pinned. |
| Web | Node 22.20.0, npm 10.9.3, Next 16.5.3, Playwright 1.66.1, installed Chrome, Lighthouse 13.9.1. |
| Service | Python 3.13.6, uv, project venv, FastAPI 0.169.1, Pydantic 2.14.4, Uvicorn 0.58.0. Docker client 29.8.2 present, Linux engine pipe unavailable. No daemon required. |
| Environment | Inspected variable names only. JAVA_HOME, ANDROID_HOME, ANDROID_SDK_ROOT, Git and cloud-related variables present. No values printed or checked into source. CLI actions scoped to repo, app data, package caches and dedicated AVD. No global permission changes. |

78 directories across the two user skill roots at inspection. Plugin cache families included 21st, Context7, user-created, bundled, curated and primary runtime. [Capability matrix](tool-capability-matrix.md) records functional evidence separately from discovery.
