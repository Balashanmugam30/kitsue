# Catalogue provenance · 28 December 2026

> K02 update · The 30 project records, original examples and refs are in [knowledge.json](../../packages/project-knowledge/knowledge.json). [Compatibility review](../../reports/K02/compatibility-validation.md). The material below records the earlier assessment.

Eight pattern records, seven underlying topics. Two related builds share a counting goal. One record is an academic experiment. All briefs, step lists, estimates and snippets are original planning material. None has been validated on a physical bench.

| ID | Project | Starting reference | Adaptation |
|---|---|---|---|
| uno | Pocket tally counter | [uno](https://docs.arduino.cc/hardware/uno-rev3/) | GND → switch → D2 (pull-up) → USB serial |
| esp | Wi-Fi tally counter | [esp](https://docs.espressif.com/projects/esp-dev-kits/en/latest/esp32/esp32-devkitc/user_guide.html) | GND → switch → IO18 (pull-up) → USB serial + Wi-Fi scan |
| adder | One-bit adder | [logic](https://new.vlab.co.in/electronics-and-communications/digital-electronics-lab-i-96) | A, B → XOR / AND → sum, carry |
| rain | Rooftop rain ledger | [rain](https://www.energy.gov/cmei/femp/articles/rainwater-harvesting-calculator) | Rainfall × area × efficiency → litres |
| bridge | Truss sketchbook | [truss](https://ocw.mit.edu/courses/3-91-mechanical-behavior-of-plastics-spring-2007/resources/05_trusses/) | Supports → reactions → joint balance |
| log | Sensor log audit | [stats](https://docs.python.org/3/library/statistics.html) | CSV → validation → median |
| iris | Classifier field notes | [iris](https://scikit-learn.org/dev/auto_examples/neighbors/plot_classification.html) | Features → scaling → kNN → held-out score |
| spectrum | Absorbance study | [lab](https://ocw.mit.edu/courses/5-35-introduction-to-experimental-chemistry-fall-2012/3f54ecef6f159a0a11dd60251491e075_MIT5_35F12_Mod1_Background.pdf) | Approved table → fit → residual plot |

The count logic also draws on [input pull-up behaviour](https://docs.arduino.cc/built-in-examples/digital/InputPullupSerial/) and the [Wi-Fi API](https://docs.espressif.com/projects/arduino-esp32/en/latest/api/wifi.html). Simulations and analytical prompts have narrower scope than a complete course.

[Project Hub](https://projecthub.arduino.cc/), [Hackster](https://www.hackster.io/), [Hackaday](https://hackaday.io/), [Instructables](https://www.instructables.com/) and [SIH](https://www.sih.gov.in/) are leads for robotics, student challenges and fabrication themes. No wholesale import or unverified tutorials. GitHub holds the implementation. IEEE Xplore did not yield a usable source in this review. ArXiv is used for the MECCANO paper. Future expansion needs source-level review, bench testing and ownership checks.
