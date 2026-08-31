## 21. Configuration register

Every configurable parameter in this product, in one place. Scattered configuration is how a longitudinal instrument quietly stops measuring the same thing over time, so this section is normative: **if a parameter is not listed here, it is not configurable.**

### 21.1 The four configuration tiers

| Tier | Set at | Changeable in a shipped build? | Who | Recorded where |
|---|---|---|---|---|
| **B — Build** | Compile time, via build profile | No | Engineering, at release | Build manifest + SBOM |
| **P — Provisioning** | Onboarding, per patient | Yes, audited | Clinician or trained caregiver | `Patient` config record + `AuditEntry` |
| **R — Runtime** | Settings, any time | Yes | Patient or caregiver | Settings record + `AuditEntry` |
| **A — Algorithm** | Release-controlled config bundle | Only by release | Engineering, with clinical sign-off | Stamped on every `DerivedFeature` and inference row |

**Three rules govern the tiers:**

| Rule | Statement |
|---|---|
| **CFG-1** | A runtime or provisioning setting can never enable a capability the build profile excluded (DEP-2). Configuration surfaces for absent capabilities are not rendered, not greyed out |
| **CFG-2** | Every algorithm parameter (tier A) is versioned as a bundle, and the bundle version is stamped on every derived value it produced. A threshold that changes retroactively changes what a historical trend means; without stamping, that change is invisible and the trend is unfalsifiable |
| **CFG-3** | Any configuration change is written to the audit trail with actor, timestamp, previous value and new value. Changes marked *Rebaseline* or *Discontinuity* in the tables below additionally force the stated data action |

**Effect-of-change column values used throughout §21.2–21.9:**

- *None* — takes effect forward, no impact on stored data
- *Rebaseline* — invalidates the affected per-patient baseline; a new baseline window must be established before affected trends resume
- *Discontinuity* — the affected trend is broken at the change point and rendered as two segments, never one continuous line
- *Backfill* — historical values must be recomputed, or a discontinuity marker applied if recomputation is impossible

---

### 21.2 Build-time configuration (tier B)

Fixed at compile time. Not present in any settings surface.

| ID | Parameter | Values | Default | Notes |
|---|---|---|---|---|
| B-01 | Build profile | `lean` / `standard` / `standard+face` / `research` | `standard` | Determines every other B-tier value below (§13.2.4) |
| B-02 | Acoustic feature library | openSMILE (pinned tag) | openSMILE | Pinned per DEP-4; version stamped per DEP-5 |
| B-03 | Supplementary DSP library | Essentia / none | Essentia in `standard` | Absent entirely in `lean` |
| B-04 | Facial AU library | present / absent | absent | Present only in `standard+face`; MediaPipe recommended over OpenFace per C-37 |
| B-05 | On-device ASR | present / absent | absent | Linguistic features require the server tier unless this is present |
| B-06 | Server tier support | compiled in / out | compiled in | A build with it out cannot upload raw audio under any runtime setting |
| B-07 | Camera capture support | compiled in / out | out in v1 | Out for the entire MVP; no camera native code present |
| B-08 | Target ABIs | armeabi-v7a, arm64-v8a, x86_64 | arm64-v8a + armeabi-v7a | Affects APK/AAB size per §13.2.6 |
| B-09 | Minimum Android API | integer | API 29 (Android 10) | |
| B-10 | Bundled language packs | list | English only | Speech assets are large; additional languages may be download-on-demand instead |
| B-11 | Bundled passage pool | pool ID + version | v1 English pool | Passage pool version is stamped on every speech session |
| B-12 | Bundled cognitive item banks | bank ID + version | v1 banks | Bank version stamped on every cognitive trial |
| B-13 | Distribution target | commercial closed-source / research | commercial | Drives the DEP-3 licence gate; a mismatch fails the build |
| B-14 | Telemetry/crash SDK | present / absent | absent by default | Any SDK added here needs a §14.4 third-party data-leakage review |

**Effect of change:** all B-tier changes ship as a new release. B-02 through B-05 additionally trigger *Backfill* or *Discontinuity* per DEP-6, because a library change moves feature values independently of the patient (§8.4.2a). B-11 and B-12 trigger *Rebaseline* for the affected per-passage or per-bank baselines only.

---

### 21.3 Provisioning configuration (tier P) — clinical

Set at onboarding, per patient. Changeable by a clinician or trained caregiver, always audited.

