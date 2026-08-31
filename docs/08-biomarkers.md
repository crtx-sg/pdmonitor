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

