# PD Monitor — Product Requirements & Evidence Document

**Version:** 1.0
**Date:** 31 August 2026
**Status:** Draft for clinical and engineering review
**Scope:** Smartphone application for longitudinal at-home monitoring of motor function, speech, cognition, medication intake and food intake in Parkinson's disease

> **Not a medical device claim.** This document describes a product in design. Nothing here constitutes medical advice, and the product described does not diagnose, grade disease severity on a clinical scale, or recommend medication changes. Section 14 sets out the regulatory position that constrains the entire design.

---

## 1. Document purpose and how to read it

This is a single reference for three audiences who need different things from it:

| Audience | Read | Skip |
|---|---|---|
| Clinical advisor (movement disorder neurologist, SLP) | §2–4, §6–9, §11, §15, §16, §20 | §12, §13 |
| Engineering | §5–13, §15, §17, §21 | §3 |
| Architects / anyone scoping build effort | §13.1 — component register with build-vs-adopt per component | — |
| Regulatory / legal | §2, §5, §13.2.2, §14, §16 | §7–9 |
| Anyone deciding what to do next | §20 — decision register, what's still open, what the decisions raised | — |
| Anyone asking "is X configurable, and by whom?" | §21 — the complete configuration register, including §21.10 on what is deliberately fixed | — |

Items requiring a movement-disorder neurologist's sign-off are tagged **[CLINICAL REVIEW]**. Items with regulatory consequence are tagged **[REG]**. Claims that must be re-verified against primary sources before they drive a decision are tagged **[VERIFY]**.

---

## 2. Executive summary

### 2.1 The problem

A neurologist manages Parkinson's disease from snapshots. A patient is seen in clinic for twenty minutes every three to six months, usually in the medicated ON state, and is asked to recall how the last quarter went. What the clinician actually needs to know — when in the day the patient is OFF, how long each levodopa dose lasts, whether benefit is arriving late or failing entirely, and whether any of this tracks with meals — is precisely the information least accessible to recall.

The existing instrument for this is a paper diary, which requires the patient to record their motor state every thirty minutes across a waking day for several days. It works, and it is the accepted standard in clinical trials, but the burden is high and adherence decays.

### 2.2 The product

An Android-first application that:

1. **Runs a short, configurable test battery** at intervals through the day, capturing objective motor, speech and cognitive measures from the phone's accelerometer, gyroscope, microphone and touchscreen.
2. **Logs events** — medication doses, meals with protein content, exercise, symptoms, falls — in one or two taps.
3. **Presents an analytics view** placing test results, doses and meals on a shared time axis, with motor phases labelled using correct clinical terminology.
4. **Generates a 15-day report** for the treating neurologist, leading with data quality and adherence, then OFF-time burden, dose-response pattern and trends.

### 2.3 Design position

Five decisions distinguish this from a generic symptom tracker, each grounded in §4:

- **Within-subject, not population classification.** The diagnosis is known. Every metric is expressed against the patient's own rolling baseline, with a stated minimal detectable change.
- **Tapping and voice carry the load; gait is secondary.** Reliability evidence, not intuition, drives the weighting.
- **Food is a first-class clinical variable, not a diary nicety.** The dose-to-meal interval and meal protein band are computed fields.
- **Self-reported motor state uses the Hauser scheme, extended with partial-OFF.** Free, standard, and directly comparable to trial data — with strict OFF preserved as the comparable figure.
- **The app measures; it never advises.** Dose calibration is a later, separately-regulated product increment.
- **Facial video is treated as the highest-risk data in the product.** Hypomimia is clinically valuable and cheap to capture, but face video never leaves the device, and the module sits outside the MVP for privacy and regulatory reasons rather than evidential ones.

---

## 3. Clinical background

### 3.1 Parkinson's disease and motor fluctuation

Parkinson's disease is a progressive neurodegenerative disorder affecting approximately 8.5 million people globally [2]. Cardinal motor features are bradykinesia, rigidity, resting tremor and postural instability [14].

Levodopa remains the most effective symptomatic therapy after more than fifty years of use [24]. Its central complication is that, as the disease progresses, the duration of benefit from each dose shortens. Patients first experience **end-of-dose wearing-off**, then, later, abrupt and unpredictable shifts between ON and OFF states unrelated to dose timing — the **ON-OFF phenomenon**. Roughly 40% of patients develop motor fluctuations within five years of starting levodopa [23]. Fluctuating motor performance becomes the principal source of disability and the dominant determinant of quality of life [23].

Three factors make this hard to manage remotely:

- The pattern is highly individual. Latency to ON, duration of benefit, and the timing of dyskinesia differ per patient and change over months.
- It is time-of-day dependent. Analysis of pooled trial diary data found that 67% of patients woke in the OFF state at baseline, dropping to 13% at two hours after waking and holding at roughly 12% across subsequent half-hour intervals [20]. Morning akinesia is a distinct clinical problem from mid-afternoon wearing-off.
- Absorption is erratic. Gastrointestinal dysfunction, gastric emptying delay and dietary composition all modulate how much levodopa reaches the brain and when [24].

### 3.2 Cognitive and speech involvement

Cognitive change in PD is predominantly executive-attentional rather than amnestic. Standard batteries assess executive function, attention/working memory, language, memory and visuospatial ability, using instruments including Trail Making Test parts A and B, Digit Symbol / Symbol Digit Modalities Test, Digit Span, Letter–Number Sequencing, Stroop, and semantic and phonemic fluency [27][16][39-source]. Attention additionally fluctuates with dopaminergic state, which is a measurement nuisance and a clinical signal at the same time.

Speech is affected early — often before diagnosis — and the syndrome has a name: **hypokinetic dysarthria**. It comprises reduced loudness, monopitch and monoloudness, harsh or breathy voice quality, imprecise articulation, inappropriate pauses and inconsistent rate, all reducing intelligibility [6]. Because voice is a motor output of a system with fine temporal control requirements, it is unusually sensitive to dopaminergic state.

### 3.3 What the clinician currently lacks

| Question | Current source | Weakness |
|---|---|---|
| How many hours per day is the patient OFF? | Paper Hauser diary | High burden; used only in short bursts before visits |
| How long does each dose last? | Patient recall | Poor recall; confounded by day-to-day variability |
| Is benefit arriving late or failing? | Patient report | Delayed-ON and dose failure are frequently under-reported |
| Does diet interact with dosing? | Direct questioning | Patients report this inconsistently [22] |
| Is cognition or speech declining? | Clinic testing every 6–12 months | Too sparse to detect trend; single-session noise |

---

## 4. Evidence review

This section is the research basis for the design. Every substantive product decision in §6–§11 traces back to a finding here.

### 4.1 Smartphone digital biomarkers in PD — the landscape

Most sensors relevant to in-clinic PD assessment are already embedded in consumer smartphones, which makes at-home objective measurement possible with no additional hardware [1].

Four applications have reached technology readiness level 7–9: **mPower**, **HopkinsPD**, the **Roche PD Mobile Application**, and **Mon4t Clinic**. Each assesses five or more affected domains through self-guided sensor-based tasks; all except Mon4t also track passively [3].

- **mPower** is the most studied. It has been used by more than 10,000 people worldwide, and its home-based tasks — balance, finger tapping, gait and voice — produced digital outcome measures that correlated with disease severity [3]. Participants performed walking, voice, tapping and memory tests up to three times daily without supervision [8-source]. Around 700 features across gait, balance, voice and tapping have been extracted from the resulting dataset in subsequent analyses [1].
- **HopkinsPD** was specifically designed to detect medication response, with the stated future aim of assisting therapeutic decision-making [3].
- The **Roche PD Mobile Application** collected clinically meaningful digital biomarkers in a clinical trial [3].

**Feasibility is the constraint, not capability.** When mPower was introduced part-way into a phase 3 trial of inosine, 88 of 236 eligible participants consented (37%) and 59 completed a baseline smartphone assessment (25%) [4]. Any adherence assumption above this in an unselected patient should be treated as optimistic.

#### 4.1.1 The single most important finding for battery design

A 2025 review of commercially available digital PD tracking products reports that across multiple studies, **tapping and voice tasks consistently outperformed gait and balance tasks on both test–retest reliability and diagnostic accuracy**. The mPower cohort study found that only a minority of gait and balance features significantly differentiated PD from healthy controls, and their low intraclass correlation coefficients raised concerns about their utility for longitudinal at-home monitoring [2].

This directly determines the weighting in §7. Gait remains in the battery — it measures something the other tasks do not — but its trends are reported with wider uncertainty bands and are not used as primary evidence of change.

#### 4.1.2 A caution on published accuracy figures

Reported classification accuracies in this literature are high and should be discounted heavily for our purposes:

| Study | Reported performance | Why it does not transfer |
|---|---|---|
| Voice ML/DL models | Some exceeding 90–95% accuracy; a Transformer model at 95.89% AUC; one telemedicine approach at 99% [2] | PD-vs-control classification, often on curated corpora with controlled recording |
| Gait/postural sway random forest | 98.5% sensitivity, 97.5% specificity [15] | Small sample; supervised administration |
| Finger drawing (spiral + wave) hybrid CNN-BiGRU | 91.2% accuracy, 58 participants [14] | Small, age-matched, supervised |
| Phone accel/gyro ON vs OFF classification | 92.5% average accuracy [13] | Closest to our use case, but still supervised in-home protocol |

We are not classifying PD versus healthy — the diagnosis is known. We are detecting within-patient state change under unsupervised, uncontrolled conditions. **No accuracy figure from the classification literature should appear in our product claims.** [REG]

A separate systematic analysis of mPower data found that age, sex and comorbidities materially affect the apparent accuracy of these tasks, and that these confounds have been ignored in many previous studies [1]. Within-subject design sidesteps most of this, which is an additional argument for it.

### 4.2 Speech biomarkers

#### 4.2.1 Task protocol

The established four-task protocol is **sustained phonation, fast syllable repetition (/pa/ /ta/ /ka/), text reading, and narration**. Administered at baseline and 12-month follow-up in one study, it distinguished PD from controls on monopitch, prolonged pauses and imprecise consonants [6].

Sustained phonation is the most extensively researched task and has a specific advantage: it is comparatively insensitive to dialect and linguistic structure [18-source]. This matters directly for a multilingual Indian deployment — the sustained vowel task ports across languages essentially unchanged, while reading passages and narration require per-language design and validation.

The user's original specification included the reading passage and the narration prompt but omitted sustained phonation and diadochokinetic repetition. Those two omissions remove access to most of the acoustic feature family (§4.2.2), because perturbation measures require steady-state phonation to be meaningful.

#### 4.2.2 Feature families and expected direction of change

Voice deviations are identified by analysing acoustic properties of sustained phonation or continuous speech. The most used and validated features derive from the fundamental frequency (F0) of the signal, plus perturbation and noise measures [8].

Objective acoustic correlates of hypokinetic dysarthria include: reduced range and variation in voice intensity and F0; shorter maximum phonation time; lower harmonics-to-noise ratio (HNR) and cepstral peak prominence (CPP); restricted vowel space area (VSA) and lower vowel articulation index (VAI); longer voice onset time; increased jitter and shimmer; slower and irregular diadochokinetic rate; and prolonged pause intervals [6].

Additional noise measures reported in PD include noise-to-harmonics ratio, glottal-to-noise excitation and voice turbulence index, reflecting incomplete vocal fold closure and bowing during phonation [7]. CPP has been demonstrated to be a good quality measure for characterising PD populations [7]. Note that literature reports some controversy over the usefulness of jitter and shimmer specifically [7] — they are retained but not treated as primary.

Definitions used in this product:

