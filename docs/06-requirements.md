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

