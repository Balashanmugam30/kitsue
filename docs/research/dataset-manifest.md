# Acquisition register · 28 December 2026

> K02 update · [Release manifest](dataset-manifest.json) · [Rights, attribution, intake and split](../../reports/K02/dataset-evaluation.md). The material below records the earlier assessment.

Publisher-level review. Counts describe published collections, never samples inspected or accepted. Zero training assets acquired. See [structured records](dataset-manifest.json) for the class lists or task groupings, limitations, access, rights and split controls. Broad assembly taxonomies are summarised, not independently enumerated.

| Candidate | Publisher count | Licence | Decision |
|---|---|---|---|
| [Arduino Uno- ESP32](https://universe.roboflow.com/hau-bui-pd8s8/arduino-uno-esp32) | 42 images, two versions | CC BY 4.0 | Review only, acquisition pending |
| [Arduino](https://universe.roboflow.com/emmass-workspace/arduino-ugn9a-benpa) | 844 images, one version | CC BY 4.0 | Review only, acquisition pending |
| [Airost Internship Project](https://universe.roboflow.com/airost-internship/airost-internship-project) | 1,697 images, five versions | CC BY 4.0 | Review only, acquisition pending |
| [Electronic Components Detection](https://universe.roboflow.com/xiami/electronic-components-detection-joj7n-b8xpi) | 3,650 images, zero dataset versions listed | BY-NC-SA 4.0 | Reject for product use |
| [T-LESS](https://cmp.felk.cvut.cz/~hodanto2/darwinset/) | Publisher rounds to 38k train and 10k test per sensor, 3 synchronised sensors | CC BY 4.0 | Review only, acquisition pending |
| [Assembly101](https://assembly-101.github.io/) | 4,321 videos | CC BY-NC 4.0 | Reject for product use |
| [MECCANO Multimodal](https://iplab.dmi.unict.it/legacy/MECCANO/) | 20 videos (11 train, 9 validation/test) per publisher listing | Unresolved | Reject for product use |

The [BOP index](https://bop.felk.cvut.cz/datasets/#T-LESS) lists T-LESS under CC BY 4.0. Use the publisher's per-sensor counts rather than adding correlated views. [MECCANO paper](https://arxiv.org/abs/2209.08691) describes an industrial-like assembly task. Its publication licence is insufficient for the data. [Open Images](https://storage.googleapis.com/openimages/web/index.html) and [COCO](https://cocodataset.org/) may provide background negatives after image-level rights checks. Neither establishes a verified board set. No standalone connector family cleared. Seek consented USB-B, Micro-B and damaged/occluded negatives.

## K02 gates

1. Freeze the chosen release ID, download URL, rights text, contributor credit, retrieval timestamp, checksum and export settings. Keep originals out of the Git tree. Resolve image and participant rights before download.
2. Hash exact files, cluster perceptual duplicates and review borderline groups across all sources. Assign one group per physical unit, scene, participant and session. Reserve whole suppliers and phones for evaluation. Preserve official test sets.
3. Review small boxes and ambiguous classes twice, normalise rotation and labels, log rejections. Count instances per class and per scene. Balance after partitioning, augment training only. Pin code, seed, environment and split manifest.
4. Test clutter, empty benches, unfamiliar boards, replicas, worn cables, glare, movement and unsupported views. Report per-class recall, false acceptance, abstention, calibration and latency by device. No synthetic-only validation or automatic component confirmation.
