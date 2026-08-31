## 7. Test battery specification

**Tiering rationale.** A 30-minute cadence is only tolerable if the frequent probe is genuinely brief. The probe therefore contains one motor task and one very short attention task, both of which are among the most reliable measures available (§4.1.1).

### 7.1 Motor tests

| Test | Tier | Protocol | Sensors | Primary outputs | Indexes | Evidence | Risk |
|---|---|---|---|---|---|---|---|
| Alternating finger tapping | **Probe** | Two on-screen targets, 20 s per hand | Touch | Tap rate; inter-tap interval mean and CV; accuracy; spatial drift; decrement across trial | Bradykinesia, sequence effect | E1 [2][3] | None |
| Rest tremor | Periodic | Phone held loosely in lap, hand at rest, 20 s | Accel, gyro | Peak frequency in 3–7 Hz band; band power; amplitude | Rest tremor | E2 | None |
| Postural tremor | Periodic | Arm outstretched holding phone, 20 s | Accel, gyro | As above, plus rest-vs-postural contrast | Tremor subtype | E2 | Low |
| Spiral and wave tracing | Periodic | Trace on-screen template, dominant then non-dominant hand | Touch @ 60 Hz | Speed; smoothness (jerk); tremor amplitude from residuals; template deviation | Tremor, bradykinesia, dysmetria | E2 [14] | None |
| Postural sway | Periodic | Stand still 30 s, feet together, phone at waist, eyes open then closed | Accel | Sway area; path length; RMS acceleration AP/ML; jerk; frequency dispersion | Postural instability | E2 | **Moderate** |
| Cued walk test | Periodic | Walk N steps in a straight line, phone in pocket or waistband, metronome-cued or self-paced, turn, return | Accel, gyro @ 100 Hz | Cadence; step-time asymmetry and variability; stride regularity; harmonic ratio; turn duration; freezing index | Bradykinesia, gait variability, FOG | E2 [10][11] | **Moderate–high** |
| Instrumented TUG | Weekly | Sit → stand → walk 3 m → turn → return → sit | Accel, gyro | Total and per-phase durations across the five TUG phases | Axial bradykinesia, transitions | E2 [12-src] | **Moderate–high** |
| Cued pick-and-place | Periodic | Lift phone from surface and replace on metronome cue, 30 s | Accel, gyro | Cue-to-movement latency; movement time; peak velocity; smoothness; cycle-to-cycle variability; decrement | Bradykinesia, movement initiation, sequence effect | **E3** — no validated equivalent found | Low |

**[DECISION D5] Both finger tapping and cued pick-and-place are retained.** They are not redundant on their face: tapping is a distal, fine-motor, touchscreen-mediated task, while pick-and-place is a proximal, gross-motor, whole-limb task with a reaction-time component that tapping lacks. Retaining both has a specific analytical benefit — because they run in the same session, tapping acts as a validated reference against which the exploratory pick-and-place task can be characterised.

Two obligations follow from keeping both:

- **Incremental-variance test (validation stage 3).** Compute the correlation between the two tasks' primary outputs within this patient. If pick-and-place explains no variance in motor state beyond what tapping already explains, it is burden without benefit and should be demoted to the weekly tier rather than the periodic one.
- **Session budget.** Both sit in the periodic battery. At the 30-minute default cadence the periodic battery does not run every bin (only the probe does), so this is affordable — but the periodic battery's 3-minute cap now has two motor tasks, three speech tasks and two cognitive tasks competing for it. Confirm the running total before adding anything further.
| Passive typing dynamics | Background | Keystroke timing during normal use | Keyboard | Hold time; flight time; variability | Fine motor slowing | E3 | None |
| Passive ambulatory sensing | Background | Continuous | Accel | Activity level; ambulatory bout characteristics; sedentary time | Overall mobility | E2 | None |

**Signal processing baseline for inertial tests:** interpolate to 100 Hz; fourth-order low-pass Butterworth, 20 Hz cut-off [10]. Orientation normalisation required because phone placement will vary between sessions.

**Not measurable with a phone:** rigidity, most axial signs, true stride length, and clinician-observed features generally. These gaps must be stated in the clinician report.

### 7.2 Speech tests

