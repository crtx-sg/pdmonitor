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