- **Jitter** — cycle-to-cycle variation in frequency, computed as the mean absolute difference between consecutive periods divided by the mean period, expressed as a percentage; reflects short-term pitch instability [9].
- **Shimmer** — cycle-to-cycle variation in amplitude, computed as the mean absolute difference between consecutive peak amplitudes divided by the mean amplitude, as a percentage [9].
- **HNR** — ratio of periodic to aperiodic components in dB; lower values indicate more noise [9].
- **CPP / CPPS** — prominence of the cepstral peak corresponding to F0, reflecting the clarity of harmonic structure; correlates with perceptual severity of voice disorder [9]. CPPS captures the signal without depending on recording technique, frequency or vocal intensity, which makes it unusually robust for at-home use [12-source]. It is a component of the Acoustic Voice Quality Index alongside HNR, shimmer, and long-term average spectrum tilt and slope [source: AVQI].
- **VAI** — computed as (F1a + F2i) / (F2a + F1i + F1u + F2u); smaller values indicate reduced articulatory working space. **VSA** is the area of the vowel triangle [9].

An exploratory study correlating voice metrics with UPDRS-III used HNR, jitter, shimmer and CPPS as independent variables against motor sub-scores, illustrating the intended analysis shape for our within-subject case [8]. [VERIFY] — that study had 13 subjects; treat as hypothesis-generating only.

#### 4.2.3 Practical constraint

Absolute intensity measures are highly sensitive to system calibration and their reliability is limited [7]. Since we cannot calibrate a consumer phone microphone to absolute SPL, **loudness must be treated as a relative within-session measure**, and intensity variability (a ratio) is preferred over mean intensity (an absolute).

### 4.3 Motor assessment via phone sensors

#### 4.3.1 Gait

Smartphone accelerometer and gyroscope data support calculation of gait characteristics conventionally used in locomotion physiology, including step duration and cadence [12-src]. A validated smartphone application, SmartMOVE, computed successive step times and step lengths from the built-in tri-axial accelerometer and gyroscope, validated against heel-mounted footswitch sensors for step times and an instrumented pressure mat for step lengths [11]. Increased gait variability has a well-established connection to fall likelihood in PD [11].

Signal processing parameters from a 20-step smartphone walking test study, adopted as our starting configuration: signals interpolated to **100 Hz** (phone sensors sample asynchronously), then smoothed with a **fourth-order low-pass Butterworth filter with a 20 Hz cut-off**, justified on the basis that meaningful human movement occurs below 20 Hz [10].

The **Timed Up-and-Go** decomposes into five phases: sit-to-stand, walk forward, 180° turn, walk back, and stand-to-sit [12-src]. Smartphone IMU-based instrumented TUG has demonstrated sufficient reliability to recognise these phases, shows good agreement with 3D motion capture, and is superior to stopwatch measurement [12-src].

Most relevant to this product: phone accelerometers and gyroscopes have been used to **distinguish ON from OFF periods in the home environment**, with a best-performing classifier averaging 92.5% accuracy [13]. That same work notes that multi-sensor body-worn arrays achieve higher accuracy but that the additional burden is not justified by the gain — an argument for the phone-only v1.

#### 4.3.2 Tapping, drawing and tremor

Finger tapping is among the two best-performing task families [2]. Repetitive finger tapping analysis has been applied to differential diagnosis between PD and atypical parkinsonism, using features including RMS angular velocity and angular acceleration of the index finger [source: Heliyon]. Touchscreen typing dynamics have been explored as a passive motor impairment estimate harvested in the wild [source].

Finger drawing of spiral and wave templates on a smartphone screen, with touch coordinates, instantaneous movement speed and timestamps recorded at **60 Hz**, achieved 87.9% accuracy for spirals alone, 87.2% for waves, and 91.2% combined in a 58-participant study [14]. The spiral task requires sustained velocity control and revealed motor instability in early PD [14]. Spiral drawing on a tablet has separately been investigated as a quantitative PD biomarker [source: Sci Rep tapping clustering].

Gait clustering work using mobile-device data found that the most severe cluster showed reduced amplitude in the early stride phase, consistent with bradykinesia and diminished ground clearance [source: Sci Rep gait clustering] — a useful example of a feature with a mechanistic interpretation rather than a black-box score.

#### 4.3.3 Assessment of the user's proposed "pick and place" task

The original specification proposed lifting and replacing the phone on a periodic auditory cue. No validated equivalent was found in the reviewed literature. It is retained as an **exploratory [E3]** task on the following reasoning: it is a cued, repetitive, goal-directed upper-limb movement, so it should expose movement initiation latency, movement time, peak velocity, smoothness and — importantly — the **sequence effect**, the progressive decrement in amplitude and speed across repetitions that is characteristic of PD bradykinesia. Its confounds are severe (surface height, seating, hand used, visual attention), and it must be validated against finger tapping before being relied upon. **[CLINICAL REVIEW]**

### 4.4 Cognitive assessment

Standard PD cognitive batteries assess five domains, with at least two tests per domain: executive function (phonemic and lexical fluency, Trail Making B), attention/working memory (Digit Symbol, Letter–Number Sequencing), language (naming, similarities), memory (word list learning, recall and recognition), and visuospatial ability [source: NCT05806866 protocol]. Broader batteries add Judgment of Line Orientation, Clock Drawing, Stroop and Digit Span [source: NCT03285347; PMC11233456].

Two findings shape our selection:

- **SDMT for tracking.** An analysis of assessment tools for cognitive performance in PD found SDMT more suitable not only for initial cognitive screening but also for tracking cognitive change over the course of the disease. Mean change from baseline to five-year follow-up was 2.1 in one prior study and 2.5 in theirs [18]. SDMT is a digit-substitution test requiring rapid symbol-to-number pairing against a key, assessing attention and processing speed while engaging visuospatial, memory and executive components [18].
- **Trail Making B for progression risk.** In the largest study to date, involving 754 longitudinally assessed REM sleep behaviour disorder patients, reduced attention and executive function — particularly Trail Making Test Part B — were the strongest indicators of future conversion to Dementia with Lewy Bodies. A proposed short online battery accordingly retained Trail Making, Switching Stroop and Target Detection [17]. That battery showed high discriminability for RBD, early-stage PD and age-related change [17].

The Parkinson's Disease Composite of Executive Functioning (PaCEF) was constructed from Trail Making, Digit Symbol, Letter–Number Sequencing, semantic fluency and phonemic fluency, and compared against MoCA and individual tests for predicting cognitive progression [16] — a useful template for a composite score, though we cannot reproduce the licensed component instruments.

**Licensing constraint.** MoCA, MDS-UPDRS, PDQ-39 and most neuropsychological instruments named above are copyrighted and require licensing and, in several cases, rater training. The product implements unlicensed analogues that map to these constructs and does not reproduce the instruments. **[REG]**

### 4.5 Motor state self-report — the Hauser diary

The most widely used paper diary for tracking motor symptoms was developed by Hauser and colleagues [46-src]. It asks patients to rate mobility for each 30-minute period and record the state that predominated in one of five categories: **OFF; ON without dyskinesia; ON with non-troublesome dyskinesia; ON with troublesome dyskinesia; asleep** [19].

Operational details adopted directly into our design:

- Each mark represents the **predominant** status for that 30-minute interval, not the entire interval [source: NCT02453386].
- A common validity rule: a 24-hour diary is invalid if more than four 30-minute entries (2 hours) are missing [19].
- The diary day conventionally runs 06:00 to 05:30 the following day [source: NCT04986982].
- Patients are **trained to concordance against a clinician** before their data is used. In trial settings this is a formal gate [19].

Reliability: in a study of 26 non-demented fluctuating patients trained on the four-category CAPSIT-PD diary, overall patient–clinician agreement was good (κ = 0.62; weighted κ = 0.84). Agreement was good for "off" and "on with dyskinesias" (κ ≥ 0.72) but only moderate for "partial off" and "on" (κ = 0.49) [21].

**Design consequence [DECISION D3].** The two states patients report reliably are OFF and ON-with-dyskinesia. Partial-OFF is **included** as a sixth self-report category, following the CAPSIT-PD four-category tradition, but its moderate reliability is handled explicitly rather than ignored:

- Analytics compute **two OFF totals in parallel**: *strict OFF* (the Hauser category alone) and *extended OFF* (OFF + partial-OFF).
- The clinician report leads with **strict OFF**, because that is the reliable figure and the one comparable to published trial data. Extended OFF appears as a secondary line.
- Onboarding concordance training must cover partial-OFF explicitly, since it is the category patients distinguish least well.
- Per-patient agreement between self-report and sensor inference is tracked over time as a κ statistic (§9.2); if this patient's partial-OFF agreement stays low, the report annotates it.

Self-report and sensor inference are kept as separate, explicitly compared tracks — never merged into a single displayed state.

Prevalence analysis using this diary structure demonstrates what our analytics should produce: prevalence of troublesome dyskinesia and OFF assessed by 30-minute intervals, mean number and duration of episodes, and counts of transitions between motor states [20].

### 4.6 Food, medication and the levodopa–protein interaction

This is the clinical rationale for treating food logging as more than a diary feature.

**Mechanism.** Modulation of levodopa transport across the blood–brain barrier by large neutral amino acids is well documented [22]. Protein-rich diets and elevated plasma LNAA concentrations impair levodopa's therapeutic effect by reducing its absorption and influx into the brain [23]. Dietary proteins, converted to amino acids after digestion, are implicated as major factors inhibiting levodopa absorption [24]. The reduction of levodopa response by amino acids and dietary protein was first noted by Cotzias and colleagues [22].

**Clinical presentation.** Protein interaction with levodopa is considered present when meals higher in protein-containing food groups — predominantly meat, eggs and dairy — are followed by any of: longer time to levodopa effectiveness; reduced benefit or duration of benefit; dose failures; or earlier wearing-off from a previously effective dose [22]. These four signatures are exactly what our analytics must detect, and they map cleanly onto measurable quantities.

**Prevalence — important for calibrating claims.** In a review of clinical records from 1,037 PD patients, **5.9% of patients on levodopa, and 12.4% of those with motor fluctuations on levodopa, correlated their fluctuations with the relative timing of levodopa and protein intake**. Those patients were younger at disease onset, had worse motor fluctuations, and had a higher incidence of family members with PD. Early wearing-off and decreased dose efficacy were the most commonly associated presentations [22].

**Why the app must not advise.** Protein-restricted diets — low-protein and protein redistribution diets — can improve levodopa efficacy in patients with motor fluctuations, but may also contribute to dyskinesia, weight loss and malnutrition including protein and calcium insufficiency [23]. In the 1,037-patient series, **60% of patients who modified their diets lost weight** [22]. There is no consensus on standard definitions of these diets or on appropriate treatment algorithms for their use [24]. Pharmacokinetics and pharmacodynamics of levodopa and amino acids are highly variable between individuals [22].

Patients also report protein effects inconsistently [22], which is the argument for capturing the data systematically rather than relying on clinical questioning.

**Design consequence.** The app captures meal timing, protein band and the derived signed dose-to-meal interval; computes the four interaction signatures; surfaces them as a pattern for clinician review; and never issues dietary guidance. **[REG]**

**Additional interactions to capture:** iron and calcium supplements (chelation); high-fat meals (delayed gastric emptying, delayed ON); constipation and gastroparesis (erratic absorption) [24]; dopamine-antagonist medications including antipsychotics and antiemetics such as metoclopramide and prochlorperazine.

### 4.7 Facial expression — hypomimia and video analysis

#### 4.7.1 Clinical construct

**Facial bradykinesia**, clinically termed **hypomimia** or "masked facies", is the reduction and slowing of facial movements affecting both the upper and lower face [28]. It is defined as loss of spontaneous facial movements and emotional facial expressions, decreased amplitude of deliberately posed expressions, reduced blink frequency, and jaw bradykinesia [29].

Two facts make it a high-value target for this product:

