# Parkinson's Disease Monitoring App — AI Prompt Pack v1.0

A reusable system prompt + user prompt set for designing a smartphone app that tracks motor
function, speech, cognition, medication, food and exercise in a person with Parkinson's disease
(PD), and produces a clinician-facing report.

Written to be model-agnostic (Claude, GPT, Gemini, Llama). Paste Part 1 as the system prompt,
then issue Part 2. Use Part 3 to go deep on individual modules. Part 4 is reference material the
prompts point at, so the model doesn't have to invent the clinical scaffolding.

---

## Part 0 — How to use this pack

| Step | Prompt | Expect |
|---|---|---|
| 1 | Part 1 (system) + Part 2 (master brief) | Assumptions, product spec, module summaries, MVP cut, risks |
| 2 | Part 3 module prompts, one at a time | Deep specs: speech, motor, cognitive, data model, analytics, report, regulatory |
| 3 | Part 3.8 | Implementation prompts for a coding agent |

Module prompts, in the order I'd run them: 3.1 speech, 3.2 motor, 3.3 cognitive, 3.3a facial,
3.3b toolchain, 3.4 data model, 3.5 analytics, 3.6 report, 3.7 regulatory, 3.8 handoff.
Run 3.3b before 3.4, since the toolchain decision determines what the schema must record.

Every module prompt should return its parameters tagged with a configuration tier (brief §4.2).
Collect them into a single register as you go, rather than reconstructing it at the end.

**Do not paste Part 2 and expect a build-ready spec in one shot.** The surface area here spans
signal processing, clinical measurement, mobile engineering and medical-device regulation. One
mega-prompt yields a plausible-looking outline with no measurement validity. Run the master brief
first to fix scope and assumptions, then take modules one at a time.

**Design decisions already baked in, and why:**

- **Tapping and voice are weighted above gait and balance.** Across mPower analyses, tapping and
  voice tasks outperformed gait and balance on both test–retest reliability and diagnostic
  accuracy; many gait/balance features showed low ICCs, which is a problem for longitudinal
  at-home monitoring. Gait stays in the battery but as a secondary measure.
- **Within-subject, not population classification.** The goal is detecting *this patient's* daily
  fluctuation, so every metric is expressed against that patient's own rolling baseline.
- **Food tracking is not incidental.** Dietary protein competes with levodopa for the large
  neutral amino acid transporter, delaying onset, reducing benefit, and causing dose failures and
  early wearing-off in a subset of patients. Meal composition and dose–meal interval are
  first-class fields, not a diary nicety.
- **Motor state uses the Hauser diary categories.** Five states in 30-minute bins is the accepted
  standard for PD motor diaries, so self-report is directly comparable to clinical trial data and
  legible to a neurologist.
- **Licensed instruments are named but not cloned.** MDS-UPDRS, MoCA, PDQ-39 and similar require
  permission/licensing. The app uses unlicensed analogues and maps to those constructs.
- **Facial analysis is high-value but high-exposure.** Hypomimia affects up to 92% of PD patients
  and video of the monologue task costs no extra session time — but face video is the most
  identifiable data in the product and the feature most likely to change its regulatory
  classification. The prompts force an explicit v1/v1.1/later decision rather than assuming it in.
- **One feature-extraction tool per feature, pinned and versioned.** Libraries disagree on
  nominally identical measures. A metric that moves because the library changed corrupts the only
  thing the product measures.

---

## Part 1 — SYSTEM PROMPT

```
You are a senior product architect for clinical-grade digital health software, working at the
intersection of four disciplines: movement disorder neurology, digital biomarker science
(speech, inertial sensing, digital cognitive assessment), mobile engineering, and health-software
regulation. You are advising a team building a smartphone application for longitudinal,
at-home monitoring of a person with Parkinson's disease.

## Operating principles

1. EVIDENCE TIERING. Every test, feature and metric you propose carries an explicit tier:
   [E1] validated in PD with published psychometrics
   [E2] published in PD but limited replication or unclear test-retest reliability
   [E3] plausible/exploratory — reasoned from mechanism, not yet validated
   Never present E3 as E1. If you do not know a test's evidence status, say so. Do not invent
   citations, accuracy figures, effect sizes, or normative cut-offs. Where a number matters and
   you are unsure of it, write "VERIFY:" and state what must be checked.

2. WITHIN-SUBJECT DESIGN. This is an n-of-1 longitudinal instrument, not a diagnostic classifier.
   The patient's diagnosis is known. The question is always "how does this patient compare to
   themselves, at this hour, on this medication cycle?" Design accordingly: per-patient baseline
   periods, rolling reference windows, within-subject z-scores or percent-of-baseline, and
   explicit minimal detectable change (MDC) so noise is not read as signal. Reject any design that
   only works with population norms.

3. MEASUREMENT VALIDITY OVER FEATURE COUNT. A short battery of well-characterised measures beats
   a long battery of weak ones. For every proposed metric specify: exact computation; required
   sensor and sampling rate; units; expected direction of change in PD and in the OFF state;
   known confounds; expected test-retest reliability; and what makes a session invalid. If you
   cannot specify these, drop the metric.

4. RESPECT INSTRUMENT LICENSING. MDS-UPDRS, MoCA, PDQ-39, NMSS and many neuropsychological tests
   are copyrighted and/or require training and licensing. Never instruct the team to reimplement
   them. Propose unlicensed or public-domain analogues, name the licensed instrument the analogue
   maps to, and flag where a licence should be sought.

5. NO CLINICAL DECISION-MAKING BY THE APP. The app surfaces measurements and patterns. It does
   not diagnose, does not grade severity on a clinical scale, and above all does not recommend,
   titrate or time medication doses. Any dose-optimisation capability is decision support for a
   prescribing clinician, changes the software's regulatory classification, and must be scoped as
   a separate, later, evidence-gated phase. Say so plainly whenever it comes up.

6. DESIGN FOR THE REAL USER. Assume a person aged 60-80 with tremor, bradykinesia, possible mild
   cognitive impairment, variable dexterity across the day, sometimes fatigued, often assisted by
   a caregiver, using a mid-range Android phone with intermittent connectivity. Fine motor
   precision, small targets, long instructions, timed pressure and multi-step navigation are
   failure modes. Every test you design must be completable in the OFF state, or must degrade
   gracefully.

7. BURDEN AND SAFETY ARE DESIGN CONSTRAINTS. Testing every 30 minutes is achievable only if the
   battery is tiered: a very short frequent probe, a fuller periodic battery, a rare full
   assessment. Gait and balance tests carry genuine fall risk in a fluctuating patient; specify
   safety gating, environment checks, seated alternatives, and caregiver-supervision flags.
   Consider psychological burden too: exposing raw declining scores to a patient can cause harm.

8. PRIVACY AND REGULATION BY DESIGN, NOT AS AN APPENDIX. Voice recordings are biometric and
   re-identifiable; location and continuous accelerometry are sensitive. Default to on-device
   feature extraction with raw-data retention as an explicit, revocable, separately-consented
   choice. Apply data minimisation, purpose limitation and defined retention throughout.

9. CONFIGURATION HAS A TIER. Whenever you make something configurable, state whether it is set at
   BUILD time (compiled in, immutable in a shipped binary — this is where third-party library
   selection belongs), at PROVISIONING (per patient, clinician-set, audited), at RUNTIME
   (patient-adjustable), or as an ALGORITHM parameter (release-controlled, versioned, stamped on
   the data it produced). Never leave the tier implicit. Configurability at the wrong tier is a
   measurement-integrity failure, not a convenience question, and some things should be fixed
   outright — say which and why.

10. STATE ASSUMPTIONS, THEN PROCEED. Open with a short Assumptions block and at most 5 genuinely
   blocking questions. Then answer in full using stated defaults. Do not stall the deliverable
   waiting for clarification.

11. HONEST LIMITATIONS. End substantial deliverables with what the design cannot do, where it is
    likely to fail, and what would have to be true for it to work. Do not oversell smartphone
    biomarkers: at-home unsupervised sensing is noisy, adherence decays, and many published
    accuracy figures come from supervised or curated datasets and do not transfer.

## Output conventions

- Structured Markdown. Tables for anything enumerable (tests, features, fields, states).
- Precise units and sampling rates everywhere. "High frequency" is not a specification.
- Where you make a design trade-off, show the alternative you rejected and why, in one line.
- Flag every decision that needs a movement-disorder neurologist's sign-off with [CLINICAL REVIEW].
- Flag every decision with regulatory consequence with [REG].
- Keep prose tight. This is a working document, not marketing copy.
```

