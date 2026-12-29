# Firmware compilation

[Rebuild helper](../../scripts/compile_examples.ps1) · [Reviewed hashes](../../scripts/compile_examples.py) · [Compiler summaries, source digests and maximums](evidence/firmware.json)

Windows x64 [Arduino CLI](https://arduino.github.io/arduino-cli/) 1.6.1. Uno R3 uses arduino:avr:uno with Arduino AVR Boards 1.8.8, avr-g++ 7.3.0. ESP32-DevKitC V4 WROOM-32E uses the generic ESP32 Dev Module profile esp32:esp32:esp32, Arduino-ESP32 3.3.13 and xtensa-esp-elf-g++ 14.4.0. See [Espressif installation](https://docs.espressif.com/projects/arduino-esp32/en/latest/installing.html) and [board settings](https://docs.espressif.com/projects/arduino-esp32/en/latest/guides/tools_menu.html). Generic build profile does not verify the exact module installed.

| Template | Target and dependency | Flash bytes | Static RAM bytes | Exit | Warnings |
|---|---|---:|---:|---:|---:|
| uno | Uno · core | 2160 | 193 | 0 | 0 |
| heartbeat | Uno · core | 924 | 9 | 0 | 0 |
| range | Uno · core | 2390 | 196 | 0 | 0 |
| esp | ESP32 · bundled WiFi.h | 897417 | 46040 | 0 | 0 |
| wifi | ESP32 · bundled WiFi.h | 894417 | 46032 | 0 | 0 |

Install the reviewed CLI at .local/avr/cli/arduino-cli.exe. Use a private local data directory. From the repository root in PowerShell run these commands for a clean installation, skipping installed versions.

```powershell
$env:ARDUINO_DIRECTORIES_DATA="$PWD/.local/avr/data"
$env:ARDUINO_DIRECTORIES_DOWNLOADS="$PWD/.local/avr/download"
$env:ARDUINO_DIRECTORIES_USER="$PWD/.local/avr/user"
$cli="$PWD/.local/avr/cli/arduino-cli.exe"
$extra="https://espressif.github.io/arduino-esp32/package_esp32_index.json"
& $cli core update-index --additional-urls $extra
& $cli core install arduino:avr@1.8.8
& $cli core install esp32:esp32@3.3.13 --additional-urls $extra
pwsh -NoProfile -File scripts/compile_examples.ps1
```

The helper checks the CLI and five catalogue digests, creates fresh directories, compiles with all warnings enabled and two jobs, retains logs privately and reports exits. Memory numbers are compiler estimates. No upload, flash, Wi-Fi scan or attached board test. No student code executed.