- **Prevalence.** It has been estimated that up to **92% of PD patients develop hypomimia over the course of the disease, making it the most common orofacial manifestation**, ahead of speech impairment, dysphagia and drooling [29].
- **Earliness.** It is a prevalent symptom of early-stage PD [30], and in a de-novo, drug-naïve cohort the prevalence was already 57% [29].

Hypomimia has documented social consequences and affects the wellbeing of both patients and care partners [30-refs].

#### 4.7.2 What automated video analysis measures

A fully automatic video-based hypomimia tool was built from video samples of **spontaneous speech** in 91 de-novo drug-naïve PD participants and 75 age- and sex-matched controls, using **twelve facial markers** covering forehead, nose root, eyebrows, eyes, lateral canthal areas, cheeks, mouth and jaw. It discriminated PD from controls with an AUC of 0.87. Hypomimia was mainly associated with dysfunction of mouth and jaw movements and decreased variability in forehead and nose-root wrinkles (p < 0.001). The strongest correlation was between reduction of lower-lip movement and nigro-putaminal dopaminergic loss (r = 0.32, p = 0.002), and with limb bradykinesia/rigidity scores (r = −0.37, p < 0.001) [29].

The critical design implication: **the video was of spontaneous speech.** Our free monologue task (§7.2) already produces exactly this material. The facial module therefore costs the patient no additional session time — it is a second sensor on an existing task.

The Facial Action Coding System (FACS) has been used to quantify PD-versus-control differences in facial expression, both with trained human coders and with automatic AU detection software, notably **OpenFace 2.0** [31]. Recent work treats PD facial impairment explicitly as a **dynamic** phenomenon involving changes in movement amplitude, timing, variability and expressivity over time, motivating temporal analysis over static facial configuration [32] — which aligns with the user's framing of *AU intensity variance* rather than AU presence.

#### 4.7.3 Sensitivity to medication state

A CNN trained on images from videos of 107 self-identified people with PD plus 1,595 control videos was applied to clinical interviews of **35 PD patients in their ON and OFF drug motor states**. It reached a test-set AUC of 0.71 on 54 subjects for detecting PD hypomimia, against 0.75 for trained neurologists using the MDS-UPDRS-III facial expression item [33]. Prior work had been constrained to laboratory tasks with evoked or posed expressions, limiting applicability to spontaneous natural expressivity [33].

This is the only evidence found that facial analysis tracks drug state, and its performance is modest. Facial expressivity is therefore included as an **exploratory [E3]** ON/OFF indicator, not a primary one.

#### 4.7.4 The severity-gradient problem

Work correlating facial action units with hypomimia and clinical scores reports error rates stratified by the MDS-UPDRS facial expression item score, at a 0.5 classification threshold: for severe hypomimia (score 3) the error rate was **0%**; for score 2, **20%**; for score 1 — minimal masking, indicated only by decreased eyelid blink frequency — **25%**; and for score 0, **33%** [34].

**This is the wrong sensitivity profile for our use case.** The method performs well where a clinician would already see the problem, and poorly at the mild end where an objective measure would add most value. Two consequences: facial metrics are not used to detect early change, and the within-patient design must be validated specifically at the mild end of this patient's range before facial trends are reported.

#### 4.7.5 Confounds — the reason this needs clinical framing

Reduced facial expressivity is **not specific to motor state**. The same observable is produced by:

- **Depression**, which is common in PD
- **Apathy** and affective flattening, which are distinct from depression and also common in PD
- **Fatigue** and time of day
- **Cognitive load** during a demanding speech task
- **Cultural display rules** — expressivity norms vary, and models trained predominantly on Western face datasets carry known demographic bias, a direct concern for Indian deployment **[CLINICAL REVIEW]**
- **Recording conditions** — lighting, camera angle and distance, glasses, facial hair, head covering

The product therefore reports facial expressivity as a measurement with named alternative explanations, never as an inference about mood or motor state. **A decline in facial expressivity must never be presented as evidence of depression.** [REG]

**Licensing note:** MDS-UPDRS item 3.2 (facial expression) instructs the rater to consider eye-blink frequency, masked facies or loss of facial expression, and spontaneous smiling [31]. The item is licensed and is not reproduced; it is named only as the construct our unlicensed metrics map to.

### 4.8 Regulatory landscape — India

**CDSCO medical device software framework.** Medical device and IVD device software as defined by CDSCO is any software intended for a medical purpose, including software as a medical device (SaMD), software in a medical device (SiMD), AI-enabled medical software, and some mobile apps [25a]. A draft guidance was issued 21 October 2025 and finalised subsequently [25b][25c].

Key provisions:

- **Classification.** Medical device software is subject to the four-tier risk-based classification of the Medical Device Rules 2017: Class A (lowest) through Class D (highest) [25a]. Class A and B are licensed by state licensing authorities; Class C and D fall to CDSCO's Central Licensing Authority [25b].
- **Intended use is decisive.** Intended-use statements should clearly cover the software's medical purpose, targeted disease or condition, target patient populations, workflows and platforms [25a].
- **The exclusion, and its trap.** Software intended solely for general wellness, fitness, education or training without a medical purpose falls outside the Medical Device Rules, as does software limited to data transfer, storage, archival, formatting or communication. Critically, **the exclusion is function-specific rather than product-specific** — where a product carries additional functions permitting use for a medical purpose, the position changes [25c].
- **AI/ML.** The guidance establishes an **Algorithm Change Protocol** for AI/ML-based tools, allowing iterative updates without constant re-licensing [25d].

**[VERIFY]** Confirm the current published guidance text and circular reference before any filing decision. This area moved substantially through 2025–2026.

**Data protection.** The Digital Personal Data Protection Act 2023 and its Rules govern the processing of personal data, with consent notice, consent manager, data principal rights and breach notification obligations. Commentary notes that the DPDP Rules, CDSCO SaMD guidance and NHCX launch collectively reduce regulatory uncertainty in Indian digital health [25e].

---

## 5. Scope, users and modes

### 5.1 In scope for v1

Single-patient deployment with one caregiver and one treating clinician. Android 10+, mid-range hardware. English at launch with a localisation architecture. Offline-first with sync.

### 5.2 Out of scope for v1

Multi-tenant clinical platform. Wearable integration. Medication dose calibration or titration support. Any clinical decision support. iOS (planned v1.1). Indian-language speech tasks (architecture only; content in v2).

### 5.3 Personas

| Persona | Description | Primary needs | Failure modes to design against |
|---|---|---|---|
| **Patient** — 60–80, 5–12 years post-diagnosis, fluctuating | Runs the battery on reminder; logs events | Speed, clarity, completability while OFF | Small targets, timed pressure, multi-step navigation, long instructions, fine drag gestures |
| **Caregiver** — spouse or adult child | Logs on the patient's behalf; supervises risky tests; annotates | Distinct identity, quick entry, ability to correct | Silent overwriting of patient-entered data; provenance loss |
| **Clinician** — neurologist, 10–15 min consultation | Consumes the 15-day report | Answer in the first 30 seconds; data-quality context | Being shown a trend without an n; anything resembling an algorithmic recommendation |

### 5.4 Modes

- **Periodic mode** — reminder-triggered test battery execution.
- **Event mode** — always-available, one-tap logging of medication, food, exercise, symptom, fall, note.
- **Review mode** — patient/caregiver-facing analytics.
- **Report mode** — clinician export.

---

## 6. Functional requirements

### 6.1 Patient profile — FR-100

| ID | Requirement |
|---|---|
| FR-101 | Capture name, age/DOB, sex, handedness, most-affected side |
| FR-102 | Capture date of diagnosis, date of symptom onset, years on levodopa |
| FR-103 | Capture Hoehn & Yahr stage if known; device therapy (DBS, pump) |
| FR-104 | Capture comorbidities affecting testing: hearing, vision, dysphagia, orthopaedic limits, prior falls, cognitive concerns |
| FR-105 | Capture baseline routine: usual wake time, sleep time, meal times |
| FR-106 | Maintain a medication list: drug, class, strength, formulation (IR/CR/dispersible), schedule, PRN flag |
| FR-107 | Medication classes supported: levodopa preparations, dopamine agonists, MAO-B inhibitors, COMT inhibitors, amantadine, anticholinergics, plus non-PD medications flagged for interpretation (antipsychotics, antiemetics, iron, calcium, sedatives) |

### 6.2 Event logging — FR-200

| ID | Requirement |
|---|---|
| FR-201 | Log medication event: drug, dose, timestamp, status (taken / skipped / delayed), PD vs non-PD category. "Take as prescribed" one-tap confirm for scheduled doses |
| FR-202 | Log food event: meal type (breakfast / lunch / dinner / snack / beverage), timestamp, protein band (none / low / moderate / high) |
| FR-203 | Protein picker must be Indian-diet aware: dal, rajma, chana, paneer, curd, milk, eggs, chicken, fish, mutton, soya, protein supplements, versus predominantly carbohydrate meals |
| FR-204 | Flag per meal: caffeine, alcohol, high fat, iron supplement, calcium supplement |
| FR-205 | Log exercise: type, start, end, perceived exertion |
| FR-206 | Log motor state self-report for a 30-minute bin using six categories: asleep; OFF; **partial-OFF**; ON without dyskinesia; ON with non-troublesome dyskinesia; ON with troublesome dyskinesia (§4.5) |
| FR-207 | Log fall event and freezing-of-gait episode as distinct types |
| FR-208 | Log free-text note |
| FR-209 | All events back-datable and editable, with a full audit trail preserving the original value, editor identity and timestamp |
| FR-210 | All events loggable fully offline |
| FR-211 | Every event records provenance: patient-entered or caregiver-entered |

### 6.3 Test battery — FR-300

| ID | Requirement |
|---|---|
| FR-301 | Per-patient configuration of which tests are enabled, their order, and their cadence (§21.3, P-01 to P-04) |
| FR-302 | Three-tier structure: **frequent probe** (< 45 s), **periodic battery** (< 3 min), **weekly assessment** (< 8 min) |
| FR-303 | **Default cadence 30 minutes**, configurable: 30 min / 1 h / 2 h / 4 h / fixed clock times / relative to scheduled medication doses **[DECISION D1]** |
| FR-303a | Test session bins align to the same 30-minute boundaries as the Hauser self-report bins, so each session maps 1:1 to a diary interval |
| FR-303b | The frequent probe must be completable within its bin with time to spare; at the 30-minute default the probe budget is hard-capped at 45 s |
| FR-303c | Reading passage is drawn at random from a matched-property pool on each administration; no passage repeats within a configurable cooldown window **[DECISION D2]** |
| FR-303d | Passage identity is recorded with every speech session; passage-sensitive features are normalised per passage (§7.2) |
| FR-304 | Quiet hours and snooze; reminders suppressed during logged sleep |
| FR-305 | Every session records: timestamp; time since last dose of each PD medication; time since last meal and that meal's protein band; concurrent self-reported motor state; device orientation and placement; passage identity (speech); facial capture mode (if enabled); data-quality verdict |
| FR-306 | Sessions abortable at any point without data loss for completed tests |
| FR-307 | Safety gating for gait and balance tests: environment pre-check, caregiver-supervision flag, seated alternative offered when fall risk is elevated |
| FR-308 | Cognitive tasks must draw from parallel item banks to control practice effects |
| FR-309 | *v1.1.* Front-camera capture during the free monologue and DDK tasks, subject to separate consent, with live preview and persistent recording indicator |
| FR-310 | *v1.1.* Raw video must be processed and discarded on-device; only derived numeric features persist (§14.3a) |
| FR-311 | *v1.1.* Sessions in which more than one face is detected are discarded |

### 6.4 Analytics — FR-400

