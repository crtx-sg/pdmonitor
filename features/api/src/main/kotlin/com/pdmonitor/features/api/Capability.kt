package com.pdmonitor.features.api

/**
 * A class of feature extraction the build may or may not contain.
 *
 * These are the extractor components of docs/13-architecture.md 13.1.2, not feature families.
 * Whether a capability is present is decided at build time by the tier-B profile
 * (docs/21-configuration.md 21.2) and is not reachable from any runtime setting (CFG-1, DEP-2).
 * A capability that is absent has no code in the artifact, and its surfaces are not rendered at
 * all -- not rendered and disabled.
 */
enum class Capability {
    /** C-30 acoustic extractor. */
    ACOUSTIC,

    /** C-31 voice activity detection and segmentation. */
    VAD,

    /** C-33 automatic speech recognition. */
    ASR,

    /** C-35 IMU feature extractor. */
    IMU,

    /** C-36 touch feature extractor. */
    TOUCH,

    /** C-37 facial landmark and action-unit extractor (v1.1). */
    FACIAL,
}
