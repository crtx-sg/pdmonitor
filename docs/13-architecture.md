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