| ID | Requirement |
|---|---|
| FR-401 | Day view: motor, speech and cognitive results, medication doses, meals, exercise, sleep and self-reported motor state on one shared time axis |
| FR-402 | Motor phases labelled with correct clinical terminology (§18 glossary) |
| FR-403 | Sensor-inferred state and patient-reported state must be visually distinct and never merged |
| FR-404 | Multi-day raster/heatmap of motor state by time of day |
| FR-405 | Dose-response curves: time-locked average of each motor metric relative to dose administration |
| FR-406 | Every displayed summary carries an n and a data-completeness percentage |
| FR-407 | Trends displayed with minimal-detectable-change bands |

### 6.5 Clinician report — FR-500

| ID | Requirement |
|---|---|
| FR-501 | Configurable period, default 15 days |
| FR-502 | Page 1 answers: is the patient fluctuating, when, how much, and does it track dosing or meals — with data-quality context |
| FR-503 | Mandatory contents per §11 |
| FR-504 | Mandatory limitations panel |
| FR-505 | Must NOT contain: diagnosis, clinical severity scale score, medication recommendation, or any algorithmic suggestion framed as clinical advice **[REG]** |
| FR-506 | Separate patient/caregiver view with different framing (§11.3) |

### 6.6 Deferred — FR-900

| ID | Requirement |
|---|---|
| FR-901 | *Deferred.* Medication timing and dose calibration decision support. Separate regulated product increment. v1 schema must capture sufficient data that this is possible later without re-collection |

---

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

## 8. Biomarker catalogue

### 8.1 Speech features

| Family | Feature | Source task | Direction in PD | Tier |
|---|---|---|---|---|
| **Acoustic** | Mean F0 | Sustained vowel, reading | Variable; often raised in men | E2 [7] |
| | Jitter (local, RAP, PPQ) | Sustained vowel | Increased | E2 [6][7] |
| | Shimmer (local, APQ) | Sustained vowel | Increased | E2 [6][7] |
| | Harmonics-to-noise ratio | Sustained vowel | Reduced | E1 [6][8] |
| | Cepstral peak prominence, smoothed | Sustained vowel + connected speech | Reduced | E1 [6][7][8] |
| | Noise-to-harmonics, GNE, VTI | Sustained vowel | Increased noise | E2 [7] |
| | Maximum phonation time | Sustained vowel | Shortened | E1 [6] |
| | Vowel space area; vowel articulation index | Reading, monologue | Reduced | E2 [6][9] |
| | Voice onset time | Reading | Prolonged | E2 [6] |
| | MFCCs, spectral moments | All | ML inputs | E2 [11-src] |
| **Prosodic** | F0 SD / range (monopitch) | Reading, monologue | Reduced | E1 [6] |
| | Intensity SD / range (monoloudness) | Reading, monologue | Reduced | E1 [6] |
| | Speech rate; articulation rate | Reading, monologue | Variable; festination in some | E2 [6] |
| | Rate variability; melodic contour; stress contrast | Reading | Flattened | E2 [6] |
| **Temporal** | Pause frequency; mean pause duration; total pause time | Reading, monologue | Increased | E1 [6] |
| | Pause-to-speech ratio | Reading, monologue | Increased | E2 |
| | Response latency to prompt | Monologue, fluency | Increased | E2 |
| | Phonation time per word; voiced/unvoiced ratio | Reading | Reduced phonation | E2 |
| | DDK rate; DDK regularity; syllable duration variability | /pa-ta-ka/ | Reduced rate, increased irregularity | E1 [6] |
| **Linguistic** | Type-token ratio; lexical diversity | Monologue | Reduced with cognitive decline | E2 |
| | Idea density; propositional content | Monologue | Reduced | E2 |
| | Syntactic complexity; mean length of utterance | Monologue | Reduced | E2 |
| | Filled pauses, repetitions, word-finding pauses | Monologue | Increased | E2 |
| | Fluency counts, clustering, switching | Fluency task | Reduced, especially switching | E1 [16] |

**Linguistic features depend on transcription.** ASR degrades on dysarthric, Indian-accented English. The pipeline must compute and report its own transcription confidence and **suppress linguistic features below threshold** rather than reporting them silently degraded.

**Absolute intensity is not usable** without calibration [7]. Report intensity variability (a ratio), not mean intensity.

### 8.2 Motor features — required specification per feature

Each implemented feature must document: exact computation; sensor and sampling rate; units; expected direction in PD; expected direction in OFF vs ON; known confounds; expected test-retest reliability; and session-invalidation criteria. **Any feature that cannot be specified this way is dropped.**

Confounds to document per test: footwear; walking surface; phone placement drift; ambient distraction; comorbid orthopaedic problems; fatigue; learning effects; and observation effect — patients perform better when they know they are being measured.

### 8.3 Facial features

| Group | Feature | Source task | Direction in PD | Tier |
|---|---|---|---|---|
| **Expressivity dynamics** | Variance of AU intensity over the utterance, per AU | Monologue | Reduced | E2 [32][34] |
| | Mean and peak AU intensity, per AU | Monologue, posed | Reduced | E2 |
| | Number of distinct expression events per minute | Monologue | Reduced | E2 |
| | Cross-AU co-activation entropy (expressive repertoire) | Monologue | Reduced | E3 |
| **Lower face** | Mouth movement amplitude | Monologue, DDK | Reduced | E1 [29] |
| | Jaw excursion amplitude and rate | DDK, monologue | Reduced | E1 [29] |
| | Lower-lip movement amplitude | Monologue | Reduced — strongest correlate of nigro-putaminal dopaminergic loss [29] | E1 |
| | Lip aperture range and cycle variability | DDK | Reduced range, increased variability | E3 |
| **Upper face** | Forehead wrinkle variability | Monologue | Reduced [29] | E1 |
| | Nose-root wrinkle variability | Monologue | Reduced [29] | E1 |
| | Eyebrow displacement range | Monologue, posed | Reduced | E2 |
| | Spontaneous blink rate | Monologue | Reduced — earliest detectable sign [34] | E2 |
| | Inter-blink interval variability | Monologue | Altered | E3 |
| **Posed expression kinematics** | Onset latency; time to peak; hold decay | Posed sequence | Prolonged latency, reduced peak, faster decay | E2 |
| | Left–right symmetry index | Posed sequence | Asymmetry consistent with most-affected side | E3 |

**Sensitivity caveat carried into the report:** per §4.7.4, these measures separate severe hypomimia reliably and mild hypomimia poorly. They are not used for early detection.

### 8.4 Feature-extraction toolchain

#### 8.4.1 Selection

| Tool | Role in this product | Deployment | Verdict |
|---|---|---|---|
| **openSMILE** | Primary standardised acoustic feature set | C++ core, Python wrapper | **Adopt as primary.** eGeMAPSv02 is an 88-feature expert set widely treated as the community standard [35][38]; ComParE 2016 exceeds 6,000 features [35][37]. A 2025 review of open-source speech packages recommends openSMILE for traditional acoustic feature extraction on grounds of ease of use and coverage [36] |
| **Praat via Parselmouth** | Reference implementation for perturbation and voice-quality measures | Python | **Adopt as reference.** Praat is the gold standard for jitter, shimmer, HNR and F0; Parselmouth exposes it in Python, though the wrapper is acknowledged to be difficult to work with because of Praat's complexity [36] |
| **torchaudio** | Loading, resampling, spectrogram/MFCC computation, augmentation | Python/GPU | Adopt for the ML pipeline; noted as an honourable mention for feature extraction [36] |
| **Hugging Face Transformers** (Wav2Vec 2.0, HuBERT, Whisper) | ASR for linguistic features; embeddings | Server | Adopt Whisper-class models for transcription. Embeddings recommended **only where explainability is not required** [36] — which excludes them from anything appearing in the clinician report |
| **Essentia** | Fast C++ pitch, envelope and frequency algorithms | C++/Python | Consider for on-device where openSMILE does not cover a need |
| **pyAudioAnalysis** | MFCCs, spectrograms, chroma, segmentation, diarization | Python | Optional — segmentation and diarization utility, not a primary feature source |
| **audioFlux** | Time-frequency transforms for neural pipelines | C/Python | Optional, research pipeline only |
| **senselab** | Unified wrapper generating features from openSMILE, Parselmouth and torchaudio in one command [36] | Python | **Do not build on in v1.** Under active development with acknowledged risk of breaking changes, and no macOS x86-64 support [36]. Revisit once stable |
| **myprosody** | Proposed for pitch, intensity and rhythm | Python | **[VERIFY] Do not adopt without checking maintenance status.** It is a thin wrapper over Praat scripts; Parselmouth gives the same measures with better maintenance and direct access to Praat's algorithms |
| **librosa** | — | Python | Not recommended here; better suited to music than speech [36] |
| **OpenFace 2.0** | Facial action unit detection | C++ | Reference implementation for AU extraction in published PD work [31]. **[REG] Verify licence terms before adoption.** §13.1.2 recommends MediaPipe Face Landmarker instead — permissively licensed, on-device, and avoids this risk |

**Every tool above is vendored and built per §13.2, and none is adopted before its licence is individually determined against the actual distribution target (§13.2.2). Praat/Parselmouth in particular must not be assumed linkable into a shipped closed-source binary.**

#### 8.4.2 Two constraints that override tool preference

**(a) Cross-tool feature values do not agree, and this is a longitudinal-integrity threat.**

Documented example: openSMILE's HNR computation in dB does not match Praat's or SpeechBrain's [39]. A metric that changes because the extraction library changed, not because the patient changed, corrupts the trend — which is the entire product.

Requirements:
- **Pin exactly one tool per feature.** No feature is computed by two tools and merged.
- Record the tool and version in the `DerivedFeature` row alongside the algorithm version (§10.2).
- Any tool change triggers backfill recomputation of the affected feature across the full history, or an explicit trend discontinuity marker in the report.
- Maintain a cross-tool agreement test in CI for any feature where a second implementation exists.

**(b) Most of this toolchain is server-side Python, which conflicts with §14.3's on-device default.**

This is the central architectural tension introduced by the library selection. The privacy design says raw audio and video default to non-retention with features extracted on-device; the recommended libraries are Python and, for the transformer models, computationally server-bound.

Resolution — a two-tier split, decided per feature, not per tool:

| Tier | Runs | Contents | Data leaving device |
|---|---|---|---|
| **On-device (default)** | Native — openSMILE C++ core, Essentia, on-device landmark/AU extraction | eGeMAPS-equivalent acoustic set; F0, intensity, pause and DDK timing; facial AU intensity time-series | **Derived features only.** No raw audio, no video, no landmarks-as-images |
| **Server (opt-in, separately consented)** | Python — Parselmouth reference measures, torchaudio, Whisper ASR | Linguistic features requiring transcription; reference-grade perturbation measures; research recomputation | Raw audio, under explicit revocable consent, with a stated retention period |

**Video never leaves the device in any tier.** Face video is materially more identifiable than voice, and no linguistic-feature equivalent justifies uploading it.

Feature-set implication: if a patient declines the server tier, the linguistic feature family (§8.1) is unavailable. That must degrade gracefully and be visible in the clinician report's completeness figures, not silently produce blank fields.

---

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

## 10. Data model

### 10.1 Core entities

`Patient` · `Caregiver` · `Clinician` · `MedicationRegimen` · `MedicationEvent` · `FoodEvent` · `ExerciseEvent` · `SleepEvent` · `SymptomReport` · `MotorStateReport` · `TestSession` · `TestTrial` · `RawSignalArtifact` · `DerivedFeature` · `BaselineWindow` · `Report` · `ConsentRecord` · `AuditEntry`

### 10.2 Cross-cutting requirements

**Time integrity is a first-class requirement.** Every clinical inference in this product depends on accurate *relative* timing between dose, meal and test. The model must handle: device time versus server time; timezone and DST; clock drift; and back-dated entries distinguished from real-time entries.

