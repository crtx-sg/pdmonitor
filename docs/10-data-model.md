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