| ID | Parameter | Range | Default | Effect of change |
|---|---|---|---|---|
| P-01 | Enabled tests | any subset of §7 catalogue | probe + periodic set per §16 | *Rebaseline* for newly enabled tests |
| P-02 | Test order within a session | ordered list | fixed default order | *None*, but note fatigue-position effects |
| P-03 | Test tier assignment | probe / periodic / weekly, per test | per §7 | *Discontinuity* if a test moves tier, since cadence affects practice and fatigue |
| P-04 | Battery cadence | 30 min / 1 h / 2 h / 4 h / fixed times / dose-relative | **30 min (D1)** | *Discontinuity* — sampling density change alters what a daily summary means |
| P-05 | Periodic battery frequency | every Nth probe bin | every 4th | *None* |
| P-06 | Weekly assessment day/time | day + clock time | Sunday 10:00 | *None* |
| P-07 | Reminder schedule | clock window | 07:00–21:00 | *None* |
| P-08 | Baseline window length | 7–28 days | 14 days | *Rebaseline* |
| P-09 | Baseline update policy | fixed / rolling / manual | rolling, 90-day window | *Rebaseline* |
| P-10 | Speech language | from B-10 bundled set | English | *Rebaseline* — cross-language speech features are not comparable |
| P-11 | Facial capture mode (v1.1) | spontaneous / posed / both | spontaneous **(D9)** | *Discontinuity* — modes are separate measurements (§7.4) |
| P-12 | Fall-risk gating level | standard / elevated / seated-only | standard | *None* |
| P-13 | Caregiver supervision required | per test | gait and TUG only | *None* |
| P-14 | Report period | 7–90 days | 15 days | *None* |
| P-15 | Patient data visibility | per metric family, on/off | all on **(D6)** | *None*; use is recorded with a reason (§11.3) |
| P-16 | Hauser self-report categories | 5-category / 6-category with partial-OFF | **6-category (D3)** | *Discontinuity* in OFF-time series |
| P-17 | Medication schedule | patient's regimen | from prescription | *None*; dose-response analysis re-anchors automatically |
| P-18 | Meal-time expectations | clock windows | from §6.1 profile | *None* |

---

### 21.4 Runtime configuration (tier R) — patient and caregiver

Adjustable in settings at any time. Subject to CFG-1.

| ID | Parameter | Range | Default | Effect of change |
|---|---|---|---|---|
| R-01 | Reminder snooze | 5 / 10 / 15 / 30 min | 10 min | *None* |
| R-02 | Quiet hours | clock window | 21:00–07:00 | *None* |
| R-03 | Sleep window | clock window | from profile | *None*; suppresses reminders |
| R-04 | Notification style | sound / vibrate / silent | sound + vibrate | *None* |
| R-05 | Text size | 100–200% | 130% | *None* |
| R-06 | Contrast mode | standard / high | standard | *None* |
| R-07 | Audio instructions | on / off | on | *None* |
| R-08 | Tap debounce window | 50–300 ms | 150 ms | *None* for UI; **must not apply to the tapping test**, where inter-tap interval is the measurement |
| R-09 | Sync policy | Wi-Fi only / any network | Wi-Fi only | *None* |
| R-10 | Raw audio retention consent | granted / withheld | withheld | *None* on stored features; withdrawal deletes retained audio |
| R-11 | Server tier consent | granted / withheld | withheld | *Discontinuity* in linguistic features, which become unavailable (§8.4.2b) |
| R-12 | Facial capture consent (v1.1) | granted / withheld | withheld | Withdrawal deletes all derived facial features (§14.3a) |
| R-13 | Caregiver access scope | view / view+log / full | view+log | *None* |
| R-14 | Patient trend visibility | on / off, per family | per P-15 | *None*; patient may self-restrict without a clinician |

**R-08 warning.** UI debounce and test measurement must be separated in code. A tremor-tolerance setting silently applied to the tapping task would corrupt the product's single most reliable motor measure.

---

### 21.5 Algorithm configuration (tier A) — signal acquisition

Release-controlled. Bundle version stamped on every derived value (CFG-2).

| ID | Parameter | Value | Source |
|---|---|---|---|
| A-01 | IMU interpolation rate | 100 Hz | [10] |
| A-02 | IMU filter | 4th-order low-pass Butterworth | [10] |
| A-03 | IMU filter cut-off | 20 Hz | Meaningful human movement is below 20 Hz [10] |
| A-04 | Touch sampling rate (drawing tasks) | 60 Hz | [14] |
| A-05 | Audio sample rate | 44.1 or 48 kHz | §7.2 |
| A-06 | Audio bit depth / channels | 16-bit mono | §7.2 |
| A-07 | Audio codec | uncompressed PCM | Lossy compression disqualifies perturbation measures |
| A-08 | Video frame rate (v1.1) | ≥ 25 fps | §7.4 |
| A-09 | Video resolution (v1.1) | 720p | §7.4 |
| A-10 | Tremor analysis band | 3–7 Hz | §7.1 |

### 21.6 Algorithm configuration (tier A) — data quality gates