**Feature versioning.** Every `DerivedFeature` row carries the algorithm version, **the algorithm-configuration bundle version (§21.1, CFG-2)**, **and the identity and version of the third-party library that produced it** (§13.2.5, DEP-5), so neither an algorithm change nor a dependency bump can silently break a longitudinal trend. The library version must be recoverable from the corresponding build artifact months later, during a report review. Recomputation and backfill strategy must be defined before first patient data is collected.

**Provenance.** Every record carries: who entered it, on which device, when, and whether it is an original or an edit.

**Baseline definition.** How the per-patient reference distribution is established, over what window, how it updates, and how MDC is computed per metric.

**Raw artifact lifecycle.** What is retained, where, encrypted how, for how long, and how deletion propagates.

**Export.** Clinician PDF; CSV/Parquet for research. FHIR resources deferred — the integration value does not justify the modelling cost at single-patient scale.

---

## 11. Clinician report specification

### 11.1 Constraint

A neurologist has minutes. **Page 1 must answer: is this patient fluctuating, when, how much, and does the pattern relate to dosing or meals — with enough data-quality context to know how far to trust it.**

### 11.2 Contents

**Page 1 — Findings**
1. Adherence and data quality: sessions completed vs scheduled; diary-day validity; days with sufficient data
2. Total and mean daily OFF time
3. Wake-up OFF frequency
4. Time-to-ON and ON duration by dose slot
5. Wearing-off pattern
6. Dyskinesia burden (troublesome vs non-troublesome)
7. Number of state transitions per day

**Appendices**
8. Trend in each motor, speech and cognitive metric with MDC bands
9. Dose-to-meal interval distribution; protein-interaction signature summary
10. Exercise summary
11. Falls and freezing episodes
12. Patient and caregiver free-text notes
13. Glossary of terminology
14. **Mandatory limitations panel**

Every summary figure carries an n and a completeness percentage.

### 11.3 Patient/caregiver view **[DECISION D6 — data is visible to the patient]**

The patient sees their own data, including cognitive and speech trends. This reverses the withholding default proposed in the previous draft.

Three design obligations follow, none of which cost anything and all of which improve the view on its own terms:

| Obligation | Specification |
|---|---|
| **Never show a point without its noise band** | Every trend renders with its MDC band. A patient watching an hourly cognitive score will otherwise read normal session-to-session variance as decline, which is both distressing and factually wrong |
| **No unsolicited decline alerts** | The patient opens the view when they choose. The app does not push a notification about a downward trend. Adherence reminders are fine; "your score dropped" is not |
| **Explain variability up front** | A persistent, plain-language note that scores move with time of day, medication timing, sleep and fatigue, and that single sessions mean little. This is true, and it is the honest frame |

Framing remains supportive and oriented toward what the patient can act on — adherence, timing patterns, exercise — rather than toward severity. But nothing is hidden.

**Per-patient override retained.** A clinician or the patient themselves can switch specific metric families off from the patient view. This is not a default and is not applied silently; if it is ever used, the reason is recorded. Some patients find continuous self-monitoring of a progressive condition distressing, and the option to stop looking should exist without requiring them to stop using the app. **[CLINICAL REVIEW]**

### 11.4 Prohibited content **[REG]**

No diagnosis. No clinical severity scale score. No medication recommendation. No algorithmic suggestion framed as clinical advice. No accuracy or performance claim borrowed from the classification literature (§4.1.2).

---

## 12. Non-functional requirements

| Area | Requirement |
|---|---|
| Offline | Full function offline; sync on reconnect with defined conflict resolution |
| Processing | On-device signal processing by default |
| Duration | Frequent probe < 45 s **hard cap** at the 30-minute default cadence (D1); periodic battery < 3 min; weekly assessment < 8 min. Budgets measured at the 90th percentile in the OFF state, not on healthy testers |
| Battery | Stated daily budget; passive sensing must be separately toggleable |
| Storage | Stated budget; raw audio retention explicitly bounded |
| Accessibility | Large targets; high contrast; adjustable text; audio instructions; no fine drag gestures on critical paths; tremor-tolerant tap handling (debounce, generous hit areas, no double-tap requirements) |
| Localisation | Full i18n architecture including per-language speech-task asset packs |
| Devices | Android 10+, mid-range; sensor sampling integrity validated at runtime |
| Dependencies | All third-party signal-processing, ASR, CV and ML libraries vendored under `external/`, built separately, linked per build profile. Application code never includes a vendor header. See §13.2; parameters in §21.2 |
| Build variants | A profile that excludes a library produces a binary containing none of its native code, not a binary that ships it disabled |

---

## 13. Architecture notes

### 13.1 Component architecture

#### 13.1.1 Layer diagram

```
┌──────────────────────────────────────────────────────────────────────────┐
│  PRESENTATION                                                            │
│  C-01 App Shell   C-02 Test Runner   C-03 Event Logger                   │
│  C-04 Analytics Views   C-05 Settings & Consent UI                       │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
┌──────────────────────────────────────────────────────────────────────────┐
│  ORCHESTRATION                                                           │
│  C-10 Scheduler & Reminders   C-11 Session Orchestrator                  │
│  C-12 Safety Gate   C-13 Content Service (passages, item banks)          │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
┌──────────────────────────────────────────────────────────────────────────┐
│  SENSING                                                                 │
│  C-20 Audio   C-21 IMU   C-22 Touch   C-23 Camera (v1.1)                 │
│  C-24 Signal Conditioning   C-25 Data Quality Gate                       │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
┌──────────────────────────────────────────────────────────────────────────┐
│  FEATURE EXTRACTION            ── features/api ──                        │
│  C-30 Acoustic*   C-31 VAD & Segmentation*   C-32 Prosodic/Temporal      │
│  C-33 ASR*   C-34 Linguistic   C-35 IMU Features   C-36 Touch Features   │
│  C-37 Facial Landmark/AU* (v1.1)   C-38 Adapter Layer                    │
│                                        * = vendored external, §13.2      │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
┌──────────────────────────────────────────────────────────────────────────┐
│  DATA                                                                    │
│  C-40 Local Store (encrypted)   C-41 Config & Consent Manager            │
│  C-42 Audit Log   C-43 Sync Engine   C-44 Key Management                 │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
┌──────────────────────────────────────────────────────────────────────────┐
│  ANALYTICS                                                               │
│  C-50 Baseline & Normalisation   C-51 Motor State Inference              │
│  C-52 Dose-Response   C-53 Food Interaction   C-54 Adherence & Quality   │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
┌──────────────────────────────────────────────────────────────────────────┐
│  SERVER TIER (opt-in, B-06)          │  REPORTING                        │
│  C-60 API   C-61 Datastore           │  C-70 Report Composer             │
│  C-62 Server Feature Workers         │  C-71 Chart Renderer              │
│  C-63 Recompute & Backfill           │  C-72 Export (CSV/Parquet)        │
└──────────────────────────────────────────────────────────────────────────┘

Cross-cutting: C-80 Feature Versioning Service · C-81 Build & Licence Gate
               C-82 Observability (privacy-preserving)
```

Two boundaries carry most of the design weight. **`features/api`** is the only surface application code uses to reach any extractor, vendored or in-house (§13.2.3). **The server-tier boundary** is where the privacy model is enforced: everything above it can run with no network, and video never crosses it in any configuration.

#### 13.1.2 Component register

**Implementation column values:** *Platform* — Android/Jetpack SDK. *Open source (vendored)* — third-party, under `external/`, per §13.2. *Open source (dependency)* — third-party, conventional dependency, not native. *Develop* — written for this product. *Hybrid* — in-house logic built on an open-source primitive.

**Presentation**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-01 | App Shell | Navigation, lifecycle, offline state, accessibility scaffold | **Develop** — Kotlin + Jetpack Compose (Platform) | Accessibility requirements (§12) are specific enough that a cross-platform toolkit costs more than it saves |
| C-02 | Test Runner | Presents each task, cueing, timing, instruction delivery | **Develop** | Task protocols are the product; cue timing accuracy is a measurement requirement |
| C-03 | Event Logger UI | One-tap medication, food, exercise, symptom, fall entry | **Develop** | Tremor-tolerant one-tap paths (§5.3) have no off-the-shelf equivalent |
| C-04 | Analytics Views | Day timeline, raster, dose-response, trends with MDC bands | **Hybrid** — in-house logic on an open-source chart library (Vico or MPAndroidChart) | Chart primitives are commodity; the MDC banding and dual-track state rendering are not |
| C-05 | Settings & Consent UI | Tier-R configuration (§21.4), granular consent grants and withdrawal | **Develop** | Must enforce CFG-1 — absent capabilities render nothing at all |

**Orchestration**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-10 | Scheduler & Reminders | 30-min cadence, dose-relative triggers, quiet hours, snooze | **Hybrid** — WorkManager + AlarmManager (Platform) | Android Doze and OEM battery optimisation are the real problem here; expect device-specific work |
| C-11 | Session Orchestrator | Assembles the battery per P-01/P-03, sequences tasks, captures session context (FR-305) | **Develop** | Core domain logic |
| C-12 | Safety Gate | Fall-risk checks, environment pre-check, caregiver-supervision flags, abort criteria | **Develop** | §7.1 clinical safety requirement |
| C-13 | Content Service | Passage pool selection with cooldown (D2), cognitive item-bank parallel forms | **Develop** | Pool-matching and cooldown logic is specific to §7.2.1 |

**Sensing**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-20 | Audio Capture | Uncompressed PCM at A-05/A-06, gain control, mic selection | **Hybrid** — thin wrapper over Oboe/AAudio (Open source, Google) | Oboe gives the low-level control needed for uncompressed capture; the wrapper enforces our parameters |
| C-21 | IMU Capture | Tri-axial accel + gyro, timestamping, sampling-integrity validation | **Hybrid** — SensorManager (Platform) + in-house integrity layer | Inconsistent sample delivery is the known hard problem (§13.3); the integrity layer is ours |
| C-22 | Touch Capture | MotionEvent history at A-04 for tapping and drawing | **Develop** on Platform | Needs historical-point extraction for true 60 Hz |
| C-23 | Camera Capture (v1.1) | Front camera, framing guide, light check, live preview | **Hybrid** — CameraX (Open source, Jetpack) | Mature; handles device fragmentation |
| C-24 | Signal Conditioning | 100 Hz interpolation, 4th-order Butterworth at 20 Hz (A-01–A-03) | **Develop** | Deliberately in-house: it is small, and it must be unit-testable against synthetic signals with known ground truth (§15). A black-box filter defeats that |
| C-25 | Data Quality Gate | A-20 to A-29 gates; issues the session quality verdict | **Develop** | Gate policy is clinical, not technical |

