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

