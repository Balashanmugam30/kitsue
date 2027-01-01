# Kitsue · Spark Studio pilot

**Your ideas. Made real.**

Kitsue is a native Android workshop for students. Choose a project, check what you already have, estimate what you need and keep a record of the build. Plans, examples, simulations and the experimental recognition model ship in the APK. Your notebook stays on your device.

[Run Kitsue](docs/onboarding/RUN-KITSUE.md) · [Android for beginners](docs/onboarding/ANDROID-BEGINNER-GUIDE.md) · [Revised pilot gallery](reports/K04/Spark/correction/README.md) · [96 design states](reports/K04/Spark/coverage.md) · [Engineering report](report.md)

## Build the app

From the repository root on Windows, use JDK 21 and Android SDK 36.

```powershell
.\apps\android\gradlew.bat -p apps/android assembleDebug
```

Install the debug APK from `apps/android/app/build/outputs/apk/debug/app-debug.apk` using the [upgrade instructions](docs/onboarding/RUN-KITSUE.md). Preserve the existing signing identity and app data. A portfolio export cannot restore a notebook.

## Use the workshop

Open Today to resume a project or Explore to choose one. Add confirmed equipment to My Kit. Prices are illustrative, and unpriced items still need quotes. Every change to a build should preserve its earlier observations.

Lens can suggest a component family and can also mistake an unknown part for a supported one. Check the model, quantity and condition yourself. Optional ARCore guidance tracks a print. It cannot verify a circuit, wiring or electrical safety. Use the manual path when tracking is unavailable.

## Development

The optional [loopback API](docs/architecture/api-contracts.md) uses the same versioned [knowledge](packages/project-knowledge/knowledge.json) as Android. It has separate storage and no automatic sync. Android runs without the service.

Follow [AGENTS.md](AGENTS.md), [architecture](docs/architecture/system-architecture.md) and the [verification commands](docs/onboarding/RUN-KITSUE.md). [CI](.github/workflows/check.yml) checks the Android build, catalogue, vision utilities and backend. Run device tests separately on an isolated profile. Keep credentials and personal evidence out of Git. Retain [source credits](docs/design/asset-manifest.md) and respect individual asset licences.

[Website retirement](reports/K04/website-removal.md) · [Security review](reports/K04/security.md) · [Historical changes](CHANGELOG.md)