**Feature extraction**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-30 | Acoustic Extractor | eGeMAPS-class features: F0, jitter, shimmer, HNR, CPPS, MFCCs | **Open source (vendored)** — openSMILE | Community standard; reimplementing perturbation measures would be reckless (§8.4) |
| C-31 | VAD & Segmentation | Speech/silence boundaries feeding all pause metrics | **Open source (vendored)** — Silero VAD or WebRTC VAD | Commodity, and pause metrics depend entirely on boundary accuracy |
| C-32 | Prosodic/Temporal Extractor | Pause frequency and duration, pause-to-speech ratio, rate, DDK rate and regularity, MPT | **Develop** on C-30 LLDs + C-31 boundaries | These are compositions over primitives, and the PD-specific definitions are ours |
| C-33 | ASR | Transcription for linguistic features, with per-utterance confidence | **Open source (vendored)** — Whisper (whisper.cpp on-device; server otherwise) | Best available for accented and dysarthric speech; confidence gates C-34 (A-27) |
| C-34 | Linguistic Extractor | Type-token ratio, idea density, syntactic complexity, filled pauses, fluency clustering | **Hybrid** — spaCy/stanza (Open source dependency) + in-house metrics | Server-tier only. Parsing is commodity; idea density and clustering definitions are ours |
| C-35 | IMU Feature Extractor | Gait, tremor, sway, pick-and-place features (§8.2) | **Develop** | **Core IP.** No validated off-the-shelf PD library exists; every feature needs the §8.2 specification, versioning and synthetic-signal tests |
| C-36 | Touch Feature Extractor | Tapping rate, ITI CV, decrement; drawing speed, jerk, tremor residuals | **Develop** | Same reasoning as C-35 |
| C-37 | Facial Landmark & AU Extractor (v1.1) | Landmarks, AU intensity time-series, blink detection | **Hybrid** — MediaPipe Face Landmarker (Open source, Apache 2.0, on-device) + in-house region metrics | **Recommended over OpenFace.** MediaPipe is permissively licensed and designed for on-device mobile use, avoiding the §13.2.2 licence risk. Derive the twelve-region metrics from [29] on top of its landmark and blendshape output. **[VERIFY]** that landmark-derived metrics reproduce the published effects before relying on them |
| C-38 | Adapter Layer | One thin adapter per external library, implementing `features/api` | **Develop** | The mechanism that makes §13.2 real |

**Data**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-40 | Local Store | Encrypted local persistence of all entities (§10) | **Hybrid** — Room (Platform) over SQLCipher (Open source) | Standard, audited encryption-at-rest |
| C-41 | Config & Consent Manager | Four-tier configuration (§21), consent state, CFG-1 enforcement | **Develop** | Enforcement must be structural |
| C-42 | Audit Log | Append-only record of every config change, edit and consent action (CFG-3) | **Develop** | DPDP and future SOUP traceability |
| C-43 | Sync Engine | Offline-first sync, conflict resolution, retry | **Develop** | Conflict semantics are domain-specific (back-dated entries, caregiver edits) |
| C-44 | Key Management | Key generation, storage, rotation | **Platform** — Android Keystore, with Tink (Open source) for crypto primitives | Never hand-roll crypto |

**Analytics**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-50 | Baseline & Normalisation | Baseline windows, robust z-scores, MDC computation, rebaseline handling | **Develop** | The within-subject design (§9.1) is the product's core method |
| C-51 | Motor State Inference | Rule-based ON/OFF/UNCERTAIN, dwell time, hysteresis; κ against self-report | **Develop** | Deliberately interpretable, not a library classifier (§9.2) |
| C-52 | Dose-Response Engine | Time-locked latency, magnitude, duration, end-of-dose decline | **Develop** | §9.3 |
| C-53 | Food Interaction Engine | The four protein-interaction signatures, minimum-n gating | **Develop** | §9.4 |
| C-54 | Adherence & Quality Engine | Completion rates, missingness characterisation, diary validity (A-77) | **Develop** | §9.6 — leads every report |

**Server tier and reporting**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-60 | Backend API | Sync endpoint, report generation trigger, export | **Hybrid** — FastAPI or Django (Open source) | Conventional |
| C-61 | Datastore | Server-side persistence | **Open source** — PostgreSQL | Conventional |
| C-62 | Server Feature Workers | Transcription-dependent and reference-grade extraction (§8.4.2b) | **Develop** orchestration over vendored libs | Only reachable with R-11 consent |
| C-63 | Recompute & Backfill | DEP-6 backfill on library or config change | **Develop** | Directly serves feature-version integrity |
| C-70 | Report Composer | 15-day clinician PDF per §11 | **Hybrid** — Typst or WeasyPrint (Open source) + in-house content rules | Layout is commodity; §11.2 content rules and §11.4 prohibitions are not |
| C-71 | Chart Renderer | Report charts | **Open source** — matplotlib or Vega-Lite | Server-side, deterministic output |
| C-72 | Export | CSV/Parquet research export | **Hybrid** — Apache Arrow (Open source) | Conventional |

**Cross-cutting**

| ID | Component | Responsibility | Implementation | Rationale |
|---|---|---|---|---|
| C-80 | Feature Versioning Service | Stamps algorithm version, config bundle version and library version on every derived value (DEP-5, CFG-2) | **Develop** | Without this, longitudinal integrity is unverifiable |
| C-81 | Build & Licence Gate | SBOM generation, licence compatibility check, dependency pinning validation (DEP-3, DEP-4, DEP-7) | **Hybrid** — Syft or CycloneDX + ScanCode (Open source) in CI | Off-the-shelf tooling, in-house policy |
| C-82 | Observability | Crash and performance telemetry | **Develop or absent** (B-14) | Any third-party SDK here needs a §14.4 data-leakage review; default is absent |

#### 13.1.3 Build-versus-adopt summary

| Category | Components | Position |
|---|---|---|
| **Adopt without hesitation** | C-30 acoustic, C-31 VAD, C-33 ASR, C-44 crypto, C-61 datastore, C-71 charts | Mature, well-validated, and reimplementing them would introduce risk rather than reduce it |
| **Adopt, wrapped** | C-20 audio, C-21 IMU, C-23 camera, C-37 facial, C-40 store, C-81 build gate | The primitive is commodity; our parameters, integrity checks and policy sit in a thin in-house layer |
| **Build — this is the product** | C-35 IMU features, C-36 touch features, C-50 baselines, C-51 motor state, C-52 dose-response, C-53 food interaction, C-80 versioning | No validated off-the-shelf equivalent exists for PD-specific measurement, and these are the components whose correctness determines whether the product works at all |
| **Build for testability, though a library exists** | C-24 signal conditioning | A 4th-order Butterworth is small enough to implement and, more importantly, must be verifiable against synthetic signals with known ground truth (§15). Ceding it to a library forfeits that gate |

**The concentration of "Build" in the analytics and IMU-feature rows is the real cost estimate.** Roughly three-quarters of the third-party surface is commodity infrastructure. The engineering effort sits in feature extraction from inertial and touch data, and in the within-subject analytics layer — which is also exactly where the measurement-validity work in §15 has to go.



Every third-party signal-processing, ASR, computer-vision or ML library is vendored under a
dedicated `external/` tree, kept out of application source, compiled separately, and linked in per
build profile. Application code never includes a vendor header.

#### 13.2.1 Why this is a requirement here, not a preference

| Driver | Consequence if not isolated |
|---|---|
| **Licence heterogeneity** | The candidate toolchain (§8.4) spans permissive, source-available, dual-commercial, academic-only and copyleft licences. If a library turns out to be undistributable in a closed-source mobile app, isolation makes relocating it to the server tier a build-config change rather than a rewrite |
| **Feature-version integrity (§8.4.2a)** | The pinned-tool-per-feature rule is only enforceable if the exact library build that produced a stored value is recoverable later. Without version pinning tied to the build artifact, a trend break becomes unexplainable |
| **Regulatory traceability [REG]** | If the product enters medical device scope (§14.1), third-party components become software of unknown provenance requiring documented identification, versioning, risk assessment and change control. A vendored tree with pinned versions and an SBOM *is* that documentation. Retrofitting it after the fact is materially more expensive |
| **Meaningful build variants** | A privacy-maximal build must contain no camera or ASR native code at all — not code that is present but disabled at runtime |

#### 13.2.2 Licence exposure — assess before committing **[REG] [VERIFY]**

This is the item most likely to force a design change late, so it should be resolved early. Each library in §8.4 needs an individual licence determination against the actual distribution target — a closed-source Android application distributed commercially.

Specific attention required for:

- **Praat, and therefore Parselmouth**, which embeds it. Verify the licence terms and state plainly what they permit. If Praat cannot be statically linked into a distributed closed-source binary, it belongs in the server tier or the offline research pipeline, and §8.4's "reference implementation" role must be read as server-side only.
- **OpenFace 2.0**, where academic-use restrictions are common in this class of tooling.
- **openSMILE**, which has historically used a dual licensing model — confirm which terms apply to commercial mobile distribution.

Do not assume any of these. A wrong assumption here surfaces at distribution, which is the worst possible time.

#### 13.2.3 Reference layout

```
/app                     application shell, UI, navigation
/core                    domain logic — no third-party DSP, no vendor headers
/sensing                 capture: audio, IMU, camera, touch
/features
  /api                   FeatureExtractor interfaces; versioned contracts
  /adapters              one thin adapter per library, implements /api
/external                vendored third-party, out of application source
  /<library>/
      upstream/          pristine source at a pinned tag; never edited in place
      patches/           local changes as discrete patch files
      build/             per-ABI build scripts, CMake toolchain files
      LICENSE
      VERSION            tag/commit, checksum, upstream URL, retrieval date
      NOTES.md           why this version, known issues, upgrade blockers
/build
  profiles/              build profile definitions
  toolchains/            NDK toolchain configuration
/config                  runtime feature flags
```

The adapter layer is the load-bearing part. Application code depends only on `features/api`; each library is reached through one thin adapter implementing those interfaces. Swapping or removing a library — because a licence fails, because a better tool appears, or because §8.4.2a's agreement test finds a discrepancy — must not touch application code.

#### 13.2.4 Build profiles

| Profile | Externals compiled in | Purpose |
|---|---|---|
| `lean` | openSMILE core only | Minimum viable on-device battery; smallest binary; contains no camera or ASR native code |
| `standard` | openSMILE, Essentia | Default shipping build for v1 |
| `standard+face` | above plus facial AU library | v1.1, gated on §13.2.2 licence resolution |
| `research` | full toolchain including server-tier tooling | Desktop and offline analysis; never shipped to patients |

Profile selection and everything it determines is B-01 to B-14 in §21.2. Nothing in the profile is reachable from a runtime setting (CFG-1).

#### 13.2.5 Rules the build must enforce structurally

These are enforcement requirements, not conventions. Each must fail a build, not appear in a style guide.

| ID | Rule |
|---|---|
| **DEP-1** | Application code cannot include a vendor header. Enforced by lint or build rule |
| **DEP-2** | A runtime feature flag cannot enable a library the build profile excluded. Configuration surfaces for absent capabilities are not rendered at all — not rendered and disabled (CFG-1) |
| **DEP-3** | The build fails if any dependency's licence is incompatible with the distribution target |
| **DEP-4** | Every dependency carries a pinned tag or commit plus checksum; an unpinned dependency fails the build |
| **DEP-5** | Every stored feature value is traceable to the library identity and version that produced it (§10.2), and that version is recoverable from the build artifact |
| **DEP-6** | Bumping a dependency requires regression evidence against pinned feature values before it lands, and triggers either backfill or an explicit trend-discontinuity marker in existing patient data |
| **DEP-7** | An SBOM is generated per build and retained with the release |
| **DEP-8** | `external/upstream/` is never edited. Local changes exist only as patch files applied at build time, so upstream updates remain tractable |

#### 13.2.6 Android specifics

NDK toolchain configuration; per-ABI builds and APK/AAB size impact of each external; page-size alignment requirements; and an explicit determination per library of whether it is viable on-device at all or is inherently server-side. The §8.4.2b tier split should be re-derived from that determination rather than assumed.

### 13.3 Other architecture notes

**Sensor timing is the hard engineering problem.** Android delivers accelerometer samples at inconsistent intervals; the 100 Hz interpolation step [10] is not optional, and sampling integrity must be validated per session and recorded as part of the data-quality verdict.

**Audio capture control** argues for native or a thin native layer — cross-platform frameworks frequently do not expose the codec, gain and sample-rate control that uncompressed PCM capture requires.

**Validation before human use.** Feature extraction must be unit-tested against synthetic signals with known ground truth, and regression-tested with pinned feature values so algorithm changes are caught. Bench validation against a metronome-driven or shake-table reference precedes any patient data collection.

