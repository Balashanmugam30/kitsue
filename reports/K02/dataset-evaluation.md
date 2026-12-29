# Data acquisition, rights and evaluation design

The [previous candidate register](../../docs/research/dataset-manifest.json) includes historical leads. K02 admitted one publicly licensed release. Generic Roboflow, Kaggle, Zenodo, Hugging Face and repository listings do not establish training permission. No new distribution-specific approval is claimed for unacquired leads.

## Acquired release

[ElectroCom61 v2](https://data.mendeley.com/datasets/6scy6h8sjz/2) · [DOI](https://doi.org/10.17632/6scy6h8sjz.2) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Md Faiyaz Abdullah Sayeedi Faiyaz, Anas Mohammad Ishfaqul Muktadir Osmani, Taimur Rahman and Jannatul Ferdous Deepti, 2024. Original lab at United International University. Release metadata and the archive training configuration indicate attribution licensing. Retain credit, link and modification history. The licence does not confer third-party trademark or personality rights.

2,121 images, 640 × 640, 12,937 YOLO rectangles, 61 source classes. SHA-256 of the archive `4126bd257c47f4933c7227eea47a29d0a3b6ab1028bec1050a72637f9910202f`. Changes include re-grouping, cropping, grayscale conversion, label consolidation, distractor partitioning, model fitting and weight quantisation. No source photos committed. The [class counts](dataset.json) include unused labels and the post-selection split. The earlier broad listings supplied no training images. There were no owner captures.

## Split integrity

The [preparer](../../tools/vision/prepare.py) pins the archive digest and bounds entry count and size. It checks decodability, label identity, rectangle extent and duplicates. It groups common source stems, three-minute capture windows or sequential file blocks and near neighbours within three dHash bits on scene or crop. Four extra neighbour links, no exact image duplicates, four crops too small. Split optimisation with seed 20261228 uses label totals only. The 139 resulting groups are disjoint by identifier. Original vendor folders were repartitioned. No augmentation precedes splitting.

| Subset | Crops | Other | Known |
|---|---:|---:|---:|
| Train | 3,550 | 2,090 | 1,460 |
| Validation | 707 | 307 | 400 |
| Test | 640 | 304 | 336 |

Negative classes are disjoint between partitions. Missing physical instance IDs and common sources leave residual correlation risk. Negative annotated objects are an easier task than a cluttered room or empty frame. The labelled square is centred using the human box. There is no automatic localisation, and these metrics cannot establish performance on uncropped camera scenes. [Original intake and phone protocol](physical-validation-checklist.md).

## Reproduce

Download the licensed YOLO archive from version 2 after reviewing the licence. Put it in the ignored `.local/vision/electrocom61.zip`. Preparation stops on a digest mismatch. Use the dedicated tool environment described in [training results](training-results.md). Per-file image and annotation digests go in the private `.local/vision/public/hashes.json`. The registered aggregate record digest allows comparison without publishing that ledger.
