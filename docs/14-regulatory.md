## 14. Privacy, security and regulatory position

### 14.1 Intended use — the highest-stakes decision **[REG]**

Because the CDSCO exclusion is function-specific rather than product-specific [25c], a single medical-purpose function changes the classification of the whole product. Two candidate intended-use statements must be drafted — one scoped to remain outside device regulation, one for a regulated monitoring claim — with an explicit list of the features that move the product from the first to the second.

**Features that would push the product into scope:** any inferred clinical state presented as an assessment rather than a measurement; any severity score; any medication timing or dose recommendation (FR-901); any output framed as supporting a diagnostic or therapeutic decision.

### 14.2 Data protection

DPDP Act 2023 and Rules: lawful basis and consent design; notice content; consent manager interaction; data principal rights (access, correction, erasure, grievance); retention limits; breach notification. Health data warrants elevated care throughout.

**Diminished capacity.** The design must handle lawful caregiver-mediated consent where the patient's capacity is reduced, without defaulting to it.

### 14.3 Voice as biometric

Raw audio is biometric and re-identifiable; it cannot be truly de-identified. Required: separate granular consent for raw-audio retention; **default non-retention** with features extracted on-device; explicit handling of incidental caregiver voice; and a decision, recorded, on whether monologue content is ever stored as text.

### 14.3a Video as biometric — stricter than voice

Face video is the most identifiable data this product touches. It carries not only the patient's identity but potentially the identity of anyone else in frame, their home interior, and inferable attributes the patient never consented to disclose.

Requirements, stricter than the audio policy:

| Control | Rule |
|---|---|
| **Retention** | Raw video is **never retained** beyond the processing window and **never leaves the device**, in any consent tier |
| **Extraction** | Landmark and AU extraction is on-device only |
| **What is stored** | Numeric AU intensity time-series and derived features only. No frames, no thumbnails, no landmark point clouds that could reconstruct a face |
| **Consent** | Separate, granular, revocable, distinct from audio consent |
| **Bystanders** | Frame check must detect and warn on additional faces; sessions with multiple faces are discarded |
| **Preview** | Live preview shown to the patient during capture so they always know the camera is active |
| **Indicator** | Persistent, unmissable recording indicator |
| **Revocation** | Revoking facial consent deletes all derived facial features, not merely stops future capture |

**[REG]** Facial analysis producing an inference about the patient's clinical state moves the product decisively toward a medical purpose under the function-specific test in §14.1. The facial module is the single feature most likely to change the regulatory classification, which is a further reason it sits outside the MVP.

### 14.4 Security

Threat model; encryption at rest and in transit; key management; authentication appropriate for an elderly user (passwords are a poor fit — consider device-bound biometric or PIN with caregiver recovery); device loss; scoped caregiver access; audit logging; third-party SDK data-leakage review.

### 14.5 Research use

If data will be used for research or model development: institutional ethics committee approval; consent separate from app terms; ICMR National Ethical Guidelines; CTRI registration if it constitutes a study; de-identification limits (see §14.3).

### 14.6 Export

GDPR and EU MDR / FDA implications to be assessed separately if the product leaves India.

---

