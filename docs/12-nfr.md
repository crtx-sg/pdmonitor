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