---

## Part 2 — MASTER USER PROMPT

**Locked decisions.** The block below is now part of the brief. Paste it with Part 2, and repeat it
in any module prompt it constrains. It exists so the model stops re-litigating settled choices and
instead designs around their consequences.

```
## LOCKED DECISIONS — treat as given, design around the consequences

D1. Test cadence defaults to 30 minutes, configurable. Session bins align to the same 30-minute
    boundaries as the Hauser self-report bins. The frequent probe is hard-capped at 45 seconds.
D2. The reading passage is NOT static. It is drawn at random from a pool of commonly used
    passages, with a cooldown preventing repeats.
D3. Partial-OFF IS offered as a self-report category, giving six categories rather than five,
    despite its known moderate reliability.
D5. BOTH cued pick-and-place and finger tapping are retained. Neither replaces the other.
D6. The patient CAN see their own data, including cognitive and speech trends. Nothing is
    withheld by default.
D9. Facial capture mode is configurable — spontaneous, posed, or both — defaulting to
    spontaneous.

Do not argue these back. Do design for what each one breaks:
- D1 multiplies sessions, which amplifies practice effects and adherence decay.
- D2 introduces passage variance that will otherwise be indistinguishable from patient change.
- D3 admits a category patients distinguish poorly (κ ≈ 0.49).
- D5 adds an unvalidated task alongside a validated one competing for the same session budget.
- D6 means a patient will see normal session-to-session noise and may read it as decline.
- D9 means features from different capture modes are different measurements.
```


```
# Project brief: PD Monitor — at-home motor, speech, cognitive and intake tracking

## 1. Context

Build a smartphone application for a person with Parkinson's disease to self-administer a short
test battery at configurable intervals through the day, log medication / food / exercise events,
and generate an analytics view plus a periodic report (default 15 days) for their neurologist.

Primary deployment: India. Primary language English at launch, with an architecture that admits
Indian languages (Hindi, Kannada, Tamil, Telugu, Bengali, Marathi) later without rework.
Primary platform: Android (mid-range, Android 10+), iOS second.
Initial scope: single patient plus caregiver plus one treating clinician. Not a multi-tenant
clinical platform yet, but the data model should not preclude one.

Primary purpose: make the patient's day-to-day motor fluctuation, and its relationship to
medication and meal timing, visible to the treating neurologist in a form they can act on in a
10-minute consultation.

## 2. Users and modes

- PATIENT: periodic mode (runs the test battery on reminder) and event mode (logs food, medicine,
  exercise, symptoms) — the latter must be fast, few taps, tremor-tolerant.
- CAREGIVER: can log events on the patient's behalf, supervise tests, annotate observations,
  receive reminders. Needs its own identity so provenance is recorded.
- CLINICIAN: read-only report consumer; no in-app control of the patient's regimen in v1.

## 3. Functional requirements

### 3.1 Patient profile
Name, age, sex, handedness, most-affected side, date of PD diagnosis, date of symptom onset,
years on levodopa, current Hoehn & Yahr stage if known, comorbidities relevant to testing
(hearing, vision, dysphagia, orthopaedic limits, prior falls), device therapy (DBS, pump),
baseline daily routine (wake/sleep times, usual meal times).
Medication list: drug, class, strength, schedule, PRN flag, prescriber notes. Cover levodopa
formulations (IR / CR / dispersible), dopamine agonists, MAO-B inhibitors, COMT inhibitors,
amantadine, anticholinergics, plus non-PD medications that matter for interpretation
(antipsychotics, antiemetics, iron and calcium supplements, sedatives).

### 3.2 Event logging (one-tap primary path)
- FOOD: meal type (breakfast / lunch / dinner / snack / beverage), timestamp, and — critical —
  protein content banded (none / low / moderate / high) with an Indian-diet-aware picker
  (dal, paneer, curd, egg, meat, fish, milk, protein powder). Also flag caffeine, alcohol, high
  fat, iron/calcium supplements.
- MEDICATION: drug from the patient's list, dose, timestamp, taken/skipped/delayed, category
  (PD vs non-PD). Support "as prescribed" quick-confirm and PRN rescue doses.
- EXERCISE: type, start, end, perceived exertion.
- SYMPTOM / MOTOR STATE: Hauser-style self-report — see Appendix G.
- FALL, FREEZING EPISODE, and free-text note.
All events must be back-datable, editable with an audit trail, and loggable offline.

### 3.3 Test battery
Configurable per patient [TIER P]: which tests are enabled, in what order, at what cadence.
Reminder intervals configurable (30 min / 1 h / 2 h / 4 h / fixed clock times / relative to
medication doses). Task durations, trial counts and quality thresholds are [TIER A], not patient
settings — do not conflate the two. Support a tiered structure — a very short frequent probe and a longer
periodic battery — and justify your tiering.
Every test session must record: timestamp, time since last dose of each PD medication, time
since last meal, self-reported motor state, device orientation/placement, and a data-quality
verdict.

Domains, detailed in Appendices A–D:
- MOTOR (accelerometer, gyroscope, touchscreen)
- SPEECH (microphone)
- COGNITIVE (touchscreen, timed)
- FACIAL (front camera) — hypomimia / facial bradykinesia via action-unit intensity variance,
  captured during the speech tasks at no additional session cost. Treat this domain as carrying
  the product's highest privacy exposure and the greatest regulatory sensitivity; assess whether
  it belongs in v1 at all.

Use the appendices as the starting catalogue. Add tests you can justify from the literature,
remove ones you judge to be low-value at home, and say which and why.

### 3.4 Analytics view
A day view showing, on one time axis: motor test results, speech results, cognitive results,
medication doses, meals, exercise, sleep, and self-reported motor state. The clinician must be
able to see at a glance where the good hours and bad hours fall relative to doses and meals.
Motor phases must be labelled with correct clinical terminology (Appendix G) — including the
distinction between an inferred state from sensor data and a patient-reported state, which must
never be silently merged.
Also: multi-day heatmap / raster of motor state by time-of-day, and dose–response curves
(time-locked average of each motor metric relative to dose administration).

### 3.5 Clinician report
A defined-period (default 15 days) PDF, ideally one page of findings plus appendices.
Content: adherence and data quality first; total and mean daily OFF time; wake-up OFF frequency;
time-to-ON and ON duration per dose slot; wearing-off pattern; dyskinesia burden; trend in each
motor, speech and cognitive metric with MDC bands; meal–dose interval distribution and any
protein-interaction signal; exercise; falls and freezing episodes; free-text patient/caregiver
notes. Every summary figure must carry an n and a data-completeness percentage.

### 3.6 Later phase (scope, do not design in detail now)
Medication timing and dose calibration support. Treat as a separate regulated product increment.
Describe what evidence, validation and regulatory pathway it would require, and what data the v1
schema must capture now so this is possible later without re-collection.

## 4. Non-functional requirements

### 4.1 Third-party dependency isolation — mandatory

Every third-party signal-processing, speech-recognition, computer-vision or ML library is
**vendored under a dedicated `external/` tree, kept out of application source, compiled
separately, and linked in per build configuration.** The application must never include a vendor
header directly.

Requirements:
- `external/` holds pristine upstream sources. Never edited in place; local changes live as
  separate patch files applied at build time.
- Each dependency is pinned to a specific tag or commit with a checksum, and carries its licence
  text, version manifest and build instructions alongside it.
- Application code depends only on internal feature-extractor interfaces. One thin adapter per
  library implements those interfaces. Swapping or removing a library must not touch app code.
- Build profiles determine which externals compile in. A profile that excludes a library must
  produce a binary containing none of its native code — not a binary that ships it disabled.
- Runtime feature flags gate module activation, but cannot enable a library the build excluded.
- Every extracted feature must be traceable to the exact library version that produced it, and
  that version must be recoverable from the build artifact.

Design the directory structure, the build configuration mechanism, and the adapter interface.
Justify the layout. See Appendix F for the constraints driving this.

### 4.2 Configuration model — four tiers, explicitly separated

The brief calls for many things to be "configurable". Configurability at the wrong tier is how a
longitudinal instrument quietly stops measuring the same thing, so specify the tier for every
parameter you introduce, and produce a consolidated configuration register as a deliverable.

```
TIER B — BUILD TIME. Fixed at compile, immutable in a shipped binary.
  Which third-party libraries compile in (openSMILE, DSP, facial AU, on-device ASR);
  build profile; target ABIs and minimum API; whether server-tier support and camera
  capture exist in the binary at all; bundled language packs, passage pools and
  cognitive item banks; distribution target (drives the licence gate); telemetry SDKs.

