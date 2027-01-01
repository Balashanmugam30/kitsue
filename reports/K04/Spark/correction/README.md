# Kitsue · Revised native pilot

[Offline comparison](index.html) · [Pip and motion](#pip-and-motion) · [Performance](#performance) · [Access](#access-and-limitations)

These screenshots come from Android Views running on Kitsue_K01, API 34. Compare the pilot archived at 0ce0aad with the revised build on a sample notebook. S01 is a frame from the launch recording. Open any image for a closer look.

## S01 · Splash

A single launch scene carries Pip from the Android icon to a lit pedestal. The wordmark rises as the notebook opens.

Cold launched the saved sample and returned from Home.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Splash](../pilot/screen-splash.webp) | ![Revised Splash](screen-splash.webp) |

## S02 · Welcome

Pip waves between workshop parts. A single orange setup button anchors the screen. Skip stays in the top bar.

Skipped setup and checked first use. Separately opened setup and saved preferences.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Welcome](../pilot/screen-welcome.webp) | ![Revised Welcome](screen-welcome.webp) |

## S07 · Today

The active build leads. The next instruction, progress and Continue build action sit together. Quick tools fold away.

Opened All steps, dismissed the sheet and reopened the workspace.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Today](../pilot/screen-today.webp) | ![Revised Today](screen-today.webp) |

## S09 · Explore

One featured project leads into a list of illustrated results. Search stays visible. Filters and explanations open on demand.

Searched, cleared an empty result, moved through the spotlight and opened a project.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Explore](../pilot/screen-explore.webp) | ![Revised Explore](screen-explore.webp) |

## S19 · Workshop

A progress dial shows the saved build. A list of tools and parts replaces the tile grid, with Resume project as the main action.

Resumed the Pocket tally counter project and opened Smart Swap.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Workshop](../pilot/screen-workshop.webp) | ![Revised Workshop](screen-workshop.webp) |

## S34 · Smart Swap

The two boards share a comparison surface. Selection changes the board size and reveals its pins. The cost difference and incomplete pricing warning stay visible.

Selected ESP32. Cancelled a proposed switch, then confirmed a change and checked the revised parts cost.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Smart Swap](../pilot/screen-swap.webp) | ![Revised Smart Swap](screen-swap.webp) |

## S39 · Guided Build

The part sits on a dark technical drawing surface. One step and a separate caution precede the completion button.

Completed a step, saw Pip react, used Undo and verified that progress returned to zero.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Guided Build](../pilot/screen-build.webp) | ![Revised Guided Build](screen-build.webp) |

## S67 · Lens

A target frames the sample part. Pip steps aside for the camera. Manual entry stays within reach.

Denied access, retried with the virtual camera, stopped analysis and opened manual entry.

| Previous Android | Revised Android |
| --- | --- |
| ![Previous Lens](../pilot/screen-lens.webp) | ![Revised Lens](screen-lens.webp) |

## Pip and motion

The same sprout, clay body and limbs carry through every pose. Pip blinks and breathes at rest, smiles on a welcome tap, looks between boards and responds to denied permission. Saved steps trigger a wink. Completion triggers celebration. This sheet shows nine live native views together in an isolated test.

[Cold launch](splash.mp4) · [Pilot walkthrough](navigation.mp4) · [All steps sheet](actions.mp4) · [Board choice and undo](swap-build.mp4)

![Launcher icon](launcher.png)

![Pip poses](screen-expressions.webp)

## Performance

Medians of six runs per APK over two emulator boots. Each boot used the same sample project, API 34, 1080 × 2400 at 420 dpi and normal motion. Each run includes a cold launch and six taps. Screen recording was off.

| Metric | 0ce0aad | Revised |
| --- | ---: | ---: |
| Cold launch | 1,280.5 ms | 1,238.5 ms |
| Frame p50 | 30 ms | 30.5 ms |
| Frame p95 | 150 ms | 200 ms |
| Janky frames | 12.97% | 19.59% |
| PSS | 105,545.5 KiB | 90,858.5 KiB |

Median PSS fell by 13.9% across all runs. The combined cold-start median hides a small slowdown within each boot. The revised app drew fewer frames on both boots, which changes the denominator of the jank rate. The higher p95 also shows longer delays. The recordings and gfxinfo totals do not isolate the cause. The full-screen fade is gone, but launch and navigation still include artwork upload and layout work. Frame pacing needs further profiling. Owner acceptance of this tradeoff is pending.

### First boot

| Metric | 0ce0aad | Revised |
| --- | ---: | ---: |
| Cold launch | 1,669 ms | 1,732 ms |
| Frame p50 | 34 ms | 32 ms |
| Frame p95 | 150 ms | 200 ms |
| Janky frames | 22.30% | 28.57% |
| PSS | 91,964 KiB | 95,392 KiB |

### Second boot

| Metric | 0ce0aad | Revised |
| --- | ---: | ---: |
| Cold launch | 762 ms | 782 ms |
| Frame p50 | 28 ms | 25 ms |
| Frame p95 | 125 ms | 200 ms |
| Janky frames | 9.71% | 14.93% |
| PSS | 137,180 KiB | 86,325 KiB |

Run PilotTest on the isolated build with gallery mode enabled. Keep the resulting notebook. Install each isolated build with adb install -r, wait two seconds and run python measure.py here. Order was previous, revised, revised, previous, previous, revised. The script force-stops only the QA app, uses am start -W, waits two seconds, taps Explore, Workshop, You, Today, Explore and Today at 1.25-second intervals, then reads gfxinfo and meminfo. High variability prevents attributing differences to any single change.

[Script](measure.py) · [Samples](samples.json)

## Access and limitations

Checked 880 × 1760 at 420 dpi, 130% text, landscape, typing with the keyboard visible, slow and fast swipes, recreation and returning from Home. Smaller screens scroll to the primary action. The step sheet has a labelled close button. The saved step is announced. An intermediate reduced-motion check measured zero additional frames during 4.7 seconds of idle Today. Normal motion was restored. Contrast checks against solid palette endpoints gave 5.99∶1 on orange, 8.40∶1 on the caution and 6.90∶1 for secondary text on paper.

Performance is still open for owner review. The emulator does not establish hardware frame pacing, real camera performance, AR tracking or electrical safety. TalkBack, Switch Access and a full contrast audit remain outstanding. Supplementary camera and size checks were captured during iteration. The eight comparisons and recordings show the final pilot.

[First use](screen-first-use.webp) · [Step sheet](screen-steps.webp) · [Board choice](screen-alternative.webp) · [Step saved](screen-saved.webp) · [Saved project](screen-cold.webp) · [Compact](screen-compact.webp) · [130% text](screen-large-text.webp) · [Keyboard](screen-keyboard.webp) · [Warm return](screen-return.webp) · [Reduced motion](screen-still.webp) · [Permission](screen-permission.webp) · [Denial](screen-denied.webp) · [Virtual scene](screen-lens-live.webp) · [Camera stopped](screen-lens-paused.webp) · [Manual entry](screen-manual-lens.webp) · [Landscape](screen-landscape.webp)
