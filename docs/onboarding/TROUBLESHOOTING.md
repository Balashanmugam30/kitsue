# Troubleshooting

## Android and API checks

- **Unexpected price.** Confirm quantities, exact board, working condition, cable, software and computer. Unknown totals require a quote. Prices are illustrative.
- **No suggestion.** Check Android camera permission and retry in Lens after returning. Even a well-framed supported item can be missed. Rebuild from the reviewed branch for a model integrity error. Never side-load replacement weights. Use My Kit directly.
- **Placement unavailable.** Use Build on a supported Uno revision. Service absence, denied permission or an unstable print can prevent tracking. Use manual guidance and record only what you observed.
- **Blank notebook.** The .qa.r package has separate fixtures. Start studio.kitsue/.MainActivity explicitly. Preserve data on signing, schema or write errors. Keep the app open on an unsaved warning and address storage before retrying.

| Symptom | Check | Recovery |
|---|---|---|
| Port busy | Inspect Get-NetTCPConnection -State Listen -LocalPort 8000 in PowerShell. | Reuse your existing service or close only your own terminal before restarting. |
| API reports 401 or 409 | Owner operations require the locally generated key and current revision. | Use the local API docs privately. Reopen the project before reapplying edits. Never paste keys into logs. |
| Startup refuses a schema | Check KITSUE_MODE and KITSUE_DB. | Use local mode and a new empty path for diagnosis. Keep the original file safe. Never reset a database merely to clear an error. |
| Gradle or SDK missing | Check java -version, ANDROID_HOME and SDK Manager. | Use the wrapper. Verify proxy and certificate configuration. Never disable TLS verification. SDK manager also lives under cmdline-tools/latest/bin. |
| Device absent or unauthorised | Check adb devices and emulator -accel-check. | Wait for boot or approve the trusted USB prompt. Specify the right serial. If a signature differs, avoid uninstalling a notebook that contains real work. |
| Empty or denied camera | Check device camera privacy, permission and rear camera availability. | You → Open app settings, allow Camera if desired, then retry in Lens. Use text instructions when unavailable. |
| Entry not saved | Inspect free storage and filtered logcat for write_error. | Use You → Save again. Preserve current app data. A referenced photo may become inaccessible when removed at its source. |
| Old project instructions | Check configuration revision and active target. | Reopen Workspace. Old journal evidence remains dated. Recheck any custom requirements before uploading firmware. |

Use `adb -s $s logcat -s Kitsue:I` for event names. Correlate API JSON records using X-Request-ID. Reproduce with synthetic data, include platform, route, expected and actual outcome. Never attach a personal notebook or raw camera frames to a public issue.

## Glass and navigation

If software graphics stutter, close only the Kitsue AVD and start it again with hardware graphics selected in Device Manager. On Android open You → Preferences to reduce glass effects or motion. Under Workspace open Project tools to find Journal, Showcase and Revise plan. Open Build to reach Code Studio and Troubleshoot.
