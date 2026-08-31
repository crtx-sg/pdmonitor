# Build order

Vertical slices. Each ships something usable and is independently testable.
Definition of done is in `CLAUDE.md` — "it runs" is not it.

| # | Slice | Delivers | Blocked by |
|---|---|---|---|
| 0 | Repo scaffold | Module boundaries, `features/api`, `external/` layout, build profiles, lint rule blocking vendor headers in app code, CI licence gate + SBOM | — |
| 1 | Config and consent core | Four-tier config, tier-A bundle versioning and stamping, audit log, CFG-1 enforcement | 0 |
| 2 | Local store | Encrypted schema, provenance, time integrity, offline-first | 1 |
| 3 | Event logging | Medication, food with protein band, exercise, motor state, fall, note. **Ship this first — it is useful on its own and needs no signal processing** | 2 |
| 4 | Scheduler | 30-min cadence, dose-relative triggers, quiet hours, Doze handling | 1 |
| 5 | Tapping test end-to-end | Capture → features → store → simple trend. The first full vertical slice through every layer | 2, 4 |
| 6 | Audio capture | Uncompressed PCM, quality gates, re-prompt on failure | 2 |
| 7 | Acoustic features | openSMILE vendored, adapter, feature versioning | 6, spec 3.1 |
| 8 | Speech tasks | Sustained vowel, DDK, passage pool with rotation, monologue | 6, 7 |
| 9 | Baselines and normalisation | Baseline windows, z-scores, MDC | 5, 7 |
| 10 | Motor state inference | Rule-based, dual-track vs self-report, κ agreement | 9 |
| 11 | Analytics views | Day timeline, trends with MDC bands | 9 |
| 12 | Dose-response and food interaction | Time-locked analysis, four protein signatures | 9, 10 |
| 13 | Clinician report | 15-day PDF, adherence first | 11, 12 |
| 14 | Remaining motor tests | Pick-and-place, tremor, spiral, sway | 5, spec 3.2 |
| 15 | Cognitive tasks | Item banks, parallel forms | spec 3.3 |
| — | Gait, TUG | v1.1, gated on ICC validation and safety design | — |
| — | Facial module | v1.1, gated on licence, privacy and mild-range validation | spec 3.3a |

**Slice 5 is the one to get right.** It is the first path through capture → conditioning →
extraction → versioning → storage → normalisation → display. Every later slice reuses that
skeleton, so a compromise here propagates.

## Specs still needed before certain slices

The product document specifies *what* to measure. It does not yet contain exact per-feature
computation definitions. Run these module prompts from the prompt pack first:

| Prompt | Blocks | Produces |
|---|---|---|
| 3.1 Speech | slices 7, 8 | Per-feature computation, recording protocol, pipeline |
| 3.2 Motor | slices 5, 14 | Per-feature computation, filter design, quality gating |
| 3.3 Cognitive | slice 15 | Task protocols, item-bank design, scoring |
| 3.4 Data model | slice 2 | Field-level schema |
| 3.3b Toolchain | slice 0 | Licence determinations, tier split |

Without these, an agent will produce a plausible feature extractor with invented definitions —
code that runs, passes tests, and measures nothing meaningful.
