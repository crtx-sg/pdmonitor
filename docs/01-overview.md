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