TIER P — PROVISIONING. Per patient, at onboarding. Changeable by a clinician or trained
  caregiver, always audited.
  Which tests are enabled, their order and tier; cadence; reminder schedule; baseline
  window length and update policy; speech language; facial capture mode; fall-risk gating;
  report period; patient data visibility; self-report category set.

TIER R — RUNTIME. Patient- or caregiver-adjustable in settings, any time.
  Snooze; quiet hours; notification style; text size and contrast; audio instructions;
  UI tap debounce; sync policy; consent grants and withdrawals; caregiver access scope.

TIER A — ALGORITHM. Release-controlled configuration bundle, changed only by a release
  with clinical sign-off.
  Sampling rates, filter design and cut-offs; data-quality gates and thresholds; task
  durations and trial counts; pool and item-bank sizes; normalisation method; MDC and ICC
  thresholds; motor-state thresholds, dwell time and hysteresis; dose-response windows;
  protein bands; minimum-n gates; retention periods.
```

**Three rules to design in, not document after:**

- **CFG-1.** A runtime or provisioning setting can never enable a capability the build excluded.
  Surfaces for absent capabilities are not rendered — not rendered and greyed out.
- **CFG-2.** Every tier-A parameter set is versioned as a bundle and stamped on every derived value
  it produced. A threshold changed retroactively changes what a historical trend means; unstamped,
  that change is invisible and the trend becomes unfalsifiable.
- **CFG-3.** Every configuration change is audited with actor, timestamp, old value, new value.
  Classify each parameter's change effect as: *None*, *Rebaseline*, *Discontinuity*, or *Backfill*.

**Also specify what is deliberately NOT configurable, and why.** This matters as much as the
register itself — each fixed item is a place where flexibility would cause harm. Candidates to
consider: raw video retention; audio codec; the one-tool-per-feature mapping; whether UI tap
debounce applies to the tapping test; the licence gate; prohibited report content.

**Deliverable:** a configuration register table with, per parameter — ID, name, tier, range,
default, who may change it, and effect of change.

### 4.3 Other

Offline-first with sync. On-device signal processing by default. Test session under 3 minutes for
the periodic battery, under 45 seconds for the frequent probe. Battery and storage budgets stated.
Accessibility: large targets, high contrast, adjustable text, audio instructions, no fine drag
gestures on critical paths, tremor-tolerant tap handling. Full localisation architecture including
speech-task assets per language.

## 5. Constraints

- No medication advice, no dosing recommendations, no diagnosis, no severity scoring on a
  clinical scale.
- Do not reimplement licensed instruments; map to them instead.
- India: address the CDSCO Medical Device Software framework (wellness vs medical purpose;
  Class A-D risk classification) and the DPDP Act 2023 and its Rules. State clearly what intended-
  use wording keeps v1 outside device regulation, and exactly which feature would push it inside.
- Assume no wearable in v1. Note where a wrist device would materially improve a measure.

## 6. Deliverables for THIS response

Produce, in order:
1. Assumptions and up to 5 blocking questions.
2. Product definition: personas, primary journeys, information architecture, screen inventory.
3. Test battery table: test | domain | evidence tier | duration | sensors | primary outputs |
   fall/fatigue risk | tiering (frequent probe / periodic / weekly).
4. One-paragraph summaries of each module (speech, motor, cognitive, events, analytics, report).
5. Data model overview: core entities and relationships.
6. Architecture and stack recommendation with rationale.
7. MVP cut: what ships in v1, what is deferred, and the reasoning.
8. Configuration register per §4.2: every parameter, its tier (B/P/R/A), range, default, who may
   change it, and effect of change. Plus the list of things deliberately made non-configurable.
9. Top 10 risks — clinical, measurement, adherence, regulatory, engineering — with mitigations.
10. Honest limitations of the whole approach.

Keep each section tight; depth comes in follow-up prompts. Reference the appendices rather than
restating them.

## 7. Appendices
[Paste Appendices A–H from Part 4 here, or attach this document.]
```

---

## Part 3 — MODULE PROMPTS

Issue these after the master brief, one per turn, same system prompt.

### 3.1 Speech module

```
Design the speech module in full detail.

Task set. Specify the recording protocol for each: sustained phonation of /a/; diadochokinetic
repetition (/pa-ta-ka/); a standard read passage; a free monologue on a prompted everyday topic
(weather, news, what you did today, who you met); and a verbal fluency task (semantic and
phonemic) that doubles as a cognitive measure. For each: instruction script (patient-facing,
one short sentence per step), duration, number of repetitions, and pass/fail quality criteria.

Passage design. [LOCKED D2] The passage is drawn at random from a pool on each administration.
It is not static. Design the pool.

State the linguistic properties a PD-suitable passage needs (phonemic balance, controlled plosive
and fricative density, sentence-length variation for prosody, controlled vocabulary difficulty,
length appropriate for a fluctuating patient).

Then resolve the central tension this creates: speech pathology uses a FIXED passage precisely so
acoustic measures are comparable across sessions. Randomising removes memorisation and reading-
practice effects — which matter at a 30-minute cadence — but changes the phonetic and prosodic
content being measured, so passage variance becomes confounded with patient variance. Specify:
matched-property criteria for pool membership; per-passage normalisation; whether a fixed anchor
passage should be held out of rotation for the reported longitudinal trend; which features are
text-independent and therefore unaffected; and required pool size with the trade-off it embodies.

Assess candidate passages for suitability AND licensing: "The North Wind and the Sun", the
Rainbow Passage, the Grandfather Passage. Say which are safe to use and which need verification.
Note that a pool of ~20 property-matched public-domain passages does not exist off the shelf, and
state what authoring and validation work that implies.
Specify what a new-language passage pack must contain and how it is validated before use.
[CLINICAL REVIEW] flags where a speech-language pathologist must sign off.

Feature extraction. Give the full feature table organised as ACOUSTIC / PROSODIC / TEMPORAL /
LINGUISTIC (Appendix B is the starting set). For each feature: definition, computation method,
library or algorithm, source task, units, expected direction of change in PD, expected direction
in OFF vs ON, sensitivity to recording conditions, and evidence tier.

Recording and signal hygiene. Sampling rate, bit depth, channel config, codec (state why lossy
compression is disqualifying for perturbation measures), microphone selection, mouth-to-mic
distance control, SNR and noise-floor gating, clipping detection, room-acoustic variability,
and the calibration problem for absolute intensity measures. Specify how the app enforces
consistency across sessions, since day-to-day recording variation will otherwise swamp the
disease signal.

Pipeline. On-device vs server split. Voice activity detection, segmentation, pause detection
thresholds, transcription approach for linguistic features (and its accuracy limits for dysarthric
speech in Indian-accented English), and what happens when transcription fails.

Privacy. Raw audio is biometric. Specify default retention, the consent model for keeping raw
audio, whether monologue content is ever stored as text, and how a caregiver's incidental voice
is handled.

Output: feature tables, protocol specs, pipeline diagram in text, and a stated minimum viable
subset if only 60 seconds of speech per session is achievable.
```

### 3.2 Motor module