**Toolchain split.** See §8.4 for the library selection and the on-device / server tiering it forces. The short version for architecture purposes: the native layer embeds openSMILE's C++ core plus on-device facial landmark extraction; the Python server tier is optional, separately consented, and handles only transcription-dependent features and reference-grade recomputation. Video is confined to the device entirely.

**Feature provenance is a schema requirement, not a logging nicety.** Because tools disagree on nominally identical measures (§8.4.2a), every derived feature row carries tool identity and version. The build must fail if a feature is computed by a tool other than its pinned one.

**Build order:** vertical slices, each independently shippable. Definition of done includes measurement-validity criteria, not merely "it runs".

---

## 14. Privacy, security and regulatory position

### 14.1 Intended use — the highest-stakes decision **[REG]**

Because the CDSCO exclusion is function-specific rather than product-specific [25c], a single medical-purpose function changes the classification of the whole product. Two candidate intended-use statements must be drafted — one scoped to remain outside device regulation, one for a regulated monitoring claim — with an explicit list of the features that move the product from the first to the second.

**Features that would push the product into scope:** any inferred clinical state presented as an assessment rather than a measurement; any severity score; any medication timing or dose recommendation (FR-901); any output framed as supporting a diagnostic or therapeutic decision.

### 14.2 Data protection

DPDP Act 2023 and Rules: lawful basis and consent design; notice content; consent manager interaction; data principal rights (access, correction, erasure, grievance); retention limits; breach notification. Health data warrants elevated care throughout.

**Diminished capacity.** The design must handle lawful caregiver-mediated consent where the patient's capacity is reduced, without defaulting to it.

### 14.3 Voice as biometric

Raw audio is biometric and re-identifiable; it cannot be truly de-identified. Required: separate granular consent for raw-audio retention; **default non-retention** with features extracted on-device; explicit handling of incidental caregiver voice; and a decision, recorded, on whether monologue content is ever stored as text.

### 14.3a Video as biometric — stricter than voice

Face video is the most identifiable data this product touches. It carries not only the patient's identity but potentially the identity of anyone else in frame, their home interior, and inferable attributes the patient never consented to disclose.

Requirements, stricter than the audio policy:

| Control | Rule |
|---|---|
| **Retention** | Raw video is **never retained** beyond the processing window and **never leaves the device**, in any consent tier |
| **Extraction** | Landmark and AU extraction is on-device only |
| **What is stored** | Numeric AU intensity time-series and derived features only. No frames, no thumbnails, no landmark point clouds that could reconstruct a face |
| **Consent** | Separate, granular, revocable, distinct from audio consent |
| **Bystanders** | Frame check must detect and warn on additional faces; sessions with multiple faces are discarded |
| **Preview** | Live preview shown to the patient during capture so they always know the camera is active |
| **Indicator** | Persistent, unmissable recording indicator |
| **Revocation** | Revoking facial consent deletes all derived facial features, not merely stops future capture |

**[REG]** Facial analysis producing an inference about the patient's clinical state moves the product decisively toward a medical purpose under the function-specific test in §14.1. The facial module is the single feature most likely to change the regulatory classification, which is a further reason it sits outside the MVP.

### 14.4 Security

Threat model; encryption at rest and in transit; key management; authentication appropriate for an elderly user (passwords are a poor fit — consider device-bound biometric or PIN with caregiver recovery); device loss; scoped caregiver access; audit logging; third-party SDK data-leakage review.

### 14.5 Research use

If data will be used for research or model development: institutional ethics committee approval; consent separate from app terms; ICMR National Ethical Guidelines; CTRI registration if it constitutes a study; de-identification limits (see §14.3).

### 14.6 Export

GDPR and EU MDR / FDA implications to be assessed separately if the product leaves India.

---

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

## 16. MVP scope

**In v1:** profile; all event logging; frequent probe (tapping, sustained phonation, target detection); periodic battery (add tremor, spiral, DDK, read passage, monologue, symbol-digit, digit span); Hauser self-report; day view; 15-day clinician report; English only; Android.

**Deferred to v1.1+:** gait and TUG (pending safety design and ICC validation); **facial / video module** (pending the §14.3a privacy design, the §14.1 regulatory reassessment, and mild-range validation per §4.7.4); weekly cognitive assessment; passive sensing; iOS; Indian-language speech packs; multi-patient clinician view.

**Note on the facial module's position.** It is deferred not because the evidence is weak — hypomimia affects up to 92% of PD patients and is the most common orofacial manifestation [29] — but because it is simultaneously the highest privacy exposure and the most likely single feature to change the regulatory classification. It should be built second, not last: the capture piggybacks on the existing monologue task at zero additional patient burden, which makes it unusually cheap to add once the privacy and regulatory work is done.

**Deferred indefinitely pending regulatory strategy:** FR-901 dose calibration.

---

## 17. Risks

| # | Risk | Category | Mitigation |
|---|---|---|---|
| 1 | Adherence collapses below usable levels | Clinical / product | Three-tier battery; probe under 45 s; caregiver logging; adherence reported honestly rather than concealed |
| 2 | Missing-not-at-random data biases every summary toward optimism | Measurement | §9.6; completeness on every figure; explicit caveat in report |
| 3 | Gait features prove unreliable at home, as literature suggests [2] | Measurement | Deferred from MVP; ICC gate before inclusion |
| 4 | Recording condition variance swamps speech signal | Measurement | Uncompressed PCM; SNR gating; distance guidance; ratio-based features over absolute |
| 5 | Practice effects mistaken for cognitive improvement | Measurement | Parallel item banks; learning-curve modelling |
| 6 | Cognitive scores merely re-measure bradykinesia | Measurement | Partial out same-session motor speed; state residual confounding |
| 7 | A single added function pushes the product into device regulation [25c] | Regulatory | Dual intended-use statements; feature-level gate list; §14.1 |
| 8 | Raw voice retention creates biometric exposure | Privacy | Default non-retention; on-device extraction; granular consent |
| 9 | Fall during a gait or balance test | Safety | Environment pre-check; caregiver supervision flag; seated alternative; deferred from MVP |
| 10 | Patient distress from seeing declining scores | Wellbeing | Separate patient view (§11.3); clinician override |
| 11 | Product perceived as offering dietary or dosing advice | Clinical / regulatory | Pattern-only framing; explicit prohibitions in §11.4 |
| 12 | Android sensor timing inconsistency corrupts inertial features | Engineering | 100 Hz interpolation; runtime sampling validation; quality verdict |
| 13 | Facial expressivity decline misattributed to motor state when the cause is depression, apathy or fatigue | Clinical | §4.7.5 confound list mandatory on every facial output; never presented as a mood inference |
| 14 | Facial AU models carry demographic bias from predominantly Western training data | Clinical / fairness | Within-subject design mitigates but does not eliminate; validate on the patient's own baseline before reporting; **[CLINICAL REVIEW]** |
| 15 | Facial metrics fail exactly where they would be most useful — the mild end [34] | Measurement | Not used for early detection; validated against the patient's own mild range before inclusion |
| 16 | Face video creates the product's largest privacy exposure and shifts regulatory classification | Privacy / regulatory | §14.3a — video never leaves device; deferred from MVP |
| 17 | Changing a feature-extraction library silently breaks a longitudinal trend [39] | Measurement / engineering | One pinned tool per feature; tool version in schema; backfill or explicit discontinuity marker (§8.4.2a) |
| 18 | Server-tier features unavailable for patients who decline audio upload, creating silent gaps | Product | Graceful degradation; completeness reported per feature family, never blank fields |
| 19 | Passage rotation adds a variance component that masks patient change (D2) | Measurement | Matched-property pool; per-passage normalisation; fixed anchor passage carries the reported trend; passage-equivalence gate in validation |
| 20 | 30-minute cadence produces practice-effect saturation on cognitive probes and accelerates adherence decay (D1) | Measurement / adherence | 45 s probe cap; large item banks; Q10 asks whether the cognitive probe belongs at that frequency at all |
| 21 | Extended-OFF figure read as equivalent to trial-comparable OFF time (D3) | Clinical communication | Strict OFF leads the report; extended OFF labelled and secondary; per-patient partial-OFF κ annotated |
| 22 | Patient reads normal session variance as decline (D6) | Wellbeing | MDC bands mandatory; no push notifications on trend movement; variability explained persistently; per-patient override available |
| 23 | Facial trends silently merged across capture modes after a configuration change (D9) | Measurement | Per-mode baselines enforced in the schema; discontinuity marker on config change |
| 24 | A core library turns out to be undistributable in a closed-source commercial app, discovered at release | Legal / engineering | §13.2.2 licence determination done early, per library, against the actual distribution target; DEP-3 fails the build on incompatibility; isolation makes relocation to the server tier a config change |
| 25 | Copyleft contamination from a statically linked dependency | Legal | Individual licence determination; adapter layer means no vendor code is entangled with application source; server-tier relocation available as the fallback |
| 26 | Third-party components undocumented if the product later enters device scope | Regulatory | Vendored tree with pinned versions, checksums and per-build SBOM from day one (DEP-4, DEP-7) — this is the SOUP documentation, produced as a by-product rather than retrofitted |
| 27 | Library upgrade silently shifts feature values across the patient's history | Measurement | DEP-6: regression evidence against pinned values required before a bump lands; backfill or explicit discontinuity marker |

---

## 18. Glossary — motor state terminology

| Term | Meaning |
|---|---|
| **ON** | Period of good medication response and improved mobility |
| **OFF** | Period when medication benefit is absent or has worn off; symptoms re-emerge |
| **Partial-OFF** | Intermediate state of incomplete medication benefit. Included in self-report per D3; reported less reliably (κ ≈ 0.49) than OFF or ON-with-dyskinesia. *Strict OFF* excludes it; *extended OFF* includes it |
| **Wearing-off / end-of-dose deterioration** | Progressively shorter duration of benefit from each dose, with predictable symptom return before the next |
| **Delayed-ON** | Longer than usual latency from dose to benefit |
| **Dose failure (no-ON)** | A dose producing no discernible benefit |
| **ON-OFF phenomenon** | Abrupt, unpredictable transitions between states, not clearly related to dose timing |
| **Peak-dose dyskinesia** | Involuntary movements coinciding with peak plasma levodopa |
| **Diphasic dyskinesia** | Dyskinesia at the beginning and end of a dose cycle rather than at peak |
| **Bradykinesia** | Slowness of movement, with decrementing amplitude on repetition |
| **Hypokinesia** | Reduced movement amplitude |
| **Akinesia** | Difficulty initiating movement |
| **Sequence effect** | Progressive decrement in amplitude and speed across repeated movements |
| **Freezing of gait (FOG)** | Transient inability to initiate or continue walking |
| **Postural instability** | Impaired balance and righting reflexes |
| **Hypokinetic dysarthria** | The characteristic PD speech disorder: reduced loudness, monopitch, monoloudness, harsh or breathy quality, imprecise articulation, inappropriate pauses, inconsistent rate |
| **Morning akinesia / wake-up OFF** | OFF state on waking, before the first dose takes effect |
| **Hypomimia / masked facies** | Facial bradykinesia: loss of spontaneous facial movements and emotional expressions, decreased amplitude of posed expressions, reduced blink frequency, jaw bradykinesia |
| **Affective flattening** | Reduced outward expression of emotion. Overlaps observably with hypomimia but is a distinct construct with distinct causes — must not be conflated with it |
| **Apathy** | Reduced motivation and goal-directed behaviour; common in PD and distinct from depression; a confound for facial expressivity measures |
| **Action unit (AU)** | A unit of the Facial Action Coding System denoting the activity of a specific facial muscle or muscle group |
| **LNAA** | Large neutral amino acids; compete with levodopa for blood-brain barrier transport |

---

## 19. References

**Smartphone digital biomarkers — landscape**

