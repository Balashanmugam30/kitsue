# Correction register

| ID | Severity and area | Evidence and cause | Change and check |
|---|---|---|---|
| D01 | P0 notebook loss risk | Single logical copy, absent key can yield empty work | Validated previous generation and malformed fixtures |
| D02 | P1 stock | Duplicate API rows summed, coercion on device | Reject ambiguous quantities in both engines |
| D03 | P1 model | 307 missed known crops | RGB competition, frozen groups and parity |
| D04 | P1 Lens | Camera stalls can leave old labels | Expiry and temporal tests |
| D05 | P1 placement | Interrupted session can leave stale guidance | Invalidate and test fallback |
| D06 | P1 firmware | Missing ESP32 compile | Pin and build both targets |
| D07 | P2 portfolio | Missing revision and code context | Extend filtered export |
| D08 | P2 native | K02 frame p95 150 ms | Profile rendering and retest |
| D09 | P2 web | Mobile TBT 333 ms once | Inspect main thread, repeat audits |
| D10 | P2 accessibility | Physical TalkBack unknown | Test software separately |
| D11 | P1 physical | No approved field session | Bench and phone protocol |
| D12 | P2 tools | Historical training advisories | Isolate and audit |

P0 describes potential impact. No known loss of owner work. Earlier binary transfer, artwork, placement scope and form-name fixes stay in regression scope.


## Disposition after verification

| ID | Current result | Evidence |
|---|---|---|
| D01 | Mitigated on synthetic failures. Dual loss and power failure open. | [Notebook](data-integrity.md) |
| D02 | Corrected for duplicate rows and invalid quantities in tested inputs. | [Backend](api-validation.md) |
| D03 | Partial. More supported accepts and higher unknown error. Experimental. | [Comparison](model-competition.md) |
| D04 | Corrected in temporal rules. Positive camera hand-off unverified. | [Lens](lens-integration.md) |
| D05 | Corrected in rule tests and unavailable path. Physical tracking blocked. | [Placement](ar-validation.md) |
| D06 | Closed for compilation only. All five targets passed. | [Firmware](code-compilation.md) |
| D07 | Closed for the structured portfolio with revision and code references. | [Workflow](student-workflow-validation.md) |
| D08 | Partial. Better controlled medians, targets missed. | [Android](android-performance.md) |
| D09 | Open. Desktop median improved, mobile deteriorated. | [Lab](web-performance.md) |
| D10 | Open. Axe checks passed. Device assistive technology remains. | [Accessibility](accessibility.md) |
| D11 | Blocked. No authorised trials. | [Protocol](physical-validation-checklist.md) |
| D12 | Contained. One outstanding advisory in isolated Pillow. | [Security](security.md) |
| D13 · P1 troubleshooting | Corrected a K03 crash when populating the extra unknown choice past the last diagnostic. | [Journey rerun](test-results.md) |
| D14 · P1 early interaction | Corrected the empty early-open disclosure and verified the form after delayed script loading. | [Hosted checks](https://github.com/Balashanmugam30/kitsue/actions/runs/52514986353) |
| D15 · P1 build input | Replaced command-line executable selection with fixed CLI and firmware digest checks. | [Ruff and rerun](test-results.md) |

[Legacy K2-01 through K2-04](../K02/defect-register.md) scope, transfer, artwork and form checks remain represented by the device journey, RGB replay, resource checks and browser assertions. K2-05 through K2-08 map to D09, D08, D03 and D12. Severity covers P0 critical loss, P1 major malfunction, P2 performance or usability and P3 minor improvements.
