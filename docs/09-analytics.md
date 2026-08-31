## 9. Analytics and motor-state inference

### 9.1 Normalisation

Raw features are converted to per-patient interpretable signals via: a defined baseline window; robust within-subject z-scores or percent-of-personal-best; and explicit minimal detectable change per metric so noise is not read as signal. Baselines must be updatable as the disease progresses, with the update event recorded so trends remain interpretable across a rebaseline.

### 9.2 Motor state — two separate tracks

**Track A — patient-reported.** Six categories in 30-minute bins — the five Hauser categories plus partial-OFF (§4.5, D3). Strict OFF and extended OFF computed in parallel. Onboarding includes concordance training. Diary-day validity follows the ≤ 2 hours missing per 24 hours rule [19].

**Track B — sensor-inferred.** States: ON, OFF, UNCERTAIN, INSUFFICIENT_DATA. Approach is **interpretable rule-based thresholding on normalised features**, not an opaque classifier, for three reasons: the clinician must be able to interrogate why a state was assigned; a classifier trained on cross-sectional PD-vs-control data does not transfer to within-patient state detection; and rule changes are auditable under an Algorithm Change Protocol [25d]. Requires: defined transition rules, minimum dwell time, and hysteresis to prevent flapping.

**The two tracks are compared, never merged.** Agreement is reported as a statistic (κ), and disagreement is itself clinically interesting.

### 9.3 Dose-response analysis

Per dose slot, time-locked to administration: latency to improvement; magnitude of improvement; duration of benefit; end-of-dose decline slope. Must handle overlapping doses, missed doses, PRN rescue doses and sparse sampling.

**Stated caveats, mandatory in output:** this is observational and uncontrolled, confounded by time of day and activity level, and **cannot establish causation**.

### 9.4 Food interaction analysis

Detect the four documented signatures of protein interaction with levodopa [22]:

1. Longer time to levodopa effectiveness
2. Reduced benefit, or reduced duration of benefit
3. Dose failures
4. Earlier wearing-off from a previously effective dose

Stratified by meal protein band and signed dose-to-meal interval. Given the 5.9% / 12.4% prevalence figures [22], the analysis must define a **minimum data volume before anything is displayed**, and frame all output as a pattern for clinician review. No dietary recommendation. **[REG]**

### 9.5 Practice effects and motor confounding

**Practice effects** are the central threat to repeated cognitive testing. Mitigations: parallel-form generation from item banks; counterbalancing; explicit learning-curve modelling; and separation of practice-driven improvement from genuine change in the trend estimate.

**Motor confounding** of touch-based cognitive tasks is a hard problem and is treated as such. Motor speed measured in the same session (tapping) is used to partial out the motor component of reaction-time-based cognitive scores. **Residual confounding will remain and must be stated in the report.**

### 9.6 Missingness — the headline analytical problem

**Data are not missing at random.** Patients skip tests precisely when they are OFF, fatigued or dyskinetic — that is, exactly when the measurement would be most informative. This biases every summary toward optimism. Given the 25–37% consent-and-completion figures observed in a trial setting [4], missingness will be substantial.

Requirements: adherence metrics reported before any clinical summary; missingness pattern characterised by time of day and by proximity to doses; and every summary statistic caveated with its completeness percentage. This is a headline caveat in the clinician report, not a footnote.

### 9.7 Visualisations

| Chart | Purpose | Misreading it invites |
|---|---|---|
| Day timeline | Locate good and bad hours relative to doses and meals | Reading a single day as typical |
| Multi-day raster / heatmap | Reveal time-of-day structure | Treating colour intensity as severity magnitude |
| Dose-response curve | Show latency, magnitude, duration | Inferring causation from a time-locked average |
| Trend plot with MDC bands | Show change over weeks | Reading within-band movement as change |

---

