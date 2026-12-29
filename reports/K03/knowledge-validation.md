# Engineering knowledge review

[Knowledge v2](../../packages/project-knowledge/knowledge.json) remains the shared Java and Python source. [Validator](../../scripts/knowledge.py) counted 73 parts, 30 plans across 17 domains, 25 directed relationships, 12 diagnostics, 71 source references, 25 Python templates and 12 priced entries. Zero bench-verified builds. Three validator tests exercise regression, duplicate and rejection cases. [Prior review and provenance](../K02/data-quality.md) remains applicable to the unchanged records.

| Reviewed identity | Supported configuration | Boundary |
|---|---|---|
| [Arduino Uno Rev3](https://docs.arduino.cc/hardware/uno-rev3/) | AVR, 5 V logic, USB-B data, D2 for tally input | No native Wi-Fi. No inferred GPIO current budget. |
| [Espressif ESP32-DevKitC V4](https://docs.espressif.com/projects/esp-dev-kits/en/latest/esp32/esp32-devkitc/user_guide.html) | WROOM-32E module, 3.3 V logic, Micro-B data, IO18 for tally input | Verify module and headers. USB input voltage does not specify input pin tolerance. |

The two board records use the USB-powered configuration. No substitute supply or pin rating can be inferred from it. Accessories, pins and code differ. Prices are dated examples. Structural checks cannot certify every rating or establish live prices or source availability. Unverified measurements and unpriced stock remain unknown. [Compatibility review](compatibility-validation.md) · [Build results](code-compilation.md)
