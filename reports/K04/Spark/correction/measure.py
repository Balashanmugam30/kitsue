"""Record one K04-C cold launch and six dock taps on the isolated API 34 fixture.

Run after the isolated PilotTest review (one sample project), portrait, no keyboard.
This command never clears data or changes settings. Run each sample independently.
"""
import json
import re
import subprocess
import time

SERIAL = "emulator-5562"
PACKAGE = "studio.kitsue.qa.r"


def adb(*args):
    return subprocess.check_output(
        ["adb", "-s", SERIAL, *args], text=True, timeout=40
    ).strip()


def shell(*args):
    return adb("shell", *args)


def extract(report, pattern):
    match = re.search(pattern, report)
    if not match:
        raise RuntimeError(f"Missing measurement for {pattern}")
    return match.group(1)


def main():
    if (adb("emu", "avd", "name").splitlines()[0] != "Kitsue_K01"
            or shell("wm", "size") != "Physical size: 1080x2400"
            or shell("getprop", "ro.build.version.sdk") != "34"):
        raise SystemExit("Expected Kitsue_K01, API 34, 1080 × 2400")

    shell("am", "force-stop", PACKAGE)
    shell("dumpsys", "gfxinfo", PACKAGE, "reset")
    launch = shell("am", "start", "-W", "-n", PACKAGE + "/studio.kitsue.MainActivity")
    if "LaunchState: COLD" not in launch:
        raise RuntimeError("Expected a cold launch")
    time.sleep(2)
    for index in [1, 2, 3, 0, 1, 0]:
        shell("input", "tap", str(index * 270 + 135), "2200")
        time.sleep(1.25)
    frames = shell("dumpsys", "gfxinfo", PACKAGE).split("HISTOGRAM")[0]
    memory = shell("dumpsys", "meminfo", PACKAGE)
    print(json.dumps({
        "cold_ms": int(extract(launch, r"TotalTime: (\d+)")),
        "frames": int(extract(frames, r"Total frames rendered: (\d+)")),
        "janky": int(extract(frames, r"Janky frames: (\d+)")),
        "p50_ms": int(extract(frames, r"50th percentile: (\d+)ms")),
        "p95_ms": int(extract(frames, r"95th percentile: (\d+)ms")),
        "pss_kib": int(extract(memory, r"TOTAL PSS:\s+(\d+)")),
    }))


if __name__ == "__main__":
    main()
