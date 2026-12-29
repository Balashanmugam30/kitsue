# Data model

> K02 update · [Notebook schema 2, evidence and preserved fields](K02-integration-contracts.md). The material below records the earlier assessment.

| Entity | Source of truth and invariants |
|---|---|
| Local owner | One installation or one API key per database. No student identity collected. |
| Profile | Experience and target level 0–5, stage, skills, interests, goal, time, team, hardware preference and INR budget. |
| Idea | Preserve original text, keep goal, output and requirements editable. Manual plans have no inferred hardware. |
| Project | Device list entry or API UUID, creation time, active pattern, numbered revision, cumulative history. No distributed identity mapping. |
| Pattern | Catalogue ID, typed mode, domain, duration, stage, level, skill, objective, architecture path, firmware target, risk, ordered milestones, starter code, source and requirements. Predecessor is the prior step. |
| Part | Exact model ID, kind, capability list, specification summary, source and nullable unit price in paise. A part can be required or optional once per plan. |
| Kit | Per-model quantity, manual confirmation and notes. Android saves privately. API accepts condition, source and confirmation per evaluation. Unknown custom models never satisfy exact requirements. |
| Evidence | Dated observation or test, linked revision. Android can retain a content URI with reader permission. API notes are text only. No inferred result. |
| Outside active workflow | PriceObservation models a dated supplier URL. Procedure and Spatial represent an asset, model version, tracking, marker, observation and checks. No supplier ingest, spatial sessions or model deployment. |

## Calculation

For each requirement, match the smaller of working confirmed stock and quantity. Sum known missing units × price into due, known matched units × price into avoided and optional gaps separately. A missing unpriced mandatory line makes remaining budget null. Over-budget known subtotals remain visible. Unpriced owned assets never add invented savings.

Ranking adds interest 18, proximity to level 8 less 4 per level, experience +4/−4, time +6/−8, team +4/−6, stage 4, skill 7, mode 6, learning goal 6, 3 per matching line and budget +12/0/−18 for fits/incomplete/over. Tie order follows the catalogue. The API searches case-folded text. Java accepts comma-separated profile fields. Scores are heuristics. No model inference.

## Revision rule

A confirmed change replaces the pattern, snapshots history and resets progress and active snippet on device. Historical observations keep their original revision. BOM, target, test, architecture, risk, cable and instructions are projections. Only the Uno and ESP32 counter pair has a supported hardware transition. Removing scanning is a scope change. Requirements in free text need human reconciliation.

Migration 001 creates the API tables and sets SQLite user_version to 1. Startup is idempotent and refuses newer versions. Write transactions check the current revision. Embedded Android state uses key v1 and fails closed on invalid top-level state.