| Test | Tier | Protocol | Feature families unlocked |
|---|---|---|---|
| Sustained /a/ phonation | **Probe** | ≥ 5 s, 3 trials, comfortable pitch and loudness | Acoustic (all perturbation and noise measures), maximum phonation time |
| Diadochokinetic /pa-ta-ka/ | Periodic | As fast and steadily as possible, ~10 s | Temporal (DDK rate, regularity, syllable duration variability) |
| Read passage | Periodic | Standardised passage, per language | Prosodic, temporal, articulatory |
| Free monologue | Periodic | Prompted: today's weather, a news headline, what you did today, whom you met, an incident | Prosodic, temporal, linguistic |
| Verbal fluency (semantic, phonemic) | Weekly | 60 s each | Linguistic + cognitive (dual-purpose) |

#### 7.2.1 Reading passage — rotating pool design **[DECISION D2]**

The passage is **not static**. It is drawn at random from a pool on each administration, with a cooldown preventing repeats.

**The tension this creates, and why it needs a design rather than a preference.** Speech pathology conventionally uses a *fixed* passage precisely so that acoustic measures are comparable across sessions. Randomising the passage removes memorisation and reading-practice effects — which matter enormously at a 30-minute cadence — but changes the phonetic and prosodic content being measured. Speech rate, pause structure and articulation measures are all partly a property of the text. Without controls, passage variance would be indistinguishable from patient variance.

Resolution — four mechanisms, all required:

| Mechanism | Specification |
|---|---|
| **Matched-property pool** | All passages balanced within tolerance on: total syllable count; mean and SD of sentence length; phoneme distribution; plosive and fricative density; vocabulary difficulty; proportion of function words. A passage failing match criteria does not enter the pool |
| **Per-passage normalisation** | Passage-sensitive features (speech rate, articulation rate, pause metrics, all linguistic features) are normalised against that passage's own baseline distribution for this patient. Passage identity is a mandatory field on every speech session (FR-303d) |
| **Fixed anchor passage** | One passage is held out of rotation and administered on a low, fixed cadence (default weekly, plus at baseline). It provides the cleanest longitudinal comparison and is the series shown in the clinician report's speech trend |
| **Invariant task fallback** | Sustained /a/ phonation and DDK are text-independent. All perturbation and voice-quality measures — jitter, shimmer, HNR, CPPS, MPT — come from these tasks and are unaffected by passage rotation. This is the primary reason those two tasks are non-negotiable (§4.2.1) |

**Pool sizing.** Minimum 20 passages at launch to give a workable cooldown at the periodic cadence, with per-passage baselines established during the baseline window. Fewer passages means faster baseline convergence but more repetition; this is a tunable trade-off and should be set with the clinical advisor. **[CLINICAL REVIEW]**

**Passage properties [CLINICAL REVIEW]:** phonemic balance; controlled plosive and fricative density; sentence-length variation sufficient to expose prosodic contour; controlled vocabulary difficulty; length appropriate to a fluctuating patient.

**Source and licensing [REG].** The brief calls for commonly used passages. Assessment before adoption:

- **"The North Wind and the Sun"** — Aesop, public domain, used in AVQI protocols in translated form [AVQI] and as the standard IPA *Illustrations of the IPA* passage across many languages. **Recommended as the anchor passage**, and the strongest basis for the Indian-language expansion, since validated translations already exist in several target languages.
- **Rainbow Passage** — widely used clinically, but originates in a copyrighted 1960 text. **Verify licensing before use.** [VERIFY]
- **Grandfather Passage** — commonly used in dysarthria assessment; verify provenance and licensing. [VERIFY]
- **Custom passages** — the remainder of the pool will need to be authored to the matched-property spec above and validated by an SLP, since there is no existing pool of 20 property-matched public-domain passages.

New-language packs require SLP validation before use.

**Recording specification:** 44.1 or 48 kHz, 16-bit, mono, uncompressed PCM. **Lossy compression is disqualifying** for perturbation measures. Enforce: SNR and noise-floor gating; clipping detection; consistent mouth-to-microphone distance via on-screen guidance; rejection and re-prompt on failure. Day-to-day recording variation will otherwise swamp the disease signal.

### 7.3 Cognitive tests

