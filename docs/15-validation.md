## 15. Validation plan

| Stage | Activity | Gate |
|---|---|---|
| 1 | Bench validation of feature extraction against synthetic and reference signals | Feature values within tolerance of ground truth |
| 2 | Healthy-volunteer usability and test-retest | ICC per feature; usable session rate |
| 3 | Small PD cohort, supervised, with concurrent clinician rating **[CLINICAL REVIEW]** | Features track observed ON/OFF; Hauser concordance achieved |
| 4 | At-home pilot | Adherence; missingness pattern; data-quality yield |
| 5 | Report utility review with treating neurologists | Report answers §11.1 in under 30 seconds |

**Test-retest reliability must be established per feature before that feature appears in a clinician report.** Given §4.1.1, gait features specifically must clear an ICC threshold or be demoted to exploratory display only.

**Additional gates arising from the §20.1 decisions:**

| Gate | Test | Pass criterion |
|---|---|---|
| **Passage equivalence (D2)** | Administer the full pool to healthy readers and to the patient during the baseline window | Between-passage variance in speech-rate and pause metrics is small relative to within-passage between-session variance. Any passage that is an outlier is removed from the pool |
| **Partial-OFF concordance (D3)** | Concordance training against a clinician must include partial-OFF intervals specifically | Per-patient κ recorded; if partial-OFF agreement is poor, the report annotates the extended-OFF figure accordingly |
| **Incremental variance (D5)** | Correlate pick-and-place outputs against tapping outputs within this patient | Pick-and-place explains variance in motor state beyond tapping, or it is demoted to weekly |
| **Probe burden (D1)** | Measure actual completion time and completion rate at 30-minute cadence over a full week, including OFF-state sessions | Completion rate sustained; probe under 45 s at the 90th percentile |
| **Capture-mode separation (D9)** | Verify facial features are stored and trended per mode | No merged series across capture modes exists anywhere in the pipeline |

---