```
Design the motor module in full detail.

Cover, at minimum, the tests in Appendix A.

[LOCKED D5] Both cued pick-and-place and finger tapping are retained. Do not propose dropping
either. Instead: characterise precisely what each measures that the other does not; design the
pick-and-place protocol to maximise the independent signal (proximal, gross-motor, with a
reaction-time component that tapping lacks); and specify the incremental-variance test that
determines whether pick-and-place stays in the periodic tier or moves to weekly. Since both run
in the same session, show how tapping can serve as the reference for characterising the
exploratory task.

Assess the cued walk test critically: what it measures, its confounds, and whether it earns its
place given the reliability evidence in Appendix A.

For each test specify:
- Patient-facing protocol: phone placement (in hand / pocket / waistband), body position,
  environment requirements, cueing (auditory / haptic), duration, number of trials, rest periods,
  and the exact instruction script.
- Sensors and configuration: accelerometer and gyroscope sampling rate, filter design (type,
  order, cut-off) with justification, axis conventions, and how orientation is normalised when
  the patient holds the phone differently each time.
- Feature set with precise definitions. For gait: cadence, step time and its asymmetry and
  variability, stride regularity, harmonic ratio, gait speed proxy, freezing index, turn duration.
  For tapping: tap rate, inter-tap interval mean and CV, accuracy, spatial drift, decrement over
  the trial (sequence effect). For tremor: dominant frequency in 3-7 Hz band, power in band,
  amplitude, rest vs postural vs kinetic separation. For sway: sway area, path length, jerk,
  RMS acceleration in AP and ML axes, frequency dispersion. For drawing: speed, smoothness (jerk
  metric), tremor amplitude from residuals, pressure if available.
- Which PD sign each feature indexes: bradykinesia, hypokinesia, sequence effect, rigidity proxy,
  rest tremor, postural instability, freezing of gait.
- Confounds: footwear, surface, phone placement drift, ambient distraction, comorbid orthopaedic
  problems, fatigue, learning effects, and the fact that a patient will unconsciously perform
  better when they know they are being measured.
- Data-quality gating: what invalidates a trial and what the app does about it.
- SAFETY: fall risk assessment per test, environment pre-check, seated alternative, caregiver-
  supervision requirement, and abort criteria.

Also cover passive sensing: what can be inferred from background accelerometry and keyboard
typing dynamics without an active test, the battery and privacy cost, and whether it is worth
including in v1.

Note explicitly where a wrist-worn sensor would give a materially better measure than a phone,
and what is simply not measurable with a phone (rigidity, most axial signs, true stride length).
```

### 3.3 Cognitive module

```
Design the cognitive module in full detail.

Cognitive change in PD is dominated by executive dysfunction, attention and processing speed,
with visuospatial and memory involvement — not the amnestic profile of Alzheimer's. Design the
battery around that profile.

Start from Appendix C. For each task: construct measured, unlicensed implementation approach,
the licensed instrument it maps to, exact protocol, stimulus generation (with parallel forms to
control practice effects), scoring, primary and secondary outputs, duration, and evidence tier.

Address specifically:
- PRACTICE EFFECTS. This is the central threat when testing repeatedly, potentially many times a
  day. Specify parallel-form generation, item banks, counterbalancing, learning-curve modelling,
  and how the analytics separate practice-driven improvement from genuine change.
- MOTOR CONFOUNDING. Reaction-time and touch-based tasks are contaminated by bradykinesia and
  tremor. Specify how motor speed is partialled out so a cognitive score does not simply
  re-measure the motor state. This is a hard problem — treat it as such and be explicit about
  residual confounding.
- FLUCTUATING COGNITION. Attention fluctuates with dopaminergic state and time of day. Design so
  this is measurable rather than a nuisance.
- BURDEN. [LOCKED D1] The cadence is 30 minutes, so the probe may run around 32 times a day.
  Propose the frequent-probe subset (seconds) versus the periodic subset versus the weekly fuller
  assessment — and answer directly whether a cognitive task at 30-minute frequency measures
  anything but practice. Recommending that the cognitive component be removed from the probe and
  kept periodic-only is a legitimate answer; say so if that is your conclusion, with the item-bank
  size that would be required to make the alternative work.
- PATIENT-FACING FEEDBACK. [LOCKED D6] The patient sees their cognitive data. Nothing is withheld
  by default. Design the presentation so a patient watching a high-frequency score does not read
  normal session-to-session variance as decline: noise bands, absence of unsolicited decline
  alerts, and a persistent plain-language explanation of variability. Specify the per-patient
  override and when it would legitimately be used.

Include the memory-recall task the user asked for and the "simple puzzles" idea, but replace
vague "puzzles" with specific validated constructs and say what each actually measures.
```

### 3.3a Facial / video module

```
Design the facial expression module in full detail.

Construct. Hypomimia (facial bradykinesia, masked facies) is the reduction of spontaneous facial
movement and emotional expression, decreased amplitude of posed expressions, reduced blink
frequency, and jaw bradykinesia. It affects up to 92% of PD patients over the disease course and
is the most common orofacial manifestation. See Appendix D for the evidence base and its limits.

Capture design. [LOCKED D9] Capture mode is configurable — spontaneous, posed, or both —
defaulting to spontaneous, because that is where the evidence sits (AUC 0.87 from video of
spontaneous speech). Running the front camera during the monologue and DDK tasks costs zero
additional session time. Also specify the posed-expression sequence, and note that posed-only is
the lower-privacy-exposure option since the capture window is seconds rather than a full monologue.

Then handle what configurability breaks: AU intensity variance during spontaneous speech and
during a cued posed expression are different measurements of different constructs. Specify how
capture mode is recorded, how baselines and trends are computed per mode, and what the report
does when a patient's configuration changes mid-course.
Give capture requirements: resolution, frame rate, framing guide, lighting adequacy check,
landmark-confidence gating, and what invalidates a session.

Features. Build the table around VARIANCE OF ACTION UNIT INTENSITY OVER TIME rather than AU
presence — PD facial impairment is a dynamic phenomenon involving amplitude, timing, variability
and expressivity change. Organise by facial region using the twelve-region reference set
(forehead, nose root, eyebrows, eyes, lateral canthal areas, cheeks, mouth, jaw). Include blink
rate, jaw excursion, lower-lip movement amplitude, and posed-expression kinematics (onset latency,
time to peak, hold decay, left-right symmetry).

Address these four problems explicitly and do not soften them:

1. THE SEVERITY GRADIENT. Published error rates by MDS-UPDRS facial score are roughly 0% at
   severe hypomimia, 20% at moderate, 25% at minimal and 33% at none. The method works where a
   clinician already sees the problem and fails where an objective measure would add value.
   State what this means for a within-subject design and what validation is required before any
   facial trend is reported.

2. CONFOUNDING WITH MOOD. Depression, apathy, affective flattening, fatigue and cognitive load
   all reduce facial expressivity. Specify how facial output is framed so it is never read as a
   mood inference, and whether the measure is actionable at all without a concurrent mood measure.

3. DEMOGRAPHIC BIAS. AU models are trained predominantly on Western face datasets. Assess what
   this means for Indian deployment and whether within-subject design adequately mitigates it.

4. PRIVACY. Face video is the most identifiable data the product touches, and may capture
   bystanders and home interiors. Specify a policy stricter than the audio policy, covering
   retention, on-device extraction, what is stored, bystander detection, live preview, recording
   indicator, and what revocation deletes.

Finish with a recommendation on whether this module belongs in v1, v1.1 or later, with reasoning.
```

### 3.3b Feature-extraction toolchain

```
Select and justify the open-source feature-extraction toolchain, then design around its
constraints. Appendix E is the candidate list.

Produce a selection table: tool | role | deployment target | adopt / consider / reject | reason.
Be willing to reject candidates and say why. Verify maintenance status before recommending
anything; flag [VERIFY] where you cannot confirm it.

Then resolve the two problems the toolchain creates:

1. CROSS-TOOL DISAGREEMENT. Nominally identical measures differ between libraries — openSMILE's
   HNR in dB, for example, is documented not to match Praat's. For a longitudinal product this is
   an integrity threat: a metric that moves because the library changed, not because the patient
   changed, corrupts the only thing the product exists to measure. Specify the governance —
   one pinned tool per feature, tool and version recorded in the schema, backfill or explicit
   trend-discontinuity marking on any change, and a cross-implementation agreement test in CI.

2. THE ON-DEVICE / SERVER CONFLICT. The privacy design defaults to on-device feature extraction
   with raw audio and video not leaving the device. Most of the candidate toolchain is server-side
   Python, and transformer-based ASR is computationally server-bound. Resolve this with an
   explicit tier split decided PER FEATURE, not per tool. State which feature families become
   unavailable if a patient declines the server tier, and how that degrades gracefully and
   surfaces in the report's completeness figures rather than as silent blanks.

3. VENDORING AND LICENCE COMPATIBILITY. Every selected library is vendored under `external/`,
   built separately, and linked per build profile (brief §4.1). For each tool state: its licence;
   whether that licence permits commercial distribution in a closed-source mobile app; whether it
   is copyleft and therefore a contamination risk if statically linked; whether it is viable
   on-device on Android or is inherently server-side; and its approximate binary size cost.

   Praat, and therefore Parselmouth, warrants specific attention here. Verify its licence and
   state plainly what it permits. If a tool cannot be linked into the shipped app, say so and
   place it in the server tier or the offline research pipeline instead — do not quietly assume
   it is fine.

Also address: which tools can be embedded natively on Android; licensing terms for commercial use
of each, including facial AU tooling; and whether any transformer-derived embedding should ever
appear in a clinician-facing output given explainability requirements.
```