[1] Smartphone-based digital biomarkers for Parkinson's disease in a remotely-administered setting. medRxiv 2021.01.13.21249660. https://www.medrxiv.org/content/10.1101/2021.01.13.21249660v2.full

[2] Commercially available products for the digital tracking of biomarkers in Parkinson's Disease. ScienceDirect, 2025. https://www.sciencedirect.com/science/article/pii/S2667032125000216

[3] Smartphone applications for Movement Disorders: Towards collaboration and re-use. ScienceDirect, 2024. https://www.sciencedirect.com/science/article/pii/S1353802023010672

[4] A Smartphone Application as an Exploratory Endpoint in a Phase 3 Parkinson's Disease Clinical Trial: A Pilot Study. Digital Biomarkers 6(1), Karger, 2022. https://karger.com/dib/article/6/1/1/823088/A-Smartphone-Application-as-an-Exploratory

[5] Remote smartphone monitoring of Parkinson's disease and individual response to therapy. Nature Biotechnology, 2021. https://www.nature.com/articles/s41587-021-00974-9

[8-src] PhoneMD: Learning to Diagnose Parkinson's Disease from Smartphone Data. arXiv:1810.01485. https://arxiv.org/pdf/1810.01485

**Speech biomarkers**

[6] Speech and language biomarkers for Parkinson's disease prediction, early diagnosis and progression. npj Parkinson's Disease, 2025. https://www.nature.com/articles/s41531-025-00913-4

[7] Towards the identification of Idiopathic Parkinson's Disease from the speech. New articulatory kinetic biomarkers. PLOS One, 2017. https://journals.plos.org/plosone/article?id=10.1371%2Fjournal.pone.0189583

[8] Associations of Voice Metrics with Postural Function in Parkinson's Disease. PMC11766558. https://www.ncbi.nlm.nih.gov/pmc/articles/PMC11766558/

[9] Detection of Novel Acoustic Biomarkers for Parkinson's Disease through a Machine Learning-Based Composite Spectrogram Analysis. medRxiv. https://www.medrxiv.org/content/10.64898/2026.01.01.25343300.full.pdf

[11-src] Towards a Corpus (and Language)-Independent Screening of Parkinson's Disease from Voice and Speech through Domain Adaptation. PMC10669342. https://pmc.ncbi.nlm.nih.gov/articles/PMC10669342/

[12-src, CPPS] Smoothed Cepstral Peak Prominence: A Comparison Between Dysphonic and Non-dysphonic Mexican Adults Employing the Praat Software. PMC11585306. https://www.ncbi.nlm.nih.gov/pmc/articles/PMC11585306/

[AVQI] Analysis of Voice Changes in Early-Stage Parkinson's Disease with AVQI and ABI: A Follow-up Study. ScienceDirect, 2024. https://www.sciencedirect.com/science/article/pii/S0892199724001607

[18-src] Evaluating the Effect of Parkinson's Disease on Jitter and Shimmer Speech Features. PMC8781904. https://pmc.ncbi.nlm.nih.gov/articles/PMC8781904/

**Motor / inertial sensing**

[10] Parkinson's disease detection from 20-step walking tests using inertial sensors of a smartphone. PLOS One, 2020. https://journals.plos.org/plosone/article?id=10.1371%2Fjournal.pone.0236258

[11] A Validated Smartphone-Based Assessment of Gait and Gait Variability in Parkinson's Disease (SmartMOVE). PLOS One, 2015. https://journals.plos.org/plosone/article?id=10.1371%2Fjournal.pone.0141694

[12-src] Gait Characteristics Analyzed with Smartphone IMU Sensors in Subjects with Parkinsonism under the Conditions of "Dry" Immersion. Sensors 22:7915, 2022. https://doi.org/10.3390/s22207915

[13] Mobile phone sensors can discern medication-related gait quality changes in Parkinson's patients in the home environment. ScienceDirect, 2021. https://www.sciencedirect.com/science/article/pii/S2666990021000276

[14] Finger drawing on smartphone screens enables early Parkinson's disease detection through hybrid 1D-CNN and BiGRU deep learning architecture. PLOS One, 2025. https://journals.plos.org/plosone/article?id=10.1371%2Fjournal.pone.0327733

[15] Finger Tapping Measures for Parkinson's Disease: Preliminary Evaluation of an Android Application for Data Collection in Australia. https://www.academia.edu/80234939/

[Heliyon] Quick computer aided differential diagnostics based on repetitive finger tapping in Parkinson's disease and atypical parkinsonisms. ScienceDirect, 2023. https://www.sciencedirect.com/science/article/pii/S2405844023020315

[Sci Rep gait] Parkinson's disease severity clustering based on gait activity from mobile device. Scientific Reports, 2025. https://www.nature.com/articles/s41598-025-22751-3

[Sci Rep tapping] Parkinson's disease severity clustering based on tapping activity on mobile device. Scientific Reports, 2022. https://www.nature.com/articles/s41598-022-06572-2

**Cognition**

[16] The Parkinson's Disease Composite of Executive Functioning (PaCEF). Neurology, 2024. https://www.neurology.org/doi/10.1212/WNL.0000000000209609

[17] Online cognitive monitoring technology for people with Parkinson's disease and REM sleep behavioural disorder. npj Digital Medicine, 2024. https://www.nature.com/articles/s41746-024-01124-6

[18] Assessment tools for cognitive performance in Parkinson's disease and its genetic contributors. Frontiers in Neurology, 2024. https://www.frontiersin.org/journals/neurology/articles/10.3389/fneur.2024.1413187/full

[27] Domain-specific accuracy of the Montreal Cognitive Assessment subsections in Parkinson's disease. https://www.researchgate.net/publication/313407159/

[NCT05806866] Progression in Cognitive ADLs in Parkinson's Disease — protocol, neuropsychological battery by domain. https://cdn.clinicaltrials.gov/large-docs/66/NCT05806866/Prot_SAP_000.pdf

[NCT03285347] Effect of Computer-based Cognitive Training on Attention and Executive Functions in Patients With Parkinson's Disease. https://clinicaltrials.gov/study/NCT03285347

**Motor state diary**

[19] TEMPO-3 statistical analysis plan and protocol — Hauser diary specification and validity rules. NCT04542499. https://cdn.clinicaltrials.gov/large-docs/99/NCT04542499/SAP_001.pdf

[20] Prevalence of Dyskinesia and OFF by 30-Minute Intervals Through the Day. PubMed 31081793. https://pubmed.ncbi.nlm.nih.gov/31081793/

[21] Use and interpretation of on/off diaries in Parkinson's disease. https://www.researchgate.net/publication/8692141/

[46-src] A Home Diary to Assess Functional Status in Patients with Parkinson's Disease with Motor Fluctuations and Dyskinesia. Hauser et al. https://www.researchgate.net/publication/12513606/

[NCT04986982] OpiCapone Effect on Motor Fluctuations and pAiN — diary day definition. https://cdn.clinicaltrials.gov/large-docs/82/NCT04986982/SAP_001.pdf

[NCT02453386] Hauser PD Home Diary validation and calculations. https://cdn.clinicaltrials.gov/large-docs/86/NCT02453386/Prot_000.pdf

**Levodopa and diet**

[22] Motor fluctuations due to interaction between dietary protein and levodopa in Parkinson's disease. Journal of Clinical Movement Disorders, 2016. https://link.springer.com/article/10.1186/s40734-016-0036-9 · PMC4881294

[23] Protein-Restricted Diets for Ameliorating Motor Fluctuations in Parkinson's Disease. PMC5487390. https://www.ncbi.nlm.nih.gov/pmc/articles/PMC5487390/

[24] To restrict or not to restrict? Practical considerations for optimizing dietary protein interactions on levodopa absorption in Parkinson's disease. PMC10290638. https://www.ncbi.nlm.nih.gov/pmc/articles/PMC10290638/

**Facial expression / hypomimia**

[28] Analysis of facial expressions in Parkinson's disease through video-based automatic methods. Bandini et al., J Neurosci Methods 281:7–20, 2017. https://www.sciencedirect.com/science/article/abs/pii/S0165027017300481

[29] Automated video-based assessment of facial bradykinesia in de-novo Parkinson's disease. Novotny et al., npj Digital Medicine 5:98, 2022. https://www.nature.com/articles/s41746-022-00642-5 · PMC9293947

[30] Explaining facial action units' correlation with hypomimia and clinical scores in Parkinson's disease. Filali Razzouki et al., npj Parkinson's Disease, 2025. https://www.nature.com/articles/s41531-025-00895-3

[31] The Story behind the Mask: A Narrative Review on Hypomimia in Parkinson's Disease. PMC10814039. https://pmc.ncbi.nlm.nih.gov/articles/PMC10814039/

[32] Interpretable Temporal Facial-Region Motion Analysis for In-the-Wild Parkinson's Disease Video Classification. arXiv:2606.10088. https://arxiv.org/pdf/2606.10088

[33] Automated Computer Vision Assessment of Hypomimia in Parkinson Disease: Proof-of-Principle Pilot Study. Abrami et al., J Med Internet Res 23:e21037, 2021. https://www.jmir.org/2021/2/e21037/ · PMC7939934

[34] Explaining facial action units' correlation with hypomimia and clinical scores in Parkinson's disease — error rates by MDS-face score. PMC11928638. https://pmc.ncbi.nlm.nih.gov/articles/PMC11928638/

[Smile] Unmasking Parkinson's Disease with Smile: An AI-enabled Screening Framework. arXiv:2308.02588. https://arxiv.org/pdf/2308.02588

**Feature-extraction toolchain**

[35] opensmile — Python package for openSMILE. audEERING. https://pypi.org/project/opensmile/ · https://github.com/audeering/opensmile-python

[36] Open-source packages for using speech data in ML. DrivenData, April 2025. https://drivendata.co/blog/speech-for-ml

[37] Dementia classification from spontaneous speech using wrapper-based feature selection — eGeMAPS / EmoBase / ComParE set sizes. arXiv:2502.03484. https://arxiv.org/pdf/2502.03484

[38] Using voice analysis as an early indicator of risk for depression in young adults — eGeMAPS as de facto standard. arXiv:2411.11541. https://arxiv.org/pdf/2411.11541

[39] Analyzing Vocal Features for Pathology. SpeechBrain documentation — documented openSMILE / Praat HNR discrepancy. https://speechbrain.readthedocs.io/en/latest/tutorials/preprocessing/voice-analysis.html

[40] Can We Trust Machine Learning? The Reliability of Features from Open-Source Speech Analysis Tools for Speech Modeling. arXiv:2506.11072. https://arxiv.org/pdf/2506.11072

[41] Introducing Parselmouth: A Python interface to Praat. https://www.researchgate.net/publication/327023550_Introducing_Parselmouth_A_Python_interface_to_Praat

**Regulatory**

[25a] India CDSCO Finalizes Guidance on Medical Device Software. Emergo by UL. https://www.emergobyul.com/news/india-cdsco-finalizes-guidance-medical-device-software

[25b] Navigating India's Medical Device Software Framework. India Briefing, 2025. https://www.india-briefing.com/news/cdsco-draft-guidance-medical-software-40691.html

[25c] From Code to Compliance: Decoding India's Medical Device Software Guidance. National Law Review. https://natlawreview.com/article/code-compliance-decoding-indias-medical-device-software-guidance

[25d] SaMD Regulation in India: CDSCO Classification, Registration Requirements & Emerging Market Strategy. Freyr. https://www.freyrsolutions.com/blog/samd-regulation-in-india-cdsco-classification-class-a-d-registration-requirements-emerging-market-strategy

[25e] Digital Healthcare 2026 — India. Chambers and Partners Global Practice Guides. https://practiceguides.chambers.com/practice-guides/digital-healthcare-2026/india/trends-and-developments

[26] Digital Personal Data Protection Act, 2023 (India), and DPDP Rules.

---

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
