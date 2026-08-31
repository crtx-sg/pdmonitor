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