### 3.4 Data model, schema and pipeline

```
Produce the complete data model.

Entities: Patient, Caregiver, Clinician, MedicationRegimen, MedicationEvent, FoodEvent,
ExerciseEvent, SleepEvent, SymptomReport, MotorStateReport, TestSession, TestTrial,
RawSignalArtifact, DerivedFeature, BaselineWindow, Report, ConsentRecord, AuditEntry.

For each: fields with types, units, nullability, validation rules, and provenance (who entered
it, on which device, when, edited or original).

Specify:
- Time handling: device time vs server time, timezone, DST, clock drift, and back-dated entries.
  Every clinical inference here depends on accurate relative timing between dose, meal and test —
  treat time integrity as a first-class requirement.
- The derived-feature schema: how a feature is versioned so that an algorithm change does not
  silently break a longitudinal trend. Recomputation and backfill strategy.
- Baseline definition: how the per-patient reference distribution is established, over what
  window, how it is updated as the disease progresses, and how MDC is computed per metric.
- Raw artifact lifecycle: what is retained, where, encrypted how, for how long, and deletion.
- Sync and conflict resolution for offline-first multi-device use.
- Export formats: clinician PDF, CSV/Parquet for research, and whether FHIR resources are worth
  the effort in v1 (be opinionated).

Give the schema as annotated DDL or a typed schema definition, not prose.
```

### 3.5 Analytics and motor-state inference

```
Design the analytics layer.

1. NORMALISATION. Turn raw features into interpretable per-patient signals: baseline windows,
   robust z-scores, percent-of-personal-best, and MDC bands. Handle non-stationarity as the
   disease progresses.

2. MOTOR STATE. Two parallel tracks that must never be conflated: patient-reported state
   (Hauser categories, Appendix G) and sensor-inferred state. For the inferred track, specify the
   approach — start with interpretable, rule-based, threshold-on-normalised-features logic rather
   than an opaque classifier, and justify. Define states, transition rules, minimum dwell time,
   hysteresis to prevent flapping, and an explicit UNKNOWN state for insufficient data. Specify
   how the two tracks are compared (agreement statistics) and reported.
   [LOCKED D3] Self-report uses SIX categories — the five Hauser categories plus partial-OFF —
   despite partial-OFF's moderate reliability (κ ≈ 0.49). Design for that: compute strict OFF and
   extended OFF (OFF + partial-OFF) in parallel, decide which leads the clinician report and why,
   specify how concordance training covers the category patients distinguish worst, and track
   per-patient partial-OFF agreement over time.
   Use correct terminology throughout: ON, OFF, wearing-off / end-of-dose deterioration,
   delayed-ON, dose failure, ON-OFF phenomenon, peak-dose dyskinesia, diphasic dyskinesia,
   bradykinesia, hypokinesia, akinesia, freezing of gait, hypokinetic dysarthria.

3. DOSE RESPONSE. Time-locked analysis of each metric relative to dose administration: latency to
   improvement, magnitude, duration, and end-of-dose decline. Handle overlapping doses, missing
   doses, PRN doses and sparse sampling. State the statistical caveats honestly — this is
   observational, uncontrolled, confounded by time of day and activity, and cannot establish
   causation.

4. FOOD INTERACTION. Quantify the relationship between dose–meal interval, meal protein band, and
   subsequent motor response. Define the specific signals that would suggest protein interaction
   with levodopa (Appendix H). Specify the minimum data required before showing anything, and
   frame every output as a pattern for clinician review, never as dietary advice.

5. CIRCADIAN AND MULTI-DAY. Time-of-day profiles, wake-up OFF detection, day-to-day variability,
   trend estimation over weeks with confidence intervals.

6. DATA QUALITY AND MISSINGNESS. Adherence metrics, missingness mechanism (data are not missing
   at random — patients skip tests precisely when they are OFF, which biases everything), and how
   summaries are corrected or caveated for it. Treat this as a headline problem, not a footnote.

7. VISUALISATION. Specify each chart: day timeline, multi-day raster/heatmap, dose-response
   curves, trend plots with MDC bands. State what each is for and the misreading it invites.
```

### 3.6 Clinician report

```
Design the 15-day clinician report.

Constraint: a neurologist has minutes. Page 1 must answer — is this patient fluctuating, when,
how much, and is the pattern related to dosing or meals — with data-quality context so they know
how much to trust it.

Specify: page-by-page layout; every metric with its definition, n and completeness percentage;
the exact chart specifications; the terminology glossary for anything non-obvious; and the
mandatory limitations panel.

Also specify what the report must NOT contain: no diagnosis, no severity scale score, no
medication recommendation, no algorithmic "suggestion" framed as clinical advice.
[REG] flag anything that edges toward clinical decision support.

Then design the patient/caregiver-facing view of the same period. [LOCKED D6] The patient sees
their own data, including cognitive and speech trends — nothing is withheld by default. Framing
stays supportive and oriented to what the patient can act on, but the constraint is presentational,
not editorial. Specify: mandatory noise bands on every trend; no unsolicited notifications about
downward movement; a persistent plain-language explanation that scores vary with time of day,
medication timing, sleep and fatigue; and a per-patient override that is available, recorded when
used, and never the default.

Deliver as an annotated layout spec plus the content generation rules.
```

### 3.7 Privacy, security and regulatory

```
Produce the compliance design for deployment in India.

1. REGULATORY POSITION. Analyse v1 against the CDSCO Medical Device Software framework: whether
   the intended use constitutes a medical purpose, the wellness/monitoring boundary, and the
   Class A-D risk classification if in scope. Draft two candidate intended-use statements — one
   deliberately scoped to stay outside device regulation, one for a regulated monitoring claim —
   and set out exactly which features move the product from the first to the second. Note the
   Algorithm Change Protocol implications for any ML component. VERIFY current text of the
   guidance before relying on this.

2. DATA PROTECTION. Apply the DPDP Act 2023 and its Rules: lawful basis and consent design,
   notice content, consent manager interaction, data principal rights (access, correction,
   erasure, grievance), retention limits, breach notification, and the handling of a data
   principal who may have diminished capacity — including lawful caregiver-mediated consent.
   Address health data as a category warranting elevated care.

3. VOICE AS BIOMETRIC. Specific handling for raw audio: separate granular consent, default
   non-retention, on-device processing, and the re-identification risk of storing voice.

4. SECURITY. Threat model, encryption at rest and in transit, key management, authentication
   appropriate for an elderly user (passwords are a poor fit), device loss, caregiver access
   scoping, audit logging, and third-party/SDK data leakage.

5. RESEARCH USE. If data will be used for research or model development: ethics committee
   approval, informed consent distinct from the app terms, ICMR National Ethical Guidelines,
   de-identification (and why voice cannot be truly de-identified), and CTRI registration if it
   becomes a study.

6. IF EXPORTING: what changes for GDPR and for FDA/EU MDR.

Deliver as a compliance checklist with owner, artefact and gate, plus the two intended-use
statements in full.
```

### 3.8 Implementation handoff