| Test | Tier | Construct | Maps to (licensed — not reproduced) | Notes |
|---|---|---|---|---|
| Target detection | **Probe** | Sustained/selective attention | CPT family | Seconds; suitable for high frequency [17] |
| Symbol–digit substitution | Periodic | Processing speed, attention | SDMT / WAIS Digit Symbol | Best single tracker of cognitive change in PD [18]; touch adaptation confounds with motor speed |
| Digit span forward and backward | Periodic | Attention; working memory | WMS Digit Span | Backward is the executive component |
| Digital trail making A and B | Weekly | Processing speed; set-shifting | TMT-A/B | B–A isolates shifting; B is the strongest progression predictor [17] |
| Switching Stroop | Weekly | Inhibition, cognitive flexibility | Stroop | [17] |
| Word list learning + delayed recall + recognition | Weekly | Verbal episodic memory | HVLT-R, CERAD | Parallel lists mandatory |
| Letter–number sequencing | Weekly | Working memory, executive | WAIS LNS | [16] |
| Semantic and phonemic fluency | Weekly | Language, executive retrieval | FAS, animal fluency | Voice-captured — triple yield (cognitive, speech, motor) |
| Visuospatial judgement | Weekly | Visuospatial | JLO, clock drawing | Visuospatial decline is characteristic in PD |
| Delayed recognition of morning stimuli | Weekly | Consolidation across the day | — | Exploits the periodic-testing structure |

**"Simple puzzles" from the original brief has been replaced** by named constructs so that results are interpretable and mappable to clinical language.

**Three hard problems, addressed in §9.5:** practice effects under high-frequency testing; motor confounding of touch-based cognitive scores; and fluctuating attention as both nuisance and signal.

### 7.4 Facial / video tests

| Test | Tier | Protocol | Capture | Primary outputs | Indexes | Evidence |
|---|---|---|---|---|---|---|
| **Passive capture during free monologue** | Periodic | Front camera runs during the existing monologue task — no additional session time | 720p, ≥ 25 fps, front camera | AU intensity time-series and their variance; blink rate; mouth and jaw movement amplitude; forehead and nose-root wrinkle variability; lower-lip movement amplitude; overall expressivity dynamics | Hypomimia / facial bradykinesia | E2 [29][31] |
| Posed expression sequence | Weekly | Cued: broad smile, brow raise, frown, eye squeeze, hold each 3 s | As above | Peak AU intensity per expression; onset latency; time to peak; hold decay; symmetry left vs right | Deliberate expression amplitude, facial akinesia | E2 [29] |
| Jaw and lip kinematics during DDK | Periodic | Front camera runs during the existing /pa-ta-ka/ task | As above | Jaw excursion amplitude; lip aperture range; movement rate; cycle-to-cycle variability; decrement across the trial | Jaw bradykinesia, orofacial sequence effect | E3 |
| Spontaneous blink rate | Periodic | Derived from the monologue capture | As above | Blinks per minute; inter-blink interval variability | Earliest hypomimia sign per [34] | E2 |

**[DECISION D9] Capture mode is configurable** — spontaneous (during monologue and DDK), posed only, or both. Default is **spontaneous**, because that is where the published evidence sits: the AUC 0.87 result came from video of spontaneous speech [29]. Posed-only is the lower-privacy-exposure option, since the capture window is seconds rather than the length of a monologue, and should be offered as such during consent.

**Critical constraint on configurability: features from different capture modes are not comparable.** AU intensity variance during spontaneous speech and during a cued posed expression are different measurements of different constructs. Requirements:

- Capture mode is a mandatory field on every facial session (FR-305).
- Baselines and trends are computed **per mode**. The two series are never merged.
- If a patient's configuration changes mid-course, the report shows a trend discontinuity at the change point rather than a continuous line.

**Capture requirements:** front camera, ≥ 25 fps, face occupying a defined fraction of frame, on-screen framing guide, ambient-light adequacy check, and rejection with re-prompt on failure. Landmark tracking confidence must be recorded per frame and low-confidence segments excluded rather than interpolated.

**Feature basis:** facial landmark and action-unit extraction, with the twelve anatomical regions from [29] as the reference region set — forehead, nose root, eyebrows, eyes, lateral canthal areas, cheeks, mouth, jaw. The primary family of measures is **variance of AU intensity over time**, not AU presence, consistent with treating hypomimia as a dynamic phenomenon [32].

**Mandatory reporting constraint:** every facial output must be accompanied by the confound list from §4.7.5. Facial expressivity is never reported as an inference about mood, motor state or engagement. **[REG]**

**Not in MVP.** Facial analysis is deferred to v1.1 pending the privacy design in §14.3a and validation at the mild end of the patient's own range (§4.7.4).

---