| ID | Parameter | Default | Action on failure |
|---|---|---|---|
| A-20 | Minimum audio SNR | **[VERIFY — set from pilot]** | Reject, re-prompt |
| A-21 | Clipping threshold | sample-level, any clipping in a phonation trial | Reject trial |
| A-22 | Maximum ambient noise floor | **[VERIFY — set from pilot]** | Reject, re-prompt |
| A-23 | IMU sampling integrity tolerance | max deviation from nominal interval | Flag session, exclude affected features |
| A-24 | Landmark confidence floor (v1.1) | per-frame | Exclude segment; never interpolate |
| A-25 | Minimum face fraction of frame (v1.1) | proportion | Reject, re-prompt |
| A-26 | Multiple-face detection | any second face | **Discard session** (§14.3a) |
| A-27 | ASR confidence floor | per-utterance | Suppress linguistic features for that session (§8.1) |
| A-28 | Minimum steps for a valid gait trial | 20 | [10] |
| A-29 | Minimum phonation duration | 5 s | §7.2 |

### 21.7 Algorithm configuration (tier A) — task parameters

| ID | Parameter | Default | Notes |
|---|---|---|---|
| A-40 | Probe duration hard cap | 45 s | D1; enforced, not aspirational |
| A-41 | Periodic battery cap | 3 min | Q13 — verify against the real battery |
| A-42 | Weekly assessment cap | 8 min | |
| A-43 | Tapping trial duration | 20 s per hand | §7.1 |
| A-44 | Pick-and-place cue interval | metronome period | **[CLINICAL REVIEW]** |
| A-45 | Pick-and-place trial duration | 30 s | D5 |
| A-46 | Walk test step count | 20 steps | [10]; configurable per brief |
| A-47 | Sway trial duration | 30 s | §7.1 |
| A-48 | DDK trial duration | ~10 s | §7.2 |
| A-49 | Fluency task duration | 60 s each | §7.3 |
| A-50 | Passage pool size | ≥ 20 | D2; §7.2.1 |
| A-51 | Passage repeat cooldown | number of sessions | D2; tune against pool size |
| A-52 | Anchor passage cadence | weekly + baseline | D2; carries the reported speech trend |
| A-53 | Cognitive item bank size, per task | **[VERIFY — see Q10]** | Must support ~32 probe sessions/day without saturation |
| A-54 | Parallel form rotation policy | counterbalanced | §9.5 |

### 21.8 Algorithm configuration (tier A) — analytics

| ID | Parameter | Default | Notes |
|---|---|---|---|
| A-70 | Normalisation method | robust within-subject z-score | §9.1 |
| A-71 | MDC computation method | per metric, from retest data | §9.1 |
| A-72 | ICC inclusion threshold | **[OPEN — Q4]** | Gates a feature into the clinician report |
| A-73 | Motor state minimum dwell time | minutes | §9.2; prevents flapping |
| A-74 | Motor state hysteresis margin | in normalised units | §9.2 |
| A-75 | Motor state thresholds, per feature | per patient, from baseline | §9.2 **[CLINICAL REVIEW]** |
| A-76 | Freezing index threshold | **[VERIFY]** | §7.1 |
| A-77 | Diary-day validity rule | ≤ 4 missing 30-min entries per 24 h | [19] |
| A-78 | Diary day start | 06:00 | [NCT04986982] |
| A-79 | OFF reporting basis | strict OFF leads; extended OFF secondary | D3; §4.5 |
| A-80 | Dose-response window | pre/post dose, in minutes | §9.3 |
| A-81 | Protein bands | none / low / moderate / high | §6.2 **[CLINICAL REVIEW]** |
| A-82 | Dose-to-meal interval bins | signed, in minutes | §9.4 |
| A-83 | Minimum n before food-interaction display | **[VERIFY — set conservatively]** | §9.4; prevents pattern-finding in noise |
| A-84 | Minimum completeness before a summary is shown | percentage | §9.6 |
| A-85 | Trend estimation window | days | §9.5 |
| A-86 | Practice-effect correction model | learning-curve fit | §9.5 |
| A-87 | Motor-confound partialling method | same-session tapping as covariate | §9.5 |

### 21.9 Retention configuration (tier A + consent-gated)

| ID | Parameter | Default | Notes |
|---|---|---|---|
| A-90 | Raw audio retention period | 0 days without R-10 consent | §14.3 |
| A-91 | Raw video retention | **0, always, in every tier** | Not configurable (§14.3a) |
| A-92 | Derived feature retention | indefinite until erasure request | §14.2 |
| A-93 | Raw IMU retention | processing window only by default | §10.2 |
| A-94 | Audit log retention | per DPDP requirements | §14.2 |

---

### 21.10 What is deliberately not configurable

Listing these matters as much as listing the configurable ones, because each is a place where flexibility would cause harm.

| Fixed | Reason |
|---|---|
| Raw video retention | Face video never leaves the device or persists, in any build, tier or consent state (§14.3a) |
| Audio codec (uncompressed) | A configurable codec invites someone to enable compression to save space, silently destroying perturbation measures |
| One extraction tool per feature | The pinned mapping is a build-level fact, not a setting (DEP-4) |
| Tapping-task tap handling | R-08 debounce must never apply here; the interval *is* the measurement |
| Clinician report prohibited content | §11.4 is not a toggle |
| Licence gate | DEP-3 cannot be bypassed by configuration |
| Multiple-face session discard | A-26 is mandatory, not a preference |
