# Integration and data model

## Request contracts

[Interactive schemas](http://127.0.0.1:8000/docs) · [Strict input types](../../services/api/advisor.py) · [Shared cases](../../packages/project-knowledge/golden.json) · [Visibility cases](../../packages/project-knowledge/visual.json)

All new operations are stateless JSON POSTs. Requests over 64 KiB and chunked/missing-length requests are rejected. The application runs on loopback. Existing /v1 owner operations still need a bearer key. No v2 write, model upload, file upload, external instructions or code execution.

| Path | Body | Response |
|---|---|---|
| /v2/recommend | Optional preferences, inventory, literal query and within_budget | Ranked records, weights, eligibility, blockers, tests, links and paise quote |
| /v2/search | Same plus category all, plans, parts, diagnostics or sources | At most 40 local matches, exact or substring then one-letter substitution |
| /v2/alternative | Same plus project, candidate and retain_wifi (defaults true) | Compatibility status and rationale. Complete swap plans include quote, target and difference when both costs are known. |
| /v2/plan | idea, optional equipment and output | Up to three sourced patterns, missing fields, unmatched terms and conflict or unsupported notices |
| /v2/check | task, visible, marker, frames, confirmed | Rule decision over submitted facts only. These facts can be simulated. |

```json
{"preferences":{"interests":["Instrumentation"],"budget":30000,"hours":3,"internet":false},"inventory":[{"model":"uno","count":1,"confirmed":true,"condition":"working"},{"model":"pc","count":1,"confirmed":true}]}
```

The optional controller field names an exact part, independently of the plan ID. A null part price makes the required balance unknown when a unit is missing. A zero software fee does not establish installation. All inventory and compatibility decisions require explicit user confirmation. Stock is capped by required quantity before valuation.

## Persistence and upgrade

Android retains application ID studio.kitsue, private preferences workshop and key v1. On load, absent schema means 1. Migration adds schema 2, a stable per-project UUID and any missing history or notes arrays in memory. The next normal save persists them. A newer schema refuses to load. An old confirmed inventory entry keeps K01's working semantics. Condition, accessories, source, preferences and journal metadata are additive. Variant-free custom entries never fulfil a canonical requirement. Existing image references stay private. Export to clipboard requires user action.

Evidence holds project, revision, task, mission, rule, model, timestamp, source, decision, visibility, marker, frames, confirmation, reason and nullable confidence. Manual reports can coexist with insufficient visibility. They never change completion. The portfolio omits attachment URIs and includes stated work, test records and limitations. Simulated outputs retain their own type.
