# Parts knowledge · 28 December 2026

> K02 update · The 73 identities and source keys are in [knowledge.json](../../packages/project-knowledge/knowledge.json). [Source review and reuse limits](../../reports/K02/data-quality.md). The material below records the earlier assessment.

[Catalogue](../../packages/project-knowledge/catalog.json) contains thirteen purchasing identities. Only two are controller-specific. Prices are illustrative integer paise. An unknown price remains null. No supplier quotes, stock checks or observed prices were stored.

| Model | Inputs and limitations | Source |
|---|---|---|
| Uno R3 | 5 V logic, D2 pulled up, USB-B data, AVR, no onboard Wi-Fi. Male leads into Uno sockets. | [Arduino datasheet](https://docs.arduino.cc/resources/datasheets/A000066-datasheet.pdf) |
| ESP32-DevKitC V4 WROOM-32E | 3.3 V IO18, USB Micro-B, female ends for male headers. Only scan count, no credentials or connection. | [Espressif guide](https://docs.espressif.com/projects/esp-dev-kits/en/latest/esp32/esp32-devkitc/user_guide.html) |
| Switch, jumpers, breadboard, cables | Dry normally open contact to ground. No powered sensor, external source or driven load. Verify physical fit and cable data capability locally. | [Input concept](https://docs.arduino.cc/built-in-examples/digital/InputPullupSerial/) |
| Computer, IDE, Python, paper and enclosure | Design assumptions or tools. Check case fit after variant choice. | [Python library](https://docs.python.org/3/library/statistics.html) |

Unspecified current limits, module revisions, adapters, protocols and header differences are unresolved. No automatic substitution for them. Restrict this demonstration to USB logic inputs. No electrical certification.

[Robu](https://robu.in/), [ElectronicsComp](https://www.electronicscomp.com/) and [element14 India](https://in.element14.com/) surfaced supplier storefronts. RS access inconclusive. No price scraping. Raspberry Pi and Adafruit manuals are future sources, with SparkFun tutorial access inconclusive.
