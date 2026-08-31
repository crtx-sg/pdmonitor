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

