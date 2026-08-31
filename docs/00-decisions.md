## 20. Decision register and remaining open questions

### 20.1 Decisions taken

| ID | Question | Decision | Where implemented | Consequence designed |
|---|---|---|---|---|
| **D1** | Test cadence | **30 minutes, configurable** | FR-303, FR-303a/b | Sessions align 1:1 with Hauser diary bins — a genuine gain, since each objective session now has a self-reported state in the same interval. Probe hard-capped at 45 s. Raises the practice-effect and missingness burden (§20.3) |
| **D2** | Reading passage | **Randomised from a pool of commonly used passages; not static** | §7.2.1, FR-303c/d | Matched-property pool, per-passage normalisation, fixed anchor passage, invariant-task fallback. Passage identity mandatory on every session |
| **D3** | Partial-OFF as a self-report category | **Include it** | §4.5, FR-206 | Six-category self-report. Strict OFF and extended OFF computed in parallel; clinician report leads with strict OFF; concordance training covers partial-OFF explicitly |
| **D5** | Pick-and-place vs finger tapping | **Keep both** | §7.1 | They measure distal-fine and proximal-gross motor function respectively. Tapping serves as the reference for characterising the exploratory task. Incremental-variance test added to validation stage 3 |
| **D6** | Patient visibility of their own data | **Keep data visible** | §11.3 | MDC bands mandatory on every trend; no unsolicited decline notifications; variability explained up front; per-patient override retained but not default |
| **D9** | Facial capture during monologue vs posed | **Configurable**, default spontaneous | §7.4 | Capture mode is a mandatory session field; baselines and trends computed per mode and never merged; configuration change produces a trend discontinuity marker |

### 20.2 Still open **[CLINICAL REVIEW]**

| ID | Question | Now more urgent because |
|---|---|---|
| **Q4** | What ICC threshold gates a feature into the clinician report? | D1 and D2 both affect feature reliability — a 30-minute cadence multiplies sessions and passage rotation adds a variance component. The threshold cannot be set from the literature; it needs this patient's own retest data |
| **Q7** | Is a facial expressivity trend clinically actionable without a concurrent mood measure, given the depression/apathy confound (§4.7.5)? And does adding a mood measure change the regulatory position? | Unchanged. Blocks the v1.1 facial module |
| **Q8** | Will facial AU models validated on predominantly Western datasets perform acceptably for this patient, and what does "acceptably" mean in a within-subject design? | Unchanged. Blocks the v1.1 facial module |

### 20.3 New questions raised by the decisions

| ID | Question | Arising from |
|---|---|---|
| **Q10** | At 30-minute cadence the frequent cognitive probe runs up to ~32 times a day. How large must the target-detection item bank be, and is a cognitive probe at that frequency measuring anything but practice? Consider dropping the cognitive component from the probe and keeping it periodic-only | D1 |
| **Q11** | How many passages does the pool need, and who authors and validates the ones that do not already exist? There is no ready-made set of 20 property-matched public-domain passages | D2 |
| **Q12** | Should the clinician report's OFF-time headline be strict OFF, extended OFF, or both side by side — and which does this neurologist actually want? | D3 |
| **Q13** | Does the periodic battery still fit its 3-minute cap with two motor tasks, three speech tasks and two cognitive tasks? Time it on a real patient in the OFF state, not on a healthy tester | D5 |
| **Q14** | Which of the §8.4 libraries are actually licensable for a closed-source commercial Android app, and does the answer force Praat/Parselmouth to be server-side only? This should be resolved before engineering commits to the tier split in §8.4.2b | §13.2.2 |

---

