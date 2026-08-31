# PD Monitor — agent instructions

Smartphone app for longitudinal at-home monitoring of a person with Parkinson's disease:
motor, speech and cognitive testing, medication/food/exercise logging, and a clinician report.

Full specification: `docs/`. Read the relevant section before writing code. Do not infer
requirements you can look up.

## Reading map — load only what the task needs

| Working on | Read |
|---|---|
| Any task | this file, `docs/00-decisions.md`, `docs/13-architecture.md` |
| Sensing / capture | `docs/07-test-battery.md`, `docs/21-configuration.md` §21.5–21.6 |
| Feature extraction | `docs/08-biomarkers.md`, `docs/13-architecture.md` §13.2 |
| Analytics | `docs/09-analytics.md`, `docs/04-evidence.md` §4.5 |
| Data model | `docs/10-data-model.md`, `docs/21-configuration.md` |
| Report | `docs/11-report.md` |
| Privacy / consent | `docs/14-regulatory.md` |
| UI | `docs/05-users.md`, `docs/12-nfr.md` |

`docs/04-evidence.md` is the clinical rationale. Read it when a design choice seems arbitrary —
it usually isn't.

## Invariants — never violate, never "improve"

These are not preferences. Each one, if broken, silently invalidates the product's measurements
or breaches its regulatory position. If a task appears to require breaking one, stop and say so.

### Measurement integrity

1. **Audio is uncompressed PCM.** 44.1 or 48 kHz, 16-bit, mono. Never introduce a lossy codec,
   not even as a fallback or a storage optimisation. Lossy compression destroys jitter, shimmer
   and HNR.
2. **One feature-extraction tool per feature, pinned.** Never compute a feature with two tools,
   never merge or average across tools, never swap a tool to "fix" a build. Tools disagree on
   nominally identical measures.
3. **Every derived value is stamped** with algorithm version, config-bundle version, and library
   identity + version. A row without all three is a bug.
4. **UI tap debounce must never apply to the tapping test.** Inter-tap interval *is* the
   measurement there. Keep UI input handling and test measurement in separate code paths.
5. **All measurement is within-subject.** Compare the patient to their own rolling baseline.
   Never introduce population norms or a PD-vs-healthy classifier.
6. **Never invent thresholds, cut-offs or normative values.** If a parameter is marked
   `[VERIFY]` or `[OPEN]` in `docs/21-configuration.md`, leave it unset and fail loudly. A
   plausible-looking default is worse than a missing one.
7. **Time integrity is a correctness requirement.** Relative timing between dose, meal and test
   is what every clinical inference rests on. Handle timezone, DST, clock drift, and distinguish
   back-dated entries from real-time ones.

### Build and configuration

8. **Application code never includes a third-party vendor header.** Everything goes through
   `features/api` and its adapters. Enforced by lint — do not add exceptions.
9. **`external/upstream/` is never edited.** Local changes are patch files applied at build time.
10. **A runtime or provisioning setting can never enable a capability the build excluded.**
    Surfaces for absent capabilities are not rendered at all — not rendered and greyed out.
11. **Every parameter belongs to exactly one tier** (Build / Provisioning / Runtime / Algorithm).
    Check `docs/21-configuration.md` before making anything configurable. If it is not in that
    register, it is not configurable — ask before adding it.

### Privacy

12. **Raw video never leaves the device and is never persisted.** In any build, any tier, any
    consent state. Only numeric derived features persist.
13. **Raw audio defaults to non-retention.** Upload requires explicit, revocable, separately
    granted consent.
14. **Consent withdrawal deletes derived features**, not just future capture.

### Clinical safety

15. **The app never recommends, times or titrates medication.** No dosing advice, no dietary
    advice, no diagnosis, no clinical severity score. Patterns are surfaced for clinician review.
16. **The clinician report must not contain** a diagnosis, a clinical scale score, a medication
    recommendation, or any algorithmic suggestion framed as clinical advice.
17. **Never reproduce licensed instruments** (MDS-UPDRS, MoCA, PDQ-39, neuropsychological tests).
    Use the unlicensed analogues specified in `docs/07-test-battery.md`.
18. **Never cite classification accuracy figures** from the PD-vs-healthy literature in any
    user-facing or clinician-facing surface. They do not transfer to within-subject monitoring.

## Locked product decisions

Do not re-litigate. Design around the consequences.

| ID | Decision |
|---|---|
| D1 | Battery cadence defaults to 30 min, configurable. Probe hard-capped at 45 s |
| D2 | Reading passage is randomised from a matched-property pool, not static |
| D3 | Self-report has six categories including partial-OFF. Strict OFF leads the report |
| D5 | Both finger tapping and cued pick-and-place are retained |
| D6 | The patient can see their own data. MDC bands mandatory; no decline notifications |
| D9 | Facial capture mode is configurable; features never merged across modes |

## Repository layout

```
/app          shell, UI, navigation
/core         domain logic — no third-party DSP, no vendor headers
/sensing      audio, IMU, touch, camera capture
/features
  /api        FeatureExtractor interfaces, versioned contracts
  /adapters   one thin adapter per external library
/external     vendored third-party (see docs/13-architecture.md §13.2)
/build        profiles, NDK toolchains
/config       runtime feature flags
/docs         the specification
```

## Definition of done

A slice is not done because it runs. It is done when:

- [ ] Feature extraction is unit-tested against synthetic signals with known ground truth
- [ ] Feature values are pinned in a regression test, so an algorithm or library change is caught
- [ ] Every parameter used is registered in `docs/21-configuration.md` with its tier
- [ ] Sampling integrity is validated at runtime and recorded in the session quality verdict
- [ ] No invented thresholds — `[VERIFY]` parameters fail loudly rather than defaulting
- [ ] Provenance is recorded: who entered, which device, when, original or edit
- [ ] Works offline
- [ ] Completable by a patient in the OFF state, or degrades gracefully

## When to stop and ask

- A task requires an unset `[VERIFY]` or `[OPEN]` parameter
- A task would break an invariant above
- The specification is genuinely silent, not merely unread
- A feature definition is not in `docs/08-biomarkers.md` — do not invent one
- Something is marked `[CLINICAL REVIEW]` or `[REG]` and the task depends on resolving it