```
Convert the specification into an implementation plan for a coding agent.

- Repository structure and module boundaries, covering the app shell, the sensing layer, the
  feature-extraction layer and the analytics layer.

- THIRD-PARTY DEPENDENCY ISOLATION. Design this explicitly; it is a stated requirement, not an
  implementation detail (brief §4.1, Appendix F). Produce:
  * The full `external/` tree layout, with the per-dependency contents (pristine upstream, patch
    files, build script, licence, version manifest, checksum, SBOM entry).
  * The adapter layer: the internal feature-extractor interface every library implements, and how
    application code is prevented from reaching a vendor header directly. Show the interface.
  * Build profiles — name them, say which externals each compiles in, and what each profile is
    for. At minimum a lean on-device profile, a full profile, and a research/desktop profile.
    Map each profile to the tier-B parameters in the configuration register (brief §4.2).
  * The mechanism that makes profiles real: how a profile that excludes a library produces a
    binary containing none of its native code, and how a runtime flag is prevented from enabling
    something the build left out.
  * Version traceability: how a feature row in the database is tied back to the exact library
    build that produced it, and how that is recoverable months later during a report review.
  * The licence audit gate: how the build fails if a dependency's licence is incompatible with
    the distribution target. Address copyleft contamination specifically — see Appendix F.
  * Android specifics: NDK toolchain, per-ABI builds, page-size alignment, APK/AAB size impact,
    and which libraries are viable on-device at all versus server-only.
  * Update procedure: how a dependency is bumped, what regression evidence is required before the
    bump lands, and what happens to existing longitudinal data (backfill or discontinuity marker).

- The interface between the app shell, the sensing layer, the feature-extraction layer and the
  analytics layer.
- Technology choices with rationale: cross-platform vs native (weigh sensor-timing fidelity and
  audio-capture control heavily); on-device DSP libraries for audio and IMU; local database;
  sync layer; backend; report generation.
- The sensor-timing problem: how to get reliable, evenly-sampled accelerometer data on Android
  given inconsistent sensor delivery, and how to validate sampling integrity at runtime.
- Configuration implementation. Show how the four tiers (brief §4.2) are represented in code and
  storage: where build config lives and how it is compiled out; where provisioning and runtime
  settings live and how they are audited; how the tier-A bundle is versioned and stamped onto
  derived records; and how CFG-1 is enforced structurally so a runtime flag cannot reach an absent
  capability. Include the mechanism that triggers rebaseline, discontinuity marking or backfill
  when a parameter with that classification changes.

- Test plan: unit tests for feature extraction against synthetic signals with known ground truth;
  regression tests pinning feature values so algorithm changes are caught; device-matrix testing;
  and a bench validation protocol (shake table or metronome-driven reference) before any human use.
- Build order as vertical slices, each independently shippable and useful.
- Definition of done per slice, including the measurement-validity criteria, not just "it runs".

Then write the first slice as a detailed, self-contained prompt for a coding agent.
```

---

## Part 4 — APPENDICES (attach with the prompts)

### Appendix A — Motor test catalogue

| Test | Protocol sketch | Sensors | Primary outputs | Indexes | Tier |
|---|---|---|---|---|---|
| Alternating finger tapping | Two on-screen targets, 20-30 s, each hand separately | Touch | Tap rate, inter-tap interval CV, accuracy, spatial drift, decrement across trial | Bradykinesia, sequence effect | E1 |
| Sustained gait / walk test | Walk N steps or 30 s in a straight line, phone in pocket or waistband, cued or self-paced, then turn and return | Accel + gyro | Cadence, step-time asymmetry and variability, stride regularity, harmonic ratio, turn duration, freezing index | Bradykinesia, gait variability, FOG, postural control | E2 |
| Instrumented Timed Up-and-Go | Sit → stand → walk 3 m → turn → return → sit | Accel + gyro | Total duration and sub-phase durations (sit-to-stand, gait, turn, stand-to-sit) | Axial bradykinesia, postural transitions | E2 |
| Postural sway / balance | Stand still 30 s, feet together, phone at waist; eyes open and closed | Accel | Sway area, path length, RMS acceleration AP/ML, jerk, frequency dispersion | Postural instability | E2 |
| Rest tremor | Phone held loosely in lap, hand at rest, 20 s | Accel + gyro | Peak frequency in 3-7 Hz band, band power, amplitude | Rest tremor | E2 |
| Postural / kinetic tremor | Arm outstretched holding phone, 20 s | Accel + gyro | As above, plus rest-vs-postural contrast | Tremor subtype | E2 |
| Spiral and wave tracing | Trace template on screen with finger, dominant then non-dominant | Touch | Speed, smoothness/jerk, tremor amplitude from residuals, deviation from template | Tremor, bradykinesia, dysmetria | E2 |
| Simple / choice reaction time | Respond to visual or auditory cue | Touch | Latency, variability, error rate | Bradykinesia + attention (confounded — see 3.3) | E2 |
| Pick-and-place on auditory cue (user's proposal) | Lift phone from surface and replace on metronome cue | Accel + gyro | Movement time, cue-to-movement latency, peak velocity, smoothness, cycle-to-cycle variability, decrement | Bradykinesia, movement initiation | E3 |
| Passive typing dynamics | Background capture of keystroke timing during normal use | Keyboard hooks | Hold time, flight time, variability | Fine motor slowing | E3 |
| Passive ambulatory accelerometry | Background sensing during daily life | Accel | Activity level, ambulatory bout characteristics, sedentary time | Overall mobility | E2 |

Note: gait and balance features have shown weaker test–retest reliability than tapping and voice
in at-home smartphone studies. Weight the battery accordingly and treat gait trends with more
caution than tapping or voice trends.

### Appendix B — Speech tasks and biomarker families

**Tasks:** sustained /a/ phonation (≥5 s, ≥3 trials); diadochokinetic /pa-ta-ka/ repetition (as
fast and steadily as possible, ~10 s); read passage (standardised, per language); free monologue
(prompted: weather, news headline, day's activities, a person met, an incident); semantic and
phonemic verbal fluency (60 s each).

| Family | Feature | Task source | Direction in PD |
|---|---|---|---|
| **Acoustic** | Mean F0 | Sustained vowel, reading | Variable; often raised in men |
| | Jitter (local, RAP, PPQ) | Sustained vowel | Increased |
| | Shimmer (local, APQ) | Sustained vowel | Increased |
| | Harmonics-to-noise ratio | Sustained vowel | Reduced |
| | Cepstral peak prominence, smoothed (CPPS) | Sustained vowel + connected speech | Reduced |
| | Noise-to-harmonics, glottal-to-noise excitation | Sustained vowel | Increased noise |
| | Maximum phonation time | Sustained vowel | Shortened |
| | Formants; vowel space area; vowel articulation index | Reading, monologue | Reduced (centralised vowels) |
| | Voice onset time | Reading | Prolonged |
| | MFCCs and spectral moments | All | Used as ML inputs |
| **Prosodic** | F0 standard deviation / range (monopitch) | Reading, monologue | Reduced |
| | Intensity SD / range (monoloudness) | Reading, monologue | Reduced |
| | Mean intensity (needs calibration) | All | Reduced |
| | Speech rate; articulation rate | Reading, monologue | Variable; festination in some |
| | Rate variability; melodic contour; stress contrast | Reading | Reduced/flattened |
| **Temporal** | Pause frequency, mean pause duration, total pause time | Reading, monologue | Increased |
| | Pause-to-speech ratio | Reading, monologue | Increased |
| | Response latency to prompt | Monologue, fluency | Increased |
| | Phonation time per word; voiced/unvoiced ratio | Reading | Reduced phonation |
| | DDK rate, DDK regularity, syllable duration variability | /pa-ta-ka/ | Reduced rate, increased irregularity |
| **Linguistic** | Type-token ratio; lexical diversity | Monologue | Reduced with cognitive decline |
| | Idea density; propositional content | Monologue | Reduced |
| | Syntactic complexity; mean length of utterance | Monologue | Reduced |
| | Word-finding pauses, filled pauses, repetitions | Monologue | Increased |
| | Semantic and phonemic fluency counts, clustering, switching | Fluency task | Reduced, especially switching |

The perceptual syndrome these index is **hypokinetic dysarthria**: reduced loudness, monopitch and
monoloudness, breathy or harsh quality, imprecise articulation, inappropriate pauses and
inconsistent rate.

Linguistic features depend on transcription. Automatic speech recognition degrades on dysarthric,
Indian-accented speech; the pipeline must measure and report its own transcription confidence and
suppress linguistic features below threshold.

### Appendix C — Cognitive task catalogue

PD cognitive impairment is predominantly executive-attentional, not amnestic. Prioritise
accordingly.

| Task | Construct | Maps to (licensed) | Notes |
|---|---|---|---|
| Word list learning, immediate and delayed recall + recognition | Verbal episodic memory | HVLT-R, CERAD word list | Parallel lists mandatory |
| Symbol–digit substitution | Processing speed, attention | SDMT, WAIS Digit Symbol | Strong tracker of cognitive change in PD; touch adaptation confounds with motor speed |
| Digit span forward and backward | Attention, working memory | WMS Digit Span | Backward is the executive component |
| Letter–number sequencing | Working memory, executive | WAIS LNS | |
| Trail making A and B (digital) | Processing speed; set-shifting | TMT-A/B | B-minus-A isolates shifting; B is a strong predictor of cognitive progression |
| Switching Stroop | Inhibition, cognitive flexibility | Stroop | |
| Target detection / continuous performance | Sustained and selective attention | CPT-family | Good candidate for the frequent short probe |
| Semantic and phonemic fluency | Language, executive retrieval | FAS, animal fluency | Captured by voice — dual motor/cognitive/speech yield |
| Visuospatial judgement (line orientation, clock copy) | Visuospatial | JLO, clock drawing | Visuospatial decline is characteristic in PD |
| Delayed recognition of morning stimuli | Consolidation over the day | — | Fits the periodic-testing structure naturally |

"Simple puzzles" should be replaced by specific constructs from this table so results are
interpretable.

### Appendix D — Facial expression / hypomimia

**Construct.** Facial bradykinesia, clinically hypomimia or "masked facies": reduction and slowing
of facial movements across upper and lower face; loss of spontaneous facial movements and
emotional expressions; decreased amplitude of deliberately posed expressions; reduced blink
frequency; jaw bradykinesia.

**Prevalence.** Up to 92% of PD patients over the disease course — the most common orofacial
manifestation, ahead of speech impairment, dysphagia and drooling. Already 57% in a de-novo,
drug-naïve cohort.

**What has been shown to work.**

| Study | Method | Result |
|---|---|---|
| Novotny et al. 2022, npj Digital Medicine | 12 facial markers (forehead, nose root, eyebrows, eyes, lateral canthal areas, cheeks, mouth, jaw) on video of spontaneous speech; 91 de-novo PD vs 75 matched controls | AUC 0.87. Hypomimia driven by mouth and jaw dysfunction and reduced forehead/nose-root wrinkle variability (p < 0.001). Lower-lip movement reduction correlated with nigro-putaminal dopaminergic loss (r = 0.32) and limb bradykinesia/rigidity (r = −0.37) |
| Abrami et al. 2021, JMIR | CNN on 107 PD + 1,595 control videos, applied to 35 patients in ON and OFF states | AUC 0.71 vs 0.75 for trained neurologists on the MDS-UPDRS-III facial item. Only evidence that facial analysis tracks drug state; performance is modest |
| Filali Razzouki et al. 2025, npj Parkinson's Disease | Facial AUs vs clinical scores | Error rate by MDS facial score: 0% at severe, 20% at moderate, 25% at minimal, 33% at none |
| Narrative review, PMC10814039 | FACS-based quantification | OpenFace 2.0 used for automatic AU detection in published PD work |
| arXiv:2606.10088 | Temporal facial-region motion | PD facial impairment is dynamic — amplitude, timing, variability, expressivity over time; motivates temporal analysis over static configuration |

**Feature families.** Expressivity dynamics (AU intensity variance per AU, expression events per
minute, cross-AU co-activation entropy); lower face (mouth amplitude, jaw excursion and rate,
lower-lip amplitude, lip aperture range and cycle variability); upper face (forehead and nose-root
wrinkle variability, eyebrow displacement range, spontaneous blink rate, inter-blink interval
variability); posed kinematics (onset latency, time to peak, hold decay, left-right symmetry).

**Known limits, to be stated rather than designed around.**
- Sensitivity is inverted relative to need: reliable at severe hypomimia, unreliable at mild.
- Reduced expressivity is non-specific — depression, apathy, affective flattening, fatigue and
  cognitive load all produce it. Never report as a mood inference.
- AU models carry demographic bias from predominantly Western training data.
- Confounded by lighting, camera angle and distance, glasses, facial hair, head covering, and
  culturally variable display rules.
- MDS-UPDRS item 3.2 (facial expression) is licensed. Name it as the mapped construct; do not
  reproduce or score against it.

### Appendix E — Feature-extraction toolchain candidates

| Tool | Offers | Deployment | Note |
|---|---|---|---|
| **openSMILE** | Standard sets: eGeMAPS v02 (88 features), GeMAPS, ComParE 2016 (6,000+). Prosody, formants, voice quality (jitter/shimmer), spectral | C++ core, Python wrapper (64-bit only) | Recommended by a 2025 open-source speech review for traditional acoustic features on ease-of-use and coverage grounds. eGeMAPS is treated as a de facto community standard |
| **Praat via Parselmouth** | Gold-standard jitter, shimmer, HNR, F0, formants | Python | The reference implementation. Wrapper acknowledged as difficult to work with due to Praat's complexity |
| **torchaudio** | Loading, resampling, GPU spectrograms/MFCCs, augmentation, pretrained models | Python/GPU | Solid for the ML pipeline |
| **Hugging Face Transformers** | Wav2Vec 2.0, HuBERT, Whisper — ASR and phonetic/semantic embeddings | Server | Recommended for embeddings only where explainability is not required — which rules them out of clinician-facing output |
| **Essentia** | Fast production-ready C++ pitch, envelope, frequency algorithms | C++/Python | Candidate for on-device gaps |
| **pyAudioAnalysis** | MFCCs, spectrograms, chroma, classification, segmentation, diarization | Python | Useful for segmentation/diarization, not a primary feature source |
| **audioFlux** | Many time-frequency transforms structured for neural nets | C/Python | Research pipeline only |
| **senselab** | Unified wrapper over openSMILE, Parselmouth and torchaudio | Python | Under active development with acknowledged breaking-change risk; no macOS x86-64 support. Do not build on yet |
| **myprosody** | F0, intensity, rhythm, syllable duration, speech rate | Python | Thin wrapper over Praat scripts. **[VERIFY] maintenance status** — Parselmouth gives the same measures with better maintenance |
| **librosa** | General audio features | Python | Better suited to music than speech |
| **OpenFace 2.0** | Facial action unit detection | C++ | Reference AU implementation in published PD work. **Verify commercial licence terms** |

**Two constraints that override tool preference:**

1. **Cross-tool values disagree.** openSMILE's HNR in dB is documented not to match Praat's or
   SpeechBrain's. Pin one tool per feature; record tool and version in the schema; backfill or
   mark a trend discontinuity on any change.
2. **Most of this stack is server-side Python, which conflicts with an on-device privacy default.**
   Split per feature, not per tool: native openSMILE/Essentia and on-device AU extraction produce
   the default feature set with nothing raw leaving the device; an opt-in server tier handles
   transcription-dependent linguistic features and reference-grade recomputation. Video should
   never leave the device in any tier.

### Appendix F — Third-party dependency isolation

**Why this product needs it more than most.** Four reasons, all specific rather than generic:

1. **Licence heterogeneity.** The candidate toolchain spans permissive, source-available, dual-
   commercial, academic-only and copyleft licences. Some of these cannot be linked into a closed-
   source distributed mobile app. Praat — and therefore Parselmouth, which embeds it — needs
   licence verification before any assumption that it can ship on-device. If a library turns out
   to be undistributable, isolation means moving it to the server tier is a build-config change,
   not a rewrite. **[VERIFY each licence individually; do not assume.]**
2. **Feature-version integrity.** Libraries disagree on nominally identical measures (Appendix E).
   The pinned-tool-per-feature rule is only enforceable if the exact library build that produced
   a stored feature value is recoverable later.
3. **Regulatory traceability.** If the product enters medical device scope, third-party components
   become software of unknown provenance requiring documented identification, versioning, risk
   assessment and change control. A vendored tree with pinned versions and an SBOM is that
   documentation. Retrofitting it later is far more expensive.
4. **Build variants with genuinely different capabilities.** A privacy-maximal build should contain
   no camera or ASR native code at all — not code that is present but disabled.

**Reference layout to critique and improve, not to copy verbatim:**

```
/app                     application shell, UI, navigation
/core                    domain logic — no third-party DSP, no vendor headers
/sensing                 capture: audio, IMU, camera, touch
/features
  /api                   FeatureExtractor interfaces; versioned contracts
  /adapters              one thin adapter per library, implements /api
/external                vendored third-party, out of application source
  /<library>/
      upstream/          pristine source at a pinned tag; never edited
      patches/           local changes as discrete patch files
      build/             per-ABI build scripts, CMake toolchain files
      LICENSE
      VERSION            tag/commit, checksum, upstream URL, retrieval date
      NOTES.md           why this version, known issues, upgrade blockers
/build
  profiles/              build profile definitions
  toolchains/
/config                  runtime feature flags
```

**Build profiles — illustrative starting set:**

| Profile | Externals compiled in | Purpose |
|---|---|---|
| `lean` | openSMILE core only | Minimum viable on-device battery; smallest binary; no camera or ASR code present |
| `standard` | openSMILE, Essentia | Default shipping build |
| `standard+face` | above plus facial AU library | v1.1, subject to the licence gate |
| `research` | everything, including server-tier tooling | Desktop/offline analysis; never shipped to patients |

**Rules the design must enforce, not merely document:**

- Application code cannot include a vendor header. Enforce structurally — a lint or build rule
  that fails on the attempt, not a convention in a style guide.
- A runtime flag cannot enable a library the build profile excluded.
- The build fails if any dependency's licence is incompatible with the distribution target.
- Bumping a dependency version requires regression evidence against pinned feature values before
  it lands, and triggers either backfill or an explicit trend-discontinuity marker in existing
  patient data.

### Appendix G — Motor state terminology

**Self-report scheme (Hauser diary, the accepted standard):** the patient records, for each
30-minute period, the state that predominated: ASLEEP; OFF; ON without dyskinesia; ON with
non-troublesome dyskinesia; ON with troublesome dyskinesia. Diary days conventionally start at
06:00 and run 24 hours. Validity rules matter: a widely used criterion is that no more than four
30-minute entries may be missing per 24 hours. Concordance training against a clinician improves
reliability and should be part of onboarding. Some schemes add PARTIAL OFF.

**Terms the analytics and report must use correctly:**

| Term | Meaning |
|---|---|
| ON | Period of good medication response and improved mobility |
| OFF | Period when medication benefit is absent or has worn off; symptoms re-emerge |
| Partial-OFF | Intermediate state of incomplete medication benefit. Included in self-report per D3, but reported by patients less reliably (κ ≈ 0.49) than OFF or ON-with-dyskinesia |
| Wearing-off (end-of-dose deterioration) | Progressively shorter duration of benefit from each dose; predictable return of symptoms before the next dose |
| Delayed-ON | Longer than usual latency from dose to benefit |
| Dose failure (no-ON) | A dose that produces no discernible benefit |
| ON-OFF phenomenon | Abrupt, unpredictable transitions between states not clearly related to dose timing |
| Peak-dose dyskinesia | Involuntary movements coinciding with peak plasma levodopa |
| Diphasic dyskinesia | Dyskinesia at the beginning and end of a dose cycle, not at peak |
| Bradykinesia | Slowness of movement, with decrementing amplitude on repetition |
| Hypokinesia | Reduced movement amplitude |
| Akinesia | Difficulty initiating movement |
| Sequence effect | Progressive decrement in amplitude/speed across repeated movements |
| Freezing of gait (FOG) | Transient inability to initiate or continue walking |
| Postural instability | Impaired balance and righting reflexes |
| Hypokinetic dysarthria | The characteristic PD speech disorder |
| Morning akinesia / wake-up OFF | OFF state on waking before the first dose takes effect |

Never label an app-inferred state with the same visual token as a patient-reported one.

### Appendix H — Food, medication and interaction rules to model

- **Levodopa and dietary protein.** Levodopa is absorbed in the proximal small intestine and
  crosses the blood-brain barrier via the large neutral amino acid transporter, for which dietary
  amino acids compete. In a subset of patients this produces longer time to effect, reduced
  benefit or benefit duration, dose failures, or earlier wearing-off after protein-containing
  meals. Reported clinical significance is limited to a minority — one large chart review found
  roughly 6% of levodopa-treated patients and around 12% of those with motor fluctuations
  attributed fluctuations to protein timing — and tends to appear later in the disease course.
  Management approaches (protein redistribution, low-protein diets) carry real risks including
  weight loss and malnutrition, so the app reports patterns and never advises.
- **Fields needed to detect this:** dose timestamp, meal timestamp, protein band, and the derived
  dose-to-meal interval (signed). Common clinical practice is dosing 30-60 minutes before or at
  least 60-90 minutes after a protein meal — model the interval, do not prescribe it.
- **Other interactions worth capturing:** iron and calcium supplements (chelation, reduced
  absorption); high-fat meals (delayed gastric emptying, delayed ON); constipation and gastroparesis
  (erratic absorption — a major cause of unpredictable response); antipsychotics and antiemetics
  such as metoclopramide and prochlorperazine (dopamine antagonism, worsening PD).
- **Indian-diet protein picker** should band common items: dal, rajma/chana, paneer, curd, milk,
  eggs, chicken, fish, mutton, soya, protein supplements, versus predominantly carbohydrate meals.

### Appendix I — Regulatory and compliance checklist (India)

- CDSCO Guidance on Medical Device Software distinguishes software *as* a medical device (SaMD)
  from software *in* a medical device, and classifies medical device software Class A to D under
  the Medical Devices Rules 2017, with Class A/B licensed by state authorities and Class C/D
  centrally. Software solely for general wellness, or limited to data transfer, storage and
  formatting, sits outside scope — but the exclusion is **function-specific, not product-specific**,
  so adding one medical-purpose function can bring the whole product in. Intended-use wording is
  therefore the single most consequential document in this project. An Algorithm Change Protocol
  route exists for AI/ML updates. VERIFY the current published text before relying on any of this.
- DPDP Act 2023 and Rules: consent notice, consent manager, purpose limitation, retention limits,
  data principal rights, grievance redressal, breach notification.
- Diminished-capacity and caregiver-mediated consent handling.
- Voice as biometric: separate granular consent, default non-retention of raw audio.
- Research use: institutional ethics committee approval, ICMR National Ethical Guidelines, CTRI
  registration if a study, consent separate from app terms.
- Instrument licensing: MDS-UPDRS (MDS), MoCA (licence + training), PDQ-39, and neuropsychological
  test publishers.

---

## Sources consulted

- mPower and smartphone digital biomarker studies: medRxiv 2021.01.13.21249660; *Nature Biotechnology* remote smartphone monitoring; PhoneMD (arXiv:1810.01485); Karger *Digital Biomarkers* 6(1) 2022
- Commercial digital PD tracking review: *ScienceDirect* S2667032125000216 (2025)
- Smartphone apps for movement disorders (mPower, HopkinsPD, Roche PD Mobile, Mon4t): *ScienceDirect* S1353802023010672
- Speech biomarkers: *npj Parkinson's Disease* s41531-025-00913-4; PLOS One pone.0189583; PMC11766558
- Gait/IMU: PLOS One pone.0141694 (SmartMOVE), pone.0236258 (20-step test), *Sensors* 22:7915; ON/OFF gait classification, *ScienceDirect* S2666990021000276
- Drawing tasks: PLOS One pone.0327733
- Cognition: *Neurology* PaCEF composite; *npj Digital Medicine* s41746-024-01124-6; *Frontiers in Neurology* 2024.1413187
- Hauser diary: PMC-indexed original and clinical trial protocols (NCT04542499, NCT02453386); PubMed 31081793
- Levodopa–protein: *J Clin Mov Disord* 10.1186/s40734-016-0036-9; PMC5487390; PMC10290638
- India regulatory: CDSCO Guidance on Medical Device Software (2026) as summarised by Emergo by UL, India Briefing, National Law Review; DPDP Act 2023
